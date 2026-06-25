package com.aizistral.enigmaticlegacy.registries;

import java.util.function.Supplier;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.client.Quote;
import com.mojang.serialization.Codec;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

public abstract class AbstractRegistry<T> {
	protected static final String MODID = EnigmaticLegacy.MODID;
	private final DeferredRegister<T> register;

	protected AbstractRegistry(ResourceKey<Registry<T>> registry) {
		this.register = DeferredRegister.create(registry, MODID);
		this.register.register(EnigmaticLegacy.getModEventBus());
		EnigmaticLegacy.getModEventBus().addListener(this::onRegisterEvent);
	}

	@SuppressWarnings("unchecked")
	protected AbstractRegistry(Registry<T> registry) {
		this((ResourceKey<Registry<T>>) registry.key());
	}

	protected void register(String name, Supplier<T> supplier) {
		this.register.register(name, supplier);
	}

	private void onRegisterEvent(RegisterEvent event) {
		if (event.getRegistryKey() == this.register.getRegistryKey()) {
			this.onRegister(event);
		}
	}

	/**
	 * Called when {@link RegisterEvent} for appropriate registry is dispatched.
	 * @param event
	 */

	protected void onRegister(RegisterEvent event) {
		// NO-OP
	}

}
