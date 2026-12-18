package dev.crzv.gui;

import dev.crzv.Config;
import dev.crzv.CrzvClient;
import dev.crzv.gfx.BlockOverlay;
import dev.crzv.gfx.Cosmos;
import dev.crzv.gfx.Gfx;
import dev.crzv.gfx.Palette;
import dev.crzv.gfx.SkyFx;
import dev.crzv.module.Module;
import dev.crzv.module.ModuleManager;
import dev.crzv.module.Setting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class CrzvScreen extends Screen {
	private Module open, listening;
	private Setting.Slider drag;
	private boolean prevL = true, prevR = true, prevShift = true;
	private double scroll;

	public CrzvScreen() { super(Text.literal("crzv client")); }

	@Override public boolean shouldPause() { return false; }
	@Override public boolean shouldCloseOnEsc() { return listening == null; }
	@Override public void removed() { Config.save(); }
	@Override public boolean mouseScrolled(double mx, double my, double h, double v) { scroll -= v * 20; return true; }

	private void txt(DrawContext c, String s, int x, int y, int col) { c.drawText(this.textRenderer, s, x, y, col, true); }
	private int tw(String s) { return this.textRenderer.getWidth(s); }
	private static boolean in(int mx, int my, int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }

	static String keyName(int k) {
		if (k == 0) return "NONE";
		if ((k >= 65 && k <= 90) || (k >= 48 && k <= 57)) return String.valueOf((char) k);
		if (k >= 290 && k <= 314) return "F" + (k - 289);
		return switch (k) {
			case 32 -> "SPACE"; case 340 -> "LSHIFT"; case 344 -> "RSHIFT"; case 341 -> "LCTRL"; case 345 -> "RCTRL";
			case 342 -> "LALT"; case 346 -> "RALT"; case 258 -> "TAB"; case 280 -> "CAPS"; case 262 -> "RIGHT";
			case 263 -> "LEFT"; case 264 -> "DOWN"; case 265 -> "UP"; case 257 -> "ENTER"; case 96 -> "`";
			default -> "KEY" + k;
		};
	}

	@Override
	public void render(DrawContext c, int mx, int my, float delta) {
		double t = CrzvClient.now();
		long win = this.client.getWindow().getHandle();
		boolean l = GLFW.glfwGetMouseButton(win, 0) == 1, r = GLFW.glfwGetMouseButton(win, 1) == 1;
		boolean sh = GLFW.glfwGetKey(win, 344) == 1;
		boolean click = l && !prevL, rclick = r && !prevR;
		prevL = l; prevR = r;
		boolean wasListening = listening != null;
		if (sh && !prevShift && !wasListening) { prevShift = sh; close(); return; }
		prevShift = sh;
		if (wasListening) pollKey(win);
		if (!l) drag = null;

		Cosmos.render(c, 0, 0, this.width, this.height, t);

		int pw = Math.min(this.width - 24, 500), ph = Math.min(this.height - 24, 340);
		int px = (this.width - pw) / 2, py = (this.height - ph) / 2;
		// liquid glass panel
		Gfx.roundRect(c, px, py, pw, ph, 14, 0x70080814, 0x70080814);
		Gfx.roundRect(c, px, py, pw, ph, 14, 0x34FFFFFF, 0x0EFFFFFF);
		Gfx.roundRect(c, px + 3, py + 3, pw - 6, 26, 11, 0x30FFFFFF, 0x00FFFFFF);
		Gfx.roundOutline(c, px, py, pw, ph, 14, 0xBBFFFFFF, 0x33FFFFFF);

		String brand = "CRZV";
		int bx = px + 16;
		for (int i = 0; i < brand.length(); i++) {
			String ch = String.valueOf(brand.charAt(i));
			txt(c, ch, bx, py + 13, 0xFF000000 | Palette.color(0, t * 0.12 + i * 0.08));
			bx += tw(ch);
		}
		txt(c, " CLIENT", bx, py + 13, 0xFFFFFFFF);

		if (open == null) drawList(c, px, py, pw, ph, mx, my, click, rclick, t);
		else drawSettings(c, px, py, pw, ph, mx, my, click, l, t);

		String hint = open == null ? "RShift close  |  click keybind then press a key  |  right-click keybind to clear" : "Changes save automatically";
		txt(c, hint, px + (pw - tw(hint)) / 2, py + ph - 14, 0xFF8F98AE);
	}

	private void pollKey(long win) {
		for (int k = 32; k <= 348; k++) {
			if (GLFW.glfwGetKey(win, k) == 1) {
				if (k == 259 || k == 261) listening.bind = 0;
				else if (k != 256) { listening.bind = k; listening.wasDown = true; }
				listening = null;
				return;
			}
		}
	}

	private void drawList(DrawContext c, int px, int py, int pw, int ph, int mx, int my, boolean click, boolean rclick, double t) {
		int top = py + 40, bot = py + ph - 24, n = ModuleManager.ALL.size();
		double max = Math.max(0, n * 34 - (bot - top));
		scroll = Math.min(Math.max(scroll, 0), max);
		c.enableScissor(px + 6, top, px + pw - 6, bot);
		for (int i = 0; i < n; i++) {
			int ry = (int) (top + i * 34 - scroll);
			if (ry + 30 < top || ry > bot) continue;
			row(c, ModuleManager.ALL.get(i), px + 14, ry, pw - 28, mx, my, click, rclick, my >= top && my < bot, t);
		}
		c.disableScissor();
	}

	private void row(DrawContext c, Module m, int x, int y, int w, int mx, int my, boolean click, boolean rclick, boolean region, double t) {
		boolean hover = region && in(mx, my, x, y, w, 30);
		Gfx.roundRect(c, x, y, w, 30, 8, hover ? 0x3AFFFFFF : 0x26FFFFFF, hover ? 0x20FFFFFF : 0x10FFFFFF);
		Gfx.roundOutline(c, x, y, w, 30, 8, 0x66FFFFFF, 0x22FFFFFF);
		txt(c, m.name, x + 12, y + 6, 0xFFFFFFFF);
		txt(c, m.desc, x + 12, y + 17, 0xFF9AA3B5);

		int sx = x + w - 12 - 34, sy = y + 7;
		int cw = 72, cx = sx - 8 - cw, cy = y + 6;
		int mbx = cx - 6 - 20, mby = y + 5;
		m.anim += ((m.enabled ? 1f : 0f) - m.anim) * 0.25f;

		// switch
		int onCol = Gfx.argb(Palette.color(0, t * 0.1), 0.85f);
		int track = Gfx.lerp(0x44FFFFFF, onCol, m.anim);
		Gfx.roundRect(c, sx, sy, 34, 16, 8, track, track);
		Gfx.roundOutline(c, sx, sy, 34, 16, 8, 0x88FFFFFF, 0x33FFFFFF);
		Gfx.circle(c, sx + 8 + m.anim * 18, sy + 8, 6, 0xF2FFFFFF);

		// keybind chip
		boolean chipHover = region && in(mx, my, cx, cy, cw, 18);
		Gfx.roundRect(c, cx, cy, cw, 18, 6, chipHover ? 0x40FFFFFF : 0x22FFFFFF, 0x12FFFFFF);
		Gfx.roundOutline(c, cx, cy, cw, 18, 6, listening == m ? 0xFF7CE8FF : 0x66FFFFFF, 0x22FFFFFF);
		String label = listening == m ? "press key..." : "[" + keyName(m.bind) + "]" + (m.hold && m.bind != 0 ? "*" : "");
		txt(c, label, cx + (cw - tw(label)) / 2, cy + 5, listening == m ? 0xFF7CE8FF : 0xFFD0D6E4);

		// options button (3 lines)
		boolean menuHover = false;
		if (m.hasOptions()) {
			menuHover = region && in(mx, my, mbx, mby, 20, 20);
			Gfx.roundRect(c, mbx, mby, 20, 20, 6, menuHover ? 0x48FFFFFF : 0x24FFFFFF, 0x12FFFFFF);
			Gfx.roundOutline(c, mbx, mby, 20, 20, 6, 0x66FFFFFF, 0x22FFFFFF);
			for (int i = 0; i < 3; i++) c.fill(mbx + 5, mby + 5 + i * 4, mbx + 15, mby + 7 + i * 4, 0xFFFFFFFF);
		}

		if (!region) return;
		if (rclick && chipHover) { m.bind = 0; return; }
		if (!click) return;
		if (chipHover) listening = m;
		else if (menuHover) { open = m; }
		else if (hover) m.enabled = !m.enabled;
	}

	private void drawSettings(DrawContext c, int px, int py, int pw, int ph, int mx, int my, boolean click, boolean leftDown, double t) {
		Module m = open;
		txt(c, m.name, px + 16 + 70, py + 13, 0xFFB8C2DA);
		int bx = px + pw - 70, by = py + 8;
		boolean bh = in(mx, my, bx, by, 54, 18);
		Gfx.roundRect(c, bx, by, 54, 18, 6, bh ? 0x48FFFFFF : 0x26FFFFFF, 0x12FFFFFF);
		Gfx.roundOutline(c, bx, by, 54, 18, 6, 0x66FFFFFF, 0x22FFFFFF);
		txt(c, "< Back", bx + (54 - tw("< Back")) / 2, by + 5, 0xFFFFFFFF);
		if (click && bh) { open = null; return; }

		// preview
		int pvx = px + 16, pvy = py + 40, pvw = pw - 32, pvh = 96;
		Gfx.roundRect(c, pvx, pvy, pvw, pvh, 10, 0xFF05060C, 0xFF05060C);
		c.enableScissor(pvx + 2, pvy + 2, pvx + pvw - 2, pvy + pvh - 2);
		if (m == ModuleManager.SKY) {
			SkyFx.render(c, pvx, pvy, pvw, pvh, ModuleManager.SKY_MODE.index, t, ModuleManager.SKY_SPEED.f(), 1f);
		} else if (m == ModuleManager.OVERLAY) {
			c.fillGradient(pvx, pvy, pvx + pvw, pvy + pvh, 0xFF0B0F1E, 0xFF1A1030);
			BlockOverlay.preview(c, pvx + pvw / 2f, pvy + pvh / 2f + 2, 30, t);
		}
		c.disableScissor();
		Gfx.roundOutline(c, pvx, pvy, pvw, pvh, 10, 0xAAFFFFFF, 0x33FFFFFF);
		txt(c, "PREVIEW", pvx + 8, pvy + 6, 0xAAFFFFFF);

		int sy = pvy + pvh + 12, lx = px + 18;
		for (Setting s : m.settings) {
			if (s instanceof Setting.Mode md) {
				txt(c, md.name, lx, sy, 0xFFB8C2DA);
				int cx = lx;
				for (int i = 0; i < md.modes.length; i++) {
					int wd = tw(md.modes[i]) + 14, cy = sy + 12;
					boolean sel = md.index == i, hv = in(mx, my, cx, cy, wd, 16);
					int fillTop = sel ? Gfx.argb(Palette.color(0, t * 0.1 + i * 0.1), 0.75f) : (hv ? 0x44FFFFFF : 0x22FFFFFF);
					Gfx.roundRect(c, cx, cy, wd, 16, 6, fillTop, sel ? Gfx.argb(Palette.color(0, t * 0.1 + i * 0.1 + 0.15), 0.55f) : 0x12FFFFFF);
					Gfx.roundOutline(c, cx, cy, wd, 16, 6, sel ? 0xCCFFFFFF : 0x55FFFFFF, 0x22FFFFFF);
					txt(c, md.modes[i], cx + 7, cy + 4, 0xFFFFFFFF);
					if (click && hv) md.index = i;
					cx += wd + 5;
				}
				sy += 36;
			} else if (s instanceof Setting.Slider sl) {
				txt(c, sl.name, lx, sy + 3, 0xFFB8C2DA);
				int tx = px + pw / 2, twd = pw / 2 - 70, ty = sy + 7;
				if (click && in(mx, my, tx - 4, sy, twd + 8, 16)) drag = sl;
				if (drag == sl && leftDown) {
					double f = Math.max(0, Math.min(1, (mx - tx) / (double) twd));
					sl.value = Math.round((sl.min + (sl.max - sl.min) * f) * 20.0) / 20.0;
				}
				float f = (float) ((sl.value - sl.min) / (sl.max - sl.min));
				Gfx.roundRect(c, tx, ty, twd, 4, 2, 0x44FFFFFF, 0x44FFFFFF);
				Gfx.roundRect(c, tx, ty, Math.max(4, (int) (twd * f)), 4, 2, Gfx.argb(Palette.color(0, t * 0.1), 0.9f), Gfx.argb(Palette.color(0, t * 0.1 + 0.3), 0.9f));
				Gfx.circle(c, tx + twd * f, ty + 2, 5, 0xFFFFFFFF);
				txt(c, String.format("%.2f", sl.value), tx + twd + 12, sy + 3, 0xFFFFFFFF);
				sy += 26;
			} else if (s instanceof Setting.Bool b) {
				txt(c, b.name, lx, sy + 3, 0xFFB8C2DA);
				int sx = px + pw - 18 - 34;
				Gfx.roundRect(c, sx, sy, 34, 16, 8, b.value ? Gfx.argb(Palette.color(0, t * 0.1), 0.85f) : 0x44FFFFFF, b.value ? Gfx.argb(Palette.color(0, t * 0.1), 0.85f) : 0x44FFFFFF);
				Gfx.roundOutline(c, sx, sy, 34, 16, 8, 0x88FFFFFF, 0x33FFFFFF);
				Gfx.circle(c, sx + (b.value ? 26 : 8), sy + 8, 6, 0xF2FFFFFF);
				if (click && in(mx, my, sx, sy, 34, 16)) b.value = !b.value;
				sy += 24;
			}
		}
	}
}
