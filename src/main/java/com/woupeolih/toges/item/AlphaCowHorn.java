package com.woupeolih.toges.item;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

public class AlphaCowHorn extends SwordItem {
	private static final Tier TIER = new Tier() {
		@Override
		public int getUses() {
			return 145;
		}

		@Override
		public float getSpeed() {
			return 8f;
		}

		@Override
		public float getAttackDamageBonus() {
			return 6f;
		}

		@Override
		public TagKey<Block> getIncorrectBlocksForDrops() {
			return BlockTags.INCORRECT_FOR_IRON_TOOL;
		}

		@Override
		public int getEnchantmentValue() {
			return 22;
		}

		@Override
		public Ingredient getRepairIngredient() {
			return  Ingredient.of(new ItemStack(Items.GOAT_HORN));
		}
	};

	public AlphaCowHorn() {
		super(TIER, new Properties().attributes(SwordItem.createAttributes(TIER, -1, 1.8f - 4f)));
	}
}
