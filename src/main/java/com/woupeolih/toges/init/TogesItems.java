package com.woupeolih.toges.init;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.item.*;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.*;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Function;
import java.util.function.UnaryOperator;

public class TogesItems {
	public static final DeferredRegister.Items REGISTRY = DeferredRegister.createItems(Toges.MODID);

	// 26.4: repair items are tag based and equipment/tool attributes live in Item.Properties.
	public static final TagKey<Item> LIGHTNINGSTONE_REPAIR = ItemTags.create(
			net.minecraft.resources.Identifier.fromNamespaceAndPath(Toges.MODID, "lightningstone_tool_repair"));

	public static final DeferredHolder<Item, ? extends Item> ALPHA_COW_HORN = item("alpha_cow_horn", AlphaCowHorn::new,
			properties -> properties.sword(AlphaCowHorn.TIER, -1.0F, 1.8F - 4.0F));
	public static final DeferredHolder<Item, ? extends Item> SIGMA_PIG_BOOTS = item("sigma_pig_boots", SigmaPigArmor.Boots::new,
			properties -> properties.humanoidArmor(SigmaPigArmor.MATERIAL, ArmorType.BOOTS).durability(175));
	public static final DeferredHolder<Item, ? extends Item> CHUCKLE_VANGUARD_GLAVIE = item("chuckle_vanguard_glavie", ChucklVanguardGlavie::new,
			properties -> properties.sword(ChucklVanguardGlavie.TIER, -1.0F, 1.4F - 4.0F));
	public static final DeferredHolder<Item, ? extends Item> CHUCKLESKULL_SKULL = item("chuckleskull_skull",
			properties -> new StandingAndWallBlockItem(TogesBlocks.CHUCKLESKULL_SKULL.get(), TogesBlocks.CHUCKLESKULL_WALL_SKULL.get(),
					Direction.DOWN, properties),
			properties -> properties.rarity(Rarity.UNCOMMON).useBlockDescriptionPrefix());
	public static final DeferredHolder<Item, ? extends Item> TOGE_HELMET = item("toge_helmet", TogeArmor.Helmet::new,
			properties -> properties.humanoidArmor(TogeArmor.MATERIAL, ArmorType.HELMET).durability(2992));
	public static final DeferredHolder<Item, ? extends Item> TOGE_STAVES = item("toge_staves", TogeStaves::new,
			properties -> properties.stacksTo(1).fireResistant().durability(9178).rarity(Rarity.EPIC).repairable(TogeArmor.REPAIR_ITEMS));
	public static final DeferredHolder<Item, ? extends Item> TOGE_BRUSH = item("toge_brush", TogeBrush::new,
			properties -> properties.stacksTo(1).durability(800).rarity(Rarity.EPIC).enchantable(15).repairable(TogeArmor.REPAIR_ITEMS));
	public static final DeferredHolder<Item, ? extends Item> TOGE_COLLOID = item("toge_colloid", TogeColloid::new,
			properties -> properties.stacksTo(64).rarity(Rarity.EPIC).food(TogesFoods.TOGE_COLLOID)
					.component(DataComponents.CONSUMABLE, TogesFoods.TOGE_COLLOID_CONSUMABLE));
	public static final DeferredHolder<Item, ? extends Item> TOGES_LETTER = item("toges_letter", TogesLetter::new,
			properties -> properties.stacksTo(1).rarity(Rarity.EPIC).fireResistant());
	public static final DeferredHolder<Item, ? extends Item> LIGHTNINGSTONE = item("lightningstone",
			Item::new, properties -> properties.stacksTo(64).rarity(Rarity.COMMON));
	public static final DeferredHolder<Item, ? extends Item> LIGHTNINGSTONE_BLOCK = block(TogesBlocks.LIGHTNINGSTONE_BLOCK);
	public static final DeferredHolder<Item, ? extends Item> LIGHTNINGSTONE_BUZZER = block(TogesBlocks.LIGHTNINGSTONE_BUZZER);
	public static final DeferredHolder<Item, ? extends Item> LIGHTNINGSTONE_BEAM_DISPENSER = item("lightningstone_beam_dispenser", LightningstoneBeamDispenser::new,
			properties -> properties.stacksTo(1).fireResistant().durability(325).rarity(Rarity.RARE).equippable(EquipmentSlot.HEAD).repairable(LIGHTNINGSTONE_REPAIR));
	public static final DeferredHolder<Item, ? extends Item> LIGHTNINGSTONE_EAST_BEAST_MODIFIED_HEAD = item("lightningstone_east_beast_modified_head", LightningstoneEastBeastModifiedHead::new,
			properties -> properties.stacksTo(1).fireResistant().durability(325).rarity(Rarity.EPIC).equippable(EquipmentSlot.HEAD).repairable(LIGHTNINGSTONE_REPAIR));
	public static final DeferredHolder<Item, ? extends Item> MUSIC_DISC_TOGE = item("music_disc_toge", Item::new,
			properties -> properties.fireResistant().stacksTo(1).rarity(Rarity.EPIC).jukeboxPlayable(TogesJukeboxSongs.TOGE_MUSIC));
	public static final DeferredHolder<Item, ? extends Item> MUSIC_DISC_LIGHTNINGSTONE_EAST_BEAST = item("music_disc_lightningstone_east_beast", Item::new,
			properties -> properties.fireResistant().stacksTo(1).rarity(Rarity.EPIC).jukeboxPlayable(TogesJukeboxSongs.LIGHTNINGSTONE_EAST_BEAST_MUSIC));
	public static final DeferredHolder<Item, ? extends Item> TOGE_HEAD = item("toge_head",
			properties -> new StandingAndWallBlockItem(TogesBlocks.TOGE_HEAD.get(), TogesBlocks.TOGE_WALL_HEAD.get(), Direction.DOWN, properties),
			properties -> properties.rarity(Rarity.EPIC).useBlockDescriptionPrefix());

