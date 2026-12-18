package dev.crzv.gfx;

import net.minecraft.client.gui.DrawContext;

public final class Gfx {
	private Gfx() {}

	public static int argb(int rgb, float a) {
		return (Math.max(0, Math.min(255, (int) (a * 255f))) << 24) | (rgb & 0xFFFFFF);
	}
	public static int mul(int c, float m) { return argb(c, ((c >>> 24) & 255) / 255f * m); }
	public static int lerp(int a, int b, float t) {
		int r = 0;
		for (int s = 0; s < 32; s += 8) {
			int ca = (a >>> s) & 255, cb = (b >>> s) & 255;
			r |= (((int) (ca + (cb - ca) * t)) & 255) << s;
		}
		return r;
	}

	public static void circle(DrawContext c, float cx, float cy, float r, int col) {
		int ri = (int) Math.ceil(r), step = ri > 40 ? 2 : 1, x = Math.round(cx), y = Math.round(cy);
		for (int dy = -ri; dy <= ri; dy += step) {
			float d = r * r - dy * dy;
			if (d < 0) continue;
			int hw = (int) Math.sqrt(d);
			c.fill(x - hw, y + dy, x + hw + 1, y + dy + step, col);
		}
	}

	public static void glow(DrawContext c, float cx, float cy, float r, int rgb, float a, int layers) {
		for (int i = 0; i < layers; i++) circle(c, cx, cy, r * (1f - (float) i / layers), argb(rgb, a / layers * 1.6f));
	}

	/** Thick line without overlapping rects, so translucent colours stay even. */
	public static void line(DrawContext c, float x0, float y0, float x1, float y1, int th, int col) {
		float dx = x1 - x0, dy = y1 - y0;
		int n = (int) Math.max(Math.abs(dx), Math.abs(dy));
		if (n > 6000) return;
		if (n == 0) { c.fill((int) x0, (int) y0, (int) x0 + th, (int) y0 + th, col); return; }
		boolean xm = Math.abs(dx) >= Math.abs(dy);
		int o = th / 2;
		for (int i = 0; i <= n; i++) {
			float f = (float) i / n;
			int x = Math.round(x0 + dx * f), y = Math.round(y0 + dy * f);
			if (xm) c.fill(x, y - o, x + 1, y - o + th, col); else c.fill(x - o, y, x - o + th, y + 1, col);
		}
	}

	private static int inset(int i, int h, int r) {
		int dy;
		if (i < r) dy = r - i; else if (i >= h - r) dy = i - (h - r) + 1; else return 0;
		double d = Math.sqrt(Math.max(0, (double) r * r - (dy - 0.5) * (dy - 0.5)));
		return (int) Math.round(r - d);
	}

	public static void roundRect(DrawContext c, int x, int y, int w, int h, int r, int top, int bot) {
		r = Math.min(r, Math.min(w, h) / 2);
		for (int i = 0; i < h; i++) {
			int in = inset(i, h, r);
			int col = top == bot ? top : lerp(top, bot, h > 1 ? (float) i / (h - 1) : 0f);
			c.fill(x + in, y + i, x + w - in, y + i + 1, col);
		}
	}

	public static void roundOutline(DrawContext c, int x, int y, int w, int h, int r, int a, int b) {
		r = Math.min(r, Math.min(w, h) / 2);
		for (int i = 0; i < h; i++) {
			int in = inset(i, h, r);
			int col = lerp(a, b, (float) i / Math.max(1, h - 1));
			if (i == 0 || i == h - 1) { c.fill(x + in, y + i, x + w - in, y + i + 1, col); continue; }
			int prev = i < h / 2 ? inset(i - 1, h, r) : inset(i + 1, h, r);
			int wd = Math.max(1, Math.abs(prev - in));
			c.fill(x + in, y + i, x + in + wd, y + i + 1, col);
			c.fill(x + w - in - wd, y + i, x + w - in, y + i + 1, col);
		}
	}

	/** Scanline fill of a convex polygon. */
	public static void poly(DrawContext c, float[] xs, float[] ys, int n, int col) {
		if (n < 3) return;
		float mn = Float.MAX_VALUE, mx = -Float.MAX_VALUE;
		for (int i = 0; i < n; i++) { mn = Math.min(mn, ys[i]); mx = Math.max(mx, ys[i]); }
		int y0 = Math.max(0, (int) Math.floor(mn)), y1 = Math.min(4000, (int) Math.ceil(mx));
		for (int y = y0; y < y1; y++) {
			float yc = y + 0.5f, lo = Float.MAX_VALUE, hi = -Float.MAX_VALUE;
			for (int i = 0; i < n; i++) {
				int j = (i + 1) % n;
				float ya = ys[i], yb = ys[j];
				if ((ya <= yc && yb > yc) || (yb <= yc && ya > yc)) {
					float x = xs[i] + (yc - ya) / (yb - ya) * (xs[j] - xs[i]);
					lo = Math.min(lo, x); hi = Math.max(hi, x);
				}
			}
			if (hi >= lo) c.fill((int) Math.floor(lo), y, Math.max((int) Math.ceil(hi), (int) Math.floor(lo) + 1), y + 1, col);
		}
	}
}
