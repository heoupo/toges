package com.woupeolih.toges.event;

import net.neoforged.fml.common.EventBusSubscriber;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.entity.boss.LightningstoneEastBeastEntity;
import com.woupeolih.toges.entity.boss.toge.TogeBaseEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.CustomizeHudOverlayEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.bus.api.SubscribeEvent;

import java.util.*;

@EventBusSubscriber(modid = Toges.MODID, value = Dist.CLIENT)
public class BossBarEvent {
	// 26.4: Entity#hashCode now reads the entity ID, which is not assigned yet inside the entity
	// constructor where LightningstoneEastBeastEntity/TogeBaseEntity register themselves. An
	// identity map avoids hashing entities before they receive a network ID; entries are still
	// pruned in onClientTick when they are removed.
	public static final Set<Mob> BOSSES = Collections.newSetFromMap(new IdentityHashMap<>());

	private static final Identifier BORDER_BACKGROUND =
			Identifier.fromNamespaceAndPath(Toges.MODID, "textures/gui/sprites/boss_bar/toge_background.png");
	private static final Identifier PROGRESS_BACKGROUND =
			Identifier.fromNamespaceAndPath(Toges.MODID, "textures/gui/sprites/boss_bar/toge_progress.png");
	private static final Identifier HEALTH_PROGRESS =
			Identifier.fromNamespaceAndPath(Toges.MODID, "textures/gui/sprites/boss_bar/toge_health_progress.png");
	private static final Identifier HURT_PROGRESS =
			Identifier.fromNamespaceAndPath(Toges.MODID, "textures/gui/sprites/boss_bar/toge_health_hurt_progress.png");

	//雷石东野兽专属血条：background(底部) -> remnant_bar(中间，随血量缩短) -> progress(上方)
	private static final Identifier EAST_BEAST_BACKGROUND =
			Identifier.fromNamespaceAndPath(Toges.MODID, "textures/gui/sprites/boss_bar/lightningstone_east_beast_background.png");
	private static final Identifier EAST_BEAST_REMNANT_BAR =
			Identifier.fromNamespaceAndPath(Toges.MODID, "textures/gui/sprites/boss_bar/lightningstone_east_beast_remnant_bar.png");
	private static final Identifier EAST_BEAST_PROGRESS =
			Identifier.fromNamespaceAndPath(Toges.MODID, "textures/gui/sprites/boss_bar/lightningstone_east_beast_progress.png");

	private static final int TEXTURE_WIDTH = 200;
	private static final int TEXTURE_HEIGHT = 20;
	private static final int PROGRESS_TEXTURE_HEIGHT = 135;

	private static final int EAST_BEAST_TEXTURE_WIDTH = 188;
	private static final int EAST_BEAST_TEXTURE_HEIGHT = 20;

	private static final int TOGE_BAR_INCREMENT = 32;
	private static final int EAST_BEAST_BAR_INCREMENT = 26;

	private static long lastUpdateTime = 0;
	private static float scrollOffset = 0.0f;
	private static final float SCROLL_SPEED = 0.25f;

	private static final Map<UUID, Long> LAST_DESC_CHANGE = new HashMap<>();
	private static final Map<UUID, Component> CACHED_DESC = new HashMap<>();
	private static final Map<UUID, Integer> CURRENT_DESC_INDEX = new HashMap<>();
	private static final Random RANDOM = new Random();
	private static int cacheCleanupTicker = 0;

	@SubscribeEvent
	public static void onClientTick(ClientTickEvent.Post event) {
		if (++cacheCleanupTicker < 20) {
			return;
		}
		cacheCleanupTicker = 0;

		if (Minecraft.getInstance().level == null) {
			BOSSES.clear();
			LAST_DESC_CHANGE.clear();
			CACHED_DESC.clear();
			CURRENT_DESC_INDEX.clear();
			return;
		}

		Set<UUID> activeBossIds = new HashSet<>();
		BOSSES.removeIf(boss -> {
			if (boss.isRemoved()) {
				return true;
			}
			activeBossIds.add(boss.getUUID());
			return false;
		});
		LAST_DESC_CHANGE.keySet().retainAll(activeBossIds);
		CACHED_DESC.keySet().retainAll(activeBossIds);
		CURRENT_DESC_INDEX.keySet().retainAll(activeBossIds);
	}

