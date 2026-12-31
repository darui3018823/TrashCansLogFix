package com.daruks.trashcanslogfix.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.tacz.guns.client.renderer.entity.TargetMinecartRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Same problem as {@link TargetRendererMixin}. The first call is for the target itself, the second for the heads. */
@Pseudo
@Mixin(TargetMinecartRenderer.class)
public abstract class TargetMinecartRendererMixin {
	@WrapOperation(
			method = "lambda$submitMinecartContents$1",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/rendertype/RenderTypes;entityTranslucent(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/rendertype/RenderType;", ordinal = 1),
			require = 0)
	private static RenderType trashcanslogfix$cullHeads(Identifier texture, Operation<RenderType> original) {
		return RenderTypes.entityTranslucentCull(texture);
	}
}
