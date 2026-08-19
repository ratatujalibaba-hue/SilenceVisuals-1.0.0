package ru.armani.silencevisuals.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;
import ru.armani.silencevisuals.config.ConfigManager;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.ModuleManager;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.ColorSetting;
import ru.armani.silencevisuals.module.setting.ModeSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;
import ru.armani.silencevisuals.module.setting.Setting;
import ru.armani.silencevisuals.utils.ColorUtils;
import ru.armani.silencevisuals.utils.MathUtils;
import ru.armani.silencevisuals.utils.RenderUtils;

import java.util.List;

/**
 * SilenceFreaks style click gui.
 *
 * <p>Interaction: left click toggles a module, right click expands its settings panel,
 * middle click starts key-bind capture. Opened with RIGHT SHIFT.
 */
public class ClickGuiScreen extends Screen {
	private static final int PANEL_WIDTH = 320;
	private static final int PANEL_HEIGHT = 250;
	private static final int ROW_HEIGHT = 16;
	private static final int SETTING_HEIGHT = 14;
	private static final int TAB_HEIGHT = 20;

	private static Category activeCategory = Category.VISUALS;

	private final ModuleManager modules = ModuleManager.get();

	private float openProgress;
	private float scroll;
	private float scrollTarget;
	private Module bindingModule;
	private NumberSetting draggedSlider;
	private long lastFrame = System.currentTimeMillis();

	public ClickGuiScreen() {
		super(Text.literal("SilenceVisuals"));
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		long now = System.currentTimeMillis();
		float frameTime = MathHelper.clamp((now - lastFrame) / 1000.0f, 0.0f, 0.1f);
		lastFrame = now;

		openProgress = MathUtils.approach(openProgress, 1.0f, 12.0f, frameTime);
		scroll = MathUtils.approach(scroll, scrollTarget, 18.0f, frameTime);
		float eased = MathUtils.easeOutCubic(openProgress);

		context.fill(0, 0, width, height, ColorUtils.fade(0xC0000000, eased));

		int panelX = (width - PANEL_WIDTH) / 2;
		int panelY = (height - PANEL_HEIGHT) / 2;
		int animatedHeight = Math.max(1, Math.round(PANEL_HEIGHT * eased));
		int animatedY = panelY + (PANEL_HEIGHT - animatedHeight) / 2;

		renderBackdrop(context, panelX, animatedY, animatedHeight, eased);
		if (eased < 0.6f) {
			return;
		}

		renderHeader(context, panelX, animatedY, eased);
		renderTabs(context, panelX, animatedY, mouseX, mouseY);
		renderModules(context, panelX, animatedY, mouseX, mouseY, frameTime);
		renderFooter(context, panelX, animatedY);
	}

	private void renderBackdrop(DrawContext context, int x, int y, int panelHeight, float eased) {
		RenderUtils.rect(context, x, y, PANEL_WIDTH, panelHeight, ColorUtils.fade(ColorUtils.BACKGROUND, eased));
		RenderUtils.drawGrid(context, x, y, PANEL_WIDTH, panelHeight, 10, ColorUtils.fade(ColorUtils.GRID, eased));
		RenderUtils.outline(context, x, y, PANEL_WIDTH, panelHeight, ColorUtils.fade(ColorUtils.ACCENT, eased));
		RenderUtils.brackets(context, x - 2, y - 2, PANEL_WIDTH + 4, panelHeight + 4, 10,
				ColorUtils.fade(ColorUtils.ACCENT, eased));

		// Oscilloscope line just below the header.
		float phase = (System.currentTimeMillis() % 4000L) / 4000.0f * (float) Math.PI * 2.0f;
		RenderUtils.drawPulse(context, x + 6, y + 26, PANEL_WIDTH - 12, 5.0f, 0.09f, phase,
				ColorUtils.fade(ColorUtils.ACCENT_DARK, eased));
	}

	private void renderHeader(DrawContext context, int x, int y, float eased) {
		RenderUtils.text(context, "SILENCE", x + 8, y + 8, ColorUtils.ACCENT);
		RenderUtils.text(context, "VISUALS", x + 8 + RenderUtils.textWidth("SILENCE "), y + 8, ColorUtils.TEXT);
		String hint = bindingModule == null ? "RIGHT SHIFT / ESC" : "PRESS A KEY...";
		RenderUtils.text(context, hint, x + PANEL_WIDTH - 8 - RenderUtils.textWidth(hint), y + 8,
				bindingModule == null ? ColorUtils.TEXT_DIM : ColorUtils.pulse(4.0f));
	}

