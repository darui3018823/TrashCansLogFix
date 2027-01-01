package com.daruks.trashcanslogfix;

import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.gun.AbstractGunItem;
import java.util.Map;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * Remembers on the gun itself that its magazine was thrown away by a reload that was then cut
 * short by switching items, so the next reload can start with the new magazine.
 */
public final class DroppedMagazine {
	private static final String TAG = "trashcanslogfix:magazine_dropped";

	/**
	 * Moments of a reload animation, in milliseconds: when the old magazine has left the gun, and
	 * where to pick the animation up again, just before the new magazine comes into view.
	 */
	public record Timing(long droppedMs, long resumeMs) {
	}

	private static final Map<String, Map<String, Timing>> TIMINGS = Map.of(
		"tacz:scar_l", Map.of(
			"reload_tactical", new Timing(667, 733),
			"reload_tactical_xmag_1", new Timing(833, 900),
			"reload_tactical_xmag_2", new Timing(767, 1100),
			"reload_tactical_xmag_3", new Timing(800, 1500),
			"reload_empty", new Timing(367, 767),
			"reload_empty_xmag_1", new Timing(433, 867),
			"reload_empty_xmag_2", new Timing(667, 1100),
			"reload_empty_xmag_3", new Timing(900, 1400)
		)
	);

	private DroppedMagazine() {
	}

	/** The timing of the given reload animation, or null if the gun is not supported. */
	public static Timing timing(ItemStack stack, String animation) {
		IGun gun = IGun.getIGunOrNull(stack);
		if (gun == null) {
			return null;
		}
		Map<String, Timing> timings = TIMINGS.get(gun.getGunId(stack).toString());
		return timings == null ? null : timings.get(animation);
	}

	/** Same choice of animation as the gun's own scripts. */
	public static String animation(boolean empty, int magazineLevel) {
		String name = empty ? "reload_empty" : "reload_tactical";
		return magazineLevel <= 0 ? name : name + "_xmag_" + Math.min(magazineLevel, 3);
	}

	public static boolean isDropped(ItemStack stack) {
		IGun gun = IGun.getIGunOrNull(stack);
		return gun != null && hasTag(stack) && gun.getCurrentAmmoCount(stack) <= 0;
	}

	/** Takes the magazine out: its rounds go back to the player, the chambered round stays. */
	public static void drop(Player player, ItemStack stack, AbstractGunItem gun) {
		if (player.isCreative()) {
			// In creative mode dropAllAmmo fills the gun instead.
			gun.setCurrentAmmoCount(stack, 0);
		} else {
			gun.dropAllAmmo(player, stack);
		}
		CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean(TAG, true));
	}

	/** Forgets the mark once there are rounds in the gun again. */
	public static void clearIfLoaded(ItemStack stack) {
		IGun gun = IGun.getIGunOrNull(stack);
		if (gun != null && hasTag(stack) && gun.getCurrentAmmoCount(stack) > 0) {
			CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(TAG));
		}
	}

	private static boolean hasTag(ItemStack stack) {
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		return data != null && data.copyTag().contains(TAG);
	}
}
