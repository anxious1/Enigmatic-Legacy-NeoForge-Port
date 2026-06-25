package com.aizistral.enigmaticlegacy.helpers;

import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Method;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;

public class MaledictomDifficultyCompat {
	private static final String MOD_ID = "maledictom_difficulty";

	private static boolean initializationAttempted;
	private static boolean available;
	private static Method getModeLevelMethod;
	private static Method getModeServerMethod;
	private static Method getBooleanLevelMethod;
	private static Method getBooleanServerMethod;
	private static Class<? extends Enum> optionEnumClass;
	private static final Map<String, Object> optionCache = new HashMap<>();
	private static Object heartDropsOption;
	private static Object offMode;
	private static Object semiMode;
	private static Object onMode;
	private static Boolean clientCursedRingEnderChestEnabled;

	private MaledictomDifficultyCompat() {}

	public static boolean isLoaded() {
		return ModList.get().isLoaded(MOD_ID);
	}

	public static HeartDropsMode getHeartDropsMode(Player player) {
		if (!isLoaded() || !initialize()) {
			return HeartDropsMode.DEFAULT;
		}

		try {
			if (player.level() instanceof ServerLevel serverLevel) {
				return resolveMode(getModeLevelMethod.invoke(null, serverLevel, heartDropsOption));
			}

			MinecraftServer server = player.getServer();

			if (server != null) {
				return resolveMode(getModeServerMethod.invoke(null, server, heartDropsOption));
			}
		} catch (Exception exception) {
			available = false;
			EnigmaticLegacy.LOGGER.error("Failed to fetch Maledictom Difficulty HEART_DROPS mode.");
			EnigmaticLegacy.LOGGER.catching(exception);
		}

		return HeartDropsMode.DEFAULT;
	}

	public static boolean isCursedRingDoubleDamageEnabled(Player player) {
		return getBoolean(player, "CURSED_RING_DOUBLE_DAMAGE", true);
	}

	public static boolean isCursedRingEternalFireEnabled(Player player) {
		return getBoolean(player, "CURSED_RING_ETERNAL_FIRE", true);
	}

	public static boolean isCursedRingEnderChestEnabled(Player player) {
		if (player.level().isClientSide) {
			return getClientBoolean("CURSED_RING_ENDER_CHEST", false);
		}

		return getBoolean(player, "CURSED_RING_ENDER_CHEST", true);
	}

	public static boolean isSeparateRingStorageEnabled(Player player) {
		return getBoolean(player, "ENDER_CHEST_NERF", true);
	}

	public static CursedRingNeutralAggroMode getCursedRingNeutralAggroMode(Player player) {
		if (!isLoaded() || !initialize()) {
			return CursedRingNeutralAggroMode.DEFAULT;
		}

		try {
			Object option = getOption("CURSED_RING_NEUTRAL_AGGRO");

			if (option == null) {
				return CursedRingNeutralAggroMode.DEFAULT;
			}

			if (player.level() instanceof ServerLevel serverLevel) {
				return resolveCursedRingNeutralAggroMode(getModeLevelMethod.invoke(null, serverLevel, option));
			}

			MinecraftServer server = player.getServer();

			if (server != null) {
				return resolveCursedRingNeutralAggroMode(getModeServerMethod.invoke(null, server, option));
			}
		} catch (Exception exception) {
			available = false;
			EnigmaticLegacy.LOGGER.error("Failed to fetch Maledictom Difficulty CURSED_RING_NEUTRAL_AGGRO mode.");
			EnigmaticLegacy.LOGGER.catching(exception);
		}

		return CursedRingNeutralAggroMode.DEFAULT;
	}

	private static HeartDropsMode resolveMode(Object mode) {
		if (mode == offMode) {
			return HeartDropsMode.OFF;
		} else if (mode == semiMode) {
			return HeartDropsMode.SEMI;
		} else if (mode == onMode) {
			return HeartDropsMode.ON;
		} else {
			return HeartDropsMode.DEFAULT;
		}
	}

	private static CursedRingNeutralAggroMode resolveCursedRingNeutralAggroMode(Object mode) {
		if (mode == offMode) {
			return CursedRingNeutralAggroMode.OFF;
		} else if (mode == semiMode) {
			return CursedRingNeutralAggroMode.SEMI;
		} else if (mode == onMode) {
			return CursedRingNeutralAggroMode.ON;
		} else {
			return CursedRingNeutralAggroMode.DEFAULT;
		}
	}

