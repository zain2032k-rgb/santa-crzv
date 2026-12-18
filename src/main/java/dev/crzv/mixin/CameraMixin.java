package dev.crzv.mixin;

import dev.crzv.module.Freelook;
import dev.crzv.module.ModuleManager;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(Camera.class)
public class CameraMixin {
	/** Freelook: the camera uses its own yaw/pitch instead of the player's. */
	@ModifyArgs(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/Camera;setRotation(FF)V"))
	private void crzv$freelook(Args args) {
		if (Freelook.active) {
			args.set(0, Freelook.yaw);
			args.set(1, Freelook.pitch);
		}
	}

	/** Clear Liquids: pretend the camera is not submerged so water/lava fog is not applied. */
	@Inject(method = "getSubmersionType", at = @At("RETURN"), cancellable = true)
	private void crzv$clearLiquids(CallbackInfoReturnable<Object> cir) {
		if (!ModuleManager.LIQUIDS.enabled) return;
		if (cir.getReturnValue() instanceof Enum<?> e) {
			String n = e.name();
			if (n.equals("WATER") || n.equals("LAVA")) {
				for (Object o : e.getDeclaringClass().getEnumConstants()) {
					if (((Enum<?>) o).name().equals("NONE")) { cir.setReturnValue(o); return; }
				}
			}
		}
	}
}
