package top.mulicstintic;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

public class HudEditorScreen extends Screen {
    private Layout dragged;
    private int grabX, grabY;

    public HudEditorScreen() {
        super(Text.literal("Редактор HUD"));
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x40000000);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        if (dragged != null) {
            int[] b = dragged.base(width, height);
            dragged.x = MathHelper.clamp(mouseX - grabX, -b[0], Math.max(-b[0], width - b[2] - b[0]));
            dragged.y = MathHelper.clamp(mouseY - grabY, -b[1], Math.max(-b[1], height - b[3] - b[1]));
        }
        for (Layout e : Layout.values()) {
            int[] b = e.base(width, height);
            int x = b[0] + e.x, y = b[1] + e.y;
            int color = e == dragged ? 0x60FFFFFF : 0x30FFFFFF;
            ctx.fill(x, y, x + b[2], y + b[3], color);
            ctx.fill(x, y, x + b[2], y + 1, Config.color(e.ordinal()));
            ctx.drawTextWithShadow(textRenderer, e.title, x + 2, y + 2, 0xFFFFFFFF);
        }
        ctx.drawCenteredTextWithShadow(textRenderer, "Тяни мышкой. Правый клик: вернуть на место. Esc: сохранить",
                width / 2, height / 2 - 30, 0xFFFFFFFF);
        Draw.round(ctx, width / 2 - 50, height / 2 - 16, 100, 16, 6, Draw.PANEL);
        ctx.drawCenteredTextWithShadow(textRenderer, "Сбросить всё", width / 2, height / 2 - 12, Config.color(0));
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        if (mx >= width / 2.0 - 50 && mx < width / 2.0 + 50 && my >= height / 2.0 - 16 && my < height / 2.0) {
            for (Layout e : Layout.values()) {
                e.x = 0;
                e.y = 0;
            }
            return true;
        }
        Layout[] all = Layout.values();
        for (int i = all.length - 1; i >= 0; i--) {
            Layout e = all[i];
            int[] b = e.base(width, height);
            if (mx >= b[0] + e.x && mx < b[0] + e.x + b[2] && my >= b[1] + e.y && my < b[1] + e.y + b[3]) {
                if (click.button() == 1) {
                    e.x = 0;
                    e.y = 0;
                } else {
                    dragged = e;
                    grabX = (int) mx - e.x;
                    grabY = (int) my - e.y;
                }
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragged = null;
        return super.mouseReleased(click);
    }

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