	@SubscribeEvent
	public static void onRenderBossBar(CustomizeHudOverlayEvent.BossEventProgress event) {
		if (BOSSES.isEmpty()) {
			return;
		}
		LerpingBossEvent bossEvent = event.getBossEvent();
		Mob boss = null;

		for (Mob mob : BOSSES) {
			if (mob.getUUID().equals(bossEvent.getId())) {
				boss = mob;
				break;
			}
		}

		if (boss == null) {
			return;
		}

		if (boss instanceof LightningstoneEastBeastEntity) {
			event.setCanceled(true);
			event.setIncrement(EAST_BEAST_BAR_INCREMENT);
			renderEastBeastBossBar(
					event.getGuiGraphics(),
					bossEvent,
					event.getY()
			);
			return;
		}

		if (boss instanceof TogeBaseEntity) {
			event.setIncrement(TOGE_BAR_INCREMENT);
			Component bossDesc;
			Minecraft mc = Minecraft.getInstance();
			Level level = mc.level;
			UUID id = boss.getUUID();
			if (level != null) {
				long currentTick = level.getGameTime();
				long lastChange = LAST_DESC_CHANGE.getOrDefault(id, -150L);
				boolean shouldSwitch = currentTick - lastChange >= 150 || !CACHED_DESC.containsKey(id);

				if (shouldSwitch) {
					int currentIndex = CURRENT_DESC_INDEX.getOrDefault(id, -1);
					int newIndex;
					if (currentIndex == -1) {
						// 随机
						newIndex = RANDOM.nextInt(16) + 1;
					} else {
						// 必须以当前名称不同
						do {
							newIndex = RANDOM.nextInt(16) + 1;
						} while (newIndex == currentIndex);
					}

					bossDesc = Component.translatable("boss.toges.desc_" + newIndex);
					CACHED_DESC.put(id, bossDesc);
					CURRENT_DESC_INDEX.put(id, newIndex);
					LAST_DESC_CHANGE.put(id, currentTick);
				} else {
					bossDesc = CACHED_DESC.get(id);
				}
			} else {
				bossDesc = Component.translatable("boss.toges.desc_1");
			}
			event.setCanceled(true);
			updateScrollOffset();
			renderCustomBossBar(
					event.getGuiGraphics(),
					bossEvent,
					event.getX(),
					event.getY(),
					boss
			);
			int descWidth = Minecraft.getInstance().font.width(bossDesc);
			int descX = Minecraft.getInstance().getWindow().getGuiScaledWidth() / 2 - descWidth / 2;
			int descY = event.getY() + 15;
			event.getGuiGraphics().text(Minecraft.getInstance().font, bossDesc, descX, descY, 0xFF2F00AE, true);
		}
	}

	private static void updateScrollOffset() {
		long currentTime = System.currentTimeMillis();
		long deltaTime = currentTime - lastUpdateTime;
		lastUpdateTime = currentTime;
		scrollOffset += (deltaTime / 1000.0f) * SCROLL_SPEED;
		if (scrollOffset > 1.0f) {
			scrollOffset = 0.0f;
		}
	}

