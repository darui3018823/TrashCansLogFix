package com.daruks.trashcanslogfix;

import com.tacz.guns.crafting.GunSmithTableRecipe;
import com.tacz.guns.init.ModRecipe;
import net.fabricmc.fabric.api.recipe.v1.FabricRecipeAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.List;

/** Client only. */
public final class SyncedGunRecipes {
	private SyncedGunRecipes() {
	}

	public static List<RecipeHolder<GunSmithTableRecipe>> get() {
		var connection = Minecraft.getInstance().getConnection();
		if (connection == null) {
			return List.of();
		}
		// Fabric API makes every RecipeAccess implement this at runtime.
		FabricRecipeAccess recipes = (FabricRecipeAccess) connection.recipes();
		return List.copyOf(recipes.getSynchronizedRecipes().getAllOfType(ModRecipe.GUN_SMITH_TABLE_CRAFTING));
	}
}
