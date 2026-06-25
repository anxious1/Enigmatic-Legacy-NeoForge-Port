package com.aizistral.enigmaticlegacy.packets.server;

import java.util.function.Supplier;

import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.EnderChestProgressionHelper;
import com.aizistral.enigmaticlegacy.helpers.MaledictomDifficultyCompat;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.SimpleMenuProvider;
import net.neoforged.neoforge.network.NetworkEvent;
import net.neoforged.neoforge.network.NetworkHooks;

/**
 * Packet for opening Ender Chest inventory to a player.
 * @author Integral
 */

public class PacketEnderRingKey {

	private boolean pressed;

	public PacketEnderRingKey(boolean pressed) {
		this.pressed = pressed;
	}

	public static void encode(PacketEnderRingKey msg, FriendlyByteBuf buf) {
		buf.writeBoolean(msg.pressed);
	}

	public static PacketEnderRingKey decode(FriendlyByteBuf buf) {
		return new PacketEnderRingKey(buf.readBoolean());
	}

	public static void handle(PacketEnderRingKey msg, Supplier<NetworkEvent.Context> ctx) {
		ctx.get().enqueueWork(() -> {
			ServerPlayer playerServ = ctx.get().getSender();

			if (playerServ == null) {
				return;
			}

			if (SuperpositionHandler.hasCurio(playerServ, EnigmaticItems.ENDER_RING)
					|| SuperpositionHandler.hasCurio(playerServ, EnigmaticItems.CURSED_RING)) {
				if (MaledictomDifficultyCompat.isSeparateRingStorageEnabled(playerServ)) {
					EnderChestProgressionHelper.openProgressionEnderChest(playerServ);
				} else {
					openVanillaEnderChest(playerServ);
				}
			}
		});
		ctx.get().setPacketHandled(true);
	}

	private static void openVanillaEnderChest(ServerPlayer playerServ) {
		SimpleMenuProvider provider = new SimpleMenuProvider((windowId, playerInv, player) ->
			ChestMenu.threeRows(windowId, playerInv, playerServ.getEnderChestInventory()),
			Component.translatable("container.enderchest"));

		NetworkHooks.openScreen(playerServ, provider);
		playerServ.awardStat(net.minecraft.stats.Stats.OPEN_ENDERCHEST);
		playerServ.level().playSound(null, playerServ.blockPosition(), SoundEvents.ENDER_CHEST_OPEN, SoundSource.PLAYERS, 0.5F, playerServ.level().random.nextFloat() * 0.1F + 0.9F);
	}

}
