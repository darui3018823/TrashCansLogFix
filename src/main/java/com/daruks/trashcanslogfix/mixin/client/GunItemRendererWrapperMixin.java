package com.daruks.trashcanslogfix.mixin.client;

import com.daruks.trashcanslogfix.client.PutAwayGun;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.client.compat.MultiBufferSource;
import com.tacz.guns.client.renderer.item.GunItemRendererWrapper;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(GunItemRendererWrapper.class)
public abstract class GunItemRendererWrapperMixin {
	@WrapMethod(method = "renderFirstPerson", require = 0)
	private void trashcanslogfix$trackPutAwayGun(
			LocalPlayer player, ItemStack stack, ItemDisplayContext context, PoseStack poseStack,
			MultiBufferSource buffers, int light, float partialTick, Operation<Void> original) {
		PutAwayGun.setDrawing(PutAwayGun.isLeftover(stack, player.getMainHandItem()));
		try {
			original.call(player, stack, context, poseStack, buffers, light, partialTick);
		} finally {
			PutAwayGun.setDrawing(false);
		}
	}
}
