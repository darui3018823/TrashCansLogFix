package com.daruks.trashcanslogfix.client;

import com.tiviacz.travelersbackpack.attachment.AttachmentUtils;
import com.tiviacz.travelersbackpack.init.ModDataComponents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

/** Where TaCZ's holstered guns go when the player wears a visible Traveler's Backpack. */
public final class BackpackHolster {
	/** Outer face of the backpack's pocket, in the 1/16 block units of TaCZ's gun display files. */
	private static final Vector3fc POSITION = new Vector3f(0.0F, 18.5F, 8.3F);
	private static final Vector3fc DIAGONAL = new Vector3f(-180.0F, 0.0F, 120.0F);
	private static final boolean BACKPACK_LOADED = FabricLoader.getInstance().isModLoaded("travelersbackpack");

	/** Body of the model being submitted. Only touched by the render thread. */
	private static @Nullable ModelPart body;

	private BackpackHolster() {
	}

	public static void setBody(@Nullable ModelPart part) {
		body = part;
	}

	public static @Nullable ModelPart body() {
		return body;
	}

	/** Guns TaCZ puts behind the body collide with the backpack; hip holsters and chest slings do not. */
	public static boolean appliesTo(LivingEntity entity, Vector3fc position) {
		return BACKPACK_LOADED && position.z() > 0.0F && entity instanceof Player player && Backpack.isVisibleOn(player);
	}

	// Copies, because the caller's vectors are the shared ones from the gun pack.
	public static Vector3f position() {
		return new Vector3f(POSITION);
	}

	/** Keeps the angle of guns that already lie flat; the ones standing on edge are laid across the backpack. */
	public static Vector3f rotation(Vector3f original) {
		return original.x() == DIAGONAL.x() ? original : new Vector3f(DIAGONAL);
	}

	/** Separate class so that Traveler's Backpack is only loaded when it is installed. */
	private static final class Backpack {
		static boolean isVisibleOn(Player player) {
			if (!AttachmentUtils.isWearingBackpack(player)) {
				return false;
			}
			ItemStack backpack = AttachmentUtils.getWearingBackpack(player);
			return backpack.getOrDefault(ModDataComponents.IS_VISIBLE, true);
		}
	}
}
