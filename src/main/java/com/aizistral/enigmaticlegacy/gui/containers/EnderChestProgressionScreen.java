package com.aizistral.enigmaticlegacy.gui.containers;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class EnderChestProgressionScreen extends AbstractContainerScreen<EnderChestProgressionContainer> {
	private static final ResourceLocation TEXTURE = new ResourceLocation("minecraft", "textures/gui/container/generic_54.png");

	public EnderChestProgressionScreen(EnderChestProgressionContainer container, Inventory inventory, Component title) {
		super(container, inventory, title);
		this.imageWidth = 176;
		this.imageHeight = 114 + container.getStorageRows() * 18;
		this.inventoryLabelY = this.imageHeight - 94;
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
		int left = this.leftPos;
		int top = this.topPos;
		int rowsHeight = this.menu.getStorageRows() * 18 + 17;
		graphics.blit(TEXTURE, left, top, 0, 0, this.imageWidth, rowsHeight);
		graphics.blit(TEXTURE, left, top + rowsHeight, 0, 126, this.imageWidth, 96);
		this.renderLockedSlotOverlay(graphics);
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		this.renderLockedSlotTooltip(graphics, mouseX, mouseY);
	}

	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
		graphics.drawString(this.font, this.title, 8, 6, 4210752, false);
		graphics.drawString(this.font, Component.translatable("container.inventory"), 8, this.inventoryLabelY, 4210752, false);
	}

	private void renderLockedSlotOverlay(GuiGraphics graphics) {
		for (int i = this.menu.getUnlockedStorageSlots(); i < this.menu.getTotalStorageSlots(); ++i) {
			int row = i / 9;
			int col = i % 9;
			int x = this.leftPos + 8 + col * 18;
			int y = this.topPos + 18 + row * 18;
			graphics.fill(x, y, x + 16, y + 16, 0x88000000);
		}
	}

	private void renderLockedSlotTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
		int lockedSlot = this.getHoveredLockedStorageSlot(mouseX, mouseY);

		if (lockedSlot >= 0 && !this.menu.getSlot(lockedSlot).hasItem()) {
			graphics.renderTooltip(this.font, Component.translatable("gui.enigmaticlegacy.ender_chest_slot_unlock_level",
					this.menu.getRequiredLevelForStorageSlot(lockedSlot)), mouseX, mouseY);
		}
	}

	private int getHoveredLockedStorageSlot(int mouseX, int mouseY) {
		for (int i = this.menu.getUnlockedStorageSlots(); i < this.menu.getTotalStorageSlots(); ++i) {
			int row = i / 9;
			int col = i % 9;
			int x = this.leftPos + 8 + col * 18;
			int y = this.topPos + 18 + row * 18;

			if (mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16) {
				return i;
			}
		}

		return -1;
	}
}
