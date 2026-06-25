package com.aizistral.enigmaticlegacy.packets.clients;

import java.util.function.Supplier;

import com.aizistral.enigmaticlegacy.helpers.MaledictomDifficultyCompat;

import net.minecraft.network.FriendlyByteBuf;
import net.neoforged.neoforge.network.NetworkEvent;

public class PacketSyncCursedRingEnderChest {
	private final boolean enabled;

	public PacketSyncCursedRingEnderChest(boolean enabled) {
		this.enabled = enabled;
	}

	public static void encode(PacketSyncCursedRingEnderChest msg, FriendlyByteBuf buf) {
		buf.writeBoolean(msg.enabled);
	}

	public static PacketSyncCursedRingEnderChest decode(FriendlyByteBuf buf) {
		return new PacketSyncCursedRingEnderChest(buf.readBoolean());
	}

	public static void handle(PacketSyncCursedRingEnderChest msg, Supplier<NetworkEvent.Context> ctx) {
		ctx.get().enqueueWork(() -> MaledictomDifficultyCompat.syncClientCursedRingEnderChest(msg.enabled));
		ctx.get().setPacketHandled(true);
	}
}
