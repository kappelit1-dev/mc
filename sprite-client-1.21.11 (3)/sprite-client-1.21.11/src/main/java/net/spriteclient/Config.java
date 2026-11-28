package net.spriteclient;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Tiny properties-file config so your toggles survive restarts. */
public final class Config {
    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("spriteclient.properties");
    }

    public static void load() {
        Path f = file();
        if (!Files.exists(f)) return;
        Properties p = new Properties();
        try (var in = Files.newInputStream(f)) {
            p.load(in);
        } catch (IOException e) {
            return;
        }
        for (Module m : Modules.ALL) {
            if (m == Modules.FLIGHT) continue; // flight always starts off
            String v = p.getProperty(m.id());
            if (v != null) {
                m.enabled = Boolean.parseBoolean(v);
                m.anim = m.enabled ? 1f : 0f;
            }
        }
    }

    public static void save() {
        Properties p = new Properties();
        for (Module m : Modules.ALL) p.setProperty(m.id(), Boolean.toString(m.enabled));
        try (var out = Files.newOutputStream(file())) {
            p.store(out, "Sprite Client");
        } catch (IOException ignored) {
        }
    }

    private Config() {}
}
