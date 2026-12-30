package com.woupeolih.toges.event;

import net.neoforged.fml.common.EventBusSubscriber;
import com.woupeolih.toges.config.TogesConfig;
import com.woupeolih.toges.init.TogesItems;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;

import java.util.Optional;

@EventBusSubscriber
public class ArmorEvent {
    public static ItemStack findCurio(LivingEntity livingEntity, Item item) {
        ItemStack foundStack = ItemStack.EMPTY;
        if (livingEntity != null) {
            if (ModList.get().isLoaded("curios")) {
                Optional<SlotResult> slotResult = CuriosApi.getCuriosInventory(livingEntity).map(inv -> inv.findFirstCurio(item))
                        .orElse(Optional.empty());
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
    @SubscribeEvent
    public static void TogeHurt(LivingDamageEvent.Pre event) {
        if (event != null && event.getEntity() != null) {
            LivingEntity livingEntity = event.getEntity();
            DamageSource damagesource = event.getSource();
            float amount = event.getNewDamage();
            if (damagesource == null || livingEntity == null)
                return;
            boolean helmet = livingEntity.getItemBySlot(EquipmentSlot.HEAD).getItem() == TogesItems.TOGE_HELMET.get() || hasCurio(livingEntity, TogesItems.TOGE_HELMET.get());
            if (!livingEntity.level().isClientSide()) {
                if (!damagesource.is(DamageTypes.GENERIC_KILL) && amount > (float) TogesConfig.TOGEHelmetDamageCap) {
                    if (helmet) {
                        event.setNewDamage((float) TogesConfig.TOGEHelmetDamageCap);
                    }
                }
            }
        }
    }
}
