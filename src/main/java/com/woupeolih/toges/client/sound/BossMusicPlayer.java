package com.woupeolih.toges.client.sound;

import com.woupeolih.toges.entity.boss.in.IBossEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

public class BossMusicPlayer {
	//参考Mowzie's Mobs
	public static BossMusicSoundInstance bossMusic;

	public BossMusicPlayer() {
	}

	public static void playBossMusic(IBossEntity boss) {
		SoundEvent music = boss.getTBossMusic();
		if (music != null &&boss instanceof Mob bossMob){
			if (bossMob.isAlive()) {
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
				if (player != null && bossMob.canAttack(player) && bossMob.distanceTo(player) < 50 * 50) {
					bossMusic = new BossMusicSoundInstance(boss.getTBossMusic(), boss);
				}
			}
			if (bossMusic != null && !Minecraft.getInstance().getSoundManager().isActive(bossMusic)) {
				Minecraft.getInstance().getSoundManager().play(bossMusic);
			}
		}
	}
	}

	public static void stopBossMusic(IBossEntity boss) {
		if (bossMusic != null && bossMusic.getBoss() == boss) {
			bossMusic.setBoss(null);
		}
	}
}
