package com.woupeolih.toges.item;

import com.woupeolih.toges.Toges;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

public class ChucklVanguardGlavie extends Item {
	// 26.4: SwordItem/Tier were removed; sword behaviour comes from Item.Properties#sword(ToolMaterial, ...).
	public static final ToolMaterial TIER = new ToolMaterial(
			BlockTags.INCORRECT_FOR_DIAMOND_TOOL,
			325,
			8f,
			12f,
			22,
			ItemTags.create(Identifier.fromNamespaceAndPath(Toges.MODID, "chuckle_vanguard_glavie_repair")));

	public ChucklVanguardGlavie(Item.Properties properties) {
		super(properties);
	}
}
