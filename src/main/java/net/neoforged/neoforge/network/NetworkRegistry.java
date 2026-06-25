package net.neoforged.neoforge.network;

import java.util.function.Predicate;
import java.util.function.Supplier;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.simple.SimpleChannel;

public final class NetworkRegistry {
	private NetworkRegistry() {
	}

	public static ChannelBuilder ChannelBuilder() {
		return new ChannelBuilder(null);
	}

	public static class ChannelBuilder {
		private final ResourceLocation name;

		private ChannelBuilder(ResourceLocation name) {
			this.name = name;
		}

		public static ChannelBuilder named(ResourceLocation name) {
			return new ChannelBuilder(name);
		}

		public ChannelBuilder networkProtocolVersion(Supplier<String> version) {
			return this;
		}

		public ChannelBuilder clientAcceptedVersions(Predicate<String> predicate) {
			return this;
		}

		public ChannelBuilder serverAcceptedVersions(Predicate<String> predicate) {
			return this;
		}

		public SimpleChannel simpleChannel() {
			return new SimpleChannel(this.name);
		}
	}
}
