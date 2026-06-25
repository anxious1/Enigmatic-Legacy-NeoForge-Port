package com.aizistral.enigmaticlegacy.api.capabilities;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.util.INBTSerializable;

public interface IPlaytimeCounter extends INBTSerializable<CompoundTag> {
	public static final IPlaytimeCounter DEFAULT = new IPlaytimeCounter() {
		@Override
		public void setTimeWithoutCurses(long time) {
			// NO-OP
		}

		@Override
		public void setTimeWithCurses(long time) {
			// NO-OP
		}

		@Override
		public void incrementTimeWithoutCurses() {
			// NO-OP
		}

		@Override
		public void incrementTimeWithCurses() {
			// NO-OP
		}

		@Override
		public long getTimeWithoutCurses() {
			return 0L;
		}

		@Override
		public long getTimeWithCurses() {
			return 1L;
		}

		@Override
		public void matchStats() {
			// NO-OP
		}

		@Override
		public CompoundTag serializeNBT(HolderLookup.Provider provider) {
			return new CompoundTag();
		}

		@Override
		public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt) {
			// NO-OP
		}
	};

	public static IPlaytimeCounter get(Player player) {
		return PlayerPlaytimeCounter.get(player);
	}

	public long getTimeWithoutCurses();

	public long getTimeWithCurses();

	public void setTimeWithoutCurses(long time);

	public void setTimeWithCurses(long time);

	public void incrementTimeWithoutCurses();

	public void incrementTimeWithCurses();

	public void matchStats();

	@Override
	public CompoundTag serializeNBT(HolderLookup.Provider provider);

	@Override
	public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt);

}
