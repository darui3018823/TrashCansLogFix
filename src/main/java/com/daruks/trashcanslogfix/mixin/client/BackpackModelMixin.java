package com.daruks.trashcanslogfix.mixin.client;

import com.daruks.trashcanslogfix.client.BackpackHolster;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tiviacz.travelersbackpack.client.model.BackpackModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(BackpackModel.class)
public abstract class BackpackModelMixin {
	/** Right after the model moves to the wearer's body and before it applies the backpack's own offset. */
	@Inject(
			method = "render",
			at = @At(
					value = "INVOKE",
					target = "Lcom/tiviacz/travelersbackpack/client/model/BackpackModel;translateAndRotate(Lcom/mojang/blaze3d/vertex/PoseStack;)V",
					shift = At.Shift.AFTER
			),
			require = 0
	)
	private void trashcanslogfix$strapToolGuns(
			CallbackInfo ci,
			@Local(argsOnly = true) PoseStack poseStack,
			@Local(argsOnly = true) SubmitNodeCollector collector,
			@Local(argsOnly = true) int light,
			@Local(argsOnly = true) ItemStack backpack) {
		BackpackHolster.submitToolGuns(backpack, poseStack, collector, light);
	}
}
