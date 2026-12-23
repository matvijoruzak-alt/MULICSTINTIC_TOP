package top.mulicstintic;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    private static final int COL = 112, ROW = 15, GAP = 8, HEAD = 20;
    private static final float[] anim = new float[Feature.values().length];
    private float open;

    public MenuScreen() {
        super(Text.literal("MULICSTINTIC_TOP"));
    }

    private int startX() {
        int count = Feature.Category.values().length;
        return (width - count * COL - (count - 1) * GAP) / 2;
    }

    private int startY() {
        return 30;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x80000000);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        open = Draw.approach(open, 1f, delta * 0.35f);
        int slide = (int) ((1f - open) * 40);

        ctx.drawCenteredTextWithShadow(textRenderer, "MULICSTINTIC_TOP", width / 2, 12, Config.color(0));

        int x = startX();
        for (Feature.Category category : Feature.Category.values()) {
            int y = startY() + slide;
            int rows = 0;
            for (Feature f : Feature.values()) if (f.category == category) rows++;

            Draw.round(ctx, x, y, COL, HEAD + rows * ROW + 4, 6, Draw.PANEL);
            ctx.drawCenteredTextWithShadow(textRenderer, category.title, x + COL / 2, y + 6, 0xFFFFFFFF);
            Draw.accent(ctx, x + 8, y + HEAD - 3, COL - 16, 1);

            int row = y + HEAD;
            for (Feature f : Feature.values()) {
                if (f.category != category) continue;
                int i = f.ordinal();
                anim[i] = Draw.approach(anim[i], f.enabled ? 1f : 0f, delta * 0.3f);
                boolean hover = inside(mouseX, mouseY, x + 3, row, COL - 6, ROW - 1);
                if (hover) Draw.round(ctx, x + 3, row, COL - 6, ROW - 1, 4, 0x30FFFFFF);
                int a = (int) (anim[i] * 90);
                if (a > 8) Draw.round(ctx, x + 3, row, COL - 6, ROW - 1, 4, Draw.alpha(Config.color(row / 8), a));
                int textX = x + 8 + (int) (anim[i] * 3);
                ctx.drawTextWithShadow(textRenderer, f.title, textX, row + 3, f.enabled ? 0xFFFFFFFF : 0xFF8A8A99);
                row += ROW;
            }
            x += COL + GAP;
        }

        int bx = width / 2 - 60, by = height - 24;
        Draw.round(ctx, bx, by, 120, 16, 6, Draw.PANEL);
        ctx.drawCenteredTextWithShadow(textRenderer, "Тема: " + Config.THEMES[Config.theme],
                width / 2, by + 4, Config.color(0));
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        if (inside(mx, my, width / 2 - 60, height - 24, 120, 16)) {
            Config.theme = (Config.theme + 1) % Config.THEMES.length;
            return true;
        }
        int x = startX();
        for (Feature.Category category : Feature.Category.values()) {
            int row = startY() + HEAD;
            for (Feature f : Feature.values()) {
                if (f.category != category) continue;
                if (inside(mx, my, x + 3, row, COL - 6, ROW - 1)) {
                    f.enabled = !f.enabled;
                    Hud.notify(f);
                    return true;
                }
                row += ROW;
            }
            x += COL + GAP;
        }
        return super.mouseClicked(click, doubled);
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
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
