package com.woupeolih.toges.item;

import com.woupeolih.toges.Toges;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

public abstract class SigmaPigArmor extends ArmorItem {
	/** Durability multiplier per armor slot, indexed by EquipmentSlot#getIndex (feet, legs, chest, head). */
	private static final int[] DURABILITY_PER_SLOT = new int[]{7, 6, 5, 10};
	/** Defense points per armor slot, indexed by EquipmentSlot#getIndex (feet, legs, chest, head). */
	private static final int[] DEFENSE_PER_SLOT = new int[]{3, 5, 7, 2};
	private static final int DURABILITY_MULTIPLIER = 25;

	private static final Holder<ArmorMaterial> MATERIAL = Holder.direct(new ArmorMaterial(
			createDefense(),
			25,
			SoundEvents.ARMOR_EQUIP_LEATHER,
			() -> Ingredient.of(new ItemStack(Items.MUD)),
			List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(Toges.MODID, "sigma_pig_armor"))),
			1f,
			0.05f));

	public SigmaPigArmor(Type type, Properties properties) {
		super(MATERIAL, type, properties.durability(DURABILITY_PER_SLOT[type.getSlot().getIndex()] * DURABILITY_MULTIPLIER));
	}

	private static Map<Type, Integer> createDefense() {
		EnumMap<Type, Integer> defense = new EnumMap<>(Type.class);
		defense.put(Type.BOOTS, DEFENSE_PER_SLOT[EquipmentSlot.FEET.getIndex()]);
		defense.put(Type.LEGGINGS, DEFENSE_PER_SLOT[EquipmentSlot.LEGS.getIndex()]);
		defense.put(Type.CHESTPLATE, DEFENSE_PER_SLOT[EquipmentSlot.CHEST.getIndex()]);
		defense.put(Type.HELMET, DEFENSE_PER_SLOT[EquipmentSlot.HEAD.getIndex()]);
		return defense;
	}

	public static class Boots extends SigmaPigArmor {
		public Boots() {
			super(Type.BOOTS, new Properties());
		}

		@Override
		public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
			return ResourceLocation.fromNamespaceAndPath(Toges.MODID, "textures/models/armor/sigma_pig_armor_layer_main.png");
		}

		@Override
		public boolean makesPiglinsNeutral(ItemStack itemstack, LivingEntity entity) {
			return false;
		}

		@Override
		public boolean canWalkOnPowderedSnow(ItemStack itemstack, LivingEntity entity) {
			return true;
		}
	}
}
