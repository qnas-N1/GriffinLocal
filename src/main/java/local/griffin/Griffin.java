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
    private static boolean enabled = true, prevModel, prevMenu;

    static {
        if (Files.isRegularFile(CONFIG)) {
            var p = new Properties();
            try (var reader = Files.newBufferedReader(CONFIG)) {
                p.load(reader);
                enabled = Boolean.parseBoolean(p.getProperty("enabled", "true"));
            } catch (IOException | IllegalArgumentException e) {
                System.err.println("[Griffin] Cannot read preferences: " + e);
            }
        }
    }

    public static boolean matches(PlayerEntityRenderState state) {
        var self = MinecraftClient.getInstance().player;
        return enabled && self != null && state.id == self.getId();
    }


    public static boolean enabled() { return enabled; }

    public static void tick(MinecraftClient client) {
        long window = client.getWindow().getHandle();
        boolean model = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_F7) == GLFW.GLFW_PRESS;
        boolean menu = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_F8) == GLFW.GLFW_PRESS;
        if (client.player != null && client.isWindowFocused()) {
            if (menu && !prevMenu) {
                if (client.currentScreen == null) client.setScreen(new NoMenu());
                else if (client.currentScreen instanceof NoMenu open) open.close();
            } else if (model && !prevModel) {
                if (client.currentScreen == null) toggle(client);
                else if (client.currentScreen instanceof NoMenu open) open.toggleModel();
            }
        }
        prevModel = model;
        prevMenu = menu;
    }

    static void toggle(MinecraftClient client) {
        enabled = !enabled;
        String message = enabled ? "Питер Гриффин" : "Обычный скин";
        try {
            Files.writeString(CONFIG, "enabled=" + enabled + "\n");
        } catch (IOException e) {
            message += " (не удалось сохранить настройки)";
        }
        client.inGameHud.setOverlayMessage(Text.literal(message), false);
    }
}
