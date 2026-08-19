package ru.armani.silencevisuals.module;

import net.minecraft.client.gui.DrawContext;
import ru.armani.silencevisuals.hud.ArmorHud;
import ru.armani.silencevisuals.hud.CooldownsHud;
import ru.armani.silencevisuals.hud.EffectNotify;
import ru.armani.silencevisuals.hud.InventoryHud;
import ru.armani.silencevisuals.hud.Keystrokes;
import ru.armani.silencevisuals.hud.PotionsHud;
import ru.armani.silencevisuals.hud.SaturationHud;
import ru.armani.silencevisuals.hud.TargetHud;
import ru.armani.silencevisuals.hud.TntTimer;
import ru.armani.silencevisuals.hud.Watermark;
import ru.armani.silencevisuals.utils.AimHelper;
import ru.armani.silencevisuals.utils.ArmorNotifier;
import ru.armani.silencevisuals.utils.AutoArmor;
import ru.armani.silencevisuals.utils.AutoEat;
import ru.armani.silencevisuals.utils.AutoLeave;
import ru.armani.silencevisuals.utils.AutoPotion;
import ru.armani.silencevisuals.utils.AutoReconnect;
import ru.armani.silencevisuals.utils.AutoRespawn;
import ru.armani.silencevisuals.utils.ChatHelper;
import ru.armani.silencevisuals.utils.CommandSync;
import ru.armani.silencevisuals.utils.Cooldowns;
import ru.armani.silencevisuals.utils.ElytraSwap;
import ru.armani.silencevisuals.utils.ExtraTweaks;
import ru.armani.silencevisuals.utils.FakePlayer;
import ru.armani.silencevisuals.utils.FastExp;
import ru.armani.silencevisuals.utils.FastSwap;
import ru.armani.silencevisuals.utils.FreeLook;
import ru.armani.silencevisuals.utils.FtHelper;
import ru.armani.silencevisuals.utils.HealingHelper;
import ru.armani.silencevisuals.utils.ItemHighlighter;
import ru.armani.silencevisuals.utils.ItemPickupLogger;
import ru.armani.silencevisuals.utils.ItemSwap;
import ru.armani.silencevisuals.utils.LockSlot;
import ru.armani.silencevisuals.utils.MacroHelper;
import ru.armani.silencevisuals.utils.Optimization;
import ru.armani.silencevisuals.utils.Predictions;
import ru.armani.silencevisuals.utils.PvpSafe;
import ru.armani.silencevisuals.utils.ShiftTab;
import ru.armani.silencevisuals.utils.ShulkerPreview;
import ru.armani.silencevisuals.utils.SoundController;
import ru.armani.silencevisuals.utils.Sprint;
import ru.armani.silencevisuals.utils.StreamerMode;
import ru.armani.silencevisuals.utils.TotemTracker;
import ru.armani.silencevisuals.utils.TweakMouse;
import ru.armani.silencevisuals.utils.Zoom;
import ru.armani.silencevisuals.visual.Animations;
import ru.armani.silencevisuals.visual.ArmorNametag;
import ru.armani.silencevisuals.visual.AspectRatio;
import ru.armani.silencevisuals.visual.Atmosphere;
import ru.armani.silencevisuals.visual.BlockOverlay;
import ru.armani.silencevisuals.visual.BodyGlow;
import ru.armani.silencevisuals.visual.ChinaHat;
import ru.armani.silencevisuals.visual.Crosshair;
import ru.armani.silencevisuals.visual.CustomHand;
import ru.armani.silencevisuals.visual.FullBright;
import ru.armani.silencevisuals.visual.HitBubble;
import ru.armani.silencevisuals.visual.HitColor;
import ru.armani.silencevisuals.visual.HitRange;
import ru.armani.silencevisuals.visual.HitSounds;
import ru.armani.silencevisuals.visual.HitboxCustomizer;
import ru.armani.silencevisuals.visual.ItemPhysic;
import ru.armani.silencevisuals.visual.JumpCircles;
import ru.armani.silencevisuals.visual.KillEffect;
import ru.armani.silencevisuals.visual.MotionBlur;
import ru.armani.silencevisuals.visual.Nametags;
import ru.armani.silencevisuals.visual.NoFluid;
import ru.armani.silencevisuals.visual.NoHurtCam;
import ru.armani.silencevisuals.visual.Particles;
import ru.armani.silencevisuals.visual.RenderTweaks;
import ru.armani.silencevisuals.visual.SelfNametag;
import ru.armani.silencevisuals.visual.TargetEsp;
import ru.armani.silencevisuals.visual.WorldCustomizer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Owns every module instance. Modules are created once at client start, kept in registration
 * order and looked up either by class (for code that needs a concrete module) or by category
 * (for the click gui).
 */
public final class ModuleManager {
	private static ModuleManager instance;

	private final List<Module> modules = new ArrayList<>();
	private final Map<Class<? extends Module>, Module> byClass = new HashMap<>();
	private final Map<Category, List<Module>> byCategory = new HashMap<>();

