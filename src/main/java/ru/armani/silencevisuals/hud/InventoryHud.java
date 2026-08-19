package ru.armani.silencevisuals.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import ru.armani.silencevisuals.module.HudModule;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.ColorSetting;
import ru.armani.silencevisuals.utils.ColorUtils;
import ru.armani.silencevisuals.utils.RenderUtils;

/** Compact 9x3 view of the inventory without the hotbar row. */
public class InventoryHud extends HudModule {
	private final BooleanSetting background = add(new BooleanSetting("Background", true));
	private final BooleanSetting hideEmptyRows = add(new BooleanSetting("Hide Empty Rows", true));
	private final ColorSetting color = add(new ColorSetting("Color", ColorUtils.ACCENT));

	public InventoryHud() {
		super("Inventory HUD", "Компактный инвентарь на экране", 0.02, 0.72);
	}

	@Override
	public void render(DrawContext context, int x, int y, float tickDelta) {
		if (mc.player == null) {
			return;
		}
		int rows = 3;
		if (hideEmptyRows.get()) {
			rows = 0;
			for (int row = 0; row < 3; row++) {
				for (int column = 0; column < 9; column++) {
					if (!mc.player.getInventory().getStack(9 + row * 9 + column).isEmpty()) {
						rows = row + 1;
						break;
					}
				}
			}
			if (rows == 0) {
				return;
			}
		}

		int width = 9 * 18 + 4;
		int height = rows * 18 + 4;
		if (background.get()) {
			RenderUtils.panel(context, x, y, width, height, ColorUtils.withAlpha(ColorUtils.PANEL, 190),
					ColorUtils.withAlpha(color.get(), 120));
		}
		for (int row = 0; row < rows; row++) {
			for (int column = 0; column < 9; column++) {
				ItemStack stack = mc.player.getInventory().getStack(9 + row * 9 + column);
				if (stack.isEmpty()) {
					continue;
				}
				int slotX = x + 2 + column * 18;
				int slotY = y + 2 + row * 18;
				context.drawItem(stack, slotX, slotY);
				context.drawStackOverlay(RenderUtils.font(), stack, slotX, slotY);
			}
		}
	}
}
