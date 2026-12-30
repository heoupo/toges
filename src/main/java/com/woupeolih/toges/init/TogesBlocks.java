package com.woupeolih.toges.init;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.block.BaseBlock.ABaseBlock;
import com.woupeolih.toges.block.LightningstoneBuzzerBlock;
import com.woupeolih.toges.block.TogesPortalBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class TogesBlocks {
	public static final DeferredRegister<Block> REGISTRY = DeferredRegister.create(BuiltInRegistries.BLOCK, Toges.MODID);
	public static final DeferredHolder<Block, Block> TOGES_PORTAL_BLOCK = REGISTRY.register("toges_portal_block", () -> new TogesPortalBlock());
	public static final DeferredHolder<Block, Block> LIGHTNINGSTONE_BUZZER = REGISTRY.register("lightningstone_buzzer", () -> new LightningstoneBuzzerBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).sound(SoundType.STONE).strength(50f, 1200f).lightLevel(s -> 15).requiresCorrectToolForDrops()));
	public static final DeferredHolder<Block, Block> CHUCKLESKULL_SKULL = REGISTRY.register("chuckleskull_skull", () -> new ABaseBlock.ABaseSkullBlock(ABaseBlock.Types.CHUCKLESKULL, BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.CUSTOM_HEAD).strength(1.0f).pushReaction(PushReaction.DESTROY), TogesSoundEvents.CHUCKLESKULL_AMBIENT));
	public static final DeferredHolder<Block, Block> CHUCKLESKULL_WALL_SKULL = REGISTRY.register("chuckleskull_wall_skull", () -> new ABaseBlock.ABaseWallSkullBlock(ABaseBlock.Types.CHUCKLESKULL, BlockBehaviour.Properties.of().strength(1.0f).lootFrom(() -> CHUCKLESKULL_SKULL.get()).pushReaction(PushReaction.DESTROY)));
	public static final DeferredHolder<Block, Block> TOGE_HEAD = REGISTRY.register("toge_head", () -> new ABaseBlock.ABaseSkullBlock(ABaseBlock.Types.TOGE, BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.CUSTOM_HEAD).strength(1.0f).pushReaction(PushReaction.DESTROY), TogesSoundEvents.TOGE_START));
	public static final DeferredHolder<Block, Block> TOGE_WALL_HEAD = REGISTRY.register("toge_wall_head", () -> new ABaseBlock.ABaseWallSkullBlock(ABaseBlock.Types.TOGE, BlockBehaviour.Properties.of().strength(1.0f).lootFrom(() -> TOGE_HEAD.get()).pushReaction(PushReaction.DESTROY)));
	public static final DeferredHolder<Block, Block> LIGHTNINGSTONE_BLOCK = REGISTRY.register("lightningstone_block", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).sound(SoundType.STONE).strength(6f, 9f).requiresCorrectToolForDrops()));
}
