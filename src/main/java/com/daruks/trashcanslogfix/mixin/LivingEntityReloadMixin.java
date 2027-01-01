package com.daruks.trashcanslogfix.mixin;

import com.daruks.trashcanslogfix.DroppedMagazine;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.entity.ReloadState;
import com.tacz.guns.api.item.gun.AbstractGunItem;
import com.tacz.guns.entity.shooter.LivingEntityReload;
import com.tacz.guns.entity.shooter.ShooterDataHolder;
import com.tacz.guns.util.AttachmentDataUtils;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(value = LivingEntityReload.class, remap = false)
public abstract class LivingEntityReloadMixin {
	@Shadow @Final private ShooterDataHolder data;

	/** Starts the reload partway through if the magazine is already out. */
	@WrapMethod(method = "reload", require = 0)
	private void trashcanslogfix$resumeReload(Operation<Void> original) {
		boolean alreadyReloading = data.reloadStateType.isReloading();
		original.call();
		if (alreadyReloading || !data.reloadStateType.isReloading() || data.reloadTimestamp == -1) {
			return;
		}
		ItemStack stack = data.currentGunItem.get();
		if (!DroppedMagazine.isDropped(stack) || !(stack.getItem() instanceof AbstractGunItem gun)) {
			return;
		}
		boolean empty = data.reloadStateType == ReloadState.StateType.EMPTY_RELOAD_FEEDING;
		TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).ifPresent(index -> {
			int level = AttachmentDataUtils.getMagExtendLevel(stack, index.getGunData());
			DroppedMagazine.Timing timing = DroppedMagazine.timing(stack, DroppedMagazine.animation(empty, level));
			if (timing != null) {
				data.reloadTimestamp -= timing.resumeMs();
			}
		});
	}

	@Inject(method = "tickReloadState", at = @At("RETURN"), require = 0)
	private void trashcanslogfix$forgetDroppedMagazine(CallbackInfoReturnable<ReloadState> cir) {
		if (data.currentGunItem != null && data.currentGunItem.get() != null) {
			DroppedMagazine.clearIfLoaded(data.currentGunItem.get());
		}
	}
}
