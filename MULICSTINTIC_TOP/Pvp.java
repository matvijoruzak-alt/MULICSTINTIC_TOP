package top.mulicstintic;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.ArrayList;
import java.util.List;

/** Підказки для PvP: тільки про власного гравця, без жодних дій за нього. */
public final class Pvp {
    public static void render(DrawContext ctx, MinecraftClient client, ClientPlayerEntity player, int width, int height) {
        int cx = width / 2;
        int y = height / 2 + 54;
        List<String> warnings = new ArrayList<>();

        if (Feature.TOTEM_WARN.active() && !player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)
                && player.getInventory().count(Items.TOTEM_OF_UNDYING) > 0) {
            warnings.add("Тотем не в левой руке!");
        }
        if (Feature.ARMOR_WARN.active()) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            for (EquipmentSlot slot : slots) {
                ItemStack stack = player.getEquippedStack(slot);
                if (stack.isDamageable() && stack.getMaxDamage() - stack.getDamage() < stack.getMaxDamage() / 10) {
                    warnings.add("Броня почти сломана: " + stack.getName().getString());
                }
            }
        }
        if (Feature.EFFECT_WARN.active()) {
            for (StatusEffectInstance effect : player.getStatusEffects()) {
                if (!effect.isInfinite() && effect.getDuration() < 200) {
                    warnings.add(effect.getEffectType().value().getName().getString()
                            + " кончается: " + (effect.getDuration() / 20 + 1) + " с");
                }
            }
        }

        Layout.PVP.push(ctx);
        if (Feature.HIT_READY.active() && player.getAttackCooldownProgress(0f) >= 1f
                && player.getMainHandStack().isDamageable()) {
            ctx.drawCenteredTextWithShadow(client.textRenderer, "Удар готов", cx, y - 14, 0xFF60FF80);
        }
        for (String warning : warnings) {
            ctx.drawCenteredTextWithShadow(client.textRenderer, warning, cx, y, 0xFFFF6060);
            y += 11;
        }
        if (Feature.ITEM_COOLDOWN.active()) {
            float left = player.getItemCooldownManager().getCooldownProgress(player.getMainHandStack(), 0f);
            if (left > 0f) {
                Draw.round(ctx, cx - 40, y + 2, 80, 5, 2, Draw.PANEL);
                Draw.round(ctx, cx - 40, y + 2, Math.max(4, (int) (80 * left)), 5, 2, Config.color(0));
            }
        }
        Layout.pop(ctx);
    }
}
