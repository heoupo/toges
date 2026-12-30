package com.woupeolih.toges.init;

import com.woupeolih.toges.Toges;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.JukeboxSong;

/**
 * Data-driven jukebox songs for the mod's music discs. The matching JSON
 * definitions live in {@code data/toges/jukebox_song/}.
 */
public final class TogesJukeboxSongs {
    public static final ResourceKey<JukeboxSong> TOGE_MUSIC = create("toge_music");
    public static final ResourceKey<JukeboxSong> LIGHTNINGSTONE_EAST_BEAST_MUSIC = create("lightningstone_east_beast_music");

    private TogesJukeboxSongs() {
    }

    private static ResourceKey<JukeboxSong> create(String name) {
        return ResourceKey.create(Registries.JUKEBOX_SONG, ResourceLocation.fromNamespaceAndPath(Toges.MODID, name));
    }
}
