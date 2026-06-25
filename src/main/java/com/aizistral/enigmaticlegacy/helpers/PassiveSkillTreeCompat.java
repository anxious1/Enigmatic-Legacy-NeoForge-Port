package com.aizistral.enigmaticlegacy.helpers;

import java.lang.reflect.Method;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;

import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.ModList;

public class PassiveSkillTreeCompat {
	private static final String MOD_ID = "skilltree";

	private static boolean initializationAttempted;
	private static boolean available;
	private static Method getOrNullMethod;
	private static Method getCurrentLevelMethod;

	private PassiveSkillTreeCompat() {}

	public static boolean isLoaded() {
		return ModList.get().isLoaded(MOD_ID);
	}

	public static int getPlayerLevel(Player player) {
		if (!isLoaded()) {
			return 0;
		}

		if (!initialize()) {
			return 0;
		}

		try {
			Object playerSkills = getOrNullMethod.invoke(null, player);

			if (playerSkills == null) {
				return 0;
			}

			return (Integer) getCurrentLevelMethod.invoke(playerSkills);
		} catch (Exception exception) {
			available = false;
			EnigmaticLegacy.LOGGER.error("Failed to fetch Passive Skill Tree player level.");
			EnigmaticLegacy.LOGGER.catching(exception);
			return 0;
		}
	}

	private static boolean initialize() {
		if (initializationAttempted) {
			return available;
		}

		initializationAttempted = true;

		try {
			Class<?> providerClass = Class.forName("daripher.skilltree.capability.skill.PlayerSkillsProvider");
			Class<?> skillsClass = Class.forName("daripher.skilltree.capability.skill.IPlayerSkills");

			getOrNullMethod = providerClass.getMethod("getOrNull", Player.class);
			getCurrentLevelMethod = skillsClass.getMethod("getCurrentLevel");
			available = true;
		} catch (Exception exception) {
			available = false;
			EnigmaticLegacy.LOGGER.error("Failed to initialize Passive Skill Tree compatibility.");
			EnigmaticLegacy.LOGGER.catching(exception);
		}

		return available;
	}
}
