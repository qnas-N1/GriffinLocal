package local.griffin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.ReloadableTexture;
import net.minecraft.client.texture.TextureContents;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL;
import org.lwjgl.system.MemoryStack;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

import static org.lwjgl.opengl.GL33C.*;

/** Captures only the area behind the menu. All OpenGL work runs on the render thread. */
final class GlassPass implements AutoCloseable {
    private static final int W = 320, H = 208;
    private static final Identifier PANEL = Identifier.of("griffin","dynamic/panel");
    private static final int[] CAPS = { GL_SCISSOR_TEST, GL_BLEND, GL_DEPTH_TEST, GL_CULL_FACE,
            GL_STENCIL_TEST, GL_FRAMEBUFFER_SRGB, GL_RASTERIZER_DISCARD };
    private final int[] viewport = new int[4];
    private final boolean[] enabled = new boolean[CAPS.length];
    private int vao, readFbo, drawFbo, a, b, blur, liquid, axis, tintLoc, scaleLoc, lightLoc;
    private int lastScale;
    private Method mainColor, texture, glId;

    // Use a managed texture for the last pass so the GUI can queue it in the
    // correct order relative to the HUD, controls and live player preview.
    private static final class Output extends ReloadableTexture {
        final int scale;
        Output(int scale) { super(PANEL); this.scale = scale; }
        @Override public TextureContents loadContents(ResourceManager resources) {
            return new TextureContents(new NativeImage(W*scale,H*scale,true),null);
        }
    }

    private static int shader(int type, String name) {
        String text;
        try (var in = GlassPass.class.getResourceAsStream("/assets/griffin/shaders/" + name)) {
            if (in == null) throw new IOException("Missing shader " + name);
            text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) { throw new UncheckedIOException(e); }
        int id = glCreateShader(type);
        glShaderSource(id,text);
        glCompileShader(id);
        if (glGetShaderi(id,GL_COMPILE_STATUS) == GL_FALSE) {
            String log = glGetShaderInfoLog(id);
            glDeleteShader(id);
            throw new IllegalStateException(name + ": " + log);
        }
        return id;
    }

    private static int program(int vertex, String name) {
        int fragment = shader(GL_FRAGMENT_SHADER,name);
        int id = glCreateProgram();
        try {
            glAttachShader(id,vertex);
            glAttachShader(id,fragment);
            glLinkProgram(id);
            if (glGetProgrami(id,GL_LINK_STATUS) == GL_FALSE)
                throw new IllegalStateException(name + ": " + glGetProgramInfoLog(id));
            glUseProgram(id);
            glUniform1i(glGetUniformLocation(id,"source"),0);
            return id;
        } catch (RuntimeException error) {
            glDeleteProgram(id);
            throw error;
        } finally { glDeleteShader(fragment); }
    }

