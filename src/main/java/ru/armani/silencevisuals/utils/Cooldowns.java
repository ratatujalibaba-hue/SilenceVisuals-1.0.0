package ru.armani.silencevisuals.utils;

import net.minecraft.item.ItemStack;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/** Central cooldown bookkeeping used by the other utility modules. */
public class Cooldowns extends Module {
	private final BooleanSetting blockUseOnCooldown = add(new BooleanSetting("Block Use On Cooldown", true));
	private final NumberSetting globalDelay = add(new NumberSetting("Global Delay", 0.0, 0.0, 20.0, 1.0));

	public Cooldowns() {
		super("Cooldowns", "Системный контроль кулдаунов", Category.UTILITIES);
	}

	public boolean isOnCooldown(ItemStack stack) {
		return inGame() && player().getItemCooldownManager().isCoolingDown(stack);
	}

	public boolean blocksUse(ItemStack stack) {
		return isEnabled() && blockUseOnCooldown.get() && isOnCooldown(stack);
	}

	public int getGlobalDelayTicks() {
		return globalDelay.getInt();
	}
}
