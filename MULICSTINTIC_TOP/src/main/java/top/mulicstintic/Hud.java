package top.mulicstintic;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.EntityHitResult;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class Hud {
    private static final int BG = 0x90000000;
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final ArrayDeque<Long> leftClicks = new ArrayDeque<>();
    private static final ArrayDeque<Long> rightClicks = new ArrayDeque<>();
    private static boolean leftWas, rightWas;

    public static void tick(MinecraftClient client) {
        boolean left = client.options.attackKey.isPressed();
        boolean right = client.options.useKey.isPressed();
        long now = System.currentTimeMillis();
        if (left && !leftWas) leftClicks.add(now);
        if (right && !rightWas) rightClicks.add(now);
        leftWas = left;
        rightWas = right;
        leftClicks.removeIf(t -> now - t > 1000);
        rightClicks.removeIf(t -> now - t > 1000);
    }

    public static void render(DrawContext ctx, RenderTickCounter counter) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null || client.options.hudHidden
                || client.getDebugHud().shouldShowDebugHud()) return;

        TextRenderer font = client.textRenderer;
        int width = ctx.getScaledWindowWidth();
        int height = ctx.getScaledWindowHeight();

        if (Feature.VIGNETTE.enabled) {
            int c = (Config.color(0) & 0xFFFFFF) | 0x50000000;
            ctx.fillGradient(0, 0, width, 24, c, c & 0xFFFFFF);
            ctx.fillGradient(0, height - 24, width, height, c & 0xFFFFFF, c);
        }

        // Лівий верхній кут
        int y = 4;
        if (Feature.WATERMARK.enabled) {
            String name = "MULICSTINTIC_TOP";
            ctx.fill(2, y - 2, 8 + font.getWidth(name), y + 11, BG);
            int x = 5;
            for (int i = 0; i < name.length(); i++) {
                String ch = String.valueOf(name.charAt(i));
                ctx.drawTextWithShadow(font, ch, x, y, Config.color(i));
                x += font.getWidth(ch);
            }
            y += 16;
        }
        List<String> info = new ArrayList<>();
        if (Feature.FPS.enabled) info.add("FPS: " + client.getCurrentFps());
        if (Feature.PING.enabled && client.getNetworkHandler() != null) {
            PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(player.getUuid());
            if (entry != null) info.add("Ping: " + entry.getLatency() + " ms");
        }
        if (Feature.COORDS.enabled) {
            info.add(String.format("XYZ: %.1f / %.1f / %.1f", player.getX(), player.getY(), player.getZ()));
        }
        if (Feature.DIRECTION.enabled) info.add("Напрямок: " + player.getHorizontalFacing().asString());
        if (Feature.SPEED.enabled) {
            info.add(String.format("Швидкість: %.2f б/с", player.getVelocity().horizontalLength() * 20));
        }
        if (Feature.CLOCK.enabled) info.add(LocalTime.now().format(TIME));
        if (Feature.GAME_TIME.enabled) {
            long ticks = client.world.getTimeOfDay() % 24000;
            info.add(String.format("У світі: %02d:%02d", (ticks / 1000 + 6) % 24, ticks % 1000 * 60 / 1000));
        }
        for (String line : info) {
            box(ctx, font, line, 2, y, 0xFFFFFFFF);
            y += 12;
        }

        // Правий верхній кут: увімкнені функції
        if (Feature.MODULE_LIST.enabled) {
            List<String> names = new ArrayList<>();
            for (Feature f : Feature.values()) {
                if (f.enabled && f != Feature.MODULE_LIST && f != Feature.WATERMARK) names.add(f.title);
            }
            names.sort(Comparator.comparingInt((String s) -> font.getWidth(s)).reversed());
            int my = 2;
            for (int i = 0; i < names.size() && my < height - 60; i++) {
                int w = font.getWidth(names.get(i));
                ctx.fill(width - w - 8, my, width, my + 11, BG);
                ctx.fill(width - 2, my, width, my + 11, Config.color(i));
                ctx.drawTextWithShadow(font, names.get(i), width - w - 5, my + 2, Config.color(i));
                my += 11;
            }
        }

        // Зліва знизу: клавіші та CPS
        int ky = height - 92;
        if (Feature.KEYSTROKES.enabled) {
            key(ctx, font, "W", client.options.forwardKey, 26, ky, 20);
            key(ctx, font, "A", client.options.leftKey, 4, ky + 22, 20);
            key(ctx, font, "S", client.options.backKey, 26, ky + 22, 20);
            key(ctx, font, "D", client.options.rightKey, 48, ky + 22, 20);
            key(ctx, font, "SPACE", client.options.jumpKey, 4, ky + 44, 64);
        }
        if (Feature.CPS.enabled) box(ctx, font, leftClicks.size() + " | " + rightClicks.size() + " CPS", 4, ky + 68, 0xFFFFFFFF);

        // Броня з міцністю
        if (Feature.ARMOR.enabled) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            int ay = height - 90;
            for (EquipmentSlot slot : slots) {
                ItemStack stack = player.getEquippedStack(slot);
                if (stack.isEmpty()) continue;
                ctx.drawItem(stack, width - 20, ay);
                if (stack.isDamageable()) {
                    String left = String.valueOf(stack.getMaxDamage() - stack.getDamage());
                    ctx.drawTextWithShadow(font, left, width - 24 - font.getWidth(left), ay + 4, 0xFFFFFFFF);
                }
                ay += 18;
            }
        }

        if (Feature.EFFECTS.enabled) {
            int ey = height / 2 - 40;
            for (StatusEffectInstance effect : player.getStatusEffects()) {
                String time = effect.isInfinite() ? "∞"
                        : String.format("%d:%02d", effect.getDuration() / 1200, effect.getDuration() / 20 % 60);
                String text = effect.getEffectType().value().getName().getString()
                        + " " + (effect.getAmplifier() + 1) + "  " + time;
                box(ctx, font, text, 2, Math.max(ey, y + 4), Config.color(ey));
                ey = Math.max(ey, y + 4) + 12;
            }
        }

        // Панель цілі: тільки те, на що дивитесь у межах досяжності
        if (Feature.TARGET_HUD.enabled && client.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity target && !target.isInvisible()) {
            int x = width / 2 + 16, ty = height / 2 + 16;
            float ratio = Math.min(1f, target.getHealth() / target.getMaxHealth());
            ctx.fill(x, ty, x + 120, ty + 32, BG);
            ctx.drawTextWithShadow(font, target.getName(), x + 5, ty + 4, 0xFFFFFFFF);
            ctx.drawTextWithShadow(font, String.format("HP: %.1f", target.getHealth()), x + 5, ty + 15, 0xFFCCCCCC);
            ctx.fill(x + 5, ty + 26, x + 115, ty + 29, 0xFF333333);
            ctx.fill(x + 5, ty + 26, x + 5 + (int) (110 * ratio), ty + 29, Config.color(0));
        }

        if (Feature.CROSSHAIR.enabled && client.options.getPerspective().isFirstPerson()) {
            int cx = width / 2, cy = height / 2, c = Config.color(0);
            ctx.fill(cx - 7, cy, cx - 2, cy + 1, c);
            ctx.fill(cx + 3, cy, cx + 8, cy + 1, c);
            ctx.fill(cx, cy - 7, cx + 1, cy - 2, c);
            ctx.fill(cx, cy + 3, cx + 1, cy + 8, c);
        }
    }

    private static void box(DrawContext ctx, TextRenderer font, String text, int x, int y, int color) {
        ctx.fill(x, y, x + font.getWidth(text) + 6, y + 11, BG);
        ctx.drawTextWithShadow(font, text, x + 3, y + 2, color);
    }

    private static void key(DrawContext ctx, TextRenderer font, String label, KeyBinding key, int x, int y, int w) {
        ctx.fill(x, y, x + w, y + 20, key.isPressed() ? 0xC0FFFFFF : BG);
        ctx.drawCenteredTextWithShadow(font, label, x + w / 2, y + 6, Config.color(x));
    }
}
