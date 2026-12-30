package com.woupeolih.toges.init;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.item.*;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class TogesItems {
	public static final DeferredRegister<Item> REGISTRY = DeferredRegister.create(BuiltInRegistries.ITEM, Toges.MODID);
	public static final DeferredHolder<Item, Item> ALPHA_COW_HORN = REGISTRY.register("alpha_cow_horn", () -> new AlphaCowHorn());
	public static final DeferredHolder<Item, Item> SIGMA_PIG_BOOTS = REGISTRY.register("sigma_pig_boots", () -> new SigmaPigArmor.Boots());
	public static final DeferredHolder<Item, Item> CHUCKLE_VANGUARD_GLAVIE = REGISTRY.register("chuckle_vanguard_glavie", () -> new ChucklVanguardGlavie());
	public static final DeferredHolder<Item, Item> CHUCKLESKULL_SKULL = REGISTRY.register("chuckleskull_skull", () -> new StandingAndWallBlockItem(TogesBlocks.CHUCKLESKULL_SKULL.get(), TogesBlocks.CHUCKLESKULL_WALL_SKULL.get(), new Item.Properties().rarity(Rarity.UNCOMMON), Direction.DOWN));
	public static final DeferredHolder<Item, Item> TOGE_HELMET = REGISTRY.register("toge_helmet", () -> new TogeArmor.Helmet());
	public static final DeferredHolder<Item, Item> TOGE_STAVES = REGISTRY.register("toge_staves", () -> new TogeStaves());
	public static final DeferredHolder<Item, Item> TOGE_BRUSH = REGISTRY.register("toge_brush", () -> new TogeBrush());
	public static final DeferredHolder<Item, Item> TOGE_COLLOID = REGISTRY.register("toge_colloid", () -> new TogeColloid());
	public static final DeferredHolder<Item, Item> TOGES_LETTER = REGISTRY.register("toges_letter", () -> new TogesLetter());
	public static final DeferredHolder<Item, Item> LIGHTNINGSTONE = REGISTRY.register("lightningstone", () -> new Item(new Item.Properties().stacksTo(64).rarity(Rarity.COMMON)));
	public static final DeferredHolder<Item, Item> LIGHTNINGSTONE_BLOCK = block(TogesBlocks.LIGHTNINGSTONE_BLOCK);
	public static final DeferredHolder<Item, Item> LIGHTNINGSTONE_BUZZER = block(TogesBlocks.LIGHTNINGSTONE_BUZZER);
	public static final DeferredHolder<Item, Item> LIGHTNINGSTONE_BEAM_DISPENSER = REGISTRY.register("lightningstone_beam_dispenser", () -> new LightningstoneBeamDispenser());
	public static final DeferredHolder<Item, Item> LIGHTNINGSTONE_EAST_BEAST_MODIFIED_HEAD = REGISTRY.register("lightningstone_east_beast_modified_head", () -> new LightningstoneEastBeastModifiedHead());
	public static final DeferredHolder<Item, Item> MUSIC_DISC_TOGE = REGISTRY.register("music_disc_toge", () -> new Item(new Item.Properties().fireResistant().stacksTo(1).rarity(Rarity.EPIC).jukeboxPlayable(TogesJukeboxSongs.TOGE_MUSIC)));
	public static final DeferredHolder<Item, Item> MUSIC_DISC_LIGHTNINGSTONE_EAST_BEAST = REGISTRY.register("music_disc_lightningstone_east_beast", () -> new Item(new Item.Properties().fireResistant().stacksTo(1).rarity(Rarity.EPIC).jukeboxPlayable(TogesJukeboxSongs.LIGHTNINGSTONE_EAST_BEAST_MUSIC)));
	public static final DeferredHolder<Item, Item> TOGE_HEAD = REGISTRY.register("toge_head", () -> new StandingAndWallBlockItem(TogesBlocks.TOGE_HEAD.get(), TogesBlocks.TOGE_WALL_HEAD.get(), new Item.Properties().rarity(Rarity.EPIC), Direction.DOWN));

	public static final DeferredHolder<Item, Item> TOGES_PORTAL_BLOCK = block(TogesBlocks.TOGES_PORTAL_BLOCK);

	public static final DeferredHolder<Item, Item> TOGE_SPAWN_EGG = REGISTRY.register("toge_spawn_egg", () -> new DeferredSpawnEggItem(TogesEntityType.TOGE, 0xffffff, 0xffffff, new Item.Properties().rarity(Rarity.EPIC)));
	public static final DeferredHolder<Item, Item> TOGE_NECROMANCER_SPAWN_EGG = REGISTRY.register("toge_necromancer_spawn_egg", () -> new DeferredSpawnEggItem(TogesEntityType.TOGE_NECROMANCER, 0xffffff, 0xffffff, new Item.Properties().rarity(Rarity.EPIC)));
	public static final DeferredHolder<Item, Item> LIGHTNINGSTONE_EAST_BEAST_SPAWN_EGG = REGISTRY.register("lightningstone_east_beast_spawn_egg", () -> new DeferredSpawnEggItem(TogesEntityType.LIGHTNINGSTONE_EAST_BEAST, 0xffffff, 0xffffff, new Item.Properties().rarity(Rarity.EPIC)));
	public static final DeferredHolder<Item, Item> SIGMA_PIG_SPAWN_EGG = REGISTRY.register("sigma_pig_spawn_egg", () -> new DeferredSpawnEggItem(TogesEntityType.SIGMA_PIG, 0xffffff, 0xffffff, new Item.Properties()));
	public static final DeferredHolder<Item, Item> ALPHA_COW_SPAWN_EGG = REGISTRY.register("alpha_cow_spawn_egg", () -> new DeferredSpawnEggItem(TogesEntityType.ALPHA_COW, 0xffffff, 0xffffff, new Item.Properties()));
	public static final DeferredHolder<Item, Item> CHAD_WOLF_SPAWN_EGG = REGISTRY.register("chad_wolf_spawn_egg", () -> new DeferredSpawnEggItem(TogesEntityType.CHAD_WOLF, 0xffffff, 0xffffff, new Item.Properties()));
	public static final DeferredHolder<Item, Item> ROTSPITE_SPAWN_EGG = REGISTRY.register("rotspite_spawn_egg", () -> new DeferredSpawnEggItem(TogesEntityType.ROTSPITE, 0xffffff, 0xffffff, new Item.Properties()));
	public static final DeferredHolder<Item, Item> CHUCKLESKULL_SPAWN_EGG = REGISTRY.register("chuckleskull_spawn_egg", () -> new DeferredSpawnEggItem(TogesEntityType.CHUCKLESKULL, 0xffffff, 0xffffff, new Item.Properties()));
	public static final DeferredHolder<Item, Item> ARMORED_SPITE_SPAWN_EGG = REGISTRY.register("armored_spite_spawn_egg", () -> new DeferredSpawnEggItem(TogesEntityType.ARMORED_SPITE, 0xffffff, 0xffffff, new Item.Properties()));
	public static final DeferredHolder<Item, Item> CHUCKLE_VANGUARD_SPAWN_EGG = REGISTRY.register("chuckle_vanguard_spawn_egg", () -> new DeferredSpawnEggItem(TogesEntityType.CHUCKLE_VANGUARD, 0xffffff, 0xffffff, new Item.Properties()));
	public static final DeferredHolder<Item, Item> TEMPERED_ROTSPITE_SPAWN_EGG = REGISTRY.register("tempered_rotspite_spawn_egg", () -> new DeferredSpawnEggItem(TogesEntityType.TEMPERED_ROTSPITE, 0xffffff, 0xffffff, new Item.Properties()));
	public static final DeferredHolder<Item, Item> TEMPERED_CHUCKLESKULL_SPAWN_EGG = REGISTRY.register("tempered_chuckleskull_spawn_egg", () -> new DeferredSpawnEggItem(TogesEntityType.TEMPERED_CHUCKLESKULL, 0xffffff, 0xffffff, new Item.Properties()));
	public static final DeferredHolder<Item, Item> TEMPERED_ARMORED_SPITE_SPAWN_EGG = REGISTRY.register("tempered_armored_spite_spawn_egg", () -> new DeferredSpawnEggItem(TogesEntityType.TEMPERED_ARMORED_SPITE, 0xffffff, 0xffffff, new Item.Properties()));
	public static final DeferredHolder<Item, Item> TEMPERED_CHUCKLE_VANGUARD_SPAWN_EGG = REGISTRY.register("tempered_chuckle_vanguard_spawn_egg", () -> new DeferredSpawnEggItem(TogesEntityType.TEMPERED_CHUCKLE_VANGUARD, 0xffffff, 0xffffff, new Item.Properties()));
	public static final DeferredHolder<Item, Item> MUSCLE_LIGHTNINGSTONE_CUBE_WING_SPAWN_EGG = REGISTRY.register("muscle_lightningstone_cube_wing_spawn_egg", () -> new DeferredSpawnEggItem(TogesEntityType.MUSCLE_LIGHTNINGSTONE_CUBE_WING, 0xffffff, 0xffffff, new Item.Properties().rarity(Rarity.RARE)));
	public static final DeferredHolder<Item, Item> LIGHTNINGSTONE_EAST_WEST_SOUTH_NORTH_DISPENSER_SPAWN_EGG = REGISTRY.register("lightningstone_east_west_south_north_dispenser_spawn_egg", () -> new DeferredSpawnEggItem(TogesEntityType.LIGHTNINGSTONE_EAST_WEST_SOUTH_NORTH_DISPENSER, 0xffffff, 0xffffff, new Item.Properties()));
	public static final DeferredHolder<Item, Item> LIGHTNINGSTONE_EAST_WEST_SOUTH_NORTH_DISPENSER_GOLEM_SPAWN_EGG = REGISTRY.register("lightningstone_east_west_south_north_dispenser_golem_spawn_egg", () -> new DeferredSpawnEggItem(TogesEntityType.LIGHTNINGSTONE_EAST_WEST_SOUTH_NORTH_DISPENSER_GOLEM, 0xffffff, 0xffffff, new Item.Properties().rarity(Rarity.RARE)));

	private static DeferredHolder<Item, Item> block(DeferredHolder<Block, Block> block) {
		return REGISTRY.register(block.getId().getPath(), () -> new BlockItem(block.get(), new Item.Properties()));
	}
}