	private static boolean getBoolean(Player player, String optionName, boolean defaultValue) {
		if (!isLoaded() || !initialize()) {
			return defaultValue;
		}

		try {
			Object option = getOption(optionName);

			if (option == null) {
				return defaultValue;
			}

			if (player.level() instanceof ServerLevel serverLevel) {
				return (boolean) getBooleanLevelMethod.invoke(null, serverLevel, option);
			}

			MinecraftServer server = player.getServer();

			if (server != null) {
				return (boolean) getBooleanServerMethod.invoke(null, server, option);
			}
		} catch (Exception exception) {
			available = false;
			EnigmaticLegacy.LOGGER.error("Failed to fetch Maledictom Difficulty boolean option " + optionName + ".");
			EnigmaticLegacy.LOGGER.catching(exception);
		}

		return defaultValue;
	}

	private static boolean getClientBoolean(String optionName, boolean defaultValue) {
		Boolean integratedValue = getIntegratedServerBoolean(optionName);

		if (integratedValue != null) {
			return integratedValue;
		}

		if ("CURSED_RING_ENDER_CHEST".equals(optionName) && clientCursedRingEnderChestEnabled != null) {
			return clientCursedRingEnderChestEnabled;
		}

		return defaultValue;
	}

	private static Boolean getIntegratedServerBoolean(String optionName) {
		if (FMLEnvironment.dist != Dist.CLIENT || !isLoaded() || !initialize()) {
			return null;
		}

		try {
			Class<?> minecraftClass = Class.forName("net.minecraft.client.Minecraft");
			Object minecraft = minecraftClass.getMethod("getInstance").invoke(null);
			Object server = minecraftClass.getMethod("getSingleplayerServer").invoke(minecraft);

			if (server instanceof MinecraftServer minecraftServer) {
				Object option = getOption(optionName);

				if (option != null) {
					return (boolean) getBooleanServerMethod.invoke(null, minecraftServer, option);
				}
			}
		} catch (Exception exception) {
			// Local client query is best-effort only; fall back to synced cache/default.
		}

		return null;
	}

	public static void syncClientCursedRingEnderChest(boolean enabled) {
		clientCursedRingEnderChestEnabled = enabled;
	}

	public static void clearClientState() {
		clientCursedRingEnderChestEnabled = null;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	private static Object getOption(String optionName) {
		if (optionCache.containsKey(optionName)) {
			return optionCache.get(optionName);
		}

		try {
			Object option = Enum.valueOf(optionEnumClass, optionName);
			optionCache.put(optionName, option);
			return option;
		} catch (IllegalArgumentException exception) {
			EnigmaticLegacy.LOGGER.warn("Maledictom Difficulty option " + optionName + " is not available.");
			optionCache.put(optionName, null);
			return null;
		}
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	private static boolean initialize() {
		if (initializationAttempted) {
			return available;
		}

		initializationAttempted = true;

		try {
			Class<?> apiClass = Class.forName("com.optimus.maledictomdifficulty.api.DifficultyIntegrationApi");
			Class<?> optionClass = Class.forName("com.optimus.maledictomdifficulty.data.DifficultyOption");
			Class<?> modeClass = Class.forName("com.optimus.maledictomdifficulty.data.TriStateValue");
			optionEnumClass = (Class<? extends Enum>) optionClass.asSubclass(Enum.class);
			Class<? extends Enum> modeEnumClass = (Class<? extends Enum>) modeClass.asSubclass(Enum.class);

			getModeLevelMethod = apiClass.getMethod("getMode", ServerLevel.class, optionClass);
			getModeServerMethod = apiClass.getMethod("getMode", MinecraftServer.class, optionClass);
			getBooleanLevelMethod = apiClass.getMethod("getBoolean", ServerLevel.class, optionClass);
			getBooleanServerMethod = apiClass.getMethod("getBoolean", MinecraftServer.class, optionClass);
			heartDropsOption = Enum.valueOf(optionEnumClass, "HEART_DROPS");
			offMode = Enum.valueOf(modeEnumClass, "OFF");
			semiMode = Enum.valueOf(modeEnumClass, "SEMI");
			onMode = Enum.valueOf(modeEnumClass, "ON");
			available = true;
		} catch (Exception exception) {
			available = false;
			EnigmaticLegacy.LOGGER.error("Failed to initialize Maledictom Difficulty compatibility.");
			EnigmaticLegacy.LOGGER.catching(exception);
		}

		return available;
	}

	public enum HeartDropsMode {
		DEFAULT,
		OFF,
		SEMI,
		ON
	}

	public enum CursedRingNeutralAggroMode {
		DEFAULT,
		OFF,
		SEMI,
		ON
	}
}
