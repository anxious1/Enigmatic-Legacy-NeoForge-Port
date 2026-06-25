package com.aizistral.enigmaticlegacy.registries;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.api.generic.ModRegistry;
import com.aizistral.enigmaticlegacy.gui.containers.EnderChestProgressionContainer;
import com.aizistral.enigmaticlegacy.gui.containers.LoreInscriberContainer;
import com.aizistral.enigmaticlegacy.gui.containers.RingStorageContainer;

import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.ObjectHolder;

public class EnigmaticMenus extends AbstractRegistry<MenuType<?>> {
	private static final EnigmaticMenus INSTANCE = new EnigmaticMenus();

	@ObjectHolder(value = MODID + ":lore_inscriber_container", registryName = "menu")
	public static final MenuType<LoreInscriberContainer> LORE_INSCRIBER_CONTAINER = null;

	@ObjectHolder(value = MODID + ":ring_storage_container", registryName = "menu")
	public static final MenuType<RingStorageContainer> RING_STORAGE_CONTAINER = null;

	@ObjectHolder(value = MODID + ":ender_chest_progression_container", registryName = "menu")
	public static final MenuType<EnderChestProgressionContainer> ENDER_CHEST_PROGRESSION_CONTAINER = null;

	private EnigmaticMenus() {
		super(BuiltInRegistries.MENU);
		this.register("lore_inscriber_container", () -> new MenuType<>(LoreInscriberContainer::new, FeatureFlags.DEFAULT_FLAGS));
		this.register("ring_storage_container", () -> IMenuTypeExtension.create((id, inventory, data) -> new RingStorageContainer(id, inventory, data.readVarInt())));
		this.register("ender_chest_progression_container", () -> IMenuTypeExtension.create((id, inventory, data) -> new EnderChestProgressionContainer(id, inventory, data.readVarInt(), data.readVarInt())));
	}

}
