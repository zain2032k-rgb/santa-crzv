package dev.crzv.gfx;

public final class Palette {
	private Palette() {}
	public static final String[] NAMES = {"Aurora", "Sunset", "Neon", "Ocean", "Ember"};
	private static final int[][] P = {
		{0x00E5FF, 0x7C4DFF, 0xFF4DD2, 0x00E5FF},
		{0xFF512F, 0xFF9A44, 0xFF4D8D, 0x8E54E9},
		{0x39FF14, 0x00F0FF, 0xFF00E5, 0xFFEA00},
		{0x00C6FF, 0x0072FF, 0x00FFC8, 0x5B7CFF},
		{0xFF3D00, 0xFFB300, 0xFF1744, 0xFF6E40}
	};

	/** Smooth cyclic colour (RGB, no alpha). phase is in cycles. */
	public static int color(int style, double phase) {
		int[] p = P[Math.floorMod(style, P.length)];
		double f = phase - Math.floor(phase), s = f * p.length;
		int i = (int) s;
		float t = (float) (s - i);
		t = t * t * (3 - 2 * t);
		return Gfx.lerp(0xFF000000 | p[i % p.length], 0xFF000000 | p[(i + 1) % p.length], t) & 0xFFFFFF;
	}

	/** 0..1 breathing value. */
	public static float breath(double t, double speed) { return (float) (0.5 + 0.5 * Math.sin(t * speed * 1.6)); }
}
