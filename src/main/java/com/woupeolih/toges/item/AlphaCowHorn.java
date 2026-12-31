package com.woupeolih.toges.item;

import com.woupeolih.toges.Toges;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

public class AlphaCowHorn extends Item {
	// 26.4: SwordItem/Tier were removed; sword behaviour comes from Item.Properties#sword(ToolMaterial, ...).
	public static final ToolMaterial TIER = new ToolMaterial(
			BlockTags.INCORRECT_FOR_IRON_TOOL,
			145,
			8f,
			6f,
			22,
			ItemTags.create(Identifier.fromNamespaceAndPath(Toges.MODID, "alpha_cow_horn_repair")));

	public AlphaCowHorn(Item.Properties properties) {
		super(properties);
	}
}