	private void renderTabs(DrawContext context, int x, int y, int mouseX, int mouseY) {
		int tabY = y + 32;
		int tabX = x + 8;
		for (Category category : Category.values()) {
			int labelWidth = RenderUtils.textWidth(category.getTitle()) + 16;
			boolean active = category == activeCategory;
			boolean hovered = isInside(mouseX, mouseY, tabX, tabY, labelWidth, TAB_HEIGHT);
			int color = active ? ColorUtils.ACCENT : hovered ? ColorUtils.TEXT : ColorUtils.TEXT_DIM;
			RenderUtils.textCentered(context, category.getTitle(), tabX + labelWidth / 2, tabY + 6, color);
			if (active) {
				RenderUtils.rect(context, tabX, tabY + TAB_HEIGHT - 2, labelWidth, 1, ColorUtils.ACCENT);
			}
			tabX += labelWidth + 4;
		}
		RenderUtils.separator(context, x + 8, tabY + TAB_HEIGHT + 1, PANEL_WIDTH - 16, ColorUtils.ACCENT_DARK);
	}

	private void renderModules(DrawContext context, int x, int y, int mouseX, int mouseY, float frameTime) {
		int listTop = y + 32 + TAB_HEIGHT + 6;
		int listBottom = y + PANEL_HEIGHT - 18;
		context.enableScissor(x + 4, listTop, x + PANEL_WIDTH - 4, listBottom);

		int rowY = listTop - Math.round(scroll);
		for (Module module : modules.getModules(activeCategory)) {
			float target = module.isExpanded() ? 1.0f : 0.0f;
			module.setExpandProgress(MathUtils.approach(module.getExpandProgress(), target, 14.0f, frameTime));

			if (rowY + ROW_HEIGHT > listTop - ROW_HEIGHT && rowY < listBottom) {
				renderRow(context, module, x, rowY, mouseX, mouseY);
			}
			rowY += ROW_HEIGHT;

			float progress = MathUtils.easeOutCubic(module.getExpandProgress());
			if (progress > 0.01f) {
				int fullHeight = visibleSettings(module).size() * SETTING_HEIGHT;
				int shown = Math.round(fullHeight * progress);
				renderSettings(context, module, x, rowY, shown, mouseX, mouseY, progress);
				rowY += shown;
			}
		}
		context.disableScissor();

		int contentHeight = rowY + Math.round(scroll) - listTop;
		int maxScroll = Math.max(0, contentHeight - (listBottom - listTop));
		scrollTarget = MathHelper.clamp(scrollTarget, 0.0f, maxScroll);
	}

	private void renderRow(DrawContext context, Module module, int panelX, int rowY, int mouseX, int mouseY) {
		int rowX = panelX + 8;
		int rowWidth = PANEL_WIDTH - 16;
		boolean hovered = isInside(mouseX, mouseY, rowX, rowY, rowWidth, ROW_HEIGHT);

		RenderUtils.rect(context, rowX, rowY, rowWidth, ROW_HEIGHT - 1,
				hovered ? ColorUtils.PANEL_LIGHT : ColorUtils.PANEL);
		if (module.isEnabled()) {
			RenderUtils.rect(context, rowX, rowY, 2, ROW_HEIGHT - 1, ColorUtils.ACCENT);
		}

		int textColor = module.isEnabled() ? ColorUtils.ACCENT : ColorUtils.TEXT;
		RenderUtils.text(context, module.getName(), rowX + 8, rowY + 4, textColor);

		String bind = module == bindingModule ? "..." : module.getKeyName();
		if (!"NONE".equals(bind) || module == bindingModule) {
			RenderUtils.text(context, "[" + bind + "]", rowX + rowWidth - 28 - RenderUtils.textWidth(bind),
					rowY + 4, ColorUtils.TEXT_DIM);
		}
		if (module.hasVisibleSettings()) {
			RenderUtils.text(context, module.isExpanded() ? "-" : "+", rowX + rowWidth - 10, rowY + 4,
					ColorUtils.ACCENT_DARK);
		}
		if (hovered && !module.getDescription().isEmpty()) {
			RenderUtils.text(context, module.getDescription(), panelX + 8, panelY() , ColorUtils.TEXT_DIM);
		}
	}

