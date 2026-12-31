package com.daruks.trashcanslogfix.mixin.client;

import com.daruks.trashcanslogfix.client.PutAwayGun;
import com.tacz.guns.client.model.BedrockAttachmentModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The black scope lens is a large square cut to shape by a stencil. While the gun is being put away the cut fails and
 * the whole square covers the screen, so it is left out for those few ticks.
 */
@Pseudo
@Mixin(BedrockAttachmentModel.class)
public abstract class BedrockAttachmentModelMixin {
	@Inject(method = "renderSolidScopeLensFillOrdered", at = @At("HEAD"), cancellable = true, require = 0)
	private void trashcanslogfix$skipLensWhilePuttingAway(CallbackInfo ci) {
		if (PutAwayGun.isDrawing()) {
			ci.cancel();
		}
	}
}