	public static final DeferredHolder<Item, ? extends Item> TOGES_PORTAL_BLOCK = block(TogesBlocks.TOGES_PORTAL_BLOCK);

	public static final DeferredHolder<Item, ? extends Item> TOGE_SPAWN_EGG = spawnEgg("toge_spawn_egg", TogesEntityType.TOGE, Rarity.EPIC);
	public static final DeferredHolder<Item, ? extends Item> TOGE_NECROMANCER_SPAWN_EGG = spawnEgg("toge_necromancer_spawn_egg", TogesEntityType.TOGE_NECROMANCER, Rarity.EPIC);
	public static final DeferredHolder<Item, ? extends Item> LIGHTNINGSTONE_EAST_BEAST_SPAWN_EGG = spawnEgg("lightningstone_east_beast_spawn_egg", TogesEntityType.LIGHTNINGSTONE_EAST_BEAST, Rarity.EPIC);
	public static final DeferredHolder<Item, ? extends Item> SIGMA_PIG_SPAWN_EGG = spawnEgg("sigma_pig_spawn_egg", TogesEntityType.SIGMA_PIG);
	public static final DeferredHolder<Item, ? extends Item> ALPHA_COW_SPAWN_EGG = spawnEgg("alpha_cow_spawn_egg", TogesEntityType.ALPHA_COW);
	public static final DeferredHolder<Item, ? extends Item> CHAD_WOLF_SPAWN_EGG = spawnEgg("chad_wolf_spawn_egg", TogesEntityType.CHAD_WOLF);
	public static final DeferredHolder<Item, ? extends Item> ROTSPITE_SPAWN_EGG = spawnEgg("rotspite_spawn_egg", TogesEntityType.ROTSPITE);
	public static final DeferredHolder<Item, ? extends Item> CHUCKLESKULL_SPAWN_EGG = spawnEgg("chuckleskull_spawn_egg", TogesEntityType.CHUCKLESKULL);
	public static final DeferredHolder<Item, ? extends Item> ARMORED_SPITE_SPAWN_EGG = spawnEgg("armored_spite_spawn_egg", TogesEntityType.ARMORED_SPITE);
	public static final DeferredHolder<Item, ? extends Item> CHUCKLE_VANGUARD_SPAWN_EGG = spawnEgg("chuckle_vanguard_spawn_egg", TogesEntityType.CHUCKLE_VANGUARD);
	public static final DeferredHolder<Item, ? extends Item> TEMPERED_ROTSPITE_SPAWN_EGG = spawnEgg("tempered_rotspite_spawn_egg", TogesEntityType.TEMPERED_ROTSPITE);
	public static final DeferredHolder<Item, ? extends Item> TEMPERED_CHUCKLESKULL_SPAWN_EGG = spawnEgg("tempered_chuckleskull_spawn_egg", TogesEntityType.TEMPERED_CHUCKLESKULL);
	public static final DeferredHolder<Item, ? extends Item> TEMPERED_ARMORED_SPITE_SPAWN_EGG = spawnEgg("tempered_armored_spite_spawn_egg", TogesEntityType.TEMPERED_ARMORED_SPITE);
	public static final DeferredHolder<Item, ? extends Item> TEMPERED_CHUCKLE_VANGUARD_SPAWN_EGG = spawnEgg("tempered_chuckle_vanguard_spawn_egg", TogesEntityType.TEMPERED_CHUCKLE_VANGUARD);
	public static final DeferredHolder<Item, ? extends Item> MUSCLE_LIGHTNINGSTONE_CUBE_WING_SPAWN_EGG = spawnEgg("muscle_lightningstone_cube_wing_spawn_egg", TogesEntityType.MUSCLE_LIGHTNINGSTONE_CUBE_WING, Rarity.RARE);
	public static final DeferredHolder<Item, ? extends Item> LIGHTNINGSTONE_EAST_WEST_SOUTH_NORTH_DISPENSER_SPAWN_EGG = spawnEgg("lightningstone_east_west_south_north_dispenser_spawn_egg", TogesEntityType.LIGHTNINGSTONE_EAST_WEST_SOUTH_NORTH_DISPENSER);
	public static final DeferredHolder<Item, ? extends Item> LIGHTNINGSTONE_EAST_WEST_SOUTH_NORTH_DISPENSER_GOLEM_SPAWN_EGG = spawnEgg("lightningstone_east_west_south_north_dispenser_golem_spawn_egg", TogesEntityType.LIGHTNINGSTONE_EAST_WEST_SOUTH_NORTH_DISPENSER_GOLEM, Rarity.RARE);

