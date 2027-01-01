package com.daruks.trashcanslogfix.client;

import com.daruks.trashcanslogfix.DroppedMagazine;
import com.tacz.guns.api.client.animation.AnimationChannelContent;
import com.tacz.guns.api.client.animation.ObjectAnimation;
import com.tacz.guns.api.client.animation.ObjectAnimationChannel;
import com.tacz.guns.api.item.IGun;
import java.util.Arrays;
import java.util.List;
import net.minecraft.world.item.ItemStack;

/** The gun whose reload animation is being started with its magazine already out. */
public final class ResumedReload {
	private static final String OLD_MAGAZINE = "additional_magazine";
	/** This one animation puts the new magazine on the bone that otherwise holds the old one. */
	private static final String SWAPPED_GUN = "tacz:glock_17";
	private static final String SWAPPED_ANIMATION = "reload_tactical_xmag";
	private static final String SWAPPED_OLD_MAGAZINE = "mag_and_bullet";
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
		boolean swapped = SWAPPED_ANIMATION.equals(animation.name)
			&& gun.getItem() instanceof IGun item && SWAPPED_GUN.equals(item.getGunId(gun).toString());
		List<ObjectAnimationChannel> channels = animation.getChannels().get(swapped ? SWAPPED_OLD_MAGAZINE : OLD_MAGAZINE);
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
