package com.daruks.trashcanslogfix.mixin.client;

import com.daruks.trashcanslogfix.client.ResumedReload;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.gameplay.LocalPlayerReload;
import com.tacz.guns.client.resource.GunDisplayInstance;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(value = LocalPlayerReload.class, remap = false)
public abstract class LocalPlayerReloadMixin {
	@WrapMethod(method = "doReload", require = 0)
	private void trashcanslogfix$resumeReload(
			IGun gun, GunDisplayInstance display, GunData data, ItemStack stack, Operation<Void> original) {
		ResumedReload.begin(stack);
		try {
			original.call(gun, display, data, stack);
		} finally {
			ResumedReload.end();
		}
	}
}
