package ru.armani.silencevisuals.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import ru.armani.silencevisuals.module.HudModule;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.ColorSetting;
import ru.armani.silencevisuals.utils.ColorUtils;
import ru.armani.silencevisuals.utils.RenderUtils;

import java.util.ArrayList;
import java.util.List;

/** Timers for ender pearls, shields and any other item on cooldown. */
public class CooldownsHud extends HudModule {
	private static final int WIDTH = 96;

	private final BooleanSetting attackCooldown = add(new BooleanSetting("Attack Cooldown", true));
	private final BooleanSetting hideInactive = add(new BooleanSetting("Hide Inactive", true));
	private final ColorSetting color = add(new ColorSetting("Color", ColorUtils.ACCENT));

	public CooldownsHud() {
		super("Cooldowns HUD", "Таймеры перезарядки предметов", 0.83, 0.6);
	}

	@Override
	public void render(DrawContext context, int x, int y, float tickDelta) {
		if (mc.player == null) {
			return;
		}
		List<Entry> entries = new ArrayList<>();
		if (attackCooldown.get()) {
			float progress = mc.player.getAttackCooldownProgress(tickDelta);
			if (progress < 1.0f || !hideInactive.get()) {
				entries.add(new Entry("ATTACK", progress));
			}
		}
		collect(entries, new ItemStack(Items.ENDER_PEARL), "PEARL", tickDelta);
		collect(entries, new ItemStack(Items.SHIELD), "SHIELD", tickDelta);
		collect(entries, new ItemStack(Items.CHORUS_FRUIT), "CHORUS", tickDelta);
		collect(entries, mc.player.getMainHandStack(), "HAND", tickDelta);

		int row = 0;
		for (Entry entry : entries) {
			int lineY = y + row * 13;
			context.drawText(RenderUtils.font(), entry.label, x, lineY, ColorUtils.TEXT_DIM, true);
			RenderUtils.bar(context, x + 40, lineY + 2, WIDTH - 40, 4, entry.progress, 0x80151814, color.get());
			String percent = Math.round(entry.progress * 100) + "%";
			context.drawText(RenderUtils.font(), percent, x + WIDTH + 4, lineY, color.get(), true);
			row++;
		}
	}

	private void collect(List<Entry> entries, ItemStack stack, String label, float tickDelta) {
		if (mc.player == null || stack.isEmpty()) {
			return;
		}
		float cooldown = mc.player.getItemCooldownManager().getCooldownProgress(stack, tickDelta);
		if (cooldown <= 0.0f && hideInactive.get()) {
			return;
		}
		entries.add(new Entry(label, 1.0f - cooldown));
	}

	private record Entry(String label, float progress) {
	}
}
