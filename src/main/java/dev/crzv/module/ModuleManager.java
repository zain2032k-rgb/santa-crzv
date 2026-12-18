package dev.crzv.module;

import java.util.ArrayList;
import java.util.List;

public final class ModuleManager {
	private ModuleManager() {}
	public static final List<Module> ALL = new ArrayList<>();
	private static Module reg(Module m) { ALL.add(m); return m; }

	public static final Module FULLBRIGHT = reg(new Module("Fullbright", "Maximum brightness everywhere"));
	public static final Module WEATHER = reg(new Module("Clear Weather", "Removes rain and thunder (client side)"));
	public static final Module LIQUIDS = reg(new Module("Clear Liquids", "See clearly through water and lava"));
	public static final Module FREELOOK = reg(new Module("Freelook", "Hold the key to look around in 3rd person"));
	public static final Module OVERLAY = reg(new Module("Block Overlay", "Breathing animated block highlight"));
	public static final Module SKY = reg(new Module("Custom Sky", "Live animated skies"));

	public static final Setting.Mode SKY_MODE = SKY.add(new Setting.Mode("Sky", "Dark Lightning", "Lightning", "Sakura", "Space", "Nebula"));
	public static final Setting.Slider SKY_SPEED = SKY.add(new Setting.Slider("Speed", 0.25, 3.0, 1.0));
	public static final Setting.Slider SKY_INTENSITY = SKY.add(new Setting.Slider("In-game intensity", 0.1, 1.0, 0.35));

	public static final Setting.Mode OVERLAY_PALETTE = OVERLAY.add(new Setting.Mode("Palette", "Aurora", "Sunset", "Neon", "Ocean", "Ember"));
	public static final Setting.Slider OVERLAY_SPEED = OVERLAY.add(new Setting.Slider("Breathe speed", 0.25, 3.0, 1.0));
	public static final Setting.Slider OVERLAY_FILL = OVERLAY.add(new Setting.Slider("Fill opacity", 0.0, 0.6, 0.25));
	public static final Setting.Bool OVERLAY_OUTLINE = OVERLAY.add(new Setting.Bool("Outline", true));

	static {
		FREELOOK.hold = true;
		FREELOOK.bind = 342; // left alt
		FREELOOK.enabled = true;
		OVERLAY.enabled = true;
	}
}