	private static <I extends Item> DeferredHolder<Item, ? extends Item> item(String name, Function<Item.Properties, ? extends I> factory) {
		return REGISTRY.registerItem(name, factory);
	}

	private static <I extends Item> DeferredHolder<Item, ? extends Item> item(String name, Function<Item.Properties, ? extends I> factory, UnaryOperator<Item.Properties> properties) {
		return REGISTRY.registerItem(name, factory, properties);
	}

	private static DeferredHolder<Item, ? extends Item> block(DeferredBlock<? extends Block> block) {
		return REGISTRY.registerItem(block.getId().getPath(), properties -> new BlockItem(block.get(), properties),
				properties -> properties.useBlockDescriptionPrefix());
	}

	private static DeferredHolder<Item, ? extends Item> spawnEgg(String name, DeferredHolder<EntityType<?>, ? extends EntityType<?>> entityType) {
		return spawnEgg(name, entityType, Rarity.COMMON);
	}

	private static DeferredHolder<Item, ? extends Item> spawnEgg(String name, DeferredHolder<EntityType<?>, ? extends EntityType<?>> entityType, Rarity rarity) {
		return item(name, SpawnEggItem::new, properties -> properties.rarity(rarity).spawns(entityType.get())
				.dispensed(DispenseBehaviorIds.SPAWN_EGG));
	}
}
