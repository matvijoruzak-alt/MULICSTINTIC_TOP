package top.mulicstintic;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.MathHelper;

/** Додаткові елементи HUD. */
public final class Extras {
    private static final int[] fps = new int[60];
    private static final int[] speed = new int[60];
    private static int ticks;
    private static int combo;
    static long lastHit;
    static int totalHits;

    public static void hit() {
        combo++;
        totalHits++;
        lastHit = System.currentTimeMillis();
    }

    public static void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null) return;
        if (player.hurtTime > 0 || System.currentTimeMillis() - lastHit > 2500) combo = 0;
        if (++ticks % 4 != 0) return;
        System.arraycopy(fps, 1, fps, 0, fps.length - 1);
        System.arraycopy(speed, 1, speed, 0, speed.length - 1);
        fps[fps.length - 1] = client.getCurrentFps();
        speed[speed.length - 1] = (int) (player.getVelocity().horizontalLength() * 200);
    }

    public static void render(DrawContext ctx, MinecraftClient client, ClientPlayerEntity player, int width, int height) {
        TextRenderer font = client.textRenderer;
        int cx = width / 2;
        int top = 4;

        if (Feature.LOW_HP.active() && player.getHealth() <= 6f) {
            int a = (int) (60 + 40 * Math.sin(System.currentTimeMillis() / 150.0));
            int red = Draw.alpha(0xFF2030, a);
            ctx.fillGradient(0, 0, width, 40, red, 0x00FF2030);
            ctx.fillGradient(0, height - 40, width, height, 0x00FF2030, red);
        }

        Layout.TOP.push(ctx);
        if (Feature.COMPASS.active()) {
            float yaw = MathHelper.wrapDegrees(player.getYaw());
            String[] names = {"Ю", "ЮЗ", "З", "СЗ", "С", "СВ", "В", "ЮВ"};
            Draw.round(ctx, cx - 80, top, 160, 14, 6, Draw.PANEL);
            for (int i = 0; i < names.length; i++) {
                float diff = MathHelper.wrapDegrees(i * 45 - yaw);
                if (Math.abs(diff) > 75) continue;
                ctx.drawCenteredTextWithShadow(font, names[i], cx + (int) diff, top + 3, 0xFFFFFFFF);
            }
            ctx.fill(cx, top + 12, cx + 1, top + 15, Config.color(0));
            top += 18;
        }

        if (Feature.BLOCK_INFO.active() && client.crosshairTarget instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK) {
            String name = client.world.getBlockState(hit.getBlockPos()).getBlock().getName().getString();
            int w = font.getWidth(name) + 12;
            Draw.round(ctx, cx - w / 2, top, w, 12, 4, Draw.PANEL);
            ctx.drawCenteredTextWithShadow(font, name, cx, top + 2, 0xFFFFFFFF);
            top += 15;
        }

        if (Feature.FPS_GRAPH.active()) {
            graph(ctx, font, "FPS " + client.getCurrentFps(), fps, cx - 62, top);
            top += 38;
        }
        if (Feature.SPEED_GRAPH.active()) {
            graph(ctx, font, "Скорость", speed, cx - 62, top);
        }
        Layout.pop(ctx);

        if (Feature.COMBO.active() && combo > 1) {
            ctx.drawCenteredTextWithShadow(font, combo + " комбо", cx, height / 2 + 24, Config.color(combo));
        }

        Layout.ITEMS.push(ctx);
        if (Feature.ITEM_COUNTS.active()) {
            Item[] items = {Items.TOTEM_OF_UNDYING, Items.GOLDEN_APPLE, Items.ENDER_PEARL, Items.ARROW};
            int x = cx + 100;
            for (Item item : items) {
                int count = 0;
                for (int i = 0; i < player.getInventory().size(); i++) {
                    ItemStack stack = player.getInventory().getStack(i);
                    if (stack.isOf(item)) count += stack.getCount();
                }
                if (count == 0) continue;
                ctx.drawItem(new ItemStack(item), x, height - 20);
                ctx.drawTextWithShadow(font, String.valueOf(count), x + 10, height - 10, 0xFFFFFFFF);
                x += 22;
            }
        }
        Layout.pop(ctx);

        ItemStack held = player.getMainHandStack();
        Layout.DURA.push(ctx);
        if (Feature.HELD_DURABILITY.active() && held.isDamageable()) {
            String left = (held.getMaxDamage() - held.getDamage()) + " / " + held.getMaxDamage();
            ctx.drawCenteredTextWithShadow(font, left, cx - 160, height - 14, 0xFFFFFFFF);
        }
        Layout.pop(ctx);

        Layout.INVENTORY.push(ctx);
        if (Feature.INVENTORY.active()) {
            int x0 = width - 9 * 18 - 6, y0 = height - 156;
            Draw.round(ctx, x0 - 3, y0 - 3, 9 * 18 + 6, 3 * 18 + 6, 6, Draw.PANEL);
            for (int slot = 9; slot < 36; slot++) {
                ItemStack stack = player.getInventory().getStack(slot);
                int x = x0 + (slot - 9) % 9 * 18 + 1, y = y0 + (slot - 9) / 9 * 18 + 1;
                if (stack.isEmpty()) continue;
                ctx.drawItem(stack, x, y);
                ctx.drawStackOverlay(font, stack, x, y);
            }
        }
        Layout.pop(ctx);
    }

    private static void graph(DrawContext ctx, TextRenderer font, String title, int[] data, int x, int y) {
        Draw.round(ctx, x, y, 124, 35, 6, Draw.PANEL);
        ctx.drawTextWithShadow(font, title, x + 4, y + 3, 0xFFFFFFFF);
        int max = 1;
        for (int v : data) max = Math.max(max, v);
        for (int i = 0; i < data.length; i++) {
            int h = data[i] * 20 / max;
            ctx.fill(x + 2 + i * 2, y + 33 - h, x + 4 + i * 2, y + 33, Config.color(i / 4));
        }
    }
}
