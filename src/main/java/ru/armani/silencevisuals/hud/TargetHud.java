package ru.armani.silencevisuals.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import ru.armani.silencevisuals.module.HudModule;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.ColorSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;
import ru.armani.silencevisuals.utils.ColorUtils;
import ru.armani.silencevisuals.utils.CombatTracker;
import ru.armani.silencevisuals.utils.MathUtils;
import ru.armani.silencevisuals.utils.RenderUtils;

public class TargetHud extends HudModule {
	private static final int WIDTH = 122;
	private static final int HEIGHT = 42;

	private final BooleanSetting showArmor = add(new BooleanSetting("Armor", true));
	private final BooleanSetting showDistance = add(new BooleanSetting("Distance", true));
	private final BooleanSetting animate = add(new BooleanSetting("Smooth Health", true));
	private final NumberSetting fadeSpeed = add(new NumberSetting("Fade Speed", 10.0, 2.0, 30.0, 0.5));
	private final ColorSetting color = add(new ColorSetting("Color", ColorUtils.ACCENT));

	private float healthAnimation;
	private float visibility;
	private long lastFrame = System.currentTimeMillis();

	public TargetHud() {
		super("Target HUD", "Здоровье, броня и ник текущей цели", 0.6, 0.35);
	}

	@Override
	public void render(DrawContext context, int x, int y, float tickDelta) {
		long now = System.currentTimeMillis();
		float delta = Math.min((now - lastFrame) / 1000.0f, 0.1f);
		lastFrame = now;

		LivingEntity target = CombatTracker.getTarget();
		visibility = MathUtils.approach(visibility, target == null ? 0.0f : 1.0f, fadeSpeed.getFloat(), delta);
		if (visibility < 0.02f || target == null) {
			return;
		}

		float healthFraction = Math.min(1.0f, target.getHealth() / Math.max(1.0f, target.getMaxHealth()));
		healthAnimation = animate.get()
				? MathUtils.approach(healthAnimation, healthFraction, 8.0f, delta)
				: healthFraction;

		float fade = MathUtils.easeOutCubic(visibility);
		int accent = ColorUtils.fade(color.get(), fade);
		int panel = ColorUtils.fade(ColorUtils.PANEL, fade);

		RenderUtils.panel(context, x, y, WIDTH, HEIGHT, panel, ColorUtils.withAlpha(accent, (int) (140 * fade)));
		RenderUtils.brackets(context, x, y, WIDTH, HEIGHT, 6, accent);

		String name = target.getName().getString();
		if (RenderUtils.textWidth(name) > 70) {
			name = RenderUtils.font().trimToWidth(name, 66) + "..";
		}
		context.drawText(RenderUtils.font(), name, x + 26, y + 6, ColorUtils.fade(ColorUtils.TEXT, fade), false);

		String health = String.format("%.1f", target.getHealth());
		context.drawText(RenderUtils.font(), health + " HP", x + WIDTH - 8 - RenderUtils.textWidth(health + " HP"),
				y + 6, ColorUtils.fade(ColorUtils.health(healthFraction), fade), false);

		RenderUtils.bar(context, x + 26, y + 18, WIDTH - 34, 4, healthAnimation,
				ColorUtils.fade(0xFF151814, fade), ColorUtils.fade(ColorUtils.health(healthFraction), fade));

		int infoY = y + 26;
		if (showArmor.get()) {
			int iconX = x + 26;
			for (EquipmentSlot slot : new EquipmentSlot[] { EquipmentSlot.HEAD, EquipmentSlot.CHEST,
					EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND }) {
				ItemStack stack = target.getEquippedStack(slot);
				if (stack.isEmpty()) {
					continue;
				}
				context.getMatrices().push();
				context.getMatrices().translate(iconX, infoY, 0);
				context.getMatrices().scale(0.6f, 0.6f, 1.0f);
				context.drawItem(stack, 0, 0);
				context.getMatrices().pop();
				iconX += 11;
			}
		}
		if (showDistance.get() && mc.player != null) {
			String distance = String.format("%.1fm", mc.player.distanceTo(target));
			context.drawText(RenderUtils.font(), distance, x + WIDTH - 8 - RenderUtils.textWidth(distance), infoY + 2,
					ColorUtils.fade(ColorUtils.TEXT_DIM, fade), false);
		}

		// Head icon placeholder frame on the left side of the panel.
		context.fill(x + 6, y + 6, x + 22, y + 22, ColorUtils.fade(0xFF151814, fade));
		context.drawBorder(x + 6, y + 6, 16, 16, ColorUtils.withAlpha(accent, (int) (180 * fade)));
		String initial = target instanceof PlayerEntity ? name.substring(0, 1).toUpperCase() : "E";
		RenderUtils.textCentered(context, initial, x + 14, y + 10, accent);
	}
}
