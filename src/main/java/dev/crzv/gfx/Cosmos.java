package dev.crzv.gfx;

import net.minecraft.client.gui.DrawContext;

/** Black hole with orbiting planets, drawn behind the GUI. */
public final class Cosmos {
	private Cosmos() {}
	// orbit factor, size, colour, phase
	private static final float[][] PL = {
		{0.20f, 4f, 0xE0A060, 0.0f}, {0.28f, 6f, 0x6FA8FF, 1.7f}, {0.37f, 9f, 0xC96B4A, 3.1f},
		{0.47f, 7f, 0x9BE3C0, 4.4f}, {0.57f, 11f, 0xB59CFF, 5.6f}, {0.68f, 5f, 0xFFD98A, 2.3f}
	};

	public static void render(DrawContext c, int x, int y, int w, int h, double t) {
		c.fillGradient(x, y, x + w, y + h, 0xB4050310, 0xCC000000);
		for (int i = 0; i < 90; i++) {
			int px = (int) (SkyFx.hh(i * 2 + 5) * w), py = (int) (SkyFx.hh(i * 2 + 6) * h);
			double s = Math.sin(t * (0.5 + SkyFx.hh(i) * 1.5) + i);
			c.fill(px, py, px + 1, py + 1, Gfx.argb(0xFFFFFF, 0.2f + 0.5f * (float) (s * s)));
		}
		float cx = w / 2f, cy = h / 2f, base = Math.min(w, h), R = base * 0.085f;

		for (float[] p : PL) { // faint orbit paths
			float rx = base * p[0] * 1.5f, ry = rx * 0.3f;
			for (double a = 0; a < Math.PI * 2; a += 0.1)
				c.fill((int) (cx + Math.cos(a) * rx), (int) (cy + Math.sin(a) * ry), (int) (cx + Math.cos(a) * rx) + 1, (int) (cy + Math.sin(a) * ry) + 1, 0x18FFFFFF);
		}
		for (float[] p : PL) planet(c, p, cx, cy, base, t, false);
		disk(c, cx, cy, R, t, false);
		Gfx.glow(c, cx, cy, R * 1.35f, 0xFFB070, 0.55f, 6);
		Gfx.circle(c, cx, cy, R, 0xFF000000);
		disk(c, cx, cy, R, t, true);
		for (float[] p : PL) planet(c, p, cx, cy, base, t, true);
	}

	private static void disk(DrawContext c, float cx, float cy, float R, double t, boolean front) {
		for (int j = 0; j < 5; j++) {
			float rr = R * (1.5f + j * 0.38f), ry = rr * 0.22f;
			int col = Gfx.lerp(0xFFFFE0B0, 0xFF8A3CFF, j / 4f) & 0xFFFFFF;
			for (double a = 0; a < Math.PI * 2; a += 0.04) {
				double s = Math.sin(a);
				if ((s >= 0) != front) continue;
				float br = 0.5f + 0.5f * (float) Math.cos(a - t * (1.6 - j * 0.2));
				int px = (int) (cx + Math.cos(a) * rr), py = (int) (cy + s * ry);
				c.fill(px, py, px + 2, py + 1, Gfx.argb(col, (0.75f - j * 0.1f) * (0.35f + 0.65f * br)));
			}
		}
	}

	private static void planet(DrawContext c, float[] p, float cx, float cy, float base, double t, boolean front) {
		float rx = base * p[0] * 1.5f, ry = rx * 0.3f;
		double a = p[3] + t * 0.32 / Math.pow(p[0], 1.5);
		double s = Math.sin(a);
		if ((s >= 0) != front) return;
		float px = cx + (float) Math.cos(a) * rx, py = cy + (float) s * ry, sz = p[1] * (0.85f + 0.15f * (float) s);
		int col = (int) p[2];
		Gfx.glow(c, px, py, sz * 1.8f, col, 0.25f, 3);
		Gfx.circle(c, px, py, sz, Gfx.argb(col, 1f));
		Gfx.circle(c, px - sz * 0.3f, py - sz * 0.3f, sz * 0.55f, 0x40FFFFFF);
	}
}
