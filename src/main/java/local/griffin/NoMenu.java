package local.griffin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** The native buttons handle keyboard navigation, narration and clicks on all supported versions. */
public final class NoMenu extends Screen {
    private static final int WHITE = 0xFFF3F7FA, MUTED = 0xFFADBAC8, GREEN = 0xFF78E2AD;
    private int x, y;
    private ButtonWidget toggle, done;

    public NoMenu() {
        super(Text.literal("No menu"));
    }

    private static Text toggleLabel() {
        return Text.literal(Griffin.enabled() ? "Выключить модель" : "Включить модель");
    }

    @Override protected void init() {
        x = (width - 258) / 2;
        y = (height - 150) / 2;
        toggle = addSelectableChild(ButtonWidget.builder(toggleLabel(), b -> toggleModel())
                .dimensions(x+125, y+79, 120, 24).build());
        done = addSelectableChild(ButtonWidget.builder(Text.literal("Готово"), b -> close())
                .dimensions(x+125, y+113, 120, 24).build());
    }

    void toggleModel() {
        Griffin.toggle(client);
        toggle.setMessage(toggleLabel());
    }

    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // A single translucent layer is drawn in render, including on versions with automatic blur.
    }

    private static boolean highlighted(ButtonWidget button, int mx, int my) {
        return button.isMouseOver(mx, my) || button.isFocused();
    }

    private void label(DrawContext c, String text, int dx, int dy, int color) {
        int left = x + dx;
        c.drawCenteredTextWithShadow(textRenderer, text, left + textRenderer.getWidth(text)/2, y+dy, color);
    }

    @Override public void render(DrawContext c, int mx, int my, float delta) {
        if (client.player == null) return;
        c.fill(0, 0, width, height, 0x88081119);
        c.fill(x-1, y+3, x+260, y+153, 0x7004090E);
        c.fill(x-1, y-1, x+259, y+151, 0xFF465264);
        c.fill(x, y, x+258, y+150, 0xFF151C26);
        c.fill(x, y, x+258, y+27, 0xFF202A37);
        // Pixel glasses in the title bar.
        c.fill(x+11,y+11,x+32,y+13,GREEN);
        for (int start : new int[]{13,23}) {
            c.fill(x+start,y+9,x+start+7,y+16,GREEN);
            c.fill(x+start+2,y+11,x+start+5,y+14,0xFF202A37);
        }
        Text brand = Text.literal("No menu").formatted(Formatting.BOLD);
        c.drawCenteredTextWithShadow(textRenderer,brand,x+39+textRenderer.getWidth(brand)/2,y+9,WHITE);
        c.fill(x+225,y+6,x+246,y+20,0xFF354254);
        c.drawCenteredTextWithShadow(textRenderer,"F8",x+236,y+9,MUTED);

        c.fill(x+12,y+38,x+114,y+138,0xFF293946);
        c.fill(x+12,y+115,x+114,y+138,0xFF23313D);
        c.fill(x+28,y+126,x+98,y+130,0xFF192732);
        float lookX = 63 + Math.clamp((mx-x-63)*.25f, -18f, 18f);
        float lookY = 88 + Math.clamp((my-y-88)*.22f, -12f, 12f);
        InventoryScreen.drawEntity(c,x+12,y+38,x+114,y+138,Griffin.enabled()?55:40,
                .0625f,x+lookX,y+lookY,client.player);

        boolean on = Griffin.enabled();
        label(c,on ? "Питер Гриффин" : "Обычный скин",125,43,WHITE);
        label(c,"Видно только тебе",125,58,MUTED);
        boolean focus = highlighted(toggle,mx,my);
        c.fill(x+125,y+79,x+245,y+103,focus ? 0xFF526579 : 0xFF303D4C);
        label(c,"Модель",133,87,WHITE);
        label(c,"F7",181,87,MUTED);
        c.fill(x+214,y+85,x+238,y+97,on ? GREEN : 0xFF758191);
        int knob = x + (on ? 228 : 216);
        c.fill(knob,y+87,knob+8,y+95,0xFF15212C);
        c.fill(x+125,y+113,x+245,y+137,highlighted(done,mx,my) ? 0xFFA3F8CA : GREEN);
        c.drawCenteredTextWithShadow(textRenderer,"Готово",x+185,y+121,0xFF15352D);
    }
}
