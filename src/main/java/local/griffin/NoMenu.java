package local.griffin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import static local.griffin.GlassTexture.paint;

/** Native buttons keep mouse, keyboard and narrator support while the glass skin renders separately. */
public final class NoMenu extends Screen {
    private int x, y;
    private ButtonWidget toggle, done;
    private long lastFrame;
    private float position, rowHover, doneHover, lightX, lightY;

    public NoMenu() {
        super(Text.literal("No menu"));
    }

    private static Text toggleLabel() {
        return Text.literal(Griffin.enabled() ? "Выключить модель" : "Включить модель");
    }

    @Override protected void init() {
        GlassTexture.ensureLoaded();
        x = (width - 288) / 2;
        y = (height - 174) / 2;
        position = Griffin.enabled() ? 1f : 0f;
        lightX = 85;
        lightY = 24;
        lastFrame = System.nanoTime();
        toggle = addSelectableChild(ButtonWidget.builder(toggleLabel(), b -> {
            Griffin.toggle(client);
            b.setMessage(toggleLabel());
        }).dimensions(x+140,y+88,132,31).build());
        done = addSelectableChild(ButtonWidget.builder(Text.literal("Готово"), b -> close())
                .dimensions(x+140,y+128,132,31).build());
    }

    private final GlassPass glass = new GlassPass();
    private boolean fallback;

    @Override public void renderBackground(DrawContext c, int mx, int my, float delta) {
        if (fallback) super.renderBackground(c,mx,my,delta);
        else c.fillGradient(0,0,width,height,0x200B1424,0x4C050F1C);
    }

    @Override public void removed() {
        glass.close();
        super.removed();
    }

    private void backdrop(DrawContext c) {
        if (!fallback) {
            try {
                glass.draw(c,x,y,lightX,lightY);
                return;
            } catch (RuntimeException | LinkageError problem) {
                fallback = true;
                System.err.println("[Griffin] Glass shader unavailable, using vanilla blur: " + problem);
                glass.close();
            }
        }
        for (int j=0;j<174;j++) {
            double dy = Math.max(0,Math.abs(j+.5-87)-61);
            int inset = (int)Math.round(26-Math.sqrt(676-dy*dy));
            c.fill(x+inset,y+j,x+288-inset,y+j+1,0xB5222D41);
        }
    }

    private static float focus(ButtonWidget button, int mx, int my) {
        return button.isMouseOver(mx,my) || button.isFocused() ? 1 : 0;
    }

    @Override public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c,mx,my,delta);
        if (client.player == null) return;
        boolean on = Griffin.enabled();
        long now = System.nanoTime();
        float dt = Math.min(.1f,(now-lastFrame)*1e-9f);
        lastFrame = now;
        float ease = 1f-(float)Math.exp(-21f*dt);
        position += ((on?1:0)-position)*ease;
        rowHover += (focus(toggle,mx,my)-rowHover)*ease;
        doneHover += (focus(done,mx,my)-doneHover)*ease;
        lightX += (Math.clamp(144+(mx-x-144)*.65f,68f,220f)-lightX)*ease*.65f;
        lightY += (Math.clamp(87+(my-y-87)*.72f,20f,154f)-lightY)*ease*.65f;

        backdrop(c);
        paint(c,x+134,y+42,on?0:144,208,144,40,255);
        paint(c,x+134,y+84,0,248,144,40,255);
        paint(c,x+134,y+84,144,248,144,40,Math.round(235*rowHover));
        paint(c,x+134,y+121,0,288,144,48,255);
        paint(c,x+134,y+121,144,288,144,48,Math.round(255*doneHover));
        paint(c,x+222,y+89,0,336,44,30,255);
        paint(c,x+222,y+89,44,336,44,30,Math.round(position*255));
        paint(c,x+223+Math.round(position*16),y+89,88,336,26,30,255);

        float lookX = 70 + Math.clamp((mx-x-70)*.22f, -16f, 16f);
        float lookY = 101 + Math.clamp((my-y-101)*.18f, -11f, 11f);
        InventoryScreen.drawEntity(c,x+14,y+43,x+126,y+159,on?60:45,
                .0625f,x+lookX,y+lookY,client.player);
    }
}