	private int panelY() {
		return (height - PANEL_HEIGHT) / 2 + PANEL_HEIGHT - 14;
	}

	private void renderSettings(DrawContext context, Module module, int panelX, int startY, int shownHeight,
			int mouseX, int mouseY, float progress) {
		int settingX = panelX + 16;
		int settingWidth = PANEL_WIDTH - 32;
		RenderUtils.rect(context, panelX + 8, startY, PANEL_WIDTH - 16, shownHeight,
				ColorUtils.fade(0xF0181A17, progress));
		RenderUtils.rect(context, panelX + 8, startY, 1, shownHeight, ColorUtils.fade(ColorUtils.ACCENT_DARK, progress));

		int settingY = startY;
		for (Setting setting : visibleSettings(module)) {
			if (settingY - startY >= shownHeight) {
				break;
			}
			renderSetting(context, setting, settingX, settingY, settingWidth, mouseX, mouseY, progress);
			settingY += SETTING_HEIGHT;
		}
	}

	private void renderSetting(DrawContext context, Setting setting, int x, int y, int width, int mouseX, int mouseY,
			float progress) {
		int labelColor = ColorUtils.fade(ColorUtils.TEXT, progress);
		RenderUtils.text(context, setting.getName(), x, y + 3, labelColor);

		if (setting instanceof BooleanSetting bool) {
			int boxX = x + width - 10;
			RenderUtils.outline(context, boxX, y + 2, 8, 8, ColorUtils.fade(ColorUtils.ACCENT_DARK, progress));
			if (bool.get()) {
				RenderUtils.rect(context, boxX + 2, y + 4, 4, 4, ColorUtils.fade(ColorUtils.ACCENT, progress));
			}
		} else if (setting instanceof NumberSetting number) {
			int barX = x + width / 2;
			int barWidth = width / 2 - 4;
			RenderUtils.bar(context, barX, y + 5, barWidth, 3, (float) number.getFraction(),
					ColorUtils.fade(0xFF2C302B, progress), ColorUtils.fade(ColorUtils.ACCENT, progress));
			String value = number.isInteger() ? String.valueOf(number.getInt())
					: String.format("%.2f", number.get());
			RenderUtils.text(context, value, barX - RenderUtils.textWidth(value) - 6, y + 3,
					ColorUtils.fade(ColorUtils.TEXT_DIM, progress));
		} else if (setting instanceof ModeSetting mode) {
			String value = mode.get();
			RenderUtils.text(context, value, x + width - RenderUtils.textWidth(value), y + 3,
					ColorUtils.fade(ColorUtils.ACCENT, progress));
		} else if (setting instanceof ColorSetting color) {
			RenderUtils.rect(context, x + width - 12, y + 2, 12, 8, ColorUtils.fade(color.get(), progress));
			if (color.isChroma()) {
				RenderUtils.outline(context, x + width - 12, y + 2, 12, 8, ColorUtils.fade(ColorUtils.TEXT, progress));
			}
		}
	}

	private void renderFooter(DrawContext context, int x, int y) {
		String hint = "ЛКМ — вкл • ПКМ — настройки • СКМ — бинд";
		RenderUtils.text(context, hint, x + 8, y + PANEL_HEIGHT - 12, ColorUtils.TEXT_DIM);
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		int panelX = (width - PANEL_WIDTH) / 2;
		int panelY = (height - PANEL_HEIGHT) / 2;

		if (handleTabs(mouseX, mouseY, panelX, panelY)) {
			return true;
		}
		if (handleList(mouseX, mouseY, button, panelX, panelY)) {
			return true;
		}
		return super.mouseClicked(mouseX, mouseY, button);
	}

	private boolean handleTabs(double mouseX, double mouseY, int panelX, int panelY) {
		int tabY = panelY + 32;
		int tabX = panelX + 8;
		for (Category category : Category.values()) {
			int labelWidth = RenderUtils.textWidth(category.getTitle()) + 16;
			if (isInside((int) mouseX, (int) mouseY, tabX, tabY, labelWidth, TAB_HEIGHT)) {
				if (activeCategory != category) {
					activeCategory = category;
					scroll = 0.0f;
					scrollTarget = 0.0f;
				}
				return true;
			}
			tabX += labelWidth + 4;
		}
		return false;
	}

