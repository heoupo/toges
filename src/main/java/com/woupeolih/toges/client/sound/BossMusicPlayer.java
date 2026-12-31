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
	//开始播放/停止播放的距离（格），留出回差，避免玩家站在边界上时反复启停
	public static final double MUSIC_START_RANGE = 50.0D;
	public static final double MUSIC_STOP_RANGE = 60.0D;

	public BossMusicPlayer() {
	}

	public static void playBossMusic(IBossEntity boss) {
		SoundEvent music = boss.getTBossMusic();
		if (music == null || !(boss instanceof Mob bossMob)) {
			return;
		}
		Player player = Minecraft.getInstance().player;
		if (player == null || !bossMob.isAlive() || bossMob.isSilent()) {
			return;
		}
		//只有BOSS真正锁定玩家（有仇恨）且玩家在可听范围内时才尝试播放
		if (!bossMob.canAttack(player) || bossMob.distanceToSqr(player) > MUSIC_START_RANGE * MUSIC_START_RANGE) {
			return;
		}
		//音乐音量被关闭时不创建实例
		if (Minecraft.getInstance().options.getSoundSourceVolume(SoundSource.MUSIC) <= 0) {
			stopBossMusic(boss);
			return;
		}
		//BOSS音乐播放期间压制原版音乐
		Minecraft.getInstance().getMusicManager().stopPlaying();
		//换了一首BOSS音乐时先停掉旧的，避免两首同时播放
		if (bossMusic != null && bossMusic.getBossSoundEvent() != music) {
			bossMusic.forceStop();
			bossMusic = null;
		}
		if (bossMusic != null && bossMusic.isStopped()) {
			bossMusic = null;
		}
		if (bossMusic == null) {
			bossMusic = new BossMusicSoundInstance(music, boss);
		}
		else if (bossMusic.getBoss() == null) {
			bossMusic.setBoss(boss);
		}
		if (!Minecraft.getInstance().getSoundManager().isActive(bossMusic)) {
			Minecraft.getInstance().getSoundManager().play(bossMusic);
		}
	}

	public static void stopBossMusic(IBossEntity boss) {
		if (bossMusic != null && bossMusic.getBoss() == boss) {
			bossMusic.setBoss(null);
		}
	}
}
