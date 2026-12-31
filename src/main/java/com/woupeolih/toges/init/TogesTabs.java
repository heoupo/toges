package com.woupeolih.toges.init;

import com.woupeolih.toges.Toges;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class TogesTabs {
	public static final DeferredRegister<CreativeModeTab> REGISTRY = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Toges.MODID);
	//方块-物品-工具-盔甲-刷怪蛋
	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TOGES_TAB = REGISTRY.register("toges_tab",
			() -> CreativeModeTab.builder().title(Component.translatable("item_group.toges.toges_tab")).icon(() -> new ItemStack(TogesItems.TOGE_SPAWN_EGG.get())).displayItems((parameters, tabData) -> {
				tabData.accept(Blocks.MUD);
				tabData.accept(Items.BRUSH);

				tabData.accept(TogesItems.ALPHA_COW_HORN.get());
				tabData.accept(TogesItems.SIGMA_PIG_BOOTS.get());
				tabData.accept(TogesItems.CHUCKLESKULL_SKULL.get());
				tabData.accept(TogesItems.CHUCKLE_VANGUARD_GLAVIE.get());
				tabData.accept(TogesItems.TOGE_HELMET.get());
				tabData.accept(TogesItems.TOGE_COLLOID.get());
				tabData.accept(TogesItems.TOGE_BRUSH.get());
				tabData.accept(TogesItems.TOGE_STAVES.get());
				tabData.accept(TogesItems.TOGES_LETTER.get());
				tabData.accept(TogesItems.MUSIC_DISC_TOGE.get());
				tabData.accept(TogesItems.TOGE_HEAD.get());
				tabData.accept(TogesItems.LIGHTNINGSTONE.get());
				tabData.accept(TogesItems.LIGHTNINGSTONE_BLOCK.get());
				tabData.accept(TogesItems.LIGHTNINGSTONE_BUZZER.get());
				tabData.accept(TogesItems.LIGHTNINGSTONE_BEAM_DISPENSER.get());
				tabData.accept(TogesItems.LIGHTNINGSTONE_EAST_BEAST_MODIFIED_HEAD.get());
				tabData.accept(TogesItems.MUSIC_DISC_LIGHTNINGSTONE_EAST_BEAST.get());

				tabData.accept(TogesItems.TOGES_PORTAL_BLOCK.get());

				tabData.accept(TogesItems.TOGE_SPAWN_EGG.get());
				tabData.accept(TogesItems.TOGE_NECROMANCER_SPAWN_EGG.get());
				tabData.accept(TogesItems.LIGHTNINGSTONE_EAST_BEAST_SPAWN_EGG.get());
				tabData.accept(TogesItems.SIGMA_PIG_SPAWN_EGG.get());
				tabData.accept(TogesItems.ALPHA_COW_SPAWN_EGG.get());
				tabData.accept(TogesItems.CHAD_WOLF_SPAWN_EGG.get());
				tabData.accept(TogesItems.ROTSPITE_SPAWN_EGG.get());
				tabData.accept(TogesItems.CHUCKLESKULL_SPAWN_EGG.get());
				tabData.accept(TogesItems.ARMORED_SPITE_SPAWN_EGG.get());
				tabData.accept(TogesItems.CHUCKLE_VANGUARD_SPAWN_EGG.get());
				tabData.accept(TogesItems.TEMPERED_ROTSPITE_SPAWN_EGG.get());
				tabData.accept(TogesItems.TEMPERED_CHUCKLESKULL_SPAWN_EGG.get());
				tabData.accept(TogesItems.TEMPERED_ARMORED_SPITE_SPAWN_EGG.get());
				tabData.accept(TogesItems.TEMPERED_CHUCKLE_VANGUARD_SPAWN_EGG.get());
				tabData.accept(TogesItems.MUSCLE_LIGHTNINGSTONE_CUBE_WING_SPAWN_EGG.get());
				tabData.accept(TogesItems.LIGHTNINGSTONE_EAST_WEST_SOUTH_NORTH_DISPENSER_SPAWN_EGG.get());
				tabData.accept(TogesItems.LIGHTNINGSTONE_EAST_WEST_SOUTH_NORTH_DISPENSER_GOLEM_SPAWN_EGG.get());
			}).build());

}
