package dev.crzv.mixin;

import dev.crzv.module.ModuleManager;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public abstract class WorldMixin {
	@Inject(method = "getRainGradient", at = @At("HEAD"), cancellable = true)
	private void crzv$noRain(float delta, CallbackInfoReturnable<Float> cir) {
		if (ModuleManager.WEATHER.enabled && ((World) (Object) this).isClient()) cir.setReturnValue(0.0f);
	}

	@Inject(method = "getThunderGradient", at = @At("HEAD"), cancellable = true)
	private void crzv$noThunder(float delta, CallbackInfoReturnable<Float> cir) {
		if (ModuleManager.WEATHER.enabled && ((World) (Object) this).isClient()) cir.setReturnValue(0.0f);
	}
}
