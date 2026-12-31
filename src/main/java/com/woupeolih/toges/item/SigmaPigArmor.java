package com.woupeolih.toges.item;

import com.woupeolih.toges.Toges;
import java.util.Map;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.entity.LivingEntity;

/**
 * 26.4: ArmorItem and getArmorTexture were removed. The boots are now a plain Item whose
 * EQUIPPABLE/attributes/durability come from Item.Properties#humanoidArmor; its texture is
 * provided by assets/toges/equipment/sigma_pig_armor.json + textures/entity/equipment/humanoid/.
 * 26.4: ArmorItem#canWalkOnPowderedSnow 已随 ArmorItem 删除；新版接口是 NeoForge 的
 * {@code IItemExtension#canWalkOnPowderedSnow(ItemStack, LivingEntity)}。PowderSnowBlock 仍会
 * 通过 {@code livingEntity.getItemBySlot(EquipmentSlot.FEET).canWalkOnPowderedSnow(livingEntity)}
 * 查询靴子，因此泥猪蹄覆盖该接口即可恢复 1.21.1 的细雪行走能力。
 */
public class SigmaPigArmor extends Item {
	public static final TagKey<Item> REPAIR_ITEMS = ItemTags.create(Identifier.fromNamespaceAndPath(Toges.MODID, "sigma_pig_armor_repair"));
	public static final ResourceKey<EquipmentAsset> ASSET_ID = ResourceKey.create(
			EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(Toges.MODID, "sigma_pig_armor"));

	public static final ArmorMaterial MATERIAL = new ArmorMaterial(
			13,
			Map.of(
					ArmorType.BOOTS, 3,
					ArmorType.LEGGINGS, 5,
					ArmorType.CHESTPLATE, 7,
					ArmorType.HELMET, 2),
			25,
			SoundEvents.ARMOR_EQUIP_LEATHER,
			1.0F,
			0.05F,
			REPAIR_ITEMS,
			ASSET_ID);

	public SigmaPigArmor(Item.Properties properties) {
		super(properties);
	}

	public static class Boots extends SigmaPigArmor {
		public Boots(Item.Properties properties) {
			super(properties);
		}

		/**
		 * 26.4 alternative to the removed ArmorItem hook: NeoForge's IItemExtension is queried by
		 * {@code PowderSnowBlock.canEntityWalkOnPowderSnow} for the FEET slot item stack.
		 */
		@Override
		public boolean canWalkOnPowderedSnow(ItemStack stack, LivingEntity wearer) {
			return true;
		}
	}
}
