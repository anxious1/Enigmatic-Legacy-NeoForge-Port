package com.aizistral.enigmaticlegacy.gui.containers;

import javax.annotation.Nullable;

import com.aizistral.enigmaticlegacy.registries.EnigmaticMenus;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class EnderChestProgressionContainer extends AbstractContainerMenu {
	private final int totalStorageSlots;
	private final int unlockedStorageSlots;

	public EnderChestProgressionContainer(int syncId, Inventory playerInv, int totalStorageSlots, int unlockedStorageSlots) {
		this(syncId, playerInv, new SimpleContainer(totalStorageSlots), totalStorageSlots, unlockedStorageSlots);
	}

	public EnderChestProgressionContainer(int syncId, Inventory playerInv, Container storage, int unlockedStorageSlots) {
		this(syncId, playerInv, storage, storage.getContainerSize(), unlockedStorageSlots);
	}

	public EnderChestProgressionContainer(int syncId, Inventory playerInv, Container storage, int totalStorageSlots, int unlockedStorageSlots) {
		this(EnigmaticMenus.ENDER_CHEST_PROGRESSION_CONTAINER, syncId, playerInv, storage, totalStorageSlots, unlockedStorageSlots);
	}

	private EnderChestProgressionContainer(@Nullable MenuType<?> menuType, int syncId, Inventory playerInv, Container storage, int totalStorageSlots, int unlockedStorageSlots) {
		super(menuType, syncId);
		this.totalStorageSlots = totalStorageSlots;
		this.unlockedStorageSlots = Math.min(unlockedStorageSlots, totalStorageSlots);

		for (int i = 0; i < this.totalStorageSlots; ++i) {
			int slotIndex = i;
			int row = i / 9;
			int col = i % 9;
			this.addSlot(new Slot(storage, i, 8 + col * 18, 18 + row * 18) {
				@Override
				public boolean mayPlace(ItemStack stack) {
					return slotIndex < EnderChestProgressionContainer.this.unlockedStorageSlots;
				}
			});
		}

		int playerInventoryY = 18 + this.getStorageRows() * 18 + 13;

		for (int row = 0; row < 3; ++row) {
			for (int col = 0; col < 9; ++col) {
				this.addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, playerInventoryY + row * 18));
			}
		}

		for (int col = 0; col < 9; ++col) {
			this.addSlot(new Slot(playerInv, col, 8 + col * 18, playerInventoryY + 58));
		}
	}

	public int getTotalStorageSlots() {
		return this.totalStorageSlots;
	}

	public int getUnlockedStorageSlots() {
		return this.unlockedStorageSlots;
	}

	public int getStorageRows() {
		return (this.totalStorageSlots + 8) / 9;
	}

	public boolean isStorageSlotLocked(int slotIndex) {
		return slotIndex >= this.unlockedStorageSlots && slotIndex < this.totalStorageSlots;
	}

	public int getRequiredLevelForStorageSlot(int slotIndex) {
		int requiredSlots = slotIndex + 1;

		if (requiredSlots <= 9) {
			return 0;
		} else if (requiredSlots <= 12) {
			return 50;
		} else if (requiredSlots <= 15) {
			return 70;
		} else if (requiredSlots <= 18) {
			return 90;
		} else if (requiredSlots <= 21) {
			return 120;
		} else if (requiredSlots <= 24) {
			return 150;
		} else if (requiredSlots <= 27) {
			return 180;
		} else {
			return 180 + (((requiredSlots - 27) + 2) / 3) * 30;
		}
	}

	@Override
	public boolean stillValid(Player playerIn) {
		return true;
	}

	@Override
	public void clicked(int slotId, int dragType, ClickType clickTypeIn, Player player) {
		if (this.isStorageSlotLocked(slotId)) {
			if (clickTypeIn == ClickType.SWAP) {
				return;
			}

			if (clickTypeIn == ClickType.PICKUP && !this.getCarried().isEmpty()) {
				return;
			}
		}

		super.clicked(slotId, dragType, clickTypeIn, player);
	}

	@Override
	public ItemStack quickMoveStack(Player playerIn, int index) {
		ItemStack itemstack = ItemStack.EMPTY;
		Slot slot = this.slots.get(index);

		if (slot != null && slot.hasItem()) {
			ItemStack itemstack1 = slot.getItem();
			itemstack = itemstack1.copy();

			if (index < this.totalStorageSlots) {
				if (!this.moveItemStackTo(itemstack1, this.totalStorageSlots, this.slots.size(), true)) {
					return ItemStack.EMPTY;
				}
			} else if (!this.moveItemStackTo(itemstack1, 0, this.unlockedStorageSlots, false)) {
				return ItemStack.EMPTY;
			}

			if (itemstack1.isEmpty()) {
				slot.set(ItemStack.EMPTY);
			} else {
				slot.setChanged();
			}

			if (itemstack1.getCount() == itemstack.getCount()) {
				return ItemStack.EMPTY;
			}

			slot.onTake(playerIn, itemstack1);
		}

		return itemstack;
	}
}
