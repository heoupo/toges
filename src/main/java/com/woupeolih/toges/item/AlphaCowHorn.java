package com.woupeolih.toges.item;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

public class AlphaCowHorn extends SwordItem {
	public AlphaCowHorn() {
		super(new Tier() {
			public int getUses() {
				return 145;
			}

			public float getSpeed() {
				return 8f;
			}

			public float getAttackDamageBonus() {
				return 6f;
			}

			public int getLevel() {
				return 2;
			}

			public int getEnchantmentValue() {
				return 22;
			}

			public Ingredient getRepairIngredient() {
				return  Ingredient.of(new ItemStack(Items.GOAT_HORN));
			}
		}, -1, 1.8f - 4f, new Properties());
	}
}