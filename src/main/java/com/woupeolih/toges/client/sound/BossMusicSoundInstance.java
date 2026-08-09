package com.woupeolih.toges.client.sound;

import com.woupeolih.toges.entity.toge.TogeBaseEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

public class BossMusicSoundInstance extends AbstractTickableSoundInstance {
	//参考Mowzie's Mobs
	private TogeBaseEntity boss;
	private final SoundEvent soundEvent;

	public BossMusicSoundInstance(SoundEvent sound, TogeBaseEntity boss) {
		super(sound, SoundSource.MUSIC, SoundInstance.createUnseededRandom());
		this.boss = boss;
		this.soundEvent = sound;
		this.attenuation = Attenuation.NONE;
		this.looping = true;
		this.delay = 0;
		this.x = boss.getX();
		this.y = boss.getY();
		this.z = boss.getZ();
	}

	public boolean canPlaySound() {
		return BossMusicPlayer.bossMusic == this;
	}

	public void tick() {
		if (boss == null || !boss.isAlive() || boss.isSilent()) {
			boss = null;
			stop();
			BossMusicPlayer.bossMusic = null;
			Minecraft.getInstance().getMusicManager().stopPlaying();
		}
	}

	public void setBoss(TogeBaseEntity boss) {
		this.boss = boss;
	}

	public TogeBaseEntity getBoss() {
		return boss;
	}

	public SoundEvent getSoundEvent() {
		return soundEvent;
	}
}
