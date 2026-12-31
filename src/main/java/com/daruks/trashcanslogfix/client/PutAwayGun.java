package com.daruks.trashcanslogfix.client;

import com.tacz.guns.api.item.IGun;
import net.minecraft.world.item.ItemStack;

/**
 * Minecraft keeps drawing the previous item for a few ticks after the player switches slots. This tracks whether the
 * gun being drawn in first person is such a leftover. Render thread only.
 */
public final class PutAwayGun {
	private static boolean drawing;

	private PutAwayGun() {
	}

	/** Compares gun ids instead of whole stacks, because firing changes the stack of a gun that is still held. */
	public static boolean isLeftover(ItemStack drawn, ItemStack held) {
		IGun drawnGun = IGun.getIGunOrNull(drawn);
		if (drawnGun == null) {
			return false;
		}
		IGun heldGun = IGun.getIGunOrNull(held);
		return heldGun == null || !drawnGun.getGunId(drawn).equals(heldGun.getGunId(held));
	}

	public static boolean isDrawing() {
		return drawing;
	}

	public static void setDrawing(boolean value) {
		drawing = value;
	}
}
