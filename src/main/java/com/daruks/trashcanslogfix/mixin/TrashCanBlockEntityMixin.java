package com.daruks.trashcanslogfix.mixin;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "com.supermartijn642.trashcans.TrashCanBlockEntity")
public abstract class TrashCanBlockEntityMixin {
	/**
	 * Empty stacks cannot be encoded, so Minecraft already drops them and logs a warning each time.
	 * Skipping them saves the same data without the warning. Optional (require = 0) so that a Trash Cans
	 * update that changes this code does not stop the game from starting.
	 */
	@Redirect(
		method = "writeData",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/level/storage/ValueOutput$TypedOutputList;add(Ljava/lang/Object;)V"
		),
		require = 0
	)
	private void trashCansLogFix$skipEmpty(ValueOutput.TypedOutputList<Object> list, Object value) {
		if (value instanceof ItemStack stack && stack.isEmpty()) {
			return;
		}
		list.add(value);
	}
}
