package dev.crzv.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import org.lwjgl.glfw.GLFW;

public final class Freelook {
	private Freelook() {}
	public static boolean active;
	public static float yaw, pitch;
	private static Perspective previous = Perspective.FIRST_PERSON;

	public static void tick(MinecraftClient mc) {
		Module m = ModuleManager.FREELOOK;
		boolean want = m.enabled && m.bind != 0 && mc.player != null && mc.currentScreen == null
				&& GLFW.glfwGetKey(mc.getWindow().getHandle(), m.bind) == GLFW.GLFW_PRESS;
		if (want && !active) {
			active = true;
			yaw = mc.player.getYaw();
			pitch = mc.player.getPitch();
			previous = mc.options.getPerspective();
			mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
		} else if (!want && active) {
			active = false;
			mc.options.setPerspective(previous);
		}
	}
}
