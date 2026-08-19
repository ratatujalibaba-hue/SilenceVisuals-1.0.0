package ru.armani.silencevisuals.utils;

import net.minecraft.client.option.Perspective;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/**
 * Detaches the camera rotation from the body. While enabled the third person camera can look
 * around freely; the body keeps the rotation it had when the module was turned on.
 */
public class FreeLook extends Module {
	private final NumberSetting sensitivity = add(new NumberSetting("Sensitivity", 1.0, 0.2, 3.0, 0.05));
	private final BooleanSetting thirdPerson = add(new BooleanSetting("Third Person", true));

	private Perspective previousPerspective = Perspective.FIRST_PERSON;
	private float bodyYaw;
	private float bodyPitch;
	private float cameraYaw;
	private float cameraPitch;

	public FreeLook() {
		super("Free Look", "Свободный обзор камеры на 360 градусов", Category.UTILITIES);
	}

	@Override
	public void onEnable() {
		if (!inGame()) {
			setEnabled(false);
			return;
		}
		previousPerspective = mc.options.getPerspective();
		if (thirdPerson.get()) {
			mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
		}
		bodyYaw = player().getYaw();
		bodyPitch = player().getPitch();
		cameraYaw = bodyYaw;
		cameraPitch = bodyPitch;
	}

	@Override
	public void onDisable() {
		if (inGame()) {
			player().setYaw(bodyYaw);
			player().setPitch(bodyPitch);
			mc.options.setPerspective(previousPerspective);
		}
	}

	@Override
	public void onTick() {
		if (!inGame()) {
			return;
		}
		// Remember where the camera drifted to and snap the body back every tick.
		cameraYaw = player().getYaw();
		cameraPitch = player().getPitch();
		player().setYaw(bodyYaw);
		player().setPitch(bodyPitch);
		player().setBodyYaw(bodyYaw);
		player().setHeadYaw(bodyYaw);
		player().setYaw(cameraYaw);
		player().setPitch(cameraPitch);
	}

	public float getSensitivity() {
		return sensitivity.getFloat();
	}

	public float getBodyYaw() {
		return bodyYaw;
	}

	public float getBodyPitch() {
		return bodyPitch;
	}
}
