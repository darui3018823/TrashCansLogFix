package com.daruks.trashcanslogfix.mixin.client;

import com.daruks.trashcanslogfix.client.RandomCocking;
import com.daruks.trashcanslogfix.client.ResumedReload;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.tacz.guns.api.client.animation.AnimationController;
import com.tacz.guns.api.client.animation.ObjectAnimationRunner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(value = AnimationController.class, remap = false)
public abstract class AnimationControllerMixin {
	@WrapOperation(
		method = "run",
		at = @At(value = "INVOKE", target = "Lcom/tacz/guns/api/client/animation/ObjectAnimationRunner;setProgressNs(J)V"),
		require = 0
	)
	private void trashcanslogfix$startPartway(ObjectAnimationRunner runner, long progressNs, Operation<Void> original) {
		RandomCocking.apply(runner.getAnimation());
		original.call(runner, ResumedReload.startNs(runner.getAnimation(), progressNs));
	}
}
