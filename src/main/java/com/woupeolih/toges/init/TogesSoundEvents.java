package com.woupeolih.toges.init;

import net.neoforged.fml.common.EventBusSubscriber;
import com.woupeolih.toges.Toges;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.lang.reflect.Field;

@SuppressWarnings("WeakerAccess")
@EventBusSubscriber(modid = Toges.MODID)
public class TogesSoundEvents {
    public static final SoundEvent TOGE_START = createSoundEvent("toge_start");
    public static final SoundEvent TOGE_ATTACK = createSoundEvent("toge_attack");
    public static final SoundEvent TOGE_DEATH = createSoundEvent("toge_death");
    public static final SoundEvent CHUCKLESKULL_AMBIENT = createSoundEvent("chuckleskull_ambient");
    public static final SoundEvent WORLD_START = createSoundEvent("world_start");
    public static final SoundEvent TOGE_MUSIC = createSoundEvent("toge_music");
    public static final SoundEvent MUSCLE_LIGHTNINGSTONE_CUBE_WING_AMBIENT = createSoundEvent("muscle_lightningstone_cube_wing_ambient");
    public static final SoundEvent MUSCLE_LIGHTNINGSTONE_CUBE_WING_SMASH = createSoundEvent("muscle_lightningstone_cube_wing_smash");
    public static final SoundEvent MUSCLE_LIGHTNINGSTONE_CUBE_WING_HURT = createSoundEvent("muscle_lightningstone_cube_wing_hurt");
    public static final SoundEvent MUSCLE_LIGHTNINGSTONE_CUBE_WING_DIE = createSoundEvent("muscle_lightningstone_cube_wing_die");
    public static final SoundEvent LIGHTNINGSTONE_EAST_WEST_SOUTH_NORTH_DISPENSER_SHOOT = createSoundEvent("lightningstone_east_west_south_north_dispenser_shoot");
    public static final SoundEvent LIGHTNINGSTONE_EAST_WEST_SOUTH_NORTH_DISPENSER_GOLEM_START_BEAM = createSoundEvent("lightningstone_east_west_south_north_dispenser_golem_start_beam");
    public static final SoundEvent LIGHTNINGSTONE_EAST_WEST_SOUTH_NORTH_DISPENSER_GOLEM_BEAM = createSoundEvent("lightningstone_east_west_south_north_dispenser_golem_beam");
    public static final SoundEvent LIGHTNINGSTONE_EAST_WEST_SOUTH_NORTH_DISPENSER_GOLEM_DIE = createSoundEvent("lightningstone_east_west_south_north_dispenser_golem_die");
    public static final SoundEvent LIGHTNINGSTONE_BUZZER_BUZZ = createSoundEvent("lightningstone_buzzer_buzz");
    public static final SoundEvent LIGHTNINGSTONE_EAST_BEAST_DANG = createSoundEvent("lightningstone_east_beast_dang");
    public static final SoundEvent LIGHTNINGSTONE_EAST_BEAST_SHOOT = createSoundEvent("lightningstone_east_beast_shoot");
    public static final SoundEvent LIGHTNINGSTONE_EAST_BEAST_ROAR = createSoundEvent("lightningstone_east_beast_roar");
    public static final SoundEvent LIGHTNINGSTONE_EAST_BEAST_SUMMON = createSoundEvent("lightningstone_east_beast_summon");
    public static final SoundEvent LIGHTNINGSTONE_EAST_BEAST_HURT = createSoundEvent("lightningstone_east_beast_hurt");
    public static final SoundEvent LIGHTNINGSTONE_EAST_BEAST_DIE = createSoundEvent("lightningstone_east_beast_die");
    public static final SoundEvent LIGHTNINGSTONE_EAST_BEAST_MUSIC = createSoundEvent("lightningstone_east_beast_music");


    private static SoundEvent createSoundEvent(final String soundName) {
        final ResourceLocation soundID = ResourceLocation.fromNamespaceAndPath(Toges.MODID, soundName);
        return SoundEvent.createVariableRangeEvent(soundID);
    }

    @SubscribeEvent
    public static void registerSoundEvents(final RegisterEvent event) {
        event.register(Registries.SOUND_EVENT, helper -> {
            try {
                for (Field f : TogesSoundEvents.class.getFields()) {
                    Object obj = f.get(null);
                    if (obj instanceof SoundEvent) {
                        helper.register(((SoundEvent) obj).getLocation(), (SoundEvent) obj);
                    } else if (obj instanceof SoundEvent[]) {
                        for (SoundEvent soundEvent : (SoundEvent[]) obj) {
                            helper.register(soundEvent.getLocation(), soundEvent);
                        }
                    }
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        });
    }
}
