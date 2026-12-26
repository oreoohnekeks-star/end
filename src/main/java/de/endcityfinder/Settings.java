package de.endcityfinder;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Einstellungen in config/endcityfinder.properties. Tasten speichert Minecraft selbst. */
final class Settings {
    boolean visible = true;
    int radius = 5000;
    int count = 10;

    private final Path file = FabricLoader.getInstance().getConfigDir().resolve("endcityfinder.properties");

    void load() {
        if (!Files.exists(file)) {
            return;
        }
        Properties p = new Properties();
        try (Reader reader = Files.newBufferedReader(file)) {
            p.load(reader);
            visible = Boolean.parseBoolean(p.getProperty("visible", "true"));
            radius = Math.max(1000, Math.min(10000, Integer.parseInt(p.getProperty("radius", "5000"))));
            count = Math.max(1, Math.min(10, Integer.parseInt(p.getProperty("count", "10"))));
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("[EndCityFinder] Einstellungen nicht lesbar: " + e);
        }
    }

    void save() {
        Properties p = new Properties();
        p.setProperty("visible", Boolean.toString(visible));
        p.setProperty("radius", Integer.toString(radius));
        p.setProperty("count", Integer.toString(count));
        try (Writer writer = Files.newBufferedWriter(file)) {
            p.store(writer, "End City Finder");
        } catch (IOException e) {
            System.err.println("[EndCityFinder] Einstellungen nicht speicherbar: " + e);
        }
    }
}
