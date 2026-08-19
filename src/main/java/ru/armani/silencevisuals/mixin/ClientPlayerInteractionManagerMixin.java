package ru.armani.silencevisuals.mixin;

import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.armani.silencevisuals.module.ModuleManager;
import ru.armani.silencevisuals.utils.CombatTracker;
import ru.armani.silencevisuals.utils.PvpSafe;

@Mixin(ClientPlayerInteractionManager.class)
public class ClientPlayerInteractionManagerMixin {
	@Inject(method = "attackEntity", at = @At("HEAD"), cancellable = true)
	private void silencevisuals$onAttack(PlayerEntity player, Entity target, CallbackInfo info) {
		PvpSafe safe = ModuleManager.get().get(PvpSafe.class);
		if (safe != null && safe.shouldBlock(target)) {
			info.cancel();
			return;
		}
		CombatTracker.onAttack(target);
	}
}
