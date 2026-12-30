package com.woupeolih.toges.init;

import com.woupeolih.toges.block.BaseBlock.ABaseBlock;
import com.woupeolih.toges.Toges;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class TogesBlockEntities {
	public static final DeferredRegister<BlockEntityType<?>> REGISTRY = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, Toges.MODID);

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ABaseBlock.ABaseSkullBlockEntity>> ABASE_SKULL_BLOCK = REGISTRY.register("abase_skull_block",
			() -> BlockEntityType.Builder.of(ABaseBlock.ABaseSkullBlockEntity::new,
					TogesBlocks.CHUCKLESKULL_SKULL.get(), TogesBlocks.CHUCKLESKULL_WALL_SKULL.get(),
					TogesBlocks.TOGE_HEAD.get(), TogesBlocks.TOGE_WALL_HEAD.get()
			).build(null));

}
