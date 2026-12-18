package dev.crzv;

import dev.crzv.module.Module;
import dev.crzv.module.ModuleManager;
import dev.crzv.module.Setting;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
	private Config() {}
	private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("crzv.properties"); }

	public static void save() {
		Properties p = new Properties();
		for (Module m : ModuleManager.ALL) {
			p.setProperty(m.name + ".enabled", Boolean.toString(m.enabled));
			p.setProperty(m.name + ".bind", Integer.toString(m.bind));
			for (Setting s : m.settings) p.setProperty(m.name + "." + s.name, s.serialize());
		}
		try (OutputStream o = Files.newOutputStream(file())) { p.store(o, "crzv client"); } catch (IOException ignored) {}
	}

	public static void load() {
		if (!Files.exists(file())) return;
		Properties p = new Properties();
		try (InputStream i = Files.newInputStream(file())) { p.load(i); } catch (IOException e) { return; }
		for (Module m : ModuleManager.ALL) {
			String en = p.getProperty(m.name + ".enabled");
			if (en != null) m.enabled = Boolean.parseBoolean(en);
			String b = p.getProperty(m.name + ".bind");
			if (b != null) { try { m.bind = Integer.parseInt(b); } catch (Exception ignored) {} }
			for (Setting s : m.settings) {
				String v = p.getProperty(m.name + "." + s.name);
				if (v != null) s.deserialize(v);
			}
		}
	}
}
