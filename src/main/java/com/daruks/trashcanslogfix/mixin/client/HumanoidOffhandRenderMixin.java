package com.daruks.trashcanslogfix.mixin.client;

import com.daruks.trashcanslogfix.client.BackpackHolster;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.client.renderer.other.HumanoidOffhandRender;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Straps holstered guns to the outside of a worn backpack instead of leaving them inside it. */
@Pseudo
@Mixin(HumanoidOffhandRender.class)
public abstract class HumanoidOffhandRenderMixin {
	@ModifyExpressionValue(
			method = "renderGunItem",
			at = @At(value = "INVOKE", target = "Lcom/tacz/guns/client/resource/pojo/display/gun/LayerGunShow;getPos()Lorg/joml/Vector3f;"),
			require = 0
	)
	private static Vector3f trashcanslogfix$moveOntoBackpack(
			Vector3f original, @Local(argsOnly = true) LivingEntity entity, @Share("strapped") LocalBooleanRef strapped) {
		strapped.set(original != null && BackpackHolster.appliesTo(entity, original));
		return strapped.get() ? BackpackHolster.position() : original;
	}

	@ModifyExpressionValue(
			method = "renderGunItem",
			at = @At(value = "INVOKE", target = "Lcom/tacz/guns/client/resource/pojo/display/gun/LayerGunShow;getRotate()Lorg/joml/Vector3f;"),
			require = 0
	)
	private static Vector3f trashcanslogfix$layAcrossBackpack(Vector3f original, @Share("strapped") LocalBooleanRef strapped) {
		return strapped.get() ? BackpackHolster.rotation(original) : original;
	}

	/** The backpack leans with the body when sneaking, so the gun has to as well. */
	@Inject(
			method = "renderGunItem",
			at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", shift = At.Shift.AFTER),
			require = 0
	)
	private static void trashcanslogfix$followBody(
			CallbackInfo ci, @Local(argsOnly = true) PoseStack poseStack, @Share("strapped") LocalBooleanRef strapped) {
		ModelPart body = BackpackHolster.body();
		if (strapped.get() && body != null) {
			body.translateAndRotate(poseStack);
		}
	}
}