	private boolean handleList(double mouseX, double mouseY, int button, int panelX, int panelY) {
		int listTop = panelY + 32 + TAB_HEIGHT + 6;
		int listBottom = panelY + PANEL_HEIGHT - 18;
		if (mouseY < listTop || mouseY > listBottom) {
			return false;
		}

		int rowY = listTop - Math.round(scroll);
		for (Module module : modules.getModules(activeCategory)) {
			if (isInside((int) mouseX, (int) mouseY, panelX + 8, rowY, PANEL_WIDTH - 16, ROW_HEIGHT)) {
				onModuleClicked(module, button);
				return true;
			}
			rowY += ROW_HEIGHT;

			float progress = MathUtils.easeOutCubic(module.getExpandProgress());
			if (progress <= 0.01f) {
				continue;
			}
			List<Setting> settings = visibleSettings(module);
			int shown = Math.round(settings.size() * SETTING_HEIGHT * progress);
			int settingsTop = rowY;
			for (Setting setting : settings) {
				if (rowY + SETTING_HEIGHT > settingsTop + shown) {
					break;
				}
				if (isInside((int) mouseX, (int) mouseY, panelX + 16, rowY, PANEL_WIDTH - 32, SETTING_HEIGHT)) {
					onSettingClicked(setting, button, mouseX, panelX);
					return true;
				}
				rowY += SETTING_HEIGHT;
			}
			rowY = settingsTop + shown;
		}
		return false;
	}

	private void onModuleClicked(Module module, int button) {
		switch (button) {
			case GLFW.GLFW_MOUSE_BUTTON_LEFT -> module.toggle();
			case GLFW.GLFW_MOUSE_BUTTON_RIGHT -> {
				if (module.hasVisibleSettings()) {
					module.setExpanded(!module.isExpanded());
				}
			}
			case GLFW.GLFW_MOUSE_BUTTON_MIDDLE -> bindingModule = bindingModule == module ? null : module;
			default -> {
			}
		}
	}

	private void onSettingClicked(Setting setting, int button, double mouseX, int panelX) {
		if (setting instanceof BooleanSetting bool) {
			bool.toggle();
		} else if (setting instanceof ModeSetting mode) {
			mode.cycle(button == GLFW.GLFW_MOUSE_BUTTON_RIGHT ? -1 : 1);
		} else if (setting instanceof NumberSetting number) {
			draggedSlider = number;
			applySlider(number, mouseX, panelX);
		} else if (setting instanceof ColorSetting color) {
			if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
				color.setChroma(!color.isChroma());
			} else {
				color.set(ColorUtils.chroma((int) (System.currentTimeMillis() % 360L), 255));
			}
		}
	}

	private void applySlider(NumberSetting number, double mouseX, int panelX) {
		int barX = panelX + 16 + (PANEL_WIDTH - 32) / 2;
		int barWidth = (PANEL_WIDTH - 32) / 2 - 4;
		number.setFraction((mouseX - barX) / barWidth);
	}

	@Override
	public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
		if (draggedSlider != null) {
			applySlider(draggedSlider, mouseX, (width - PANEL_WIDTH) / 2);
			return true;
		}
		return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		draggedSlider = null;
		return super.mouseReleased(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		scrollTarget = Math.max(0.0f, scrollTarget - (float) vertical * 18.0f);
		return true;
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (bindingModule != null) {
			bindingModule.setKey(keyCode == GLFW.GLFW_KEY_DELETE || keyCode == GLFW.GLFW_KEY_ESCAPE
					? GLFW.GLFW_KEY_UNKNOWN : keyCode);
			bindingModule = null;
			return true;
		}
		if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT || keyCode == GLFW.GLFW_KEY_ESCAPE) {
			close();
			return true;
		}
		return super.keyPressed(keyCode, scanCode, modifiers);
	}

	@Override
	public void close() {
		ConfigManager.save();
		super.close();
	}

	private List<Setting> visibleSettings(Module module) {
		return module.getSettings().stream().filter(Setting::isVisible).toList();
	}

	private static boolean isInside(int mouseX, int mouseY, int x, int y, int width, int height) {
		return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
	}
}
