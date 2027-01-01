package local.griffin;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.resource.metadata.TextureResourceMetadata;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.ReloadableTexture;
import net.minecraft.client.texture.TextureContents;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/** A single filtered RGBA atlas. Coordinates are in GUI units at one fourth the PNG size. */
final class GlassTexture extends ReloadableTexture {
    private static final Identifier ID = Identifier.of("griffin", "textures/glass.png");
    private static final MethodHandle PIPELINE_DRAW = pipelineDraw();
    private static int loadedScale;
    private final int scale;

    private GlassTexture(int scale) {
        super(ID);
        this.scale = scale;
    }

    static void ensureLoaded() {
        var client = MinecraftClient.getInstance();
        var window = client.getWindow();
        int scale = Math.clamp(Math.round((float)window.getFramebufferWidth() / window.getScaledWidth()), 1, 4);
        if (loadedScale != scale) {
            client.getTextureManager().registerTexture(ID, new GlassTexture(scale));
            loadedScale = scale;
        }
    }

    @Override public TextureContents loadContents(ResourceManager manager) throws IOException {
        // TextureResourceMetadata gained extra constructor parameters in 1.21.11.
        var options = new JsonObject();
        options.addProperty("blur", true);
        options.addProperty("clamp", true);
        var filter = TextureResourceMetadata.CODEC.parse(JsonOps.INSTANCE, options).getOrThrow();
        try (var input = GlassTexture.class.getResourceAsStream("/assets/griffin/textures/glass.png")) {
            if (input == null) throw new IOException("Missing glass texture");
            NativeImage source = NativeImage.read(input);
            if (scale == 4) return new TextureContents(source, filter);
            // Older GUI renderers force nearest filtering. Resample once at the physical GUI resolution.
            try (source) {
                NativeImage scaled = new NativeImage(320*scale,384*scale,false);
                try {
                    source.resizeSubRectTo(0,0,source.getWidth(),source.getHeight(),scaled);
                    return new TextureContents(scaled, filter);
                } catch (RuntimeException | Error error) {
                    scaled.close();
                    throw error;
                }
            }
        }
    }

    // From 1.21.6 the first argument is a RenderPipeline. Resolve its intermediary
    // descriptor once, so the same JAR also loads on the earlier renderer.
    private static MethodHandle pipelineDraw() {
        try {
            var pipeline = Class.forName("com.mojang.blaze3d.pipeline.RenderPipeline");
            var type = MethodType.methodType(void.class, pipeline, Identifier.class, int.class, int.class,
                    float.class, float.class, int.class, int.class, int.class, int.class, int.class, int.class, int.class);
            var draw = MethodHandles.publicLookup().findVirtual(DrawContext.class, "method_25293", type);
            var gui = Class.forName("net.minecraft.class_10799").getField("field_56883").get(null);
            return MethodHandles.insertArguments(draw, 1, gui);
        } catch (ClassNotFoundException | NoSuchMethodException legacy) {
            return null;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot bind GUI rendering pipeline", error);
        }
    }

    static void paint(DrawContext c, int x, int y, int u, int v, int w, int h, int alpha) {
        paint(c,ID,x,y,u,v,w,h,320,384,alpha);
    }

    static void paint(DrawContext c, Identifier id, int x, int y, int u, int v,
                      int w, int h, int tw, int th, int alpha) {
        if (alpha <= 0) return;
        int tint = (alpha << 24) | 0xFFFFFF;
        if (PIPELINE_DRAW == null) {
            Legacy.paint(c,id,x,y,u,v,w,h,tw,th,tint);
            return;
        }
        try {
            PIPELINE_DRAW.invokeExact(c,id,x,y,(float)u,(float)v,w,h,w,h,tw,th,tint);
        } catch (RuntimeException | Error e) {
            throw e;
        } catch (Throwable e) {
            throw new IllegalStateException("Could not render No menu", e);
        }
    }

    private static final class Legacy {
        static void paint(DrawContext c, Identifier id, int x, int y, int u, int v, int w, int h, int tw, int th, int tint) {
            c.drawTexture(RenderLayer::getGuiTextured,id,x,y,u,v,w,h,w,h,tw,th,tint);
        }
    }
}
