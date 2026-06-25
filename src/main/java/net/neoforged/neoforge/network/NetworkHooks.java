package net.neoforged.neoforge.network;

import java.util.function.Consumer;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;

public final class NetworkHooks {
	private NetworkHooks() {
	}

	public static Packet<ClientGamePacketListener> getEntitySpawningPacket(Entity entity) {
		return null;
	}

	public static void openScreen(ServerPlayer player, MenuProvider provider) {
		player.openMenu(provider);
	}

	public static void openScreen(ServerPlayer player, MenuProvider provider, Consumer<FriendlyByteBuf> extraDataWriter) {
		player.openMenu(provider);
	}
}
