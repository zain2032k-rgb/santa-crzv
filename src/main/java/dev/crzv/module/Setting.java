package dev.crzv.module;

public abstract class Setting {
	public final String name;
	protected Setting(String name) { this.name = name; }
	public abstract String serialize();
	public abstract void deserialize(String s);

	public static class Mode extends Setting {
		public final String[] modes;
		public int index;
		public Mode(String name, String... modes) { super(name); this.modes = modes; }
		public String get() { return modes[index]; }
		public String serialize() { return Integer.toString(index); }
		public void deserialize(String s) { try { int i = Integer.parseInt(s.trim()); if (i >= 0 && i < modes.length) index = i; } catch (Exception ignored) {} }
	}
	public static class Slider extends Setting {
		public final double min, max;
		public double value;
		public Slider(String name, double min, double max, double def) { super(name); this.min = min; this.max = max; this.value = def; }
		public float f() { return (float) value; }
		public String serialize() { return Double.toString(value); }
		public void deserialize(String s) { try { value = Math.max(min, Math.min(max, Double.parseDouble(s.trim()))); } catch (Exception ignored) {} }
	}
	public static class Bool extends Setting {
		public boolean value;
		public Bool(String name, boolean def) { super(name); this.value = def; }
		public String serialize() { return Boolean.toString(value); }
		public void deserialize(String s) { value = Boolean.parseBoolean(s.trim()); }
	}
}
