package com.aizistral.enigmaticlegacy.helpers;

import com.aizistral.enigmaticlegacy.gui.containers.EnderChestProgressionContainer;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleMenuProvider;
import net.neoforged.neoforge.network.NetworkHooks;

public class EnderChestProgressionHelper {
	private static final int TOTAL_PROGRESSION_SLOTS = 54;

	private EnderChestProgressionHelper() {}

	public static int getUnlockedSlots(ServerPlayer player) {
		return Math.min(RingStorageHelper.getStorageSize(player), TOTAL_PROGRESSION_SLOTS);
	}

	public static void openProgressionEnderChest(ServerPlayer player) {
		EnderChestExpansionContainer storage = new EnderChestExpansionContainer(player);
		int unlockedSlots = getUnlockedSlots(player);
		int totalSlots = getVisibleSlots(unlockedSlots, storage);
		SimpleMenuProvider provider = new SimpleMenuProvider((windowId, playerInv, menuPlayer) ->
			new EnderChestProgressionContainer(windowId, playerInv, storage, totalSlots, unlockedSlots),
			Component.translatable("container.enderchest"));

		NetworkHooks.openScreen(player, provider, buf -> {
			buf.writeVarInt(totalSlots);
			buf.writeVarInt(unlockedSlots);
		});
		player.awardStat(net.minecraft.stats.Stats.OPEN_ENDERCHEST);
		player.level().playSound(null, player.blockPosition(), SoundEvents.ENDER_CHEST_OPEN, SoundSource.BLOCKS, 0.5F, player.level().random.nextFloat() * 0.1F + 0.9F);
	}

	private static int getVisibleSlots(int unlockedSlots, Container storage) {
		int visibleSlots = getVisibleSlotsForUnlockedSlots(unlockedSlots);

		for (int i = storage.getContainerSize() - 1; i >= 0; --i) {
			if (!storage.getItem(i).isEmpty()) {
				visibleSlots = Math.max(visibleSlots, roundUpToRow(i + 1));
				break;
			}
		}

		return Math.min(TOTAL_PROGRESSION_SLOTS, visibleSlots);
	}

	private static int getVisibleSlotsForUnlockedSlots(int unlockedSlots) {
		int unlockedRows = Math.max(1, roundUpToRow(unlockedSlots) / 9);

		if (unlockedSlots % 9 == 0 && unlockedSlots < TOTAL_PROGRESSION_SLOTS) {
			return Math.min(TOTAL_PROGRESSION_SLOTS, (unlockedRows + 1) * 9);
		}

		return Math.min(TOTAL_PROGRESSION_SLOTS, unlockedRows * 9);
	}

	private static int roundUpToRow(int slots) {
		return ((slots + 8) / 9) * 9;
	}
}
