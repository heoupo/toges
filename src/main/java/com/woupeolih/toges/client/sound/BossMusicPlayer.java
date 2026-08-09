package com.woupeolih.toges.client.sound;

import com.woupeolih.toges.entity.toge.TogeBaseEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

public class BossMusicPlayer {
	//参考Mowzie's Mobs
	public static BossMusicSoundInstance bossMusic;

	public static void playBossMusic(TogeBaseEntity boss) {
		SoundEvent music = boss.getBossMusic();
		if (music != null && boss.isAlive()) {
			Player player = Minecraft.getInstance().player;
			Minecraft.getInstance().getMusicManager().stopPlaying();
			if (bossMusic != null) {
				float volume = Minecraft.getInstance().options.getSoundSourceVolume(SoundSource.MUSIC);
				if (volume <= 0) {
					bossMusic = null;
				}
				else if (bossMusic.getBoss() == null && bossMusic.getSoundEvent() == music) {
					bossMusic.setBoss(boss);
				}
			}
			else {
				if (player != null && boss.canAttack(player) && boss.distanceTo(player) < 50 * 50) {
					bossMusic = new BossMusicSoundInstance(boss.getBossMusic(), boss);
				}
			}
			if (bossMusic != null && !Minecraft.getInstance().getSoundManager().isActive(bossMusic)) {
				Minecraft.getInstance().getSoundManager().play(bossMusic);
			}
		}
	}

	public static void stopBossMusic(TogeBaseEntity boss) {
		if (bossMusic != null && bossMusic.getBoss() == boss) {
			bossMusic.setBoss(null);
		}
	}
}