package top.mulicstintic;

import net.minecraft.client.gui.DrawContext;

/** Заокруглені панелі та інші примітиви. */
public final class Draw {
    public static final int PANEL = 0xC0101018;

    public static void round(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        ctx.fill(x, y + r, x + w, y + h - r, color);
        for (int i = 0; i < r; i++) {
            double d = r - i - 0.5;
            int inset = r - (int) Math.round(Math.sqrt(r * r - d * d));
            ctx.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            ctx.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, color);
        }
    }

    /** Горизонтальна смуга з переливом кольорів теми. */
    public static void accent(DrawContext ctx, int x, int y, int w, int h) {
        for (int i = 0; i < w; i += 2) {
            ctx.fill(x + i, y, x + Math.min(i + 2, w), y + h, Config.color(i / 6));
        }
    }

    public static int alpha(int color, int alpha) {
        return (color & 0xFFFFFF) | (alpha << 24);
    }

    public static float approach(float value, float target, float speed) {
        return value + (target - value) * Math.min(1f, speed);
    }
}
