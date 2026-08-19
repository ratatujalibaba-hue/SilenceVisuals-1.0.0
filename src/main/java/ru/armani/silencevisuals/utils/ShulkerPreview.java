package ru.armani.silencevisuals.utils;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

import java.util.ArrayList;
import java.util.List;

/** Renders the contents of a shulker box when hovering it in an inventory. */
public class ShulkerPreview extends Module {
	private final NumberSetting columns = add(new NumberSetting("Columns", 9.0, 3.0, 9.0, 1.0));
	private final BooleanSetting background = add(new BooleanSetting("Background", true));
	private final BooleanSetting counts = add(new BooleanSetting("Item Counts", true));

	public ShulkerPreview() {
		super("Shulker Preview", "Просмотр содержимого шалкера", Category.UTILITIES);
	}

	/** Contents of the stack, empty when it is not a container. */
	public List<ItemStack> contents(ItemStack stack) {
		List<ItemStack> items = new ArrayList<>();
		var container = stack.get(DataComponentTypes.CONTAINER);
		if (container == null) {
			return items;
		}
		container.streamNonEmpty().forEach(items::add);
		return items;
	}

	public void render(DrawContext context, ItemStack stack, int mouseX, int mouseY) {
		if (!isEnabled()) {
			return;
		}
		List<ItemStack> items = contents(stack);
		if (items.isEmpty()) {
			return;
		}
		int cols = columns.getInt();
		int rows = (items.size() + cols - 1) / cols;
		int width = cols * 18 + 4;
		int height = rows * 18 + 4;
		int x = mouseX + 12;
		int y = mouseY - height - 6;

		context.getMatrices().push();
		context.getMatrices().translate(0.0f, 0.0f, 400.0f);
		if (background.get()) {
			RenderUtils.panel(context, x, y, width, height);
		}
		for (int i = 0; i < items.size(); i++) {
			int slotX = x + 2 + (i % cols) * 18;
			int slotY = y + 2 + (i / cols) * 18;
			context.drawItem(items.get(i), slotX, slotY);
			if (counts.get()) {
				context.drawStackOverlay(RenderUtils.font(), items.get(i), slotX, slotY);
			}
		}
		context.getMatrices().pop();
	}
}
