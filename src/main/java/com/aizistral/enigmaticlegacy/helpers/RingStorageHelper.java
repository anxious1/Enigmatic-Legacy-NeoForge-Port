package com.aizistral.enigmaticlegacy.helpers;

import java.util.ArrayList;
import java.util.List;

import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class RingStorageHelper {
	public static final String STORAGE_TAG = "EnigmaticLegacyRingStorage";
	private static final String ITEMS_TAG = "Items";

	private RingStorageHelper() {}

	public static SimpleContainer createStorage(ServerPlayer player) {
		int size = getStorageSize(player);
		List<ItemStack> storedItems = readStoredItems(player);
		SimpleContainer storage = new SimpleContainer(size) {
			@Override
			public void setChanged() {
				super.setChanged();
				saveStorage(player, this);
			}
		};

		for (int i = 0; i < size; i++) {
			ItemStack stack = i < storedItems.size() ? storedItems.get(i) : ItemStack.EMPTY;
			storage.setItem(i, stack);
		}

		for (int i = size; i < storedItems.size(); i++) {
			distributeOverflow(player, storedItems.get(i).copy());
		}

		saveStorage(player, storage);
		return storage;
	}

	public static int getStorageSize(Player player) {
		int level = Math.max(PassiveSkillTreeCompat.getPlayerLevel(player), 0);

		if (level >= 180) {
			return Math.min(54, 27 + ((level - 180) / 30) * 3);
		} else if (level >= 150) {
			return 24;
		} else if (level >= 120) {
			return 21;
		} else if (level >= 90) {
			return 18;
		} else if (level >= 70) {
			return 15;
		} else if (level >= 50) {
			return 12;
		} else {
			return 9;
		}
	}

	public static int getLegacyStorageSize(Player player) {
		int level = Math.max(PassiveSkillTreeCompat.getPlayerLevel(player), 0);

		if (level >= 180) {
			return 27;
		} else if (level >= 150) {
			return 24;
		} else if (level >= 120) {
			return 21;
		} else if (level >= 90) {
			return 18;
		} else if (level >= 70) {
			return 15;
		} else if (level >= 50) {
			return 12;
		} else {
			return 9;
		}
	}

	public static void loadStorage(Player player, Container container) {
		List<ItemStack> storedItems = readStoredItems(player);

		for (int i = 0; i < container.getContainerSize(); i++) {
			ItemStack stack = i < storedItems.size() ? storedItems.get(i) : ItemStack.EMPTY;
			container.setItem(i, stack);
		}
	}

	public static List<ItemStack> readStoredItems(Player player) {
		List<ItemStack> storedItems = new ArrayList<>();
		Tag maybeTag = SuperpositionHandler.getPersistentTag(player, STORAGE_TAG, null);

		if (!(maybeTag instanceof CompoundTag tag)) {
			return storedItems;
		}

		ListTag items = tag.getList(ITEMS_TAG, Tag.TAG_COMPOUND);

		for (int i = 0; i < items.size(); i++) {
			storedItems.add(ItemStack.of(items.getCompound(i)));
		}

		return storedItems;
	}

	public static void saveStorage(Player player, Container container) {
		CompoundTag tag = new CompoundTag();
		ListTag items = new ListTag();

		for (int i = 0; i < container.getContainerSize(); i++) {
			items.add(container.getItem(i).serializeNBT());
		}

		tag.put(ITEMS_TAG, items);
		SuperpositionHandler.setPersistentTag(player, STORAGE_TAG, tag);
	}

	public static int recoverStorage(ServerPlayer player) {
		List<ItemStack> storedItems = readStoredItems(player);
		int recoveredStacks = 0;

		for (ItemStack storedStack : storedItems) {
			if (!storedStack.isEmpty()) {
				distributeOverflow(player, storedStack.copy());
				recoveredStacks++;
			}
		}

		if (recoveredStacks > 0) {
			SuperpositionHandler.removePersistentTag(player, STORAGE_TAG);
		}

		return recoveredStacks;
	}

	private static void distributeOverflow(ServerPlayer player, ItemStack stack) {
		if (stack.isEmpty()) {
			return;
		}

		player.getInventory().add(stack);

		if (!stack.isEmpty()) {
			player.spawnAtLocation(stack);
		}
	}
}
