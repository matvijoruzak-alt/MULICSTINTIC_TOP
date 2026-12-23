package top.mulicstintic;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.util.hit.EntityHitResult;

/** Поточна ціль: тільки та, яку гравець бачить. */
public final class Target {
    public static LivingEntity current;
    private static long seenAt;

    public static void set(LivingEntity entity) {
        current = entity;
        seenAt = System.currentTimeMillis();
    }

    public static void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null) {
            current = null;
            return;
        }
        if (client.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity living
                && !living.isDead() && !(living instanceof ArmorStandEntity)) {
            set(living);
        }
        if (current == null) return;

        if (current.isDead()) {
            if (Feature.KILL_EFFECT.active() && System.currentTimeMillis() - Extras.lastHit < 2000) Effects.kill(client, current);
            current = null;
        } else if (current.isRemoved() || current.isInvisible() || !player.canSee(current)
                || player.squaredDistanceTo(current) > 64
                || System.currentTimeMillis() - seenAt > 2000) {
            current = null;
        }
    }
}
