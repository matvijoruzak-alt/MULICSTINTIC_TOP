package top.mulicstintic;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.session.Session;
import net.minecraft.util.Uuids;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Ніки для серверів без ліцензії. Паролі та токени не зберігаються. */
public final class Accounts {
    public static final int MAX = 6;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("mulicstintic_accounts.txt");
    private static Session original;

    public static List<String> load() {
        List<String> names = new ArrayList<>();
        try {
            if (Files.exists(FILE)) {
                for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                    if (valid(line) && names.size() < MAX) names.add(line);
                }
            }
        } catch (IOException e) {
            System.err.println("[MULICSTINTIC_TOP] accounts load failed: " + e.getMessage());
        }
        return names;
    }

    public static void save(List<String> names) {
        try {
            Files.write(FILE, names, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("[MULICSTINTIC_TOP] accounts save failed: " + e.getMessage());
        }
    }

    public static boolean valid(String name) {
        return name.matches("[A-Za-z0-9_]{3,16}");
    }

    public static boolean use(MinecraftClient client, String name) {
        return set(client, new Session(name, Uuids.getOfflinePlayerUuid(name), "0", Optional.empty(), Optional.empty()));
    }

    public static boolean restore(MinecraftClient client) {
        return original == null || set(client, original);
    }

    private static boolean set(MinecraftClient client, Session session) {
        // поле шукаємо за типом: імена в зібраній грі відрізняються
        for (Field field : MinecraftClient.class.getDeclaredFields()) {
            if (field.getType() != Session.class) continue;
            try {
                field.setAccessible(true);
                if (original == null) original = client.getSession();
                field.set(client, session);
                return true;
            } catch (ReflectiveOperationException | RuntimeException e) {
                System.err.println("[MULICSTINTIC_TOP] account switch failed: " + e.getMessage());
            }
        }
        return false;
    }
}
