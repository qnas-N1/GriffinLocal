package local.griffin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.ReloadableTexture;
import net.minecraft.client.texture.TextureContents;
import net.minecraft.resource.ResourceManager;
import java.io.IOException;

// Direct registration also works on clients with Fabric Loader alone.
final class PeterTexture extends ReloadableTexture {
    private static boolean registered;
    private PeterTexture() { super(Griffin.TEXTURE); }

    static void ensureLoaded() {
        if (!registered) {
            MinecraftClient.getInstance().getTextureManager().registerTexture(Griffin.TEXTURE, new PeterTexture());
            registered = true;
        }
    }

    @Override public TextureContents loadContents(ResourceManager manager) throws IOException {
        try (var input = PeterTexture.class.getResourceAsStream("/assets/griffin/textures/peter.png")) {
            if (input == null) throw new IOException("Missing Peter texture");
            return new TextureContents(NativeImage.read(input), null);
        }
    }
}
