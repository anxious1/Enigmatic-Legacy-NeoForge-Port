package com.aizistral.enigmaticlegacy.packets.clients;

import java.util.function.Supplier;

import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.neoforged.neoforge.network.NetworkEvent;


public class PacketUpdateCompass {
	private BlockPos pos;

	public PacketUpdateCompass(BlockPos pos) {
		this.pos = pos;
	}

	public static void encode(PacketUpdateCompass msg, FriendlyByteBuf buf) {
		if (msg.pos == null) {
			buf.writeBoolean(true);
		} else {
			buf.writeBoolean(false);
			buf.writeBlockPos(msg.pos);
		}
	}

	public static PacketUpdateCompass decode(FriendlyByteBuf buf) {
		if (buf.readBoolean()) {
			return new PacketUpdateCompass(null);
		} else {
			return new PacketUpdateCompass(buf.readBlockPos());
		}
	}

	public static void handle(PacketUpdateCompass msg, Supplier<NetworkEvent.Context> ctx) {
		ctx.get().enqueueWork(() -> {
			EnigmaticItems.SOUL_COMPASS.setNearestCrystal(msg.pos);
		});

		ctx.get().setPacketHandled(true);
	}

}