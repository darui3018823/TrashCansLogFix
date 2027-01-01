package com.daruks.trashcanslogfix.client;

import com.daruks.trashcanslogfix.DroppedMagazine;
import com.tacz.guns.api.client.animation.AnimationChannelContent;
import com.tacz.guns.api.client.animation.ObjectAnimation;
import com.tacz.guns.api.client.animation.ObjectAnimationChannel;
import java.util.Arrays;
import java.util.List;
import net.minecraft.world.item.ItemStack;

/** The gun whose reload animation is being started with its magazine already out. */
public final class ResumedReload {
	private static final String OLD_MAGAZINE = "additional_magazine";
	private static final float FAR_AWAY = 1000;
	private static ItemStack gun;

	private ResumedReload() {
	}

	public static void begin(ItemStack stack) {
		gun = DroppedMagazine.isDropped(stack) ? stack : null;
	}

	public static void end() {
		gun = null;
	}

	/** Where to start the animation, in nanoseconds. */
	public static long startNs(ObjectAnimation animation, long original) {
		if (gun == null) {
			return original;
		}
		DroppedMagazine.Timing timing = DroppedMagazine.timing(gun, animation.name);
		if (timing == null) {
			return original;
		}
		hideOldMagazine(animation);
		return timing.resumeMs() * 1_000_000L;
	}

	/** The old magazine is gone, so the hand must not still be holding it. */
	private static void hideOldMagazine(ObjectAnimation animation) {
		List<ObjectAnimationChannel> channels = animation.getChannels().get(OLD_MAGAZINE);
		if (channels == null) {
			return;
		}
		boolean scaled = channels.stream().anyMatch(channel -> channel.type == ObjectAnimationChannel.ChannelType.SCALE);
		for (ObjectAnimationChannel channel : channels) {
			// Some animations never scale the old magazine: move it out of sight instead.
			if (scaled && channel.type == ObjectAnimationChannel.ChannelType.SCALE) {
				fill(channel, 0);
			} else if (!scaled && channel.type == ObjectAnimationChannel.ChannelType.TRANSLATION) {
				fill(channel, FAR_AWAY);
			}
		}
	}

	private static void fill(ObjectAnimationChannel channel, float number) {
		// The content is shared with the other runs of this animation: change a copy.
		channel.content = new AnimationChannelContent(channel.content);
		for (float[] value : channel.content.values) {
			Arrays.fill(value, number);
		}
		channel.interpolator = channel.interpolator.clone();
		channel.interpolator.compile(channel.content);
	}
}
