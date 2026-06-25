package net.neoforged.neoforge.common;

import java.util.function.Supplier;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.fluids.FluidType;

public final class ForgeMod {
	public static final Supplier<Attribute> SWIM_SPEED = () -> NeoForgeMod.SWIM_SPEED.value();
	public static final Supplier<Attribute> ENTITY_GRAVITY = () -> Attributes.GRAVITY.value();
	public static final Supplier<Attribute> BLOCK_REACH = () -> Attributes.BLOCK_INTERACTION_RANGE.value();
	public static final Supplier<FluidType> WATER_TYPE = () -> NeoForgeMod.WATER_TYPE.value();

	private ForgeMod() {
	}
}
