package top.mulicstintic;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Ефекти поверх екрана. */
public final class Overlay {
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");
    private static final long START = System.currentTimeMillis();

    public static void render(DrawContext ctx, MinecraftClient client, ClientPlayerEntity player, int width, int height) {
        int cx = width / 2, cy = height / 2;
        long now = System.currentTimeMillis();
        double t = now / 1000.0;

        if (Feature.WARM_FILTER.active()) ctx.fill(0, 0, width, height, 0x18FF8C20);
        if (Feature.COLD_FILTER.active()) ctx.fill(0, 0, width, height, 0x182080FF);
        if (Feature.CINEMA.active()) {
            ctx.fill(0, 0, width, height / 12, 0xFF000000);
            ctx.fill(0, height - height / 12, width, height, 0xFF000000);
        }
        if (Feature.SCREEN_SNOW.active()) {
            for (int i = 0; i < 70; i++) {
                int x = (int) ((i * 83.1 + Math.sin(t + i) * 8 + width) % width);
                int y = (int) ((i * 47.9 + t * (15 + i % 13)) % height);
                ctx.fill(x, y, x + 1 + i % 2, y + 1 + i % 2, 0xB0FFFFFF);
            }
        }
        if (Feature.SCREEN_STARS.active()) {
            for (int i = 0; i < 40; i++) {
                int x = (int) ((i * 131.7) % width);
                int y = (int) ((i * 71.3) % height);
                int a = (int) (80 + 80 * Math.sin(t * 2 + i));
                if (a > 10) ctx.fill(x, y, x + 2, y + 2, Draw.alpha(Config.color(i), a));
            }
        }
        if (Feature.BORDER.active()) {
            for (int x = 0; x < width; x += 4) {
                ctx.fill(x, 0, x + 4, 2, Config.color(x / 16));
                ctx.fill(x, height - 2, x + 4, height, Config.color(x / 16 + 8));
            }
            for (int y = 0; y < height; y += 4) {
                ctx.fill(0, y, 2, y + 4, Config.color(y / 16 + 8));
                ctx.fill(width - 2, y, width, y + 4, Config.color(y / 16));
            }
        }
        if (Feature.HOTBAR_GLOW.active()) {
            Draw.accent(ctx, cx - 91, height - 24, 182, 1);
            ctx.fillGradient(cx - 91, height - 40, cx + 91, height - 24,
                    Draw.alpha(Config.color(0), 0), Draw.alpha(Config.color(0), 90));
        }
        if (Feature.CROSS_DOT.active()) ctx.fill(cx - 1, cy - 1, cx + 1, cy + 1, Config.color(0));
        if (Feature.CROSS_CIRCLE.active()) {
            for (int i = 0; i < 24; i++) {
                double a = Math.PI * 2 * i / 24 + t;
                int x = cx + (int) Math.round(Math.cos(a) * 9), y = cy + (int) Math.round(Math.sin(a) * 9);
                ctx.fill(x, y, x + 1, y + 1, Config.color(i));
            }
        }
        if (Feature.HIT_MARKER.active() && now - Extras.lastHit < 200) {
            for (int i = 4; i < 8; i++) {
                ctx.fill(cx - i, cy - i, cx - i + 1, cy - i + 1, 0xFFFFFFFF);
                ctx.fill(cx + i, cy - i, cx + i + 1, cy - i + 1, 0xFFFFFFFF);
                ctx.fill(cx - i, cy + i, cx - i + 1, cy + i + 1, 0xFFFFFFFF);
                ctx.fill(cx + i, cy + i, cx + i + 1, cy + i + 1, 0xFFFFFFFF);
            }
        }
        if (Feature.HURT_FLASH.active() && player.hurtTime > 0) {
            ctx.fill(0, 0, width, height, Draw.alpha(0xFF2030, player.hurtTime * 7));
        }
        Layout.HEALTH.push(ctx);
        if (Feature.HEALTH_BAR.active()) {
            float ratio = Math.max(0f, Math.min(1f, player.getHealth() / player.getMaxHealth()));
            Draw.round(ctx, cx - 60, height - 68, 120, 6, 3, Draw.PANEL);
            Draw.round(ctx, cx - 60, height - 68, Math.max(6, (int) (120 * ratio)), 6, 3, Config.color(0));
        }
        Layout.pop(ctx);
        Layout.CLOCK.push(ctx);
        if (Feature.BIG_CLOCK.active()) {
            ctx.getMatrices().pushMatrix();
            ctx.getMatrices().translate(cx, height / 4f);
            ctx.getMatrices().scale(3f, 3f);
            ctx.drawCenteredTextWithShadow(client.textRenderer, LocalTime.now().format(CLOCK), 0, 0, Config.color(0));
            ctx.getMatrices().popMatrix();
        }
        Layout.pop(ctx);
        long played = now - START;
        if (Feature.BREAK_REMINDER.active() && played > 3_600_000 && played % 3_600_000 < 10_000) {
            ctx.drawCenteredTextWithShadow(client.textRenderer, "Прошёл час игры. Сделай перерыв!",
                    cx, height / 3, 0xFFFFD060);
        }
    }
}
