package ru.armani.silencevisuals.visual;

import net.minecraft.util.math.Vec3d;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.ColorSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;
import ru.armani.silencevisuals.utils.ColorUtils;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Expanding rings spawned on the ground whenever the player jumps. */
public class JumpCircles extends Module {
	private final NumberSetting lifetime = add(new NumberSetting("Lifetime", 0.8, 0.2, 3.0, 0.1));
	private final NumberSetting maxRadius = add(new NumberSetting("Max Radius", 1.4, 0.3, 5.0, 0.1));
	private final NumberSetting lineWidth = add(new NumberSetting("Line Width", 2.0, 1.0, 6.0, 0.5));
	private final ColorSetting color = add(new ColorSetting("Color", ColorUtils.ACCENT));

	private final List<Ring> rings = new ArrayList<>();
	private boolean wasOnGround = true;

	public JumpCircles() {
		super("Jump Circles", "Круги на земле при прыжке", Category.VISUALS);
	}

	@Override
	public void onDisable() {
		rings.clear();
	}

	@Override
	public void onTick() {
		if (!inGame()) {
			return;
		}
		boolean onGround = player().isOnGround();
		if (wasOnGround && !onGround) {
			rings.add(new Ring(player().getPos()));
		}
		wasOnGround = onGround;
	}

	public List<Ring> getRings() {
		Iterator<Ring> iterator = rings.iterator();
		while (iterator.hasNext()) {
			if (iterator.next().progress(lifetime.get()) >= 1.0f) {
				iterator.remove();
			}
		}
		return rings;
	}

	public double getMaxRadius() {
		return maxRadius.get();
	}

	public double getLifetime() {
		return lifetime.get();
	}

	public float getLineWidth() {
		return lineWidth.getFloat();
	}

	public int getColor() {
		return color.get();
	}

	public static final class Ring {
		private final Vec3d position;
		private final long created = System.currentTimeMillis();

		private Ring(Vec3d position) {
			this.position = position;
		}

		public Vec3d getPosition() {
			return position;
		}

		public float progress(double lifetimeSeconds) {
			return (float) Math.min(1.0, (System.currentTimeMillis() - created) / (lifetimeSeconds * 1000.0));
		}
	}
}