	private static void renderCustomBossBar(GuiGraphicsExtractor guiGraphics, LerpingBossEvent bossEvent, int x, int y, Mob boss) {
		Minecraft minecraft = Minecraft.getInstance();
		int screenWidth = minecraft.getWindow().getGuiScaledWidth();

		int barX = screenWidth / 2 - TEXTURE_WIDTH / 2;
		int barY = y - 3;

		guiGraphics.blit(GuiPipeline.TEXTURED, BORDER_BACKGROUND, barX, barY, 0, 0, TEXTURE_WIDTH, TEXTURE_HEIGHT, TEXTURE_WIDTH, TEXTURE_HEIGHT);

		int innerX = barX + 3;
		int innerY = barY + 3;
		int innerWidth = TEXTURE_WIDTH - 6;
		int innerHeight = TEXTURE_HEIGHT - 6;
		float progress = bossEvent.getProgress();
		int healthWidth = (int) (innerWidth * progress);
		int vOffset = (int) (scrollOffset * (PROGRESS_TEXTURE_HEIGHT - innerHeight));

		guiGraphics.blit(
				GuiPipeline.TEXTURED,
				PROGRESS_BACKGROUND,
				innerX, innerY,
				0, vOffset,
				innerWidth, innerHeight,
				TEXTURE_WIDTH, PROGRESS_TEXTURE_HEIGHT
		);
		if (healthWidth > 0) {
			guiGraphics.blit(
					GuiPipeline.TEXTURED,
					boss.hurtTime > 0 ? HURT_PROGRESS : HEALTH_PROGRESS,
					innerX, innerY,
					0, vOffset,
					healthWidth, innerHeight,
					TEXTURE_WIDTH, PROGRESS_TEXTURE_HEIGHT
			);
		}
		Component name = bossEvent.getName();
		int nameWidth = minecraft.font.width(name);
		int nameX = screenWidth / 2 - nameWidth / 2;
		int nameY = barY - 6;
		// 26.4 GuiGraphicsExtractor#text drops colors whose ARGB alpha is zero (old drawString treated
		// 0xRRGGBB as opaque), so name/title text must carry an explicit opaque alpha channel.
		// 1.21.1 used GuiGraphics#drawString (default dropShadow=true): a manual black shadow plus
		// the automatic font shadow. Keep both layers so the name has the old dark shadow rather
		// than a thin same-colour edge.
		guiGraphics.text(minecraft.font, name, nameX+1, nameY+1, 0xFF000000, true);
		guiGraphics.text(minecraft.font, name, nameX, nameY, 0xFF2F00AE, true);
	}
	private static void renderEastBeastBossBar(GuiGraphicsExtractor guiGraphics, LerpingBossEvent bossEvent, int y) {
		Minecraft minecraft = Minecraft.getInstance();
		int screenWidth = minecraft.getWindow().getGuiScaledWidth();

		int barX = screenWidth / 2 - EAST_BEAST_TEXTURE_WIDTH / 2;
		int barY = y - 3;

		guiGraphics.blit(
				GuiPipeline.TEXTURED,
				EAST_BEAST_BACKGROUND,
				barX, barY,
				0, 0,
				EAST_BEAST_TEXTURE_WIDTH, EAST_BEAST_TEXTURE_HEIGHT,
				EAST_BEAST_TEXTURE_WIDTH, EAST_BEAST_TEXTURE_HEIGHT
		);

		int healthWidth = (int) (EAST_BEAST_TEXTURE_WIDTH * Math.clamp(bossEvent.getProgress(), 0.0F, 1.0F));
		if (healthWidth > 0) {
			guiGraphics.blit(
					GuiPipeline.TEXTURED,
					EAST_BEAST_REMNANT_BAR,
					barX, barY,
					0, 0,
					healthWidth, EAST_BEAST_TEXTURE_HEIGHT,
					EAST_BEAST_TEXTURE_WIDTH, EAST_BEAST_TEXTURE_HEIGHT
			);
		}

		guiGraphics.blit(
				GuiPipeline.TEXTURED,
				EAST_BEAST_PROGRESS,
				barX, barY,
				0, 0,
				EAST_BEAST_TEXTURE_WIDTH, EAST_BEAST_TEXTURE_HEIGHT,
				EAST_BEAST_TEXTURE_WIDTH, EAST_BEAST_TEXTURE_HEIGHT
		);

		Component name = bossEvent.getName();
		int nameWidth = minecraft.font.width(name);
		int nameX = screenWidth / 2 - nameWidth / 2;
		int nameY = barY - 6;
		guiGraphics.text(minecraft.font, name, nameX + 1, nameY + 1, 0xFF000000, true);
		guiGraphics.text(minecraft.font, name, nameX, nameY, 0xFF0E29BD, true);
	}
}
