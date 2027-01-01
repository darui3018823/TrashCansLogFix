package com.daruks.trashcanslogfix.mixin;

import com.daruks.trashcanslogfix.DroppedMagazine;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.entity.ReloadState;
import com.tacz.guns.api.item.gun.AbstractGunItem;
import com.tacz.guns.entity.shooter.LivingEntityDrawGun;
import com.tacz.guns.entity.shooter.ShooterDataHolder;
import com.tacz.guns.util.AttachmentDataUtils;
import java.util.function.Supplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(value = LivingEntityDrawGun.class, remap = false)
public abstract class LivingEntityDrawGunMixin {
	@Shadow @Final private LivingEntity shooter;
	@Shadow @Final private ShooterDataHolder data;

	/**
	 * Switching items resets the reload. If the old magazine was already thrown away by then, take
	 * it out of the gun that is being put away.
	 */
	@Inject(method = "draw", at = @At("HEAD"), require = 0)
	private void trashcanslogfix$keepMagazineOut(Supplier<ItemStack> next, CallbackInfo ci) {
		ReloadState.StateType state = data.reloadStateType;
		boolean empty = state == ReloadState.StateType.EMPTY_RELOAD_FEEDING;
		if (!empty && state != ReloadState.StateType.TACTICAL_RELOAD_FEEDING) {
			return;
		}
		if (data.reloadTimestamp == -1 || data.currentGunItem == null || !(shooter instanceof Player player)) {
			return;
		}
		ItemStack stack = data.currentGunItem.get();
		if (stack == null || !(stack.getItem() instanceof AbstractGunItem gun)) {
			return;
		}
		TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).ifPresent(index -> {
			int level = AttachmentDataUtils.getMagExtendLevel(stack, index.getGunData());
			DroppedMagazine.Timing timing = DroppedMagazine.timing(stack, DroppedMagazine.animation(empty, level));
			if (timing != null && System.currentTimeMillis() - data.reloadTimestamp >= timing.droppedMs()) {
				DroppedMagazine.drop(player, stack, gun);
			}
		});
	}
}
