package ru.armani.silencevisuals.utils;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

/** Keeps track of the entity the local player is currently fighting. */
public final class CombatTracker {
	private static final long TARGET_TIMEOUT_MS = 4000L;

	private static LivingEntity target;
	private static long lastAttackTime;
	private static long lastHurtTime;

	private CombatTracker() {
	}

	public static void onAttack(Entity entity) {
		if (entity instanceof LivingEntity living) {
			target = living;
			lastAttackTime = System.currentTimeMillis();
		}
	}

	public static void onLocalPlayerHurt() {
		lastHurtTime = System.currentTimeMillis();
	}

	public static long getLastAttackTime() {
		return lastAttackTime;
	}

	public static long getLastHurtTime() {
		return lastHurtTime;
	}

	/** Attack target, or the entity currently under the crosshair as a fallback. */
	public static LivingEntity getTarget() {
		if (target != null && (!target.isAlive() || target.isRemoved()
				|| System.currentTimeMillis() - lastAttackTime > TARGET_TIMEOUT_MS)) {
			target = null;
		}
		if (target != null) {
			return target;
		}
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.crosshairTarget instanceof net.minecraft.util.hit.EntityHitResult hit
				&& hit.getEntity() instanceof LivingEntity living) {
			return living;
		}
		return null;
	}

	public static void clear() {
		target = null;
	}
}
