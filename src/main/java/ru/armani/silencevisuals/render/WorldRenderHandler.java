package ru.armani.silencevisuals.render;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import ru.armani.silencevisuals.module.ModuleManager;
import ru.armani.silencevisuals.utils.ItemHighlighter;
import ru.armani.silencevisuals.utils.Predictions;
import ru.armani.silencevisuals.utils.RenderUtils;
import ru.armani.silencevisuals.visual.BodyGlow;
import ru.armani.silencevisuals.visual.HitRange;
import ru.armani.silencevisuals.visual.HitboxCustomizer;
import ru.armani.silencevisuals.visual.TargetEsp;
import ru.armani.silencevisuals.utils.CombatTracker;

import java.util.List;

/** Draws every world-space visual in a single pass so the buffers are flushed only once. */
public final class WorldRenderHandler {
	private WorldRenderHandler() {
	}

	public static void register() {
		WorldRenderEvents.AFTER_ENTITIES.register(WorldRenderHandler::render);
	}

	private static void render(WorldRenderContext context) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.player == null || mc.world == null) {
			return;
		}
		MatrixStack matrices = context.matrixStack();
		VertexConsumerProvider consumers = context.consumers();
		if (matrices == null || consumers == null) {
			return;
		}
		float tickDelta = context.tickCounter().getTickDelta(false);
		Vec3d camera = context.camera().getPos();
		ModuleManager modules = ModuleManager.get();

		matrices.push();
		matrices.translate(-camera.x, -camera.y, -camera.z);

		renderHitboxes(modules, mc, matrices, consumers, tickDelta, camera);
		renderGlow(modules, mc, matrices, consumers, tickDelta, camera);
		renderTargetEsp(modules, matrices, consumers, tickDelta, camera);
		renderHitRange(modules, mc, matrices, consumers, tickDelta);
		renderItemHighlighter(modules, matrices, consumers, tickDelta, camera);
		renderPredictions(modules, matrices, consumers);

		matrices.pop();
	}

	private static void renderHitboxes(ModuleManager modules, MinecraftClient mc, MatrixStack matrices,
			VertexConsumerProvider consumers, float tickDelta, Vec3d camera) {
		HitboxCustomizer hitboxes = modules.get(HitboxCustomizer.class);
		if (hitboxes == null || !hitboxes.isEnabled()) {
			return;
		}
		double rangeSq = hitboxes.getRange() * hitboxes.getRange();
		for (Entity entity : mc.world.getEntities()) {
			if (entity == mc.player || entity.squaredDistanceTo(mc.player) > rangeSq) {
				continue;
			}
			if (!isSelected(entity, hitboxes.showPlayers(), hitboxes.showMobs(), hitboxes.showItems())) {
				continue;
			}
			Box box = RenderUtils.entityBox(entity, tickDelta, Vec3d.ZERO, hitboxes.getExpand());
			if (hitboxes.isFilled()) {
				RenderUtils.drawFilledBox(matrices, consumers, box, hitboxes.getColor());
			}
			RenderUtils.drawBox(matrices, consumers, box, hitboxes.getColor());
		}
	}

	private static void renderGlow(ModuleManager modules, MinecraftClient mc, MatrixStack matrices,
			VertexConsumerProvider consumers, float tickDelta, Vec3d camera) {
		BodyGlow glow = modules.get(BodyGlow.class);
		if (glow == null || !glow.isEnabled()) {
			return;
		}
		double rangeSq = glow.getRange() * glow.getRange();
		for (Entity entity : mc.world.getEntities()) {
			if (!(entity instanceof LivingEntity living) || living.squaredDistanceTo(mc.player) > rangeSq) {
				continue;
			}
			if (living == mc.player && !glow.showSelf()) {
				continue;
			}
			if (!isSelected(living, glow.showPlayers(), glow.showMobs(), false) && living != mc.player) {
				continue;
			}
			Box box = RenderUtils.entityBox(living, tickDelta, Vec3d.ZERO, 0.05);
			RenderUtils.drawFilledBox(matrices, consumers, box, glow.getColor());
		}
	}

	private static void renderTargetEsp(ModuleManager modules, MatrixStack matrices, VertexConsumerProvider consumers,
			float tickDelta, Vec3d camera) {
		TargetEsp esp = modules.get(TargetEsp.class);
		if (esp == null || !esp.isEnabled()) {
			return;
		}
		Entity target = CombatTracker.getTarget();
		if (target == null) {
			return;
		}
		Vec3d position = RenderUtils.interpolate(target, tickDelta);
		if (esp.drawCircle()) {
			RenderUtils.drawCircle(matrices, consumers, position, esp.getRadius(), 48, esp.getColor(), 2.0f);
		}
		if (esp.drawBox()) {
			RenderUtils.drawBox(matrices, consumers, RenderUtils.entityBox(target, tickDelta, Vec3d.ZERO, 0.05),
					esp.getColor());
		}
	}

	private static void renderHitRange(ModuleManager modules, MinecraftClient mc, MatrixStack matrices,
			VertexConsumerProvider consumers, float tickDelta) {
		HitRange range = modules.get(HitRange.class);
		if (range == null || !range.isEnabled()) {
			return;
		}
		Vec3d position = RenderUtils.interpolate(mc.player, tickDelta);
		if (!range.followFeet()) {
			position = position.add(0.0, mc.player.getStandingEyeHeight() / 2.0, 0.0);
		}
		RenderUtils.drawCircle(matrices, consumers, position, range.getRange(), 64, range.getColor(), range.getLineWidth());
	}

	private static void renderItemHighlighter(ModuleManager modules, MatrixStack matrices,
			VertexConsumerProvider consumers, float tickDelta, Vec3d camera) {
		ItemHighlighter highlighter = modules.get(ItemHighlighter.class);
		if (highlighter == null || !highlighter.isEnabled()) {
			return;
		}
		for (ItemEntity item : highlighter.collect()) {
			RenderUtils.drawBox(matrices, consumers, RenderUtils.entityBox(item, tickDelta, Vec3d.ZERO, 0.1),
					highlighter.getColor());
		}
	}

	private static void renderPredictions(ModuleManager modules, MatrixStack matrices,
			VertexConsumerProvider consumers) {
		Predictions predictions = modules.get(Predictions.class);
		if (predictions == null || !predictions.isEnabled() || !predictions.shouldRender()) {
			return;
		}
		List<Vec3d> path = predictions.simulate();
		for (Vec3d point : path) {
			Box box = new Box(point.x - 0.03, point.y - 0.03, point.z - 0.03, point.x + 0.03, point.y + 0.03,
					point.z + 0.03);
			RenderUtils.drawFilledBox(matrices, consumers, box, predictions.getColor());
		}
	}

	private static boolean isSelected(Entity entity, boolean players, boolean mobs, boolean items) {
		if (entity instanceof PlayerEntity) {
			return players;
		}
		if (entity instanceof MobEntity) {
			return mobs;
		}
		return items && entity instanceof ItemEntity;
	}
}
