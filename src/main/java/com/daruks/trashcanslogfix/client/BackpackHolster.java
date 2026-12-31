package com.daruks.trashcanslogfix.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.util.math.MathUtil;
import com.tiviacz.travelersbackpack.attachment.AttachmentUtils;
import com.tiviacz.travelersbackpack.config.TravelersBackpackConfig;
import com.tiviacz.travelersbackpack.init.ModDataComponents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Where guns go when the player wears a visible Traveler's Backpack. Positions and angles use the units of TaCZ's
 * gun display files: 1/16 blocks measured from the feet, and degrees.
 */
public final class BackpackHolster {
	/** Guns from the backpack's tool slots that are drawn. The holstered hotbar gun comes on top of these. */
	private static final int MAX_TOOL_GUNS = 2;
	private static final float HEIGHT = 18.5F;
	/** Just outside the backpack's pocket. */
	private static final float DEPTH = 8.3F;
	private static final float LAYER_DEPTH = 1.8F;
	private static final float SCALE = 0.5F;
	private static final boolean LOADED = FabricLoader.getInstance().isModLoaded("travelersbackpack")
			&& FabricLoader.getInstance().isModLoaded("tacz");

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

	/**
	 * Layer for the holstered hotbar gun counted from 1, or 0 to leave it where TaCZ wants it. Guns TaCZ puts behind
	 * the body collide with the backpack; hip holsters and chest slings do not.
	 */
	public static int hotbarLayer(LivingEntity entity, Vector3f position) {
		return LOADED && position.z() > 0.0F && entity instanceof Player player ? Backpack.hotbarLayer(player) : 0;
	}

	public static Vector3f position(int layer) {
		return new Vector3f(0.0F, HEIGHT, DEPTH + LAYER_DEPTH * (layer - 1));
	}

	/** Every other layer leans the opposite way, so that two guns cross instead of covering each other. */
	public static Vector3f rotation(int layer) {
		return new Vector3f(-180.0F, 0.0F, layer % 2 == 1 ? 120.0F : 60.0F);
	}

	public static List<ItemStack> withoutGuns(List<ItemStack> tools) {
		return LOADED ? tools.stream().filter(tool -> !Backpack.isGun(tool)).toList() : tools;
	}

	/** Expects the pose of the wearer's body. */
	public static void submitToolGuns(ItemStack backpack, PoseStack poseStack, SubmitNodeCollector collector, int light) {
		if (LOADED && collector != null) {
			Backpack.submitToolGuns(backpack, poseStack, collector, light);
		}
	}

	/** Separate class so that the other mods' classes are only loaded when both are installed. */
	private static final class Backpack {
		static boolean isGun(ItemStack stack) {
			return IGun.getIGunOrNull(stack) != null;
		}

		static int hotbarLayer(Player player) {
			if (!AttachmentUtils.isWearingBackpack(player)) {
				return 0;
			}
			ItemStack backpack = AttachmentUtils.getWearingBackpack(player);
			return backpack.getOrDefault(ModDataComponents.IS_VISIBLE, true) ? toolGuns(backpack).size() + 1 : 0;
		}

		private static List<ItemStack> toolGuns(ItemStack backpack) {
			ItemContainerContents tools = backpack.get(ModDataComponents.TOOLS_CONTAINER);
			if (tools == null || !TravelersBackpackConfig.CLIENT.renderTools.get()) {
				return List.of();
			}
			return tools.nonEmptyItemCopyStream().filter(Backpack::isGun).limit(MAX_TOOL_GUNS).toList();
		}

		static void submitToolGuns(ItemStack backpack, PoseStack poseStack, SubmitNodeCollector collector, int light) {
			int layer = 0;
			for (ItemStack gun : toolGuns(backpack)) {
				layer++;
				Vector3f position = position(layer);
				Vector3f rotation = rotation(layer);
				Quaternionf quaternion = new Quaternionf();
				MathUtil.toQuaternion((float) Math.toRadians(rotation.x), (float) Math.toRadians(rotation.y),
						(float) Math.toRadians(rotation.z), quaternion);

				// Same steps as TaCZ's HumanoidOffhandRender.renderGunItem.
				poseStack.pushPose();
				poseStack.translate(-position.x / 16.0F, 1.5F - position.y / 16.0F, position.z / 16.0F);
				poseStack.scale(-SCALE, -SCALE, SCALE);
				poseStack.rotate(quaternion);
				ItemStackRenderState state = new ItemStackRenderState();
				Minecraft.getInstance().getItemModelResolver()
						.updateForTopItem(state, gun, ItemDisplayContext.FIXED, null, null, 0);
				state.submit(poseStack, collector, light, OverlayTexture.NO_OVERLAY, 0);
				poseStack.popPose();
			}
		}
	}
}
