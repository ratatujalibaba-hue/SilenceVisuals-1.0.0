package ru.armani.silencevisuals.utils;

import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** Cancels attacks against friends, teammates and pets. */
public class PvpSafe extends Module {
	private final BooleanSetting pets = add(new BooleanSetting("Pets", true));
	private final BooleanSetting teammates = add(new BooleanSetting("Same Team", true));
	private final BooleanSetting friends = add(new BooleanSetting("Friends", true));
	private final BooleanSetting notify = add(new BooleanSetting("Notify", true));

	private final Set<String> friendList = new HashSet<>();

	public PvpSafe() {
		super("PVP Safe", "Блокировка ударов по союзникам и питомцам", Category.UTILITIES);
	}

	public void addFriend(String name) {
		friendList.add(name.toLowerCase(Locale.ROOT));
	}

	public void removeFriend(String name) {
		friendList.remove(name.toLowerCase(Locale.ROOT));
	}

	public Set<String> getFriends() {
		return friendList;
	}

	/** True when the attack on {@code entity} has to be cancelled. */
	public boolean shouldBlock(Entity entity) {
		if (!isEnabled() || mc.player == null || entity == mc.player) {
			return false;
		}
		boolean blocked = false;
		if (pets.get() && entity instanceof TameableEntity tameable && tameable.isTamed()
				&& tameable.getOwner() == mc.player) {
			blocked = true;
		}
		if (entity instanceof PlayerEntity target) {
			if (friends.get() && friendList.contains(target.getName().getString().toLowerCase(Locale.ROOT))) {
				blocked = true;
			}
			if (teammates.get() && mc.player.isTeammate(target)) {
				blocked = true;
			}
		}
		if (blocked && notify.get()) {
			ChatUtils.send("PVP Safe: удар по " + entity.getName().getString() + " отменён");
		}
		return blocked;
	}
}
