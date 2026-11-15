package com.woupeolih.toges.item;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

public class ChucklVanguardGlavie extends SwordItem {
	public ChucklVanguardGlavie() {
		super(new Tier() {
			public int getUses() {
				return 325;
			}

			public float getSpeed() {
				return 8f;
			}

			public float getAttackDamageBonus() {
				return 12f;
			}

			public int getLevel() {
				return 3;
			}

			public int getEnchantmentValue() {
				return 22;
			}

			public Ingredient getRepairIngredient() {
				return  Ingredient.of(new ItemStack(Items.IRON_INGOT));
			}
		}, -1, 1.4f - 4f, new Properties());
	}
}