package com.daruks.trashcanslogfix.mixin.client;

import com.daruks.trashcanslogfix.SyncedGunRecipes;
import com.tacz.guns.client.gui.GunSmithTableScreen;
import com.tacz.guns.crafting.GunSmithTableRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Pseudo
@Mixin(GunSmithTableScreen.class)
public abstract class GunSmithTableScreenMixin {
	@Inject(method = "getGunSmithTableRecipes", at = @At("RETURN"), cancellable = true)
	private void trashcanslogfix$useSyncedRecipes(CallbackInfoReturnable<List<RecipeHolder<GunSmithTableRecipe>>> cir) {
		if (cir.getReturnValue().isEmpty()) {
			cir.setReturnValue(SyncedGunRecipes.get());
		}
	}
}
