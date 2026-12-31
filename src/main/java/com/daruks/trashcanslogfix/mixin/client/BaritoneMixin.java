package com.daruks.trashcanslogfix.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * Baritone never stops its cache threads, so the game cannot exit on its own and Minecraft's shutdown watchdog kills
 * it with a crash report 15 seconds later. Daemon threads do not keep the game alive.
 */
@Pseudo
@Mixin(targets = "baritone.Baritone")
public abstract class BaritoneMixin {
	@ModifyExpressionValue(
			method = "<clinit>",
			at = @At(value = "NEW", target = "java/util/concurrent/ThreadPoolExecutor"),
			require = 0
	)
	private static ThreadPoolExecutor trashcanslogfix$useDaemonThreads(ThreadPoolExecutor executor) {
		ThreadFactory threads = Executors.defaultThreadFactory();
		executor.setThreadFactory(task -> {
			Thread thread = threads.newThread(task);
			thread.setDaemon(true);
			return thread;
		});
		return executor;
	}
}
