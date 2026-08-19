package ru.armani.silencevisuals.utils;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.network.OtherClientPlayerEntity;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

import java.util.UUID;

/** Spawns a client side dummy player to preview visual modules. */
public class FakePlayer extends Module {
	private final NumberSetting health = add(new NumberSetting("Health", 20.0, 1.0, 20.0, 1.0));
	private final BooleanSetting copyEquipment = add(new BooleanSetting("Copy Equipment", true));
	private final BooleanSetting followRotation = add(new BooleanSetting("Copy Rotation", true));

	private OtherClientPlayerEntity fake;

	public FakePlayer() {
		super("Fake Player", "Тестовый фейк-игрок для проверки визуалов", Category.UTILITIES);
	}

	@Override
	public void onEnable() {
		if (!inGame()) {
			setEnabled(false);
			return;
		}
		fake = new OtherClientPlayerEntity(world(), new GameProfile(UUID.randomUUID(), "SilenceDummy"));
		fake.copyPositionAndRotation(player());
		fake.setHealth(health.getFloat());
		if (copyEquipment.get()) {
			for (var slot : net.minecraft.entity.EquipmentSlot.values()) {
				fake.equipStack(slot, player().getEquippedStack(slot).copy());
			}
		}
		world().addEntity(fake);
	}

	@Override
	public void onDisable() {
		if (fake != null && mc.world != null) {
			mc.world.removeEntity(fake.getId(), net.minecraft.entity.Entity.RemovalReason.DISCARDED);
		}
		fake = null;
	}

	@Override
	public void onTick() {
		if (fake == null || !inGame()) {
			return;
		}
		if (followRotation.get()) {
			fake.setYaw(player().getYaw() + 180.0f);
			fake.setHeadYaw(fake.getYaw());
			fake.setBodyYaw(fake.getYaw());
		}
		fake.setHealth(health.getFloat());
	}

	public OtherClientPlayerEntity getFake() {
		return fake;
	}
}
