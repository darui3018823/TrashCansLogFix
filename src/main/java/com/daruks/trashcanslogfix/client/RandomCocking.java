package com.daruks.trashcanslogfix.client;

import com.google.gson.JsonParseException;
import com.tacz.guns.api.client.animation.AnimationChannelContent;
import com.tacz.guns.api.client.animation.Animations;
import com.tacz.guns.api.client.animation.ObjectAnimation;
import com.tacz.guns.api.client.animation.ObjectAnimationChannel;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.resource.ClientAssetsManager;
import com.tacz.guns.client.resource.pojo.animation.bedrock.BedrockAnimationFile;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.IntSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Picks how the AK-47 is charged at the end of an empty reload. Only the hands change, never the timing. */
public final class RandomCocking {
	private static final Logger LOGGER = LoggerFactory.getLogger("trashcanslogfix");
	private static final Identifier AK47 = Identifier.fromNamespaceAndPath("tacz", "ak47");
	private static final String FILE = "/assets/trashcanslogfix/cocking/ak47.json";
	private static final String LEFT_HAND = "lefthand";
	private static final String RIGHT_HAND = "righthand";
	/** Time for the left hand to go from the magazine to its first own keyframe. */
	private static final float LEAD_IN_S = 0.3F;
	private static IntSupplier roll = () -> ThreadLocalRandom.current().nextInt(4);
	private static Map<String, ObjectAnimation> motions;

	private RandomCocking() {
	}

	/** Half of the reloads keep the original right hand; the rest use the left, from below or from above. */
	private static String variant() {
		return switch (roll.getAsInt()) {
			case 0 -> ".under";
			case 1 -> ".over";
			default -> null;
		};
	}

	/** The animation must be a fresh copy made for one run. */
	public static void apply(ObjectAnimation animation) {
		if (!animation.name.startsWith("reload_empty") || !holdsAk47()) {
			return;
		}
		String variant = variant();
		if (variant == null) {
			return;
		}
		ObjectAnimation motion = motions().get(animation.name + variant);
		if (motion == null) {
			return;
		}
		for (ObjectAnimationChannel own : motion.getChannels().getOrDefault(LEFT_HAND, List.of())) {
			float[] times = own.content.keyframeTimeS;
			float from = times[0] - LEAD_IN_S;
			float to = times[times.length - 1];
			// The left hand leaves the magazine for the charging handle; the right hand stays on the grip.
			splice(animation, LEFT_HAND, own.type, from, to, own.content);
			splice(animation, RIGHT_HAND, own.type, from, to, null);
		}
	}

	/** Replaces the keyframes between two times, on a copy: the content is shared between runs. */
	private static void splice(ObjectAnimation animation, String node, ObjectAnimationChannel.ChannelType type,
			float from, float to, AnimationChannelContent own) {
		for (ObjectAnimationChannel channel : animation.getChannels().getOrDefault(node, List.of())) {
			if (channel.type != type) {
				continue;
			}
			AnimationChannelContent old = channel.content;
			List<Float> times = new ArrayList<>();
			List<float[]> values = new ArrayList<>();
			List<AnimationChannelContent.LerpMode> modes = new ArrayList<>();
			boolean added = own == null;
			for (int i = 0; i < old.keyframeTimeS.length; i++) {
				float time = old.keyframeTimeS[i];
				if (time > from && !added) {
					for (int k = 0; k < own.keyframeTimeS.length; k++) {
						times.add(own.keyframeTimeS[k]);
						values.add(own.values[k]);
						modes.add(own.lerpModes[k]);
					}
					added = true;
				}
				if (time <= from || time > to) {
					times.add(time);
					values.add(old.values[i]);
					modes.add(old.lerpModes[i]);
				}
			}
			AnimationChannelContent content = new AnimationChannelContent(old);
			content.keyframeTimeS = new float[times.size()];
			for (int i = 0; i < times.size(); i++) {
				content.keyframeTimeS[i] = times.get(i);
			}
			content.values = values.toArray(float[][]::new);
			content.lerpModes = modes.toArray(AnimationChannelContent.LerpMode[]::new);
			channel.content = content;
			channel.interpolator = channel.interpolator.clone();
			channel.interpolator.compile(content);
		}
	}

	private static boolean holdsAk47() {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null) {
			return false;
		}
		ItemStack stack = player.getMainHandItem();
		return stack.getItem() instanceof IGun gun && AK47.equals(gun.getGunId(stack));
	}

	private static Map<String, ObjectAnimation> motions() {
		if (motions == null) {
			motions = new HashMap<>();
			try (InputStream in = RandomCocking.class.getResourceAsStream(FILE)) {
				if (in == null) {
					throw new IOException("missing " + FILE);
				}
				BedrockAnimationFile file = ClientAssetsManager.GSON.fromJson(
					new InputStreamReader(in, StandardCharsets.UTF_8), BedrockAnimationFile.class);
				for (ObjectAnimation motion : Animations.createAnimationFromBedrock(file)) {
					motions.put(motion.name, motion);
				}
			} catch (IOException | JsonParseException e) {
				LOGGER.warn("Could not read the AK-47 charging motions; using the original one", e);
			}
		}
		return motions;
	}
}
