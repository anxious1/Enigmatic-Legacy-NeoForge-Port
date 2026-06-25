package com.aizistral.enigmaticlegacy.gui.containers;

import javax.annotation.Nullable;

import com.aizistral.enigmaticlegacy.helpers.RingStorageHelper;
import com.aizistral.enigmaticlegacy.registries.EnigmaticMenus;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class RingStorageContainer extends AbstractContainerMenu {
	private final Container storage;
	private final int storageSlots;

	public RingStorageContainer(int syncId, Inventory playerInv, int storageSlots) {
		this(syncId, playerInv, new SimpleContainer(storageSlots), storageSlots);
	}

	public RingStorageContainer(int syncId, Inventory playerInv, Container storage, int storageSlots) {
		this(EnigmaticMenus.RING_STORAGE_CONTAINER, syncId, playerInv, storage, storageSlots);
	}

	private RingStorageContainer(@Nullable MenuType<?> menuType, int syncId, Inventory playerInv, Container storage, int storageSlots) {
		super(menuType, syncId);
		this.storage = storage;
		this.storageSlots = storageSlots;

		for (int i = 0; i < this.storageSlots; ++i) {
			int row = i / 9;
			int col = i % 9;
			this.addSlot(new Slot(this.storage, i, 8 + col * 18, 18 + row * 18));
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

	public int getStorageSlots() {
		return this.storageSlots;
	}

	public int getStorageRows() {
		return (this.storageSlots + 8) / 9;
	}

	@Override
	public boolean stillValid(Player playerIn) {
		return true;
	}

	@Override
	public ItemStack quickMoveStack(Player playerIn, int index) {
		ItemStack itemstack = ItemStack.EMPTY;
		Slot slot = this.slots.get(index);

		if (slot != null && slot.hasItem()) {
			ItemStack itemstack1 = slot.getItem();
			itemstack = itemstack1.copy();

			if (index < this.storageSlots) {
				if (!this.moveItemStackTo(itemstack1, this.storageSlots, this.slots.size(), true)) {
					return ItemStack.EMPTY;
				}
			} else if (!this.moveItemStackTo(itemstack1, 0, this.storageSlots, false)) {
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

	@Override
	public void removed(Player playerIn) {
		super.removed(playerIn);

		if (!playerIn.level().isClientSide) {
			RingStorageHelper.saveStorage(playerIn, this.storage);
		}
	}
}
