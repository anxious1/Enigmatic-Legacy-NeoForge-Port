package net.neoforged.neoforge.network.simple;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.NetworkEvent;

public class SimpleChannel {
	private final ResourceLocation name;

	public SimpleChannel(ResourceLocation name) {
		this.name = name;
	}

	public <MSG> void registerMessage(int index, Class<MSG> type, BiConsumer<MSG, FriendlyByteBuf> encoder,
			Function<FriendlyByteBuf, MSG> decoder, BiConsumer<MSG, Supplier<NetworkEvent.Context>> handler) {
		// Compatibility shim for the old SimpleChannel API.
	}

	public void send(Object target, Object message) {
		// Compatibility shim for the old SimpleChannel API.
	}

	public void sendToServer(Object message) {
		// Compatibility shim for the old SimpleChannel API.
	}

	@Override
	public String toString() {
		return "SimpleChannel[" + this.name + "]";
	}
}
