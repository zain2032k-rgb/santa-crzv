package dev.crzv.mixin;

import dev.crzv.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SimpleOption.class)
public class SimpleOptionMixin<T> {
	/** Fullbright: report an extreme gamma value to the lightmap. */
	@SuppressWarnings("unchecked")
	@Inject(method = "getValue", at = @At("HEAD"), cancellable = true)
	private void crzv$fullbright(CallbackInfoReturnable<T> cir) {
		if (!ModuleManager.FULLBRIGHT.enabled) return;
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc != null && mc.options != null && (Object) this == mc.options.getGamma()) {
			cir.setReturnValue((T) (Object) Double.valueOf(16.0));
		}
	}
}
