package com.aizistral.enigmaticlegacy.helpers;

import net.minecraft.client.gui.screens.Screen;

public final class CuriosGuiHelper {
	private static final String CURIOS_SCREEN_PREFIX = "top.theillusivec4.curios.client.gui.CuriosScreen";

	private CuriosGuiHelper() {}

	public static boolean isCuriosScreen(Screen screen) {
		return screen != null && screen.getClass().getName().startsWith(CURIOS_SCREEN_PREFIX);
	}

	public static boolean isRecipeBookVisible(Screen screen) {
		if (screen == null) {
			return false;
		}

		try {
			Object component = screen.getClass().getMethod("getRecipeBookComponent").invoke(screen);

			if (component == null) {
				return false;
			}

			Object visible = component.getClass().getMethod("isVisible").invoke(component);
			return visible instanceof Boolean && (Boolean) visible;
		} catch (Exception exception) {
			return false;
		}
	}
}
