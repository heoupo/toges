package com.woupeolih.toges.event;

import net.neoforged.fml.common.EventBusSubscriber;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.block.TogesPortalBlock;
import com.woupeolih.toges.init.TogesDimensions;
import com.woupeolih.toges.init.TogesSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BrushItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.bus.api.SubscribeEvent;

@EventBusSubscriber(modid = Toges.MODID)
public class ItemEvent {

	@SubscribeEvent
	public static void UseItemTo(PlayerInteractEvent.RightClickBlock event) {
		Player player = event.getEntity();
		ItemStack itemStack = event.getItemStack();
		if (itemStack.getItem() instanceof BrushItem) {
			BlockPos pos = event.getHitVec().getBlockPos().relative(event.getHitVec().getDirection());
			BlockPos posIn = event.getHitVec().getBlockPos();
			Player entity = player;
			ItemStack itemstack = itemStack;
			Level level = event.getLevel();
			int x = pos.getX();
			int y = pos.getY();
			int z = pos.getZ();

			if (entity != null && entity.mayUseItemAt(pos, event.getHitVec().getDirection(), itemstack)) {
				if (level.isEmptyBlock(pos)) {
					if (entity.level().dimension() == Level.OVERWORLD || entity.level().dimension() == TogesDimensions.TOGES) {
						boolean bl = TogesPortalBlock.portalSpawn(level, pos);
						if (bl) {
							level.playSound(null, BlockPos.containing(x, y, z), TogesSoundEvents.WORLD_START, SoundSource.MUSIC, 10.0f, 1.0f);
						}
					}
				}
			}
		}
	}
}