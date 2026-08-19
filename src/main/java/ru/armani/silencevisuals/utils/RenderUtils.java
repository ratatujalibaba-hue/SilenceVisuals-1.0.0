package ru.armani.silencevisuals.utils;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** 2D and 3D drawing helpers shared by the click gui, the hud and the world visuals. */
public final class RenderUtils {
	private RenderUtils() {
	}

	public static MinecraftClient mc() {
		return MinecraftClient.getInstance();
	}

	public static TextRenderer font() {
		return mc().textRenderer;
	}

	public static int textWidth(String text) {
		return font().getWidth(text);
	}

	public static void text(DrawContext context, String text, int x, int y, int color) {
		context.drawText(font(), text, x, y, color, false);
	}

	public static void textShadow(DrawContext context, String text, int x, int y, int color) {
		context.drawText(font(), text, x, y, color, true);
	}

	public static void textCentered(DrawContext context, String text, int centerX, int y, int color) {
		context.drawText(font(), text, centerX - textWidth(text) / 2, y, color, false);
	}

	public static void rect(DrawContext context, int x, int y, int width, int height, int color) {
		context.fill(x, y, x + width, y + height, color);
	}

	public static void outline(DrawContext context, int x, int y, int width, int height, int color) {
		context.drawBorder(x, y, width, height, color);
	}

	/** Panel with a thin lime outline and a slightly lighter inner edge. */
	public static void panel(DrawContext context, int x, int y, int width, int height, int background, int border) {
		context.fill(x, y, x + width, y + height, background);
		context.drawBorder(x, y, width, height, border);
	}

	/** Panel using the default SilenceFreaks palette. */
	public static void panel(DrawContext context, int x, int y, int width, int height) {
		panel(context, x, y, width, height, ColorUtils.PANEL, ColorUtils.ACCENT);
	}

	/** Corner brackets in the SilenceFreaks HUD style. */
	public static void brackets(DrawContext context, int x, int y, int width, int height, int length, int color) {
		context.fill(x, y, x + length, y + 1, color);
		context.fill(x, y, x + 1, y + length, color);
		context.fill(x + width - length, y, x + width, y + 1, color);
		context.fill(x + width - 1, y, x + width, y + length, color);
		context.fill(x, y + height - 1, x + length, y + height, color);
		context.fill(x, y + height - length, x + 1, y + height, color);
		context.fill(x + width - length, y + height - 1, x + width, y + height, color);
		context.fill(x + width - 1, y + height - length, x + width, y + height, color);
	}

	/**
	 * Draws the translucent background grid of the menu.
	 *
	 * @param cell size of a single grid cell in gui pixels
	 */
	public static void drawGrid(DrawContext context, int x, int y, int width, int height, int cell, int color) {
		if (cell <= 0) {
			return;
		}
		for (int gx = x; gx <= x + width; gx += cell) {
			context.fill(gx, y, gx + 1, y + height, color);
		}
		for (int gy = y; gy <= y + height; gy += cell) {
			context.fill(x, gy, x + width, gy + 1, color);
		}
	}

	/**
	 * Draws an oscilloscope style sine line.
	 *
	 * @param amplitude peak height of the wave in gui pixels
	 * @param frequency waves per 100 gui pixels
	 * @param phase     animation phase, usually derived from the system clock
	 */
	public static void drawPulse(DrawContext context, int x, int y, int width, float amplitude, float frequency,
			float phase, int color) {
		int previous = Integer.MIN_VALUE;
		for (int i = 0; i <= width; i++) {
			double angle = (i / 100.0) * frequency * Math.PI * 2.0 + phase;
			// Envelope keeps the wave calm and spikes it periodically, like a heartbeat monitor.
			double envelope = 0.35 + 0.65 * Math.pow(Math.max(0.0, Math.sin(angle * 0.25 + phase * 0.5)), 4);
			int current = y - (int) Math.round(Math.sin(angle) * amplitude * envelope);
			if (previous == Integer.MIN_VALUE) {
				previous = current;
			}
			int top = Math.min(previous, current);
			int bottom = Math.max(previous, current);
			context.fill(x + i, top, x + i + 1, bottom + 1, color);
			previous = current;
		}
	}

