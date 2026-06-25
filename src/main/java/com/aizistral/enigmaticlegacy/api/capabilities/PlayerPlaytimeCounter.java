package com.aizistral.enigmaticlegacy.api.capabilities;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Player;

import java.util.Map;
import java.util.WeakHashMap;

public class PlayerPlaytimeCounter implements IPlaytimeCounter {
	public static final ResourceLocation TIME_WITH_CURSES_STAT = ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID, "play_time_with_seven_curses");
	public static final ResourceLocation TIME_WITHOUT_CURSES_STAT = ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID, "play_time_without_seven_curses");
	private static final Map<Player, IPlaytimeCounter> COUNTERS = new WeakHashMap<>();

	private final Player player;
	private long timeWithCurses, timeWithoutCurses;

	public PlayerPlaytimeCounter(Player player) {
		this.player = player;
	}

	public static IPlaytimeCounter get(Player player) {
		return player == null ? IPlaytimeCounter.DEFAULT : COUNTERS.computeIfAbsent(player, PlayerPlaytimeCounter::new);
	}

	@Override
	public long getTimeWithoutCurses() {
		return this.timeWithoutCurses;
	}

	@Override
	public long getTimeWithCurses() {
		return this.timeWithCurses;
	}

	@Override
	public void setTimeWithoutCurses(long time) {
		if (time != this.timeWithoutCurses) {
			this.updateStat(TIME_WITHOUT_CURSES_STAT, (int) time);
		}

		this.timeWithoutCurses = time;
	}

	@Override
	public void setTimeWithCurses(long time) {
		if (time != this.timeWithCurses) {
			this.updateStat(TIME_WITH_CURSES_STAT, (int) time);
		}

		this.timeWithCurses = time;
	}

	@Override
	public void incrementTimeWithoutCurses() {
		this.updateStat(TIME_WITHOUT_CURSES_STAT, (int) ++this.timeWithoutCurses);
	}

	@Override
	public void incrementTimeWithCurses() {
		this.updateStat(TIME_WITH_CURSES_STAT, (int) ++this.timeWithCurses);
	}

	@Override
	public void matchStats() {
		this.updateStat(TIME_WITH_CURSES_STAT, (int) this.timeWithCurses);
		this.updateStat(TIME_WITHOUT_CURSES_STAT, (int) this.timeWithoutCurses);
	}

	private void updateStat(ResourceLocation stat, int value) {
		if (this.player instanceof ServerPlayer player) {
			player.getStats().setValue(player, Stats.CUSTOM.get(stat), value);
		}
	}

	@Override
	public CompoundTag serializeNBT(HolderLookup.Provider provider) {
		var tag = new CompoundTag();
		tag.putLong("timeWithCurses", this.timeWithCurses);
		tag.putLong("timeWithoutCurses", this.timeWithoutCurses);
		return tag;
	}

	@Override
	public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
		this.timeWithCurses = tag.getLong("timeWithCurses");
		this.timeWithoutCurses = tag.getLong("timeWithoutCurses");
	}

}
