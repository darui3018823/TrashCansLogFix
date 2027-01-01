package com.daruks.trashcanslogfix;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.gun.AbstractGunItem;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.slf4j.LoggerFactory;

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

	/** Gun id, then animation name, then the two times. Zeroes mark an animation that cannot be resumed. */
	private static final String FILE = "/trashcanslogfix.magazines.json";
	private static final Map<String, Map<String, long[]>> TIMINGS = load();

	private DroppedMagazine() {
	}

	private static Map<String, Map<String, long[]>> load() {
		try (InputStream in = DroppedMagazine.class.getResourceAsStream(FILE)) {
			if (in == null) {
				throw new IOException("missing " + FILE);
			}
			return new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), new TypeToken<>() { });
		} catch (IOException | JsonParseException e) {
			LoggerFactory.getLogger("trashcanslogfix").warn("Could not read the magazine times; reloads always start over", e);
			return Map.of();
		}
	}

	private static Map<String, long[]> timings(ItemStack stack) {
		IGun gun = IGun.getIGunOrNull(stack);
		return gun == null ? Map.of() : TIMINGS.getOrDefault(gun.getGunId(stack).toString(), Map.of());
	}

	/** The timing of the given reload animation, or null if it cannot be resumed. */
	public static Timing timing(ItemStack stack, String animation) {
		long[] times = timings(stack).get(animation);
		return times == null || times[1] == 0 ? null : new Timing(times[0], times[1]);
	}

	/** The timing of the animation that the gun's own scripts choose for this magazine. */
	public static Timing timing(ItemStack stack, int magazineLevel) {
		IGun gun = IGun.getIGunOrNull(stack);
		if (gun == null) {
			return null;
		}
		// Not the reload state: some scripts report every reload as an empty one.
		boolean empty = gun.getCurrentAmmoCount(stack) <= 0 && !gun.hasBulletInBarrel(stack);
		String name = empty ? "reload_empty" : "reload_tactical";
		Map<String, long[]> timings = timings(stack);
		// Some guns share one animation between several extended magazines, or have none for them.
		for (int level = Math.min(magazineLevel, 3); level > 0; level--) {
			if (timings.containsKey(name + "_xmag_" + level)) {
				return timing(stack, name + "_xmag_" + level);
			}
		}
		if (magazineLevel > 0 && timings.containsKey(name + "_xmag")) {
			return timing(stack, name + "_xmag");
		}
		return timing(stack, name);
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
