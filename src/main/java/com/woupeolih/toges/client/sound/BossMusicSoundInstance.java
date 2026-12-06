package com.woupeolih.toges.client.sound;

import com.woupeolih.toges.entity.boss.in.IBossEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

public class BossMusicSoundInstance extends AbstractTickableSoundInstance {
	//参考Mowzie's Mobs
	private IBossEntity boss;
	private final SoundEvent soundEvent;

	public BossMusicSoundInstance(SoundEvent sound, IBossEntity boss) {
		super(sound, SoundSource.MUSIC, SoundInstance.createUnseededRandom());
		this.boss = boss;
		this.soundEvent = sound;
		this.attenuation = Attenuation.NONE;
		this.looping = true;
		this.delay = 0;
		if (boss instanceof Mob mob) {
			this.x = mob.getX();
			this.y = mob.getY();
			this.z = mob.getZ();
		}
	}

	public boolean canPlaySound() {
		return BossMusicPlayer.bossMusic == this;
	}

	public void tick() {
		Minecraft minecraft = Minecraft.getInstance();
		Player player = minecraft.player;
		//BOSS死亡、被静音、玩家离开可听范围或切换维度时停止
		if (!(boss instanceof Mob mob) || player == null
				|| !mob.isAlive() || mob.isSilent()
				|| mob.distanceToSqr(player) > BossMusicPlayer.MUSIC_STOP_RANGE * BossMusicPlayer.MUSIC_STOP_RANGE) {
			boss = null;
			stop();
			BossMusicPlayer.bossMusic = null;
			minecraft.getMusicManager().stopPlaying();
			return;
		}
		//音乐位置跟随BOSS
		this.x = mob.getX();
		this.y = mob.getY();
		this.z = mob.getZ();
	}

	public void setBoss(IBossEntity boss) {
		this.boss = boss;
	}

	public IBossEntity getBoss() {
		return boss;
	}

	public SoundEvent getSoundEvent() {
		return soundEvent;
	}

	//stop() 在父类中是 protected final，这里提供外部可用的停止方法
	public void forceStop() {
		stop();
	}
}
