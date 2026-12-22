package top.mulicstintic;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

/** Косметичні частки навколо власного гравця. Бачите їх тільки ви. */
public final class Effects {
    private static int age;

    public static void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null || client.isPaused()) return;
        age++;

        double x = player.getX(), y = player.getY(), z = player.getZ();
        double top = y + player.getHeight();
        // від першої особи капелюх і німб закривали б огляд
        boolean thirdPerson = !client.options.getPerspective().isFirstPerson();

        if (Feature.CHINA_HAT.enabled && thirdPerson && age % 3 == 0) {
            for (int ring = 0; ring < 3; ring++) {
                circle(client, dust(ring), x, top + 0.25 - ring * 0.1, z, 0.15 + ring * 0.22, 8 + ring * 6);
            }
        }
        if (Feature.HALO.enabled && thirdPerson && age % 2 == 0) {
            circle(client, dust(0), x, top + 0.35, z, 0.35, 14);
        }
        if (Feature.TRAIL.enabled && player.getVelocity().horizontalLengthSquared() > 0.001) {
            add(client, dust(age), x, y + 0.15, z);
        }
        if (Feature.AURA.enabled) {
            double angle = age * 0.3;
            double height = y + (age % 40) / 20.0;
            add(client, ParticleTypes.END_ROD, x + Math.cos(angle) * 0.8, height, z + Math.sin(angle) * 0.8);
            add(client, ParticleTypes.END_ROD, x - Math.cos(angle) * 0.8, height, z - Math.sin(angle) * 0.8);
        }
    }

    private static ParticleEffect dust(int offset) {
        return new DustParticleEffect(Config.color(offset) & 0xFFFFFF, 0.6f);
    }

    private static void circle(MinecraftClient client, ParticleEffect effect,
                               double x, double y, double z, double radius, int points) {
        for (int i = 0; i < points; i++) {
            double a = Math.PI * 2 * i / points + age * 0.1;
            add(client, effect, x + Math.cos(a) * radius, y, z + Math.sin(a) * radius);
        }
    }

    private static void add(MinecraftClient client, ParticleEffect effect, double x, double y, double z) {
        client.world.addParticleClient(effect, x, y, z, 0, 0, 0);
    }
}
