package net.neoforged.neoforge.client.event;

import com.mojang.blaze3d.platform.Window;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.bus.api.Event;

public class RenderGuiOverlayEvent extends Event {
	private final GuiGraphics guiGraphics;
	private final Object overlay;

	protected RenderGuiOverlayEvent(GuiGraphics guiGraphics, Object overlay) {
		this.guiGraphics = guiGraphics;
		this.overlay = overlay;
	}

	public GuiGraphics getGuiGraphics() {
		return this.guiGraphics;
	}

	public Window getWindow() {
		return Minecraft.getInstance().getWindow();
	}

	public Object getOverlay() {
		return this.overlay;
	}

	public static class Pre extends RenderGuiOverlayEvent {
		public Pre(GuiGraphics guiGraphics, Object overlay) {
			super(guiGraphics, overlay);
		}
	}
}
