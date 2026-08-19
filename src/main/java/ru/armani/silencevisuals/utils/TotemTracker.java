package ru.armani.silencevisuals.utils;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/** Counts the player's own totems and shows which nearby players are holding one. */
public class TotemTracker extends Module {
	private final BooleanSetting ownCount = add(new BooleanSetting("Own Count", true));
	private final BooleanSetting enemies = add(new BooleanSetting("Enemy Totems", true));
	private final BooleanSetting popNotify = add(new BooleanSetting("Pop Notify", true));
	private final NumberSetting range = add(new NumberSetting("Range", 24.0, 4.0, 64.0, 1.0));

	private int lastOwnCount = -1;

	public TotemTracker() {
		super("Totem Tracker", "Подсчет тотемов бессмертия", Category.UTILITIES);
	}

	@Override
	public void onTick() {
		if (!inGame() || !popNotify.get()) {
			return;
		}
		int current = countOwn();
		if (lastOwnCount > 0 && current < lastOwnCount) {
			ChatUtils.send("Totem popped! Осталось: " + current);
		}
		lastOwnCount = current;
	}

	public void render(DrawContext context, int x, int y) {
		if (!inGame()) {
			return;
		}
		int row = 0;
		if (ownCount.get()) {
			context.drawText(RenderUtils.font(), "TOTEMS " + countOwn(), x, y, ColorUtils.ACCENT, true);
			row++;
		}
		if (!enemies.get()) {
			return;
		}
		for (PlayerEntity other : world().getPlayers()) {
			if (other == player() || other.distanceTo(player()) > range.get()) {
				continue;
			}
			boolean holding = other.getEquippedStack(EquipmentSlot.OFFHAND).isOf(Items.TOTEM_OF_UNDYING)
					|| other.getEquippedStack(EquipmentSlot.MAINHAND).isOf(Items.TOTEM_OF_UNDYING);
			if (!holding) {
				continue;
			}
			context.drawText(RenderUtils.font(), other.getName().getString() + " TOTEM", x, y + row * 10,
					ColorUtils.RED, true);
			row++;
		}
	}

	private int countOwn() {
		int count = 0;
		for (int slot = 0; slot < player().getInventory().size(); slot++) {
			ItemStack stack = player().getInventory().getStack(slot);
			if (stack.isOf(Items.TOTEM_OF_UNDYING)) {
				count += stack.getCount();
			}
		}
		if (player().getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
			count += player().getOffHandStack().getCount();
		}
		return count;
	}
}
