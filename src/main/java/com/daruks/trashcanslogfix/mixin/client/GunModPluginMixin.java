package com.daruks.trashcanslogfix.mixin.client;

import com.daruks.trashcanslogfix.SyncedGunRecipes;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.tacz.guns.compat.jei.GunModPlugin;
import com.tacz.guns.crafting.GunSmithTableRecipe;
import com.tacz.guns.resource.CommonAssetsManager;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Pseudo
@Mixin(GunModPlugin.class)
public abstract class GunModPluginMixin {
	/** The manager only exists where the server runs, so TaCZ's JEI plugin crashes on dedicated servers. */
	@WrapOperation(
			method = "registerRecipes",
			at = @At(value = "INVOKE", target = "Lcom/tacz/guns/resource/CommonAssetsManager;getGunSmithTableRecipes()Ljava/util/List;")
	)
	private List<RecipeHolder<GunSmithTableRecipe>> trashcanslogfix$useSyncedRecipes(
			CommonAssetsManager manager, Operation<List<RecipeHolder<GunSmithTableRecipe>>> original) {
		return manager == null ? SyncedGunRecipes.get() : original.call(manager);
	}
}
