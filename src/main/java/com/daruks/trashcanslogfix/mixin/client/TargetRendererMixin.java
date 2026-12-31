package com.daruks.trashcanslogfix.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.tacz.guns.client.renderer.block.TargetRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The head is a flat plate with the face and the back of the head in the same place. Without culling both are drawn
 * and the back of the head covers the face.
 */
@Pseudo
@Mixin(TargetRenderer.class)
public abstract class TargetRendererMixin {
	@WrapOperation(
			method = "lambda$render$0",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/rendertype/RenderTypes;entityCutout(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/rendertype/RenderType;"),
			require = 0)
	private static RenderType trashcanslogfix$cullHead(Identifier texture, Operation<RenderType> original) {
		return RenderTypes.entityCutoutCull(texture);
	}
}
