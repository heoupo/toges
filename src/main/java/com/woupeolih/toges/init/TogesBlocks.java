package com.woupeolih.toges.init;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.block.BaseBlock.ABaseBlock;
import com.woupeolih.toges.block.LightningstoneBuzzerBlock;
import com.woupeolih.toges.block.TogesPortalBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class TogesBlocks {
    public static final DeferredRegister.Blocks REGISTRY = DeferredRegister.createBlocks(Toges.MODID);

    public static final DeferredBlock<TogesPortalBlock> TOGES_PORTAL_BLOCK = REGISTRY.registerBlock(
            "toges_portal_block",
            TogesPortalBlock::new,
            properties -> properties.noCollision().randomTicks().pushReaction(PushReaction.IMMOVEABLE)
                    .strength(-1.0F).sound(BlockSoundSets.GLASS).lightLevel(state -> 15).noLootTable());

    public static final DeferredBlock<LightningstoneBuzzerBlock> LIGHTNINGSTONE_BUZZER = REGISTRY.registerBlock(
            "lightningstone_buzzer",
            LightningstoneBuzzerBlock::new,
            properties -> properties.mapColor(MapColor.STONE).sound(BlockSoundSets.STONE).strength(50f, 1200f)
                    .lightLevel(state -> 15).requiresCorrectToolForDrops());

    public static final DeferredBlock<ABaseBlock.ABaseSkullBlock> CHUCKLESKULL_SKULL = REGISTRY.registerBlock(
            "chuckleskull_skull",
            properties -> new ABaseBlock.ABaseSkullBlock(ABaseBlock.Types.CHUCKLESKULL, properties, TogesSoundEvents.CHUCKLESKULL_AMBIENT),
            properties -> properties.instrument(NoteBlockInstrument.CUSTOM_HEAD).strength(1.0f).pushReaction(PushReaction.POPPED));

    public static final DeferredBlock<ABaseBlock.ABaseWallSkullBlock> CHUCKLESKULL_WALL_SKULL = REGISTRY.registerBlock(
            "chuckleskull_wall_skull",
            properties -> new ABaseBlock.ABaseWallSkullBlock(ABaseBlock.Types.CHUCKLESKULL, properties),
            properties -> properties.strength(1.0f).pushReaction(PushReaction.POPPED));

    public static final DeferredBlock<ABaseBlock.ABaseSkullBlock> TOGE_HEAD = REGISTRY.registerBlock(
            "toge_head",
            properties -> new ABaseBlock.ABaseSkullBlock(ABaseBlock.Types.TOGE, properties, TogesSoundEvents.TOGE_START),
            properties -> properties.instrument(NoteBlockInstrument.CUSTOM_HEAD).strength(1.0f).pushReaction(PushReaction.POPPED));

    public static final DeferredBlock<ABaseBlock.ABaseWallSkullBlock> TOGE_WALL_HEAD = REGISTRY.registerBlock(
            "toge_wall_head",
            properties -> new ABaseBlock.ABaseWallSkullBlock(ABaseBlock.Types.TOGE, properties),
            properties -> properties.strength(1.0f).pushReaction(PushReaction.POPPED));

    public static final DeferredBlock<Block> LIGHTNINGSTONE_BLOCK = REGISTRY.registerBlock(
            "lightningstone_block",
            Block::new,
            properties -> properties.mapColor(MapColor.COLOR_BLUE).sound(BlockSoundSets.STONE).strength(6f, 9f).requiresCorrectToolForDrops());
}
