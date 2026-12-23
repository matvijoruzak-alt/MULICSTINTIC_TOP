package top.mulicstintic;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.BlockPos;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Рядки з інформацією про власного гравця та світ. */
public final class Info {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final int[] samples = new int[100];
    private static int sample, jumps;
    private static double distance, maxSpeed;
    private static boolean onGround = true;
    private static double lastX, lastZ;

    public static void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.isPaused()) return;
        double step = Math.hypot(player.getX() - lastX, player.getZ() - lastZ);
        if (step < 10) distance += step; // великі стрибки це телепорти
        lastX = player.getX();
        lastZ = player.getZ();
        maxSpeed = Math.max(maxSpeed, player.getVelocity().horizontalLength() * 20);
        if (onGround && !player.isOnGround() && player.getVelocity().y > 0) jumps++;
        onGround = player.isOnGround();
        samples[sample++ % samples.length] = client.getCurrentFps();
    }

    public static void add(List<String> out, MinecraftClient client, ClientPlayerEntity player) {
        BlockPos pos = player.getBlockPos();
        if (Feature.BIOME.active()) {
            out.add("Биом: " + client.world.getBiome(pos).getKey().map(k -> k.getValue().getPath()).orElse("?"));
        }
        if (Feature.DIMENSION.active()) out.add("Измерение: " + client.world.getRegistryKey().getValue().getPath());
        if (Feature.CHUNK.active()) out.add("Чанк: " + (pos.getX() >> 4) + ", " + (pos.getZ() >> 4));
        if (Feature.ANGLES.active()) {
            out.add(String.format("Углы: %.0f / %.0f", net.minecraft.util.math.MathHelper.wrapDegrees(player.getYaw()),
                    player.getPitch()));
        }
        if (Feature.BLOCK_UNDER.active()) {
            out.add("Под ногами: " + client.world.getBlockState(pos.down()).getBlock().getName().getString());
        }
        if (Feature.LIGHT.active()) out.add("Свет: " + client.world.getLightLevel(pos));
        if (Feature.DAY.active()) out.add("День: " + (client.world.getTimeOfDay() / 24000 + 1));
        if (Feature.HEALTH.active()) out.add(String.format("Здоровье: %.1f", player.getHealth()));
        if (Feature.HUNGER.active()) out.add("Сытость: " + player.getHungerManager().getFoodLevel() + " / 20");
        if (Feature.ARMOR_POINTS.active()) out.add("Броня: " + player.getArmor() + " / 20");
        if (Feature.XP_LEVEL.active()) out.add("Опыт: " + player.experienceLevel);
        if (Feature.AIR.active()) out.add("Воздух: " + Math.max(0, player.getAir() / 20) + " с");
        if (Feature.DATE.active()) out.add(LocalDate.now().format(DATE));
        if (Feature.ONLINE.active() && client.getNetworkHandler() != null) {
            out.add("Онлайн: " + client.getNetworkHandler().getPlayerList().size());
        }
        if (Feature.DISTANCE.active()) out.add(String.format("Пройдено: %.0f б", distance));
        if (Feature.MAX_SPEED.active()) out.add(String.format("Макс: %.2f б/с", maxSpeed));
        if (Feature.VERTICAL.active()) out.add(String.format("Вертикаль: %.2f б/с", player.getVelocity().y * 20));
        if (Feature.NETHER_COORDS.active()) {
            boolean nether = client.world.getRegistryKey().getValue().getPath().equals("the_nether");
            double k = nether ? 8 : 0.125;
            out.add(String.format((nether ? "Верхний мир" : "Незер") + ": %.0f / %.0f", player.getX() * k, player.getZ() * k));
        }
        if (Feature.FPS_STATS.active()) {
            int min = Integer.MAX_VALUE, sum = 0, count = Math.max(1, Math.min(sample, samples.length));
            for (int i = 0; i < count; i++) {
                min = Math.min(min, samples[i]);
                sum += samples[i];
            }
            out.add("FPS мин/сред: " + min + " / " + sum / count);
        }
        if (Feature.JUMPS.active()) out.add("Прыжков: " + jumps);
        if (Feature.HITS.active()) out.add("Ударов: " + Extras.totalHits);
        if (Feature.FREE_SLOTS.active()) {
            int free = 0;
            for (int i = 0; i < 36; i++) if (player.getInventory().getStack(i).isEmpty()) free++;
            out.add("Свободных слотов: " + free);
        }
        if (Feature.HELD_NAME.active() && !player.getMainHandStack().isEmpty()) {
            out.add("В руке: " + player.getMainHandStack().getName().getString());
        }
    }
}
