package local.griffin;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Griffin {
    public static final Identifier TEXTURE = Identifier.of("griffin", "textures/peter.png");
    private static final Path CONFIG = FabricLoader.getInstance().getConfigDir().resolve("griffinlocal.properties");
    private static boolean enabled = true, prevMenu;
    static boolean english, autoUpdates=true;
    static int outfit, transparency=60, blur=70;
    private static float jump, run;

    static {
        if (Files.isRegularFile(CONFIG)) {
            var p = new Properties();
            try (var reader = Files.newBufferedReader(CONFIG)) {
                p.load(reader);
                enabled = Boolean.parseBoolean(p.getProperty("enabled", "true"));
                autoUpdates=Boolean.parseBoolean(p.getProperty("autoUpdates","true"));
                english = "en".equals(p.getProperty("language"));
                outfit=read(p,"outfit",0,2);
                transparency=read(p,"transparency",60,100);
                blur=read(p,"blur",70,100);
            } catch (IOException | IllegalArgumentException e) {
                System.err.println("[Griffin] Cannot read preferences: " + e);
            }
        }
    }

    private static int read(Properties p,String key,int fallback,int max) {
        try { return Math.clamp(Integer.parseInt(p.getProperty(key)),0,max); }
        catch (NumberFormatException e) { return fallback; }
    }
    static void save() {
        try {
            Files.createDirectories(CONFIG.getParent());
            Files.writeString(CONFIG, "enabled="+enabled+"\nlanguage="+(english?"en":"ru")
                    +"\noutfit="+outfit+"\ntransparency="+transparency+"\nblur="+blur+"\nautoUpdates="+autoUpdates+"\n");
        } catch (IOException e) {
            MinecraftClient.getInstance().inGameHud.setOverlayMessage(Text.literal(english?
                    "Cannot save settings":"Не удалось сохранить настройки"),false);
        }
    }

    public static boolean matches(PlayerEntityRenderState state) {
        var self = MinecraftClient.getInstance().player;
        return enabled && self != null && state.id == self.getId();
    }
    public static boolean enabled() { return enabled; }
    public static int style() { return outfit; }
    static void toggle() { enabled=!enabled; save(); }
    public static boolean firstPerson() {
        var client=MinecraftClient.getInstance();
        return enabled && client.player!=null && client.getCameraEntity()==client.player;
    }

    public static void tick(MinecraftClient client) {
        long window = client.getWindow().getHandle();
        boolean menu = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_F12) == GLFW.GLFW_PRESS;
        var p=client.player;
        if (menu && !prevMenu && p != null && client.isWindowFocused()) {
            if (client.currentScreen == null) client.setScreen(new NoMenu());
            else if (client.currentScreen instanceof NoMenu open) open.close();
        }
        prevMenu = menu;
        if(p!=null) Updates.tick(client);
        if(p==null || !enabled) { jump=run=0; Motion.reset(); return; }
        if(client.isPaused()) return;
        Motion.tick(p);
        boolean air=!p.isOnGround() && !p.getAbilities().flying && !p.isTouchingWater()
                && !p.isClimbing() && !p.hasVehicle();
        jump+=((air?1f:0f)-jump)*.48f;
        run+=((p.isSprinting() && !air && !p.isTouchingWater() && !p.isClimbing()?1f:0f)-run)*.38f;
    }
    static float jump() {return jump;}
    static float run() {return run;}
}