	/** Horizontal lime gradient separator. */
	public static void separator(DrawContext context, int x, int y, int width, int color) {
		context.fillGradient(x, y, x + width, y + 1, ColorUtils.withAlpha(color, 0), color);
		context.fillGradient(x + width, y, x + width * 2, y + 1, color, ColorUtils.withAlpha(color, 0));
	}

	/** Progress/slider bar with a lime fill. */
	public static void bar(DrawContext context, int x, int y, int width, int height, float fraction, int background,
			int fill) {
		context.fill(x, y, x + width, y + height, background);
		int filled = Math.round(width * MathHelper.clamp(fraction, 0.0f, 1.0f));
		if (filled > 0) {
			context.fillGradient(x, y, x + filled, y + height, ColorUtils.limeGradient(0.2f), fill);
		}
	}

	public static void drawBox(MatrixStack matrices, VertexConsumerProvider consumers, Box box, int color) {
		VertexConsumer consumer = consumers.getBuffer(RenderLayer.getLines());
		VertexRendering.drawBox(matrices, consumer, box, ColorUtils.getRed(color) / 255.0f,
				ColorUtils.getGreen(color) / 255.0f, ColorUtils.getBlue(color) / 255.0f,
				ColorUtils.getAlpha(color) / 255.0f);
	}

	public static void drawFilledBox(MatrixStack matrices, VertexConsumerProvider consumers, Box box, int color) {
		VertexConsumer consumer = consumers.getBuffer(RenderLayer.getDebugFilledBox());
		VertexRendering.drawFilledBox(matrices, consumer, box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ,
				ColorUtils.getRed(color) / 255.0f, ColorUtils.getGreen(color) / 255.0f,
				ColorUtils.getBlue(color) / 255.0f, ColorUtils.getAlpha(color) / 255.0f);
	}

	/** Horizontal circle used by hit range, target esp and jump circles. */
	public static void drawCircle(MatrixStack matrices, VertexConsumerProvider consumers, Vec3d center, double radius,
			int segments, int color, float lineWidth) {
		VertexConsumer consumer = consumers.getBuffer(RenderLayer.getDebugLineStrip(lineWidth));
		Matrix4f matrix = matrices.peek().getPositionMatrix();
		float r = ColorUtils.getRed(color) / 255.0f;
		float g = ColorUtils.getGreen(color) / 255.0f;
		float b = ColorUtils.getBlue(color) / 255.0f;
		float a = ColorUtils.getAlpha(color) / 255.0f;
		for (int i = 0; i <= segments; i++) {
			double angle = (Math.PI * 2.0 * i) / segments;
			float px = (float) (center.x + Math.cos(angle) * radius);
			float pz = (float) (center.z + Math.sin(angle) * radius);
			consumer.vertex(matrix, px, (float) center.y, pz).color(r, g, b, a);
		}
	}

	/** Interpolated entity position for smooth world rendering. */
	public static Vec3d interpolate(Entity entity, float tickDelta) {
		return new Vec3d(
				MathHelper.lerp(tickDelta, entity.lastRenderX, entity.getX()),
				MathHelper.lerp(tickDelta, entity.lastRenderY, entity.getY()),
				MathHelper.lerp(tickDelta, entity.lastRenderZ, entity.getZ()));
	}

	/** Entity bounding box translated into camera space. */
	public static Box entityBox(Entity entity, float tickDelta, Vec3d cameraPos, double inflate) {
		Vec3d pos = interpolate(entity, tickDelta);
		Box box = entity.getBoundingBox().offset(pos.subtract(entity.getPos()));
		return box.expand(inflate).offset(cameraPos.multiply(-1.0));
	}
}
