package com.daruks.trashcanslogfix.mixin;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.supermartijn642.trashcans.TrashCanBlockEntity")
public abstract class TrashCanBlockEntityMixin {
	// Both injections are optional (require = 0) so that a Trash Cans update that changes this code
	// does not stop the game from starting.

	/**
	 * Automation may insert 0 items, which Trash Cans records as an empty stack. The history only has
	 * six entries, so those would push out items that were really deleted.
	 */
	@Inject(method = "pushDeletedItem", at = @At("HEAD"), cancellable = true, require = 0)
	private void trashCansLogFix$ignoreEmpty(ItemStack stack, CallbackInfo ci) {
		if (stack.isEmpty()) {
			ci.cancel();
		}
	}

	/**
	 * Covers entries that become empty after they were added. Empty stacks cannot be encoded, so
	 * Minecraft already drops them and logs a warning; skipping them saves the same data quietly.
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
