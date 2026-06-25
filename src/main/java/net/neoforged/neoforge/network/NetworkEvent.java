package net.neoforged.neoforge.network;

import net.minecraft.server.level.ServerPlayer;

public final class NetworkEvent {
	private NetworkEvent() {
	}

	public static class Context {
		public void enqueueWork(Runnable runnable) {
			runnable.run();
		}

		public ServerPlayer getSender() {
			return null;
		}

		public void setPacketHandled(boolean handled) {
			// Compatibility shim for the old SimpleChannel API.
		}
	}
}
