package com.woupeolih.toges.item;

import com.woupeolih.toges.Toges;
import java.util.Map;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

/**
 * 26.4: ArmorItem and getArmorTexture were removed. The helmet is now a plain Item whose
 * EQUIPPABLE/attributes/durability come from Item.Properties#humanoidArmor; its texture is
 * provided by assets/toges/equipment/toge_armor.json + textures/entity/equipment/humanoid/.
 */
public class TogeArmor extends Item {
	public static final TagKey<Item> REPAIR_ITEMS = ItemTags.create(Identifier.fromNamespaceAndPath(Toges.MODID, "toge_tool_repair"));
	public static final ResourceKey<EquipmentAsset> ASSET_ID = ResourceKey.create(
			EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(Toges.MODID, "toge_armor"));

	// 272 * ArmorType.HELMET#unitDurability(11) = 2992, matching the old 16 * 187 helmet durability.
	public static final ArmorMaterial MATERIAL = new ArmorMaterial(
			272,
			Map.of(
					ArmorType.BOOTS, 10,
					ArmorType.LEGGINGS, 5,
					ArmorType.CHESTPLATE, 7,
					ArmorType.HELMET, 10),
			30,
			SoundEvents.ARMOR_EQUIP_CHAIN,
			3.0F,
			0.2F,
			REPAIR_ITEMS,
			ASSET_ID);

	public TogeArmor(Item.Properties properties) {
		super(properties);
	}

	public static class Helmet extends TogeArmor {
		public Helmet(Item.Properties properties) {
			super(properties);
		}
	}
}
