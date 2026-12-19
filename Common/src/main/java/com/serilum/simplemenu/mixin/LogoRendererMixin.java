package com.serilum.simplemenu.mixin;

import com.serilum.simplemenu.config.ConfigHandler;
import com.serilum.simplemenu.data.Variables;
import com.serilum.simplemenu.util.Reference;
import com.serilum.simplemenu.util.Util;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LogoRenderer.class, priority = 1001)
public class LogoRendererMixin {
	@Shadow public static @Final @Mutable Identifier MINECRAFT_LOGO;
	@Shadow public static @Final @Mutable Identifier EASTER_EGG_LOGO;
	@Shadow public static @Final @Mutable Identifier MINECRAFT_EDITION;

	@Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IFI)V", at = @At(value = "HEAD"))
	public void extractRenderState(GuiGraphicsExtractor $$0, int $$1, float $$2, int $$3, CallbackInfo ci) {
		if (ConfigHandler.replaceMainMenuLogo && Variables.loadedLogoImage) {
			MINECRAFT_LOGO = Identifier.fromNamespaceAndPath(Reference.MOD_ID, "logo");
			EASTER_EGG_LOGO = Identifier.fromNamespaceAndPath(Reference.MOD_ID, "logo");
		}

		if (ConfigHandler.replaceMainMenuEditionLogo && Variables.loadedLogoEditionImage) {
			MINECRAFT_EDITION = Identifier.fromNamespaceAndPath(Reference.MOD_ID, "edition");
		}
	}

	@ModifyArg(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IFI)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIIII)V", ordinal = 0), index = 7)
	public int extractRenderState_logoHeight(int logoHeight) {
		if (Util.shouldShowFullCustomLogo()) {
			return Util.fullLogoHeight;
		}

		return logoHeight;
	}

	@ModifyArg(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IFI)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIIII)V", ordinal = 1), index = 3)
	public int extractRenderState_editionY(int editionY) {
		if (Util.shouldShowFullCustomLogo()) {
			return Util.getEditionYBelowFullLogo(editionY);
		}

		return editionY;
	}
}
