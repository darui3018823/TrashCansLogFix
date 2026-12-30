package com.daruks.trashcanslogfix.mixin;

import com.tacz.guns.init.ModRecipe;
import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Minecraft no longer sends recipes to clients, which leaves TaCZ's gun smith tables empty on dedicated servers. */
@Pseudo
@Mixin(ModRecipe.class)
public abstract class ModRecipeMixin {
	@Inject(method = "init", at = @At("TAIL"))
	private static void trashcanslogfix$syncGunRecipes(CallbackInfo ci) {
		RecipeSynchronization.synchronizeRecipeSerializer(ModRecipe.GUN_SMITH_TABLE_RECIPE_SERIALIZER);
	}
}