	private ModuleManager() {
		for (Category category : Category.values()) {
			byCategory.put(category, new ArrayList<>());
		}
		registerVisuals();
		registerHud();
		registerUtilities();
	}

	public static ModuleManager get() {
		if (instance == null) {
			instance = new ModuleManager();
		}
		return instance;
	}

	private void registerVisuals() {
		register(new Animations());
		register(new AspectRatio());
		register(new BlockOverlay());
		register(new ChinaHat());
		register(new CustomHand());
		register(new ArmorNametag());
		register(new Atmosphere());
		register(new BodyGlow());
		register(new Crosshair());
		register(new FullBright());
		register(new HitBubble());
		register(new HitRange());
		register(new HitboxCustomizer());
		register(new JumpCircles());
		register(new MotionBlur());
		register(new NoHurtCam());
		register(new HitColor());
		register(new HitSounds());
		register(new ItemPhysic());
		register(new KillEffect());
		register(new Nametags());
		register(new Particles());
		register(new NoFluid());
		register(new RenderTweaks());
		register(new SelfNametag());
		register(new TargetEsp());
		register(new WorldCustomizer());
	}

	private void registerHud() {
		register(new ArmorHud());
		register(new EffectNotify());
		register(new InventoryHud());
		register(new CooldownsHud());
		register(new Keystrokes());
		register(new PotionsHud());
		register(new TargetHud());
		register(new SaturationHud());
		register(new TntTimer());
		register(new Watermark());
	}

	private void registerUtilities() {
		register(new ArmorNotifier());
		register(new AutoEat());
		register(new AutoLeave());
		register(new AutoReconnect());
		register(new ChatHelper());
		register(new Cooldowns());
		register(new AimHelper());
		register(new AutoArmor());
		register(new AutoPotion());
		register(new AutoRespawn());
		register(new CommandSync());
		register(new ElytraSwap());
		register(new FakePlayer());
		register(new FastExp());
		register(new FastSwap());
		register(new FreeLook());
		register(new FtHelper());
		register(new HealingHelper());
		register(new ItemHighlighter());
		register(new ItemPickupLogger());
		register(new ItemSwap());
		register(new LockSlot());
		register(new MacroHelper());
		register(new Optimization());
		register(new Predictions());
		register(new PvpSafe());
		register(new ShiftTab());
		register(new ShulkerPreview());
		register(new SoundController());
		register(new Sprint());
		register(new StreamerMode());
		register(new TweakMouse());
		register(new TotemTracker());
		register(new Zoom());
		register(new ExtraTweaks());
	}

	private void register(Module module) {
		modules.add(module);
		byClass.put(module.getClass(), module);
		byCategory.get(module.getCategory()).add(module);
	}

	public List<Module> getModules() {
		return modules;
	}

	public List<Module> getModules(Category category) {
		return byCategory.get(category);
	}

	@SuppressWarnings("unchecked")
	public <T extends Module> T get(Class<T> type) {
		return (T) byClass.get(type);
	}

	public Module getByName(String name) {
		for (Module module : modules) {
			if (module.getName().equalsIgnoreCase(name)) {
				return module;
			}
		}
		return null;
	}

	/** Every enabled HUD module, in registration order. */
	public List<HudModule> getHudModules() {
		List<HudModule> result = new ArrayList<>();
		for (Module module : byCategory.get(Category.HUD)) {
			if (module instanceof HudModule hud) {
				result.add(hud);
			}
		}
		return result;
	}

	public void onTick() {
		for (Module module : modules) {
			if (module.isEnabled()) {
				module.onTick();
			}
		}
	}

	public void onHudRender(DrawContext context, float tickDelta) {
		var mc = net.minecraft.client.MinecraftClient.getInstance();
		if (mc.player == null || mc.options.hudHidden || mc.getDebugHud().shouldShowDebugHud()) {
			return;
		}
		ru.armani.silencevisuals.render.OverlayRenderHandler.render(context, tickDelta);

		int width = context.getScaledWindowWidth();
		int height = context.getScaledWindowHeight();
		for (HudModule hud : getHudModules()) {
			if (!hud.isEnabled()) {
				continue;
			}
			float scale = hud.getScale();
			context.getMatrices().push();
			context.getMatrices().translate(hud.getX(width), hud.getY(height), 0.0f);
			context.getMatrices().scale(scale, scale, 1.0f);
			hud.render(context, 0, 0, tickDelta);
			context.getMatrices().pop();
		}
	}

	/** Toggles every module bound to the pressed key. */
	public void onKeyPressed(int key) {
		for (Module module : modules) {
			if (module.getKey() == key) {
				module.toggle();
			}
		}
	}

	public List<Module> search(String query) {
		String lower = query.toLowerCase(Locale.ROOT);
		List<Module> result = new ArrayList<>();
		for (Module module : modules) {
			if (module.getName().toLowerCase(Locale.ROOT).contains(lower)) {
				result.add(module);
			}
		}
		return result;
	}
}
