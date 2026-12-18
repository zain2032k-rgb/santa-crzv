package dev.crzv.module;

import java.util.ArrayList;
import java.util.List;

public class Module {
	public final String name, desc;
	public boolean enabled;
	public int bind;          // GLFW key code, 0 = none
	public boolean hold;      // hold-to-activate instead of toggle
	public boolean wasDown;   // key edge detection
	public float anim;        // GUI switch animation
	public final List<Setting> settings = new ArrayList<>();
	public Module(String name, String desc) { this.name = name; this.desc = desc; }
	public <T extends Setting> T add(T s) { settings.add(s); return s; }
	public boolean hasOptions() { return !settings.isEmpty(); }
}
