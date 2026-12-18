package dev.crzv.gfx;

import dev.crzv.module.ModuleManager;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;

import java.util.ArrayList;
import java.util.List;

/** Breathing, colour-cycling highlight on the targeted block (projected onto the HUD layer). */
public final class BlockOverlay {
	private BlockOverlay() {}
	private static final double NEAR = 0.05;
	private static final int[][] FACE = {{0, 2, 6, 4}, {1, 3, 7, 5}, {0, 1, 5, 4}, {2, 3, 7, 6}, {0, 1, 3, 2}, {4, 5, 7, 6}};
	private static final double[][] NORM = {{-1, 0, 0}, {1, 0, 0}, {0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}};

	public static void render(DrawContext ctx, MinecraftClient mc, double t) {
		if (!ModuleManager.OVERLAY.enabled || mc.world == null || mc.player == null) return;
		if (!(mc.crosshairTarget instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
		BlockPos pos = hit.getBlockPos();
		BlockState st = mc.world.getBlockState(pos);
		VoxelShape shape = st.getOutlineShape(mc.world, pos);
		Box box = (shape.isEmpty() ? new Box(0, 0, 0, 1, 1, 1) : shape.getBoundingBox()).offset(pos);

		Camera cam = mc.gameRenderer.getCamera();
		Vec3d cp = cam.getCameraPos();
		double yaw = Math.toRadians(cam.getYaw()), pitch = Math.toRadians(cam.getPitch());
		double[] fwd = {-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch)};
		double[] right = {-Math.cos(yaw), 0, -Math.sin(yaw)};
		double[] up = {right[1] * fwd[2] - right[2] * fwd[1], right[2] * fwd[0] - right[0] * fwd[2], right[0] * fwd[1] - right[1] * fwd[0]};
		int W = mc.getWindow().getScaledWidth(), H = mc.getWindow().getScaledHeight();
		double focal = (H / 2.0) / Math.tan(Math.toRadians(mc.options.getFov().getValue()) / 2.0);

		double[][] wp = new double[8][3], cs = new double[8][3];
		for (int i = 0; i < 8; i++) {
			wp[i][0] = (i & 1) == 0 ? box.minX : box.maxX;
			wp[i][1] = (i & 2) == 0 ? box.minY : box.maxY;
			wp[i][2] = (i & 4) == 0 ? box.minZ : box.maxZ;
			double dx = wp[i][0] - cp.x, dy = wp[i][1] - cp.y, dz = wp[i][2] - cp.z;
			cs[i][0] = dx * right[0] + dy * right[1] + dz * right[2];
			cs[i][1] = dx * up[0] + dy * up[1] + dz * up[2];
			cs[i][2] = dx * fwd[0] + dy * fwd[1] + dz * fwd[2];
		}

		int style = ModuleManager.OVERLAY_PALETTE.index;
		double speed = ModuleManager.OVERLAY_SPEED.value;
		float breath = Palette.breath(t, speed), fillOp = ModuleManager.OVERLAY_FILL.f();
		double phase = t * 0.06 * speed;

		for (int f = 0; f < 6; f++) {
			double[] c0 = wp[FACE[f][0]], nr = NORM[f];
			if ((cp.x - c0[0]) * nr[0] + (cp.y - c0[1]) * nr[1] + (cp.z - c0[2]) * nr[2] <= 0) continue;
			List<double[]> poly = new ArrayList<>();
			for (int k : FACE[f]) poly.add(cs[k]);
			poly = clip(poly);
			if (poly.size() < 3) continue;
			float[] xs = new float[poly.size()], ys = new float[poly.size()];
			for (int i = 0; i < xs.length; i++) {
				xs[i] = (float) (W / 2.0 + poly.get(i)[0] / poly.get(i)[2] * focal);
				ys[i] = (float) (H / 2.0 - poly.get(i)[1] / poly.get(i)[2] * focal);
			}
			float a = fillOp * (0.3f + 0.7f * breath) * (f % 2 == 0 ? 1f : 0.75f);
			Gfx.poly(ctx, xs, ys, xs.length, Gfx.argb(Palette.color(style, phase + f * 0.07), a));
		}

		if (!ModuleManager.OVERLAY_OUTLINE.value) return;
		int e = 0;
		for (int i = 0; i < 8; i++) {
			for (int bit : new int[]{1, 2, 4}) {
				if ((i & bit) != 0) continue;
				e++;
				double[] a = cs[i].clone(), b = cs[i | bit].clone();
				if (a[2] < NEAR && b[2] < NEAR) continue;
				if (a[2] < NEAR) a = cut(a, b); else if (b[2] < NEAR) b = cut(b, a);
				float x0 = (float) (W / 2.0 + a[0] / a[2] * focal), y0 = (float) (H / 2.0 - a[1] / a[2] * focal);
				float x1 = (float) (W / 2.0 + b[0] / b[2] * focal), y1 = (float) (H / 2.0 - b[1] / b[2] * focal);
				int rgb = Palette.color(style, phase + e * 0.05);
				float al = 0.55f + 0.45f * breath;
				Gfx.line(ctx, x0, y0, x1, y1, 4, Gfx.argb(rgb, al * 0.22f));
				Gfx.line(ctx, x0, y0, x1, y1, 2, Gfx.argb(rgb, al));
			}
		}
	}

	private static double[] cut(double[] behind, double[] front) {
		double f = (NEAR - behind[2]) / (front[2] - behind[2]);
		return new double[]{behind[0] + (front[0] - behind[0]) * f, behind[1] + (front[1] - behind[1]) * f, NEAR};
	}

	private static List<double[]> clip(List<double[]> in) {
		List<double[]> out = new ArrayList<>();
		int n = in.size();
		for (int i = 0; i < n; i++) {
			double[] a = in.get(i), b = in.get((i + 1) % n);
			boolean ai = a[2] >= NEAR, bi = b[2] >= NEAR;
			if (ai) out.add(a);
			if (ai != bi) out.add(cut(ai ? b : a, ai ? a : b));
		}
		return out;
	}

	/** Isometric cube used for the GUI preview. */
	public static void preview(DrawContext c, float cx, float cy, float s, double t) {
		int style = ModuleManager.OVERLAY_PALETTE.index;
		double speed = ModuleManager.OVERLAY_SPEED.value, phase = t * 0.06 * speed;
		float breath = Palette.breath(t, speed), fillOp = Math.max(0.15f, ModuleManager.OVERLAY_FILL.f() * 1.4f), k = 0.866f * s;
		float[][][] faces = {
			{{cx, cy - s}, {cx + k, cy - s / 2}, {cx, cy}, {cx - k, cy - s / 2}},
			{{cx - k, cy - s / 2}, {cx, cy}, {cx, cy + s}, {cx - k, cy + s / 2}},
			{{cx, cy}, {cx + k, cy - s / 2}, {cx + k, cy + s / 2}, {cx, cy + s}}
		};
		for (int f = 0; f < 3; f++) {
			float[] xs = new float[4], ys = new float[4];
			for (int i = 0; i < 4; i++) { xs[i] = faces[f][i][0]; ys[i] = faces[f][i][1]; }
			Gfx.poly(c, xs, ys, 4, Gfx.argb(Palette.color(style, phase + f * 0.07), fillOp * (0.3f + 0.7f * breath) * (f == 0 ? 1f : 0.75f)));
		}
		if (!ModuleManager.OVERLAY_OUTLINE.value) return;
		float[][] edges = {
			{cx, cy - s, cx + k, cy - s / 2}, {cx + k, cy - s / 2, cx + k, cy + s / 2}, {cx + k, cy + s / 2, cx, cy + s},
			{cx, cy + s, cx - k, cy + s / 2}, {cx - k, cy + s / 2, cx - k, cy - s / 2}, {cx - k, cy - s / 2, cx, cy - s},
			{cx, cy, cx - k, cy - s / 2}, {cx, cy, cx + k, cy - s / 2}, {cx, cy, cx, cy + s}
		};
		for (int i = 0; i < edges.length; i++) {
			int rgb = Palette.color(style, phase + i * 0.05);
			float al = 0.55f + 0.45f * breath;
			Gfx.line(c, edges[i][0], edges[i][1], edges[i][2], edges[i][3], 4, Gfx.argb(rgb, al * 0.22f));
			Gfx.line(c, edges[i][0], edges[i][1], edges[i][2], edges[i][3], 2, Gfx.argb(rgb, al));
		}
	}
}
