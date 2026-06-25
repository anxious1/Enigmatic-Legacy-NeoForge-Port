package com.aizistral.enigmaticlegacy.api.materials;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.etherium.core.IEtheriumConfig;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

public final class EnigmaticArmorMaterials {
	public static final Holder<ArmorMaterial> ETHERIUM = Holder.direct(create("etherium", 24,
			SoundEvents.ARMOR_EQUIP_IRON, 4F, 0, () -> getEtheriumConfig().getRepairMaterial(),
			Map.of(ArmorItem.Type.BOOTS, 4, ArmorItem.Type.LEGGINGS, 7, ArmorItem.Type.CHESTPLATE, 9, ArmorItem.Type.HELMET, 4)));

	private static IEtheriumConfig etheriumConfig;

	private EnigmaticArmorMaterials() {
	}

	private static ArmorMaterial create(String name, int enchantability, Holder<SoundEvent> equipSound, float toughness, float knockbackResistance,
			Supplier<Ingredient> repairMaterial, Map<ArmorItem.Type, Integer> defense) {
		return new ArmorMaterial(new EnumMap<>(defense), enchantability, equipSound, repairMaterial,
				List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID, name))), toughness, knockbackResistance);
	}

	public static IEtheriumConfig getEtheriumConfig() {
		return etheriumConfig;
	}

	public static void setEtheriumConfig(IEtheriumConfig config) {
		etheriumConfig = Objects.requireNonNull(config);
	}

}
