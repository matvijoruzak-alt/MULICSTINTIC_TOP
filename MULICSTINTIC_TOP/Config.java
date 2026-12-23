package top.mulicstintic;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
    public static final String[] THEMES = {"Радуга", "Фиолетовая", "Голубая", "Красная", "Зелёная"};
    public static int theme = 0;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("mulicstintic_top.properties");

    public static int color(int offset) {
        return switch (theme) {
            case 1 -> 0xFFB06CFF;
            case 2 -> 0xFF4FC3FF;
            case 3 -> 0xFFFF5468;
            case 4 -> 0xFF5CFF8F;
            default -> {
                float hue = ((System.currentTimeMillis() + offset * 120L) % 4000L) / 4000f;
                yield 0xFF000000 | java.awt.Color.HSBtoRGB(hue, 0.6f, 1f);
            }
        };
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(FILE)) {
            p.load(in);
            for (Feature f : Feature.values()) {
                f.enabled = Boolean.parseBoolean(p.getProperty(f.name(), String.valueOf(f.enabled)));
            }
            for (Layout e : Layout.values()) {
                e.x = Integer.parseInt(p.getProperty("pos." + e.name() + ".x", "0"));
                e.y = Integer.parseInt(p.getProperty("pos." + e.name() + ".y", "0"));
            }
            theme = Math.floorMod(Integer.parseInt(p.getProperty("theme", "0")), THEMES.length);
        } catch (IOException | NumberFormatException e) {
            System.err.println("[MULICSTINTIC_TOP] config load failed: " + e.getMessage());
        }
    }

    public static void save() {
        Properties p = new Properties();
        for (Feature f : Feature.values()) p.setProperty(f.name(), String.valueOf(f.enabled));
        for (Layout e : Layout.values()) {
            p.setProperty("pos." + e.name() + ".x", String.valueOf(e.x));
            p.setProperty("pos." + e.name() + ".y", String.valueOf(e.y));
        }
        p.setProperty("theme", String.valueOf(theme));
        try (OutputStream out = Files.newOutputStream(FILE)) {
            p.store(out, "MULICSTINTIC_TOP");
        } catch (IOException e) {
            System.err.println("[MULICSTINTIC_TOP] config save failed: " + e.getMessage());
        }
    }
}
