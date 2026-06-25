package net.neoforged.neoforge.network;

import java.util.function.Supplier;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

public final class PacketDistributor {
	public static final Distributor<ServerPlayer> PLAYER = new Distributor<>();
	public static final Distributor<Void> SERVER = new Distributor<>();
	public static final Distributor<Void> ALL = new Distributor<>();
	public static final Distributor<TargetPoint> NEAR = new Distributor<>();

	private PacketDistributor() {
	}

	public static class Distributor<T> {
		public Object noArg() {
			return this;
		}

		public Object with(Supplier<T> supplier) {
			return supplier.get();
		}
	}

	public static class TargetPoint {
		public final double x;
		public final double y;
		public final double z;
		public final double range;
		public final ResourceKey<Level> dimension;

		public TargetPoint(double x, double y, double z, double range, ResourceKey<Level> dimension) {
			this.x = x;
			this.y = y;
			this.z = z;
			this.range = range;
			this.dimension = dimension;
		}
	}
}
