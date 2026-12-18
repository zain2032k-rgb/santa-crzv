package dev.crzv.gfx;

import net.minecraft.client.gui.DrawContext;

import java.util.Random;

/** Live animated skies. Used for the GUI preview (A = 1) and as an in-game overlay (A = intensity). */
public final class SkyFx {
	private SkyFx() {}
	public static final String[] NAMES = {"Dark Lightning", "Lightning", "Sakura", "Space", "Nebula"};

	static float hh(int i) {
		int x = i * 0x9E3779B1;
		x ^= x >>> 15; x *= 0x85EBCA6B; x ^= x >>> 13;
		return (x & 0xFFFFFF) / (float) 0x1000000;
	}

	public static void render(DrawContext c, int x, int y, int w, int h, int mode, double t, float speed, float A) {
		double tt = t * speed;
		switch (mode) {
			case 0, 1 -> storm(c, x, y, w, h, mode, tt, A);
			case 2 -> sakura(c, x, y, w, h, tt, A);
			case 3 -> space(c, x, y, w, h, tt, A);
			default -> nebula(c, x, y, w, h, tt, A);
		}
	}

	private static void stars(DrawContext c, int x, int y, int w, int h, int n, double tt, float A, int seed) {
		for (int i = 0; i < n; i++) {
			int px = x + (int) (hh(i * 3 + seed) * w), py = y + (int) (hh(i * 3 + 1 + seed) * h);
			double s = Math.sin(tt * (0.6 + hh(i * 3 + 2) * 1.4) * 1.5 + i);
			float tw = 0.3f + 0.7f * (float) (s * s);
			int sz = i % 9 == 0 ? 2 : 1;
			int tint = i % 5 == 0 ? 0xBFD4FF : (i % 7 == 0 ? 0xFFE9C4 : 0xFFFFFF);
			c.fill(px, py, px + sz, py + sz, Gfx.argb(tint, A * tw));
		}
	}

	private static void bolt(DrawContext c, int x, int y, int w, int h, long seed, float s, int core, int glow) {
		Random r = new Random(seed);
		float px = x + (0.2f + r.nextFloat() * 0.6f) * w, py = y;
		int seg = 14;
		float sy = h * 0.8f / seg;
		for (int i = 0; i < seg; i++) {
			float nx = px + (r.nextFloat() - 0.5f) * w * 0.12f, ny = py + sy * (0.6f + r.nextFloat() * 0.8f);
			Gfx.line(c, px, py, nx, ny, 5, Gfx.argb(glow, 0.25f * s));
			Gfx.line(c, px, py, nx, ny, 2, Gfx.argb(core, s));
			if (r.nextFloat() < 0.25f) {
				float bx = nx + (r.nextFloat() - 0.5f) * w * 0.2f, by = ny + sy * 2;
				Gfx.line(c, nx, ny, bx, by, 1, Gfx.argb(core, s * 0.7f));
			}
			px = nx; py = ny;
		}
	}

	private static void storm(DrawContext c, int x, int y, int w, int h, int mode, double tt, float A) {
		int top = mode == 0 ? 0x04050C : 0x1B2447, bot = mode == 0 ? 0x161233 : 0x4A5A9A;
		c.fillGradient(x, y, x + w, y + h, Gfx.argb(top, 0.92f * A), Gfx.argb(bot, 0.92f * A));
		int cloud = mode == 0 ? 0x0A0B18 : 0x2A3358;
		for (int i = 0; i < 7; i++) {
			float f = (float) ((i * 0.157 + tt * 0.012) % 1.0);
			float cx = x + f * (w + 240) - 120, cy = y + h * (0.12f + 0.1f * hh(i));
			float r = h * (0.1f + 0.06f * hh(i + 9));
			int col = Gfx.argb(cloud, 0.55f * A);
			Gfx.circle(c, cx, cy, r, col);
			Gfx.circle(c, cx + r * 0.9f, cy + r * 0.2f, r * 0.8f, col);
			Gfx.circle(c, cx - r * 0.9f, cy + r * 0.25f, r * 0.7f, col);
		}
		double period = mode == 0 ? 3.2 : 2.0;
		long k = (long) Math.floor(tt / period);
		double local = tt - k * period;
		Random rr = new Random(k * 31 + mode);
		double off = 0.3 + rr.nextDouble() * (period - 1.2), dt = local - off;
		if (dt >= 0 && dt < 0.45) {
			float s = (float) (1 - dt / 0.45) * (float) (0.65 + 0.35 * Math.sin(dt * 70));
			c.fill(x, y, x + w, y + h, Gfx.argb(0xBFD8FF, Math.max(0, s) * 0.28f * A));
			bolt(c, x, y, w, h, k * 977 + mode, Math.max(0, s) * Math.max(A, 0.5f),
					mode == 0 ? 0xE6D8FF : 0xFFFFFF, mode == 0 ? 0x8A5CFF : 0x6FD0FF);
		}
	}

