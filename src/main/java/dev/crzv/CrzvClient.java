package dev.crzv;

import dev.crzv.gfx.BlockOverlay;
import dev.crzv.gfx.Palette;
import dev.crzv.gfx.SkyFx;
import dev.crzv.gui.CrzvScreen;
import dev.crzv.module.Freelook;
import dev.crzv.module.Module;
import dev.crzv.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

public class CrzvClient implements ClientModInitializer {
	private static final long START = System.nanoTime();
	private static boolean shiftDown = true;

	public static double now() { return (System.nanoTime() - START) / 1.0e9; }

	@Override
	public void onInitializeClient() {
		Config.load();
		ClientTickEvents.END_CLIENT_TICK.register(CrzvClient::tick);
		HudRenderCallback.EVENT.register((ctx, tickCounter) -> hud(ctx));
	}

	private static void tick(MinecraftClient mc) {
		if (mc.getWindow() == null) return;
		long win = mc.getWindow().getHandle();
		boolean sh = GLFW.glfwGetKey(win, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
		if (sh && !shiftDown && mc.currentScreen == null && mc.world != null) mc.setScreen(new CrzvScreen());
		shiftDown = sh;
		for (Module m : ModuleManager.ALL) {
			if (m.bind == 0 || m.hold) continue;
			boolean down = mc.currentScreen == null && GLFW.glfwGetKey(win, m.bind) == GLFW.GLFW_PRESS;
			if (down && !m.wasDown) m.enabled = !m.enabled;
			m.wasDown = down;
		}
		Freelook.tick(mc);
	}

	private static void hud(DrawContext ctx) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.world == null || mc.currentScreen instanceof CrzvScreen || mc.options.hudHidden) return;
		double t = now();
		int w = mc.getWindow().getScaledWidth(), h = mc.getWindow().getScaledHeight();
		if (ModuleManager.SKY.enabled) {
			SkyFx.render(ctx, 0, 0, w, h, ModuleManager.SKY_MODE.index, t,
					ModuleManager.SKY_SPEED.f(), ModuleManager.SKY_INTENSITY.f());
		}
		BlockOverlay.render(ctx, mc, t);
		ctx.drawText(mc.textRenderer, "crzv client", 4, 4, 0xFF000000 | Palette.color(0, t * 0.1), true);
	}
}