    private static int scratch() {
        int id = glGenTextures();
        glBindTexture(GL_TEXTURE_2D,id);
        glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MIN_FILTER,GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MAG_FILTER,GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_WRAP_S,GL_CLAMP_TO_EDGE);
        glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_WRAP_T,GL_CLAMP_TO_EDGE);
        glTexImage2D(GL_TEXTURE_2D,0,GL_RGBA8,W,H,0,GL_RGBA,GL_UNSIGNED_BYTE,0L);
        return id;
    }

    private void init() {
        int vertex = shader(GL_VERTEX_SHADER,"fullscreen.vert");
        try {
            blur = program(vertex,"gaussian.frag");
            liquid = program(vertex,"liquid.frag");
        } finally { glDeleteShader(vertex); }
        axis = glGetUniformLocation(blur,"axis");
        tintLoc = glGetUniformLocation(liquid,"transparency");
        scaleLoc = glGetUniformLocation(liquid,"scale");
        lightLoc = glGetUniformLocation(liquid,"light");
        readFbo = glGenFramebuffers();
        drawFbo = glGenFramebuffers();
        vao = glGenVertexArrays();
        a = scratch();
        b = scratch();
    }

    // 1.21.4 exposes integer texture names. From 1.21.5 the same framebuffer
    // getter returns a GpuTexture and its OpenGL backend exposes the name.
    private int textureId(Object object, boolean main) {
        try {
            if (mainColor == null) {
                try {
                    mainColor = Framebuffer.class.getMethod("method_30277");
                    if (mainColor.getReturnType() != int.class) {
                        texture = AbstractTexture.class.getMethod("method_68004");
                        glId = Class.forName("net.minecraft.class_10868").getMethod("method_68427");
                    } else texture = AbstractTexture.class.getMethod("method_4624");
                } catch (NoSuchMethodException dev) {
                    mainColor = Framebuffer.class.getMethod("getColorAttachment");
                    texture = AbstractTexture.class.getMethod("getGlId");
                }
            }
            Object result = (main ? mainColor : texture).invoke(object);
            return (Integer)(glId == null ? result : glId.invoke(result));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to resolve the OpenGL attachment",e);
        }
    }

    private static void attach(int target, int texture) {
        glFramebufferTexture2D(target,GL_COLOR_ATTACHMENT0,GL_TEXTURE_2D,texture,0);
        int status = glCheckFramebufferStatus(target);
        if (status != GL_FRAMEBUFFER_COMPLETE)
            throw new IllegalStateException("Incomplete glass framebuffer " + status);
    }

    private static void pass(int from, int to) {
        glBindTexture(GL_TEXTURE_2D,from);
        attach(GL_DRAW_FRAMEBUFFER,to);
        glDrawArrays(GL_TRIANGLES,0,3);
    }

    void draw(DrawContext context, int x, int y, float lightX, float lightY, int alpha) {
        var client = MinecraftClient.getInstance();
        var fb = client.getFramebuffer();
        var manager = client.getTextureManager();
        int scale = Math.max(1, Math.round((float)fb.textureWidth/context.getScaledWindowWidth()));
        if (lastScale != scale) {
            manager.registerTexture(PANEL,new Output(scale));
            lastScale = scale;
        }
        int src = textureId(fb,true);
        int dst = textureId(manager.getTexture(PANEL),false);
        if (src <= 0 || dst <= 0 || src == dst) throw new IllegalStateException("Invalid glass textures");

        int read = glGetInteger(GL_READ_FRAMEBUFFER_BINDING);
        int draw = glGetInteger(GL_DRAW_FRAMEBUFFER_BINDING);
        int program = glGetInteger(GL_CURRENT_PROGRAM);
        int array = glGetInteger(GL_VERTEX_ARRAY_BINDING);
        int active = glGetInteger(GL_ACTIVE_TEXTURE);
        glGetIntegerv(GL_VIEWPORT,viewport);
        glActiveTexture(GL_TEXTURE0);
        int bound = glGetInteger(GL_TEXTURE_BINDING_2D);
        boolean samplers = GL.getCapabilities().OpenGL33;
        int sampler = samplers ? glGetInteger(GL_SAMPLER_BINDING) : 0;
        for (int i=0;i<CAPS.length;i++) enabled[i] = glIsEnabled(CAPS[i]);
        try (MemoryStack stack = MemoryStack.stackPush()) {
            var mask = stack.malloc(4);
            glGetBooleanv(GL_COLOR_WRITEMASK,mask);
            try {
                for (int cap : CAPS) glDisable(cap);
                if (samplers) glBindSampler(0,0);
                glColorMask(true,true,true,true);
                if (vao == 0) init();
                glBindVertexArray(vao);
                glBindFramebuffer(GL_READ_FRAMEBUFFER,readFbo);
                attach(GL_READ_FRAMEBUFFER,src);
                glBindFramebuffer(GL_DRAW_FRAMEBUFFER,drawFbo);
                attach(GL_DRAW_FRAMEBUFFER,a);
                // Flip once from OpenGL bottom-left to GUI top-left. The 16-unit
                // horizontal and 14-unit upper margins extend beyond the filter.
                int left = (x-16)*scale;
                int top = fb.textureHeight-(y-14)*scale;
                glBlitFramebuffer(left,top,left+W*scale,top-H*scale,0,0,W,H,GL_COLOR_BUFFER_BIT,GL_LINEAR);
                glViewport(0,0,W,H);
                if(Griffin.blur>0) {
                    float radius=Griffin.blur/70f;
                    glUseProgram(blur);
                    glUniform2f(axis,radius/W,0);
                    pass(a,b);
                    glUniform2f(axis,0,radius/H);
                    pass(b,a);
                }
                glViewport(0,0,W*scale,H*scale);
                glUseProgram(liquid);
                glUniform1f(tintLoc,Griffin.transparency/100f);
                glUniform1f(scaleLoc,scale);
                glUniform2f(lightLoc,lightX,lightY);
                pass(a,dst);
            } finally {
                glColorMask(mask.get(0)!=0,mask.get(1)!=0,mask.get(2)!=0,mask.get(3)!=0);
                glBindFramebuffer(GL_READ_FRAMEBUFFER,read);
                glBindFramebuffer(GL_DRAW_FRAMEBUFFER,draw);
                glUseProgram(program);
                glBindVertexArray(array);
                glViewport(viewport[0],viewport[1],viewport[2],viewport[3]);
                glBindTexture(GL_TEXTURE_2D,bound);
                if (samplers) glBindSampler(0,sampler);
                glActiveTexture(active);
                for (int i=0;i<CAPS.length;i++) if (enabled[i]) glEnable(CAPS[i]);
            }
        }
        GlassTexture.paint(context,PANEL,x-16,y-14,0,0,W,H,W,H,alpha);
    }

    @Override public void close() {
        if (readFbo!=0) glDeleteFramebuffers(readFbo);
        if (drawFbo!=0) glDeleteFramebuffers(drawFbo);
        if (a!=0) glDeleteTextures(a);
        if (b!=0) glDeleteTextures(b);
        if (vao!=0) glDeleteVertexArrays(vao);
        if (blur!=0) glDeleteProgram(blur);
        if (liquid!=0) glDeleteProgram(liquid);
        readFbo = drawFbo = a = b = vao = blur = liquid = 0;
        if (lastScale!=0) {
            MinecraftClient.getInstance().getTextureManager().destroyTexture(PANEL);
            lastScale=0;
        }
    }
}
