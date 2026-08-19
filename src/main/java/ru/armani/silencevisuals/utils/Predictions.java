package ru.armani.silencevisuals.utils;

import net.minecraft.item.Items;
import net.minecraft.util.math.Vec3d;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.ColorSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

import java.util.ArrayList;
import java.util.List;

/** Simulated flight path for pearls, arrows and the fishing rod. */
public class Predictions extends Module {
	private final NumberSetting steps = add(new NumberSetting("Steps", 80.0, 10.0, 300.0, 5.0));
	private final NumberSetting gravity = add(new NumberSetting("Gravity", 0.03, 0.01, 0.12, 0.005));
	private final NumberSetting drag = add(new NumberSetting("Drag", 0.99, 0.9, 1.0, 0.005));
	private final NumberSetting velocity = add(new NumberSetting("Velocity", 1.5, 0.5, 3.0, 0.05));
	private final ColorSetting color = add(new ColorSetting("Color", ColorUtils.ACCENT));

	public Predictions() {
		super("Predictions", "Траектории стрел, удочки и жемчуга", Category.UTILITIES);
	}

	public boolean shouldRender() {
		if (!inGame()) {
			return false;
		}
		var stack = player().getMainHandStack();
		return stack.isOf(Items.ENDER_PEARL) || stack.isOf(Items.BOW) || stack.isOf(Items.CROSSBOW)
				|| stack.isOf(Items.FISHING_ROD) || stack.isOf(Items.SPLASH_POTION) || stack.isOf(Items.SNOWBALL);
	}

	/** Simulated points in world space. */
	public List<Vec3d> simulate() {
		List<Vec3d> path = new ArrayList<>();
		if (!inGame()) {
			return path;
		}
		Vec3d position = player().getEyePos();
		Vec3d motion = player().getRotationVec(1.0f).multiply(velocity.get()).add(player().getVelocity());
		for (int i = 0; i < steps.getInt(); i++) {
			position = position.add(motion);
			motion = motion.multiply(drag.get()).subtract(0.0, gravity.get(), 0.0);
			path.add(position);
			if (!world().getBlockState(net.minecraft.util.math.BlockPos.ofFloored(position)).isAir()) {
				break;
			}
		}
		return path;
	}

	public int getColor() {
		return color.get();
	}
}
