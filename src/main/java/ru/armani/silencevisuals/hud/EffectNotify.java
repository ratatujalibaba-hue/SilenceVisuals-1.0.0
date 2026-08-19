package ru.armani.silencevisuals.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.entity.effect.StatusEffect;
import ru.armani.silencevisuals.module.HudModule;
import ru.armani.silencevisuals.module.setting.ColorSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;
import ru.armani.silencevisuals.utils.ColorUtils;
import ru.armani.silencevisuals.utils.MathUtils;
import ru.armani.silencevisuals.utils.RenderUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/** Sci-Fi toast notifications when a potion effect is gained or lost. */
public class EffectNotify extends HudModule {
	private final NumberSetting duration = add(new NumberSetting("Duration", 3.0, 1.0, 10.0, 0.5));
	private final ColorSetting color = add(new ColorSetting("Color", ColorUtils.ACCENT));

	private final Set<RegistryEntry<StatusEffect>> known = new HashSet<>();
	private final List<Notification> notifications = new ArrayList<>();

	public EffectNotify() {
		super("Effect Notify", "Уведомления о полученных эффектах", 0.99, 0.3);
	}

	@Override
	public void onDisable() {
		known.clear();
		notifications.clear();
	}

	@Override
	public void onTick() {
		if (mc.player == null) {
			return;
		}
		Set<RegistryEntry<StatusEffect>> current = new HashSet<>();
		for (StatusEffectInstance instance : mc.player.getStatusEffects()) {
			current.add(instance.getEffectType());
			if (known.add(instance.getEffectType())) {
				notifications.add(new Notification("+ " + label(instance), true));
			}
		}
		Iterator<RegistryEntry<StatusEffect>> iterator = known.iterator();
		while (iterator.hasNext()) {
			RegistryEntry<StatusEffect> effect = iterator.next();
			if (!current.contains(effect)) {
				iterator.remove();
				notifications.add(new Notification("- " + effect.value().getName().getString(), false));
			}
		}
	}

	@Override
	public void render(DrawContext context, int x, int y, float tickDelta) {
		notifications.removeIf(notification -> notification.age() > duration.get() * 1000.0);

		int row = 0;
		for (Notification notification : notifications) {
			float life = (float) (notification.age() / (duration.get() * 1000.0));
			float slide = MathUtils.easeOutCubic(Math.min(1.0f, life * 6.0f))
					* (1.0f - MathUtils.easeInOutCubic(Math.max(0.0f, (life - 0.8f) * 5.0f)));
			int width = RenderUtils.textWidth(notification.text) + 14;
			int drawX = x - Math.round(width * slide);
			int drawY = y + row * 16;
			int accent = notification.positive ? color.get() : ColorUtils.RED;

			context.fill(drawX, drawY, drawX + width, drawY + 14, ColorUtils.withAlpha(ColorUtils.PANEL, 200));
			context.fill(drawX, drawY, drawX + 2, drawY + 14, accent);
			context.drawText(RenderUtils.font(), notification.text, drawX + 6, drawY + 3, ColorUtils.TEXT, false);
			row++;
		}
	}

	private String label(StatusEffectInstance instance) {
		String name = instance.getEffectType().value().getName().getString();
		return instance.getAmplifier() > 0 ? name + " " + (instance.getAmplifier() + 1) : name;
	}

	private static final class Notification {
		private final String text;
		private final boolean positive;
		private final long created = System.currentTimeMillis();

		private Notification(String text, boolean positive) {
			this.text = text;
			this.positive = positive;
		}

		private long age() {
			return System.currentTimeMillis() - created;
		}
	}
}
