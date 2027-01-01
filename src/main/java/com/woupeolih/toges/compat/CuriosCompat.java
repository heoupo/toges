package com.woupeolih.toges.compat;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

import java.util.Optional;


public final class CuriosCompat {

    private CuriosCompat() {}

    public static ItemStack findCurio(LivingEntity livingEntity, Item item) {
        ItemStack foundStack = ItemStack.EMPTY;
        if (livingEntity != null) {
            if (ModList.get().isLoaded("curios")) {
                Optional<SlotResult> slotResult = CuriosApi.getCuriosInventory(livingEntity).flatMap(inv -> inv.findFirstCurio(item));
                if (slotResult.isPresent()) {
                    foundStack = slotResult.get().stack();
                }
            }
        }

        return foundStack;
    }

    public static boolean hasCurio(LivingEntity livingEntity, Item item) {
        return !findCurio(livingEntity, item).isEmpty();
    }
}