package ru.armani.silencevisuals.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import ru.armani.silencevisuals.module.HudModule;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.ModeSetting;
import ru.armani.silencevisuals.utils.ColorUtils;
import ru.armani.silencevisuals.utils.RenderUtils;

public class ArmorHud extends HudModule {
	private final ModeSetting direction = add(new ModeSetting("Direction", "Horizontal", "Horizontal", "Vertical"));
	private final BooleanSetting durability = add(new BooleanSetting("Durability", true));
	private final BooleanSetting percent = add(new BooleanSetting("Percent", false));
	private final BooleanSetting offhand = add(new BooleanSetting("Offhand", true));

	public ArmorHud() {
		super("Armor HUD", "Иконки и прочность надетой брони", 0.42, 0.82);
	}

	@Override
	public void render(DrawContext context, int x, int y, float tickDelta) {
		if (mc.player == null) {
			return;
		}
		int index = 0;
		for (int slot = 3; slot >= 0; slot--) {
			ItemStack stack = mc.player.getInventory().armor.get(slot);
			if (stack.isEmpty()) {
				continue;
			}
			drawPiece(context, x, y, index++, stack);
		}
		if (offhand.get()) {
			ItemStack stack = mc.player.getOffHandStack();
			if (!stack.isEmpty()) {
				drawPiece(context, x, y, index, stack);
			}
		}
	}

	private void drawPiece(DrawContext context, int x, int y, int index, ItemStack stack) {
		int slotX = direction.is("Horizontal") ? x + index * 20 : x;
		int slotY = direction.is("Horizontal") ? y : y + index * 22;

		context.drawItem(stack, slotX, slotY);
		context.drawStackOverlay(RenderUtils.font(), stack, slotX, slotY);

		if (!durability.get() || !stack.isDamageable()) {
			return;
		}
		int left = stack.getMaxDamage() - stack.getDamage();
		float fraction = (float) left / stack.getMaxDamage();
		String label = percent.get() ? Math.round(fraction * 100) + "%" : String.valueOf(left);
		int color = ColorUtils.health(fraction);
		context.drawText(RenderUtils.font(), label, slotX + 8 - RenderUtils.textWidth(label) / 2, slotY + 17, color,
				true);
	}
}
