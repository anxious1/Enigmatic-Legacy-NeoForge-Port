package com.aizistral.enigmaticlegacy.helpers;

import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

public class EnderChestExpansionContainer implements Container {
	public static final String STORAGE_TAG = "EnigmaticLegacyEnderChestExpansion";
	private static final String ITEMS_TAG = "Items";
	private static final int VANILLA_SLOTS = 27;
	private static final int TOTAL_SLOTS = 54;
	private static final int EXTRA_SLOTS = TOTAL_SLOTS - VANILLA_SLOTS;

	private final ServerPlayer player;
	private final Container vanillaEnderChest;
	private final ItemStack[] extraItems = new ItemStack[EXTRA_SLOTS];

	public EnderChestExpansionContainer(ServerPlayer player) {
		this.player = player;
		this.vanillaEnderChest = player.getEnderChestInventory();

		for (int i = 0; i < this.extraItems.length; i++) {
			this.extraItems[i] = ItemStack.EMPTY;
		}

		this.loadExtraItems();
	}

	@Override
	public int getContainerSize() {
		return TOTAL_SLOTS;
	}

	@Override
	public boolean isEmpty() {
		for (int i = 0; i < this.getContainerSize(); i++) {
			if (!this.getItem(i).isEmpty()) {
				return false;
			}
		}

		return true;
	}

	@Override
	public ItemStack getItem(int index) {
		if (index < VANILLA_SLOTS) {
			return this.vanillaEnderChest.getItem(index);
		}

		return this.extraItems[index - VANILLA_SLOTS];
	}

	@Override
	public ItemStack removeItem(int index, int count) {
		if (index < VANILLA_SLOTS) {
			ItemStack removed = this.vanillaEnderChest.removeItem(index, count);
			this.setChanged();
			return removed;
		}

		ItemStack removed = this.extraItems[index - VANILLA_SLOTS].split(count);

		if (!removed.isEmpty()) {
			this.setChanged();
		}

		return removed;
	}

	@Override
	public ItemStack removeItemNoUpdate(int index) {
		if (index < VANILLA_SLOTS) {
			return this.vanillaEnderChest.removeItemNoUpdate(index);
		}

		ItemStack stack = this.extraItems[index - VANILLA_SLOTS];
		this.extraItems[index - VANILLA_SLOTS] = ItemStack.EMPTY;
		return stack;
	}

	@Override
	public void setItem(int index, ItemStack stack) {
		if (index < VANILLA_SLOTS) {
			this.vanillaEnderChest.setItem(index, stack);
		} else {
			this.extraItems[index - VANILLA_SLOTS] = stack;
		}

		this.setChanged();
	}

	@Override
	public void setChanged() {
		this.vanillaEnderChest.setChanged();
		this.saveExtraItems();
	}

	@Override
	public boolean stillValid(net.minecraft.world.entity.player.Player player) {
		return true;
	}

	@Override
	public void clearContent() {
		this.vanillaEnderChest.clearContent();

		for (int i = 0; i < this.extraItems.length; i++) {
			this.extraItems[i] = ItemStack.EMPTY;
		}

		this.setChanged();
	}

	private void loadExtraItems() {
		Tag maybeTag = SuperpositionHandler.getPersistentTag(this.player, STORAGE_TAG, null);

		if (!(maybeTag instanceof CompoundTag tag)) {
			return;
		}

		ListTag items = tag.getList(ITEMS_TAG, Tag.TAG_COMPOUND);

		for (int i = 0; i < this.extraItems.length; i++) {
			this.extraItems[i] = i < items.size() ? ItemStack.of(items.getCompound(i)) : ItemStack.EMPTY;
		}
	}

	private void saveExtraItems() {
		CompoundTag tag = new CompoundTag();
		ListTag items = new ListTag();

		for (ItemStack stack : this.extraItems) {
			items.add(stack.serializeNBT());
		}

		tag.put(ITEMS_TAG, items);
		SuperpositionHandler.setPersistentTag(this.player, STORAGE_TAG, tag);
	}
}
