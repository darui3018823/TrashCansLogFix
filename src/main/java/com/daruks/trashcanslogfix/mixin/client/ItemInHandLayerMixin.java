package com.daruks.trashcanslogfix.mixin.client;

import com.daruks.trashcanslogfix.client.BackpackHolster;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** TaCZ draws holstered guns at the end of this layer, where the body's pose is out of its reach. */
@Mixin(ItemInHandLayer.class)
public abstract class ItemInHandLayerMixin extends RenderLayer<ArmedEntityRenderState, EntityModel<ArmedEntityRenderState>> {
	private ItemInHandLayerMixin(RenderLayerParent<ArmedEntityRenderState, EntityModel<ArmedEntityRenderState>> renderer) {
		super(renderer);
	}

	@Inject(
			method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/ArmedEntityRenderState;FF)V",
			at = @At("HEAD")
	)
	private void trashcanslogfix$rememberBody(CallbackInfo ci) {
		Object model = this.getParentModel();
		BackpackHolster.setBody(model instanceof HumanoidModel<?> humanoid ? humanoid.body : null);
	}
}
