package ru.armani.silencevisuals.utils;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.ColorSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;
import ru.armani.silencevisuals.utils.RenderUtils;

/**
 * Visual aim assistance: shows how far the crosshair is off the closest target and
 * in which direction it has to move. Purely informational, it never moves the camera.
 */
public class AimHelper extends Module {
	private final NumberSetting range = add(new NumberSetting("Range", 4.5, 1.0, 12.0, 0.5));
	private final NumberSetting fov = add(new NumberSetting("FOV", 90.0, 10.0, 180.0, 5.0));
	private final ColorSetting color = add(new ColorSetting("Color", ru.armani.silencevisuals.utils.ColorUtils.ACCENT));

	public AimHelper() {
		super("Aim Helper", "Визуальный помощник наведения на цель", Category.UTILITIES);
	}

	public void render(DrawContext context, int screenWidth, int screenHeight) {
		if (!inGame()) {
			return;
		}
		LivingEntity best = null;
		double bestAngle = fov.get();
		for (var entity : world().getEntities()) {
			if (!(entity instanceof LivingEntity living) || living == player() || !living.isAlive()) {
				continue;
			}
			if (living.distanceTo(player()) > range.get()) {
				continue;
			}
			double angle = angleTo(living);
			if (angle < bestAngle) {
				bestAngle = angle;
				best = living;
			}
		}
		if (best == null) {
			return;
		}

		int centerX = screenWidth / 2;
		int centerY = screenHeight / 2;
		double yawDelta = MathHelper.wrapDegrees(yawTo(best) - player().getYaw());
		int offset = (int) MathHelper.clamp(yawDelta * 2.0, -40.0, 40.0);
		int tint = color.get();
		context.fill(centerX + offset - 1, centerY - 14, centerX + offset + 1, centerY - 8, tint);
		RenderUtils.textCentered(context, String.format("%.1f°", bestAngle), centerX, centerY - 26, tint);
	}

	private double yawTo(LivingEntity target) {
		Vec3d delta = target.getPos().subtract(player().getEyePos());
		return Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0;
	}

	private double angleTo(LivingEntity target) {
		return Math.abs(MathHelper.wrapDegrees(yawTo(target) - player().getYaw()));
	}
}