	private static void sakura(DrawContext c, int x, int y, int w, int h, double tt, float A) {
		c.fillGradient(x, y, x + w, y + h, Gfx.argb(0xFFD6E6, 0.55f * A), Gfx.argb(0xE7A0C8, 0.55f * A));
		Gfx.glow(c, x + w * 0.8f, y + h * 0.22f, h * 0.35f, 0xFFF0F5, A * 0.5f, 5);
		for (int i = 0; i < 70; i++) {
			float spd = 0.5f + hh(i * 5) * 0.9f;
			double ph = (tt * 0.09 * spd + hh(i * 5 + 1)) % 1.0;
			float px = (float) (hh(i * 5 + 2) * w + Math.sin(tt * 0.8 * spd + i) * w * 0.025 + ph * w * 0.12);
			px = x + ((px % w) + w) % w;
			float py = (float) (y - 6 + ph * (h + 12));
			int sz = 2 + (i % 3);
			int col = i % 3 == 0 ? 0xFFD0E4 : (i % 3 == 1 ? 0xFF9EC4 : 0xFFB6D2);
			c.fill((int) px, (int) py, (int) px + sz + 1, (int) py + sz, Gfx.argb(col, 0.95f * A));
			c.fill((int) px + 1, (int) py - 1, (int) px + sz, (int) py, Gfx.argb(0xFFFFFF, 0.6f * A));
		}
	}

	private static void space(DrawContext c, int x, int y, int w, int h, double tt, float A) {
		c.fillGradient(x, y, x + w, y + h, Gfx.argb(0x000005, 0.95f * A), Gfx.argb(0x080B24, 0.95f * A));
		stars(c, x, y, w, h, 150, tt, A, 1);
		float px = x + w * 0.8f, py = y + h * 0.35f, r = h * 0.14f;
		Gfx.glow(c, px, py, r * 1.5f, 0x5AA0FF, A * 0.35f, 5);
		Gfx.circle(c, px, py, r, Gfx.argb(0x3A6EA5, A));
		Gfx.circle(c, px - r * 0.3f, py - r * 0.3f, r * 0.55f, Gfx.argb(0x8FC1FF, 0.25f * A));
		long k = (long) (tt / 5);
		double local = tt - k * 5;
		if (local < 0.7) {
			Random r2 = new Random(k);
			float sx = x + r2.nextFloat() * w * 0.8f, sy = y + r2.nextFloat() * h * 0.4f, f = (float) (local / 0.7), len = h * 0.5f;
			float hx = sx + f * len, hy = sy + f * len * 0.5f;
			Gfx.line(c, hx - 40, hy - 20, hx, hy, 2, Gfx.argb(0xFFFFFF, (1 - f) * A));
		}
	}

	private static void nebula(DrawContext c, int x, int y, int w, int h, double tt, float A) {
		c.fillGradient(x, y, x + w, y + h, Gfx.argb(0x03010A, 0.95f * A), Gfx.argb(0x0A0420, 0.95f * A));
		int[] cols = {0xB026FF, 0x2E7BFF, 0xFF3EA5, 0x1FE0C8};
		for (int i = 0; i < 4; i++) {
			float bx = x + w * (0.5f + 0.38f * (float) Math.sin(tt * 0.07 + i * 1.9));
			float by = y + h * (0.5f + 0.3f * (float) Math.cos(tt * 0.05 + i * 2.3));
			float r = h * (0.45f + 0.1f * (float) Math.sin(tt * 0.11 + i));
			Gfx.glow(c, bx, by, r, cols[i], A * 0.55f, 5);
		}
		stars(c, x, y, w, h, 90, tt, A, 77);
	}
}
