package com.serilum.simplemenu.mixin;

import com.serilum.simplemenu.config.ConfigHandler;
import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.client.resources.SplashManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SplashManager.class, priority = 1001)
public class SplashManagerMixin {
	@Inject(method = "getSplash()Lnet/minecraft/client/gui/components/SplashRenderer;", at = @At(value = "HEAD"), cancellable = true)
	public void getSplash(CallbackInfoReturnable<SplashRenderer> cir) {
		if (ConfigHandler.hideSplashText) {
			cir.setReturnValue(null);
		}
	}
}
