package com.aizistral.enigmaticlegacy.registries;

import com.aizistral.enigmaticlegacy.api.generic.ConfigurableItem;

import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;

public class EnigmaticEnchantments extends AbstractRegistry<Enchantment> {
	private static final EnigmaticEnchantments INSTANCE = new EnigmaticEnchantments();

	@ConfigurableItem("Sharpshooter Enchantment")
	public static Enchantment SHARPSHOOTER;

	@ConfigurableItem("Ceaseless Enchantment")
	public static Enchantment CEASELESS;

	@ConfigurableItem("Torrent Enchantment")
	public static Enchantment TORRENT;

	@ConfigurableItem("Wrath Enchantment")
	public static Enchantment WRATH;

	@ConfigurableItem("Slayer Enchantment")
	public static Enchantment SLAYER;

	@ConfigurableItem("Curse of Nemesis")
	public static Enchantment NEMESIS;

	@ConfigurableItem("Curse of Eternal Binding")
	public static Enchantment ETERNAL_BINDING;

	@ConfigurableItem("Curse of Sorrow")
	public static Enchantment SORROW;

	private EnigmaticEnchantments() {
		super(BuiltInRegistries.ENCHANTMENT);

		this.register("sharpshooter", () -> SHARPSHOOTER = placeholder("sharpshooter", 5, EquipmentSlotGroup.MAINHAND));
		this.register("ceaseless", () -> CEASELESS = placeholder("ceaseless", 1, EquipmentSlotGroup.MAINHAND));
		this.register("nemesis", () -> NEMESIS = placeholder("nemesis", 3, EquipmentSlotGroup.MAINHAND));
		this.register("torrent", () -> TORRENT = placeholder("torrent", 5, EquipmentSlotGroup.MAINHAND));
		this.register("wrath", () -> WRATH = placeholder("wrath", 5, EquipmentSlotGroup.MAINHAND));
		this.register("slayer", () -> SLAYER = placeholder("slayer", 5, EquipmentSlotGroup.MAINHAND));
		this.register("eternal_binding", () -> ETERNAL_BINDING = placeholder("eternal_binding", 1, EquipmentSlotGroup.ARMOR));
		this.register("sorrow", () -> SORROW = placeholder("sorrow", 3, EquipmentSlotGroup.ARMOR));
	}

	private static Enchantment placeholder(String name, int maxLevel, EquipmentSlotGroup... slots) {
		var supportedItems = HolderSet.direct(BuiltInRegistries.ITEM.wrapAsHolder(Items.BOOK));
		var definition = Enchantment.definition(supportedItems, 1, maxLevel,
				Enchantment.constantCost(1), Enchantment.constantCost(50), 1, slots);
		return Enchantment.enchantment(definition)
				.withCustomName(component -> Component.translatable("enchantment." + MODID + "." + name))
				.build(ResourceLocation.fromNamespaceAndPath(MODID, name));
	}

	public static float torrentBonusDamageByCreature(int level) {
		return level * 2.5F;
	}

	public static float wrathBonusDamageByCreature(int level) {
		return level * 3.0F;
	}

	public static float slayerBonusDamageByCreature(int level) {
		return level * 2.0F;
	}
}
