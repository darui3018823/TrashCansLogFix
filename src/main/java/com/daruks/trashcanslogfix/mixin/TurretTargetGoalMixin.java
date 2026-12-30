package com.daruks.trashcanslogfix.mixin;

import net.minecraft.world.entity.monster.Enemy;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "me.jungdab.jdturrets.entity.ai.TurretTargetGoal")
public abstract class TurretTargetGoalMixin {
	/**
	 * Turrets sort mobs into hostile and friendly by {@code instanceof Monster}. Phantoms, slimes,
	 * ghasts and a few others are not Monsters, so they were treated as friendly. All hostile mobs
	 * implement Enemy.
	 */
	@Redirect(
		method = "findTarget",
		at = @At(value = "CONSTANT", args = "classValue=net/minecraft/world/entity/monster/Monster"),
		require = 0
	)
	private boolean trashCansLogFix$isHostile(Object entity, Class<?> monster) {
		return monster.isInstance(entity) || entity instanceof Enemy;
	}
}
