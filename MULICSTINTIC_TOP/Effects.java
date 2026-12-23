package top.mulicstintic;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.particle.Particle;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

/** Косметичні частки. Бачите їх тільки ви. */
public final class Effects {
    private static int age;
    private static boolean wasOnGround = true;
    private static int jumpAge = -1;
    private static double jumpX, jumpY, jumpZ;

    public static void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null || client.isPaused()) return;
        age++;

        double x = player.getX(), y = player.getY(), z = player.getZ();
        double top = y + player.getHeight();
        boolean thirdPerson = !client.options.getPerspective().isFirstPerson();

        if (Feature.CHINA_HAT.active() && thirdPerson && age % 2 == 0) {
            for (int ring = 0; ring < 4; ring++) {
                circle(client, dust(ring * 2, 0.5f), x, top + 0.3 - ring * 0.08, z, 0.08 + ring * 0.18, 6 + ring * 7);
            }
        }
        if (Feature.HALO.active() && thirdPerson && age % 2 == 0) {
            circle(client, dust(0, 0.6f), x, top + 0.4, z, 0.35, 18);
        }
        if (Feature.WINGS.active() && thirdPerson && age % 3 == 0) wings(client, player);
        if (Feature.TRAIL.active() && player.getVelocity().horizontalLengthSquared() > 0.001) {
            add(client, dust(age, 0.9f), x, y + 0.15, z);
            add(client, dust(age + 4, 0.7f), x, y + 0.45, z);
        }
        if (Feature.AURA.active()) {
            double angle = age * 0.3;
            double h = y + (age % 40) / 20.0;
            add(client, ParticleTypes.END_ROD, x + Math.cos(angle) * 0.8, h, z + Math.sin(angle) * 0.8);
            add(client, ParticleTypes.END_ROD, x - Math.cos(angle) * 0.8, h, z - Math.sin(angle) * 0.8);
        }

        if (age % 3 == 0) ambientAll(client, player);
        if (player.getVelocity().horizontalLengthSquared() > 0.001) {
            if (Feature.FLAME_TRAIL.active()) add(client, ParticleTypes.FLAME, x, y + 0.1, z);
            if (Feature.SOUL_TRAIL.active()) add(client, ParticleTypes.SOUL_FIRE_FLAME, x, y + 0.25, z);
            if (Feature.CLOUD_STEPS.active() && age % 3 == 0) add(client, ParticleTypes.CLOUD, x, y + 0.05, z);
        }
        shapes(client, player, x, y, z, top, thirdPerson);

        // коло, що розходиться від точки стрибка
        if (wasOnGround && !player.isOnGround() && player.getVelocity().y > 0) {
            jumpAge = 0;
            jumpX = x;
            jumpY = y;
            jumpZ = z;
        }
        wasOnGround = player.isOnGround();
        if (jumpAge >= 0) {
            if (Feature.JUMP_CIRCLES.active()) {
                double radius = 0.3 + jumpAge * 0.18;
                circle(client, dust(jumpAge, 0.6f), jumpX, jumpY + 0.05, jumpZ, radius, 14 + jumpAge * 4);
            }
            if (++jumpAge > 7) jumpAge = -1;
        }

        LivingEntity target = Target.current;
        if (Feature.TARGET_RING.active() && target != null) {
            double h = target.getY() + target.getHeight() * (0.5 + 0.5 * Math.sin(age * 0.2));
            double radius = target.getWidth() * 0.9;
            for (int i = 0; i < 3; i++) {
                double a = age * 0.35 + i * Math.PI * 2 / 3;
                add(client, dust(i * 3, 0.8f),
                        target.getX() + Math.cos(a) * radius, h, target.getZ() + Math.sin(a) * radius);
            }
        }
    }

    private static void ambientAll(MinecraftClient client, ClientPlayerEntity player) {
        if (Feature.SNOW.active()) ambient(client, ParticleTypes.SNOWFLAKE, player);
        if (Feature.CHERRY.active()) ambient(client, ParticleTypes.CHERRY_LEAVES, player);
        if (Feature.HEARTS.active()) ambient(client, ParticleTypes.HEART, player);
        if (Feature.NOTES.active()) ambient(client, ParticleTypes.NOTE, player);
        if (Feature.SPARKS.active()) ambient(client, ParticleTypes.ELECTRIC_SPARK, player);
        if (Feature.RUNES.active()) ambient(client, ParticleTypes.ENCHANT, player);
        if (Feature.PORTAL.active()) ambient(client, ParticleTypes.PORTAL, player);
        if (Feature.STARS.active()) ambient(client, ParticleTypes.END_ROD, player);
        if (Feature.GLOW.active()) ambient(client, ParticleTypes.GLOW, player);
        if (Feature.WAX.active()) ambient(client, ParticleTypes.WAX_ON, player);
        if (Feature.EMERALDS.active()) ambient(client, ParticleTypes.HAPPY_VILLAGER, player);
        if (Feature.MAGIC.active()) ambient(client, ParticleTypes.WITCH, player);
        if (Feature.CRIT_AURA.active()) ambient(client, ParticleTypes.CRIT, player);
    }

    private static void ambient(MinecraftClient client, ParticleEffect effect, ClientPlayerEntity player) {
        double angle = Math.random() * Math.PI * 2;
        double radius = 0.7 + Math.random() * 1.8;
        add(client, effect, player.getX() + Math.cos(angle) * radius,
                player.getY() + Math.random() * 2.6, player.getZ() + Math.sin(angle) * radius);
    }

    private static boolean wasAirborne;

    private static void shapes(MinecraftClient client, ClientPlayerEntity player,
                               double x, double y, double z, double top, boolean thirdPerson) {
        if (Feature.SPIRAL.active()) {
            double a = age * 0.5;
            add(client, dust(age, 0.7f), x + Math.cos(a) * 0.7, y + (age % 30) / 15.0, z + Math.sin(a) * 0.7);
        }
        if (Feature.ORBIT.active()) {
            for (int i = 0; i < 3; i++) {
                double a = age * 0.2 + i * Math.PI * 2 / 3;
                add(client, dust(i * 5, 0.9f), x + Math.cos(a) * 1.1, y + 1 + Math.sin(a + i) * 0.6,
                        z + Math.sin(a) * 1.1);
            }
        }
        if (Feature.FEET_RING.active() && age % 2 == 0) {
            circle(client, dust(2, 0.6f), x, y + 0.05, z, 0.8, 22);
        }
        if (Feature.CROWN.active() && thirdPerson && age % 2 == 0) {
            circle(client, dust(1, 0.5f), x, top + 0.15, z, 0.28, 16);
            for (int i = 0; i < 6; i++) {
                double a = Math.PI * 2 * i / 6;
                add(client, dust(i, 0.6f), x + Math.cos(a) * 0.28, top + 0.32, z + Math.sin(a) * 0.28);
            }
        }
        if (wasAirborne && player.isOnGround() && Feature.LAND_WAVE.active()) {
            for (int ring = 1; ring <= 3; ring++) {
                circle(client, dust(ring * 3, 0.8f), x, y + 0.05, z, ring * 0.5, ring * 14);
            }
        }
        wasAirborne = !player.isOnGround();
    }

    public static void hit(MinecraftClient client, LivingEntity entity) {
        double y = entity.getY() + entity.getHeight() / 2;
        for (int i = 0; i < 20; i++) {
            particle(client, i % 2 == 0 ? ParticleTypes.ENCHANTED_HIT : ParticleTypes.FIREWORK,
                    entity.getX(), y, entity.getZ(),
                    (Math.random() - 0.5) * 0.6, (Math.random() - 0.3) * 0.5, (Math.random() - 0.5) * 0.6);
        }
    }

    public static void burst(MinecraftClient client, ParticleEffect effect, LivingEntity entity) {
        for (int i = 0; i < 8; i++) {
            add(client, effect, entity.getX() + Math.random() - 0.5,
                    entity.getY() + Math.random() * entity.getHeight(), entity.getZ() + Math.random() - 0.5);
        }
    }

    public static void kill(MinecraftClient client, LivingEntity entity) {
        for (int i = 0; i < 80; i++) {
            particle(client, ParticleTypes.TOTEM_OF_UNDYING,
                    entity.getX(), entity.getY() + 1, entity.getZ(),
                    (Math.random() - 0.5), Math.random(), (Math.random() - 0.5));
        }
    }

    private static void wings(MinecraftClient client, ClientPlayerEntity player) {
        double yaw = Math.toRadians(player.getBodyYaw());
        double backX = Math.sin(yaw) * 0.35, backZ = -Math.cos(yaw) * 0.35;
        double sideX = Math.cos(yaw), sideZ = Math.sin(yaw);
        double flap = 0.85 + 0.15 * Math.sin(age * 0.25);
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 1; i <= 8; i++) {
                double out = (0.1 + i * 0.12) * flap * side;
                double up = 1.15 + Math.sin(i / 8.0 * Math.PI * 0.8) * 0.55;
                for (int feather = 0; feather < 1 + (8 - i) / 3; feather++) {
                    add(client, dust(i + feather, 0.5f),
                            player.getX() + backX + sideX * out,
                            player.getY() + up - feather * 0.2,
                            player.getZ() + backZ + sideZ * out);
                }
            }
        }
    }

    private static ParticleEffect dust(int offset, float size) {
        if (!Feature.COLOR_DUST.active()) return ParticleTypes.END_ROD;
        return new DustParticleEffect(Config.color(offset) & 0xFFFFFF, size);
    }

    private static void circle(MinecraftClient client, ParticleEffect effect,
                               double x, double y, double z, double radius, int points) {
        for (int i = 0; i < points; i++) {
            double a = Math.PI * 2 * i / points + age * 0.1;
            add(client, effect, x + Math.cos(a) * radius, y, z + Math.sin(a) * radius);
        }
    }

    private static void add(MinecraftClient client, ParticleEffect effect, double x, double y, double z) {
        particle(client, effect, x, y, z, 0, 0, 0);
    }

    private static void particle(MinecraftClient client, ParticleEffect effect,
                                 double x, double y, double z, double vx, double vy, double vz) {
        Particle spawned = client.particleManager.addParticle(effect, x, y, z, vx, vy, vz);
        // коротке життя, щоб іскри не тягнулися шлейфом за гравцем
        if (spawned != null && effect == ParticleTypes.END_ROD) spawned.setMaxAge(8);
    }
}
