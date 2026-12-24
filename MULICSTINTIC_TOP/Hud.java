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

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class Hud {
    private static final int BG = Draw.PANEL;
    private static final float[] slide = new float[Feature.values().length];
    private static final float[] keyAnim = new float[512];
    private static float health = 1f;
    private static Feature noticeFeature;
    private static long noticeAt;
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final ArrayDeque<Long> leftClicks = new ArrayDeque<>();
    private static final ArrayDeque<Long> rightClicks = new ArrayDeque<>();
    private static boolean leftWas, rightWas;
    private static final long START = System.currentTimeMillis();

    public static void notify(Feature feature) {
        noticeFeature = feature;
        noticeAt = System.currentTimeMillis();
    }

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
        if (player == null || client.world == null) return;
        tick(client); // щокадру, щоб CPS не губив швидкі кліки
        if (client.options.hudHidden) return;

        TextRenderer font = client.textRenderer;
        int width = ctx.getScaledWindowWidth();
        int height = ctx.getScaledWindowHeight();

        if (Feature.VIGNETTE.active()) {
            int c = (Config.color(0) & 0xFFFFFF) | 0x50000000;
            ctx.fillGradient(0, 0, width, 24, c, c & 0xFFFFFF);
            ctx.fillGradient(0, height - 24, width, height, c & 0xFFFFFF, c);
        }

        // Лівий верхній кут
        int y = 4;
        Layout.MARK.push(ctx);
        if (Feature.WATERMARK.active()) {
            String name = "MULICSTINTIC_TOP v10";
            int ping = 0;
            if (client.getNetworkHandler() != null) {
                PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(player.getUuid());
                if (entry != null) ping = entry.getLatency();
            }
            String stats = client.getCurrentFps() + " fps  " + ping + " ms  " + LocalTime.now().format(TIME);
            int nameW = font.getWidth(name);
            int total = nameW + font.getWidth(stats) + 22;
            Draw.round(ctx, 4, y, total, 16, 6, BG);
            int x = 10;
            for (int i = 0; i < name.length(); i++) {
                String ch = String.valueOf(name.charAt(i));
                ctx.drawTextWithShadow(font, ch, x, y + 4, Config.color(i));
                x += font.getWidth(ch);
            }
            ctx.fill(x + 4, y + 4, x + 5, y + 12, 0x80FFFFFF);
            ctx.drawTextWithShadow(font, stats, x + 9, y + 4, 0xFFDDDDDD);
            y += 20;
        }
        Layout.pop(ctx);
        List<String> info = new ArrayList<>();
        if (Feature.COORDS.active()) {
            info.add(String.format("XYZ: %.1f / %.1f / %.1f", player.getX(), player.getY(), player.getZ()));
        }
        if (Feature.DIRECTION.active()) info.add("Направление: " + switch (player.getHorizontalFacing()) {
            case NORTH -> "север";
            case SOUTH -> "юг";
            case WEST -> "запад";
            default -> "восток";
        });
        if (Feature.SPEED.active()) {
            info.add(String.format("Скорость: %.2f б/с", player.getVelocity().horizontalLength() * 20));
        }
        if (Feature.GAME_TIME.active()) {
            long ticks = client.world.getTimeOfDay() % 24000;
            info.add(String.format("В мире: %02d:%02d", (ticks / 1000 + 6) % 24, ticks % 1000 * 60 / 1000));
        }
        if (Feature.PLAYTIME.active()) {
            long sec = (System.currentTimeMillis() - START) / 1000;
            info.add(String.format("В игре: %d:%02d:%02d", sec / 3600, sec / 60 % 60, sec % 60));
        }
        if (Feature.SERVER_IP.active() && client.getCurrentServerEntry() != null) {
            info.add("Сервер: " + client.getCurrentServerEntry().address);
        }
        if (Feature.MEMORY.active()) {
            Runtime rt = Runtime.getRuntime();
            info.add("RAM: " + (rt.totalMemory() - rt.freeMemory()) / 1048576 + " / " + rt.maxMemory() / 1048576 + " MB");
        }
        Info.add(info, client, player);
        int startY = y, lineX = 2, columnWidth = 0;
        Layout.INFO.push(ctx);
        for (String line : info) {
            if (y > height - 112) {
                y = startY;
                lineX += columnWidth + 12;
                columnWidth = 0;
            }
            box(ctx, font, line, lineX, y, 0xFFFFFFFF);
            columnWidth = Math.max(columnWidth, font.getWidth(line));
            y += 12;
        }
        Layout.pop(ctx);

        // Правий верхній кут: увімкнені функції з плавною появою
        List<Feature> list = new ArrayList<>(List.of(Feature.values()));
        list.sort(Comparator.comparingInt((Feature f) -> font.getWidth(f.title)).reversed());
        float step = counter.getDynamicDeltaTicks() * 0.3f;
        int my = 4;
        Layout.MODULES.push(ctx);
        for (Feature f : list) {
            int i = f.ordinal();
            boolean shown = Feature.MODULE_LIST.active() && f.active()
                    && f != Feature.MODULE_LIST && f != Feature.WATERMARK;
            slide[i] = Draw.approach(slide[i], shown ? 1f : 0f, step);
            if (slide[i] < 0.02f || my > height - 110) continue;
            int w = font.getWidth(f.title) + 10;
            int x = width - (int) (w * slide[i]) - 3;
            Draw.round(ctx, x, my, w, 11, 3, BG);
            ctx.fill(x + w - 2, my + 1, x + w, my + 10, Config.color(my / 11));
            ctx.drawTextWithShadow(font, f.title, x + 4, my + 2, Config.color(my / 11));
            my += (int) Math.ceil(12 * slide[i]);
        }
        Layout.pop(ctx);

        // Зліва знизу: клавіші та CPS
        Layout.KEYS.push(ctx);
        int ky = height - 92;
        if (Feature.KEYSTROKES.active()) {
            key(ctx, font, "W", client.options.forwardKey, 26, ky, 20);
            key(ctx, font, "A", client.options.leftKey, 4, ky + 22, 20);
            key(ctx, font, "S", client.options.backKey, 26, ky + 22, 20);
            key(ctx, font, "D", client.options.rightKey, 48, ky + 22, 20);
            key(ctx, font, "SPACE", client.options.jumpKey, 4, ky + 44, 64);
        }
        if (Feature.CPS.active()) box(ctx, font, leftClicks.size() + " | " + rightClicks.size() + " CPS", 4, ky + 68, 0xFFFFFFFF);
        Layout.pop(ctx);

        // Броня з міцністю
        Layout.ARMOR.push(ctx);
        if (Feature.ARMOR.active()) {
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
        Layout.pop(ctx);

        Layout.EFFECTS.push(ctx);
        if (Feature.EFFECTS.active()) {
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
        Layout.pop(ctx);

        // Панель цілі
        LivingEntity target = Target.current;
        Layout.TARGET.push(ctx);
        if (Feature.TARGET_HUD.active() && target != null) {
            int x = width / 2 + 18, ty = height / 2 + 14;
            float ratio = Math.max(0f, Math.min(1f, target.getHealth() / target.getMaxHealth()));
            health = Draw.approach(health, ratio, counter.getDynamicDeltaTicks() * 0.25f);
            Draw.round(ctx, x, ty, 132, 38, 8, BG);
            Draw.accent(ctx, x + 8, ty, 116, 1);
            ctx.drawTextWithShadow(font, target.getName(), x + 8, ty + 6, 0xFFFFFFFF);
            ctx.drawTextWithShadow(font, String.format("%.1f HP", target.getHealth()), x + 8, ty + 18, 0xFFBBBBCC);
            Draw.round(ctx, x + 8, ty + 30, 116, 4, 2, 0xFF2A2A35);
            Draw.round(ctx, x + 8, ty + 30, Math.max(4, (int) (116 * health)), 4, 2, Config.color(0));
        }
        Layout.pop(ctx);

        if (Feature.CROSSHAIR.active() && client.options.getPerspective().isFirstPerson()) {
            int cx = width / 2, cy = height / 2, c = Config.color(0);
            float charge = player.getAttackCooldownProgress(0f);
            int gap = 2 + (int) ((1f - charge) * 4);
            ctx.fill(cx - gap - 5, cy, cx - gap, cy + 1, c);
            ctx.fill(cx + gap + 1, cy, cx + gap + 6, cy + 1, c);
            ctx.fill(cx, cy - gap - 5, cx + 1, cy - gap, c);
            ctx.fill(cx, cy + gap + 1, cx + 1, cy + gap + 6, c);
            if (charge < 1f) ctx.fill(cx - 8, cy + 14, cx - 8 + (int) (17 * charge), cy + 16, c);
        }

        Extras.render(ctx, client, player, width, height);
        Overlay.render(ctx, client, player, width, height);
        Pvp.render(ctx, client, player, width, height);

        long since = System.currentTimeMillis() - noticeAt;
        if (Feature.NOTIFICATIONS.active() && noticeFeature != null && since < 2000) {
            String text = noticeFeature.title + (noticeFeature.enabled ? ": включено" : ": выключено");
            int w = font.getWidth(text) + 16;
            float in = Math.min(1f, Math.min(since, 2000 - since) / 250f);
            int x = width - (int) (w * in) - 4;
            Draw.round(ctx, x, height - 180, w, 18, 6, BG);
            Draw.accent(ctx, x + 6, height - 164, w - 12, 1);
            ctx.drawTextWithShadow(font, text, x + 8, height - 175, 0xFFFFFFFF);
        }
    }

    private static void box(DrawContext ctx, TextRenderer font, String text, int x, int y, int color) {
        Draw.round(ctx, x, y, font.getWidth(text) + 8, 11, 4, BG);
        ctx.drawTextWithShadow(font, text, x + 4, y + 2, color);
    }

    private static void key(DrawContext ctx, TextRenderer font, String label, KeyBinding key, int x, int y, int w) {
        int i = (x * 7 + y % 97) % keyAnim.length;
        keyAnim[i] = Draw.approach(keyAnim[i], key.isPressed() ? 1f : 0f, 0.25f);
        Draw.round(ctx, x, y, w, 20, 5, BG);
        int a = (int) (keyAnim[i] * 170);
        if (a > 8) Draw.round(ctx, x, y, w, 20, 5, Draw.alpha(Config.color(x), a));
        ctx.drawCenteredTextWithShadow(font, label, x + w / 2, y + 6, 0xFFFFFFFF);
    }
}
