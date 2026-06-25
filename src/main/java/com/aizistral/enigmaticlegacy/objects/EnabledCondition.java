package com.aizistral.enigmaticlegacy.objects;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.config.OmniconfigHandler;
import com.mojang.serialization.MapCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.minecraft.core.registries.BuiltInRegistries;

/**
 * Condition that checks whether item is instance of IPerhaps, and if it is,
 * whether or not it is enabled. Used to disable recipes for items disabled
 * in config.
 * @author Integral
 */

public class EnabledCondition implements ICondition {
	public static final MapCodec<EnabledCondition> CODEC = ResourceLocation.CODEC.fieldOf("item").xmap(EnabledCondition::new, condition -> condition.item);
	private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID, "is_enabled");
	private final ResourceLocation item;

	public EnabledCondition(ResourceLocation item) {
		this.item = item;
	}

	@Override
	public boolean test(IContext context) {
		Item item = BuiltInRegistries.ITEM.getValue(this.item);

		if (this.item.toString().equals(EnigmaticLegacy.MODID + ":bonuswoolrecipes"))
			return OmniconfigHandler.bonusWoolRecipesEnabled.getValue();
		else
			return OmniconfigHandler.isItemEnabled(item);
	}

	@Override
	public MapCodec<? extends ICondition> codec() {
		return CODEC;
	}
}

