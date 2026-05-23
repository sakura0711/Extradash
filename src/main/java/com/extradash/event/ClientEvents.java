package com.extradash.event;

import java.util.Locale;

import com.extradash.Extradash;
import com.extradash.client.KeyBinding;
import com.extradash.config.ExtradashCommonConfig;
import com.extradash.config.ExtradashClientConfig;
import com.extradash.util.InputHandlers;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public class ClientEvents {
	private static final int HOTBAR_WIDTH = 182;
	private static final int HUD_ICON_SIZE = 18;
	private static final int HUD_ICON_TEXTURE_SIZE = 18;
	private static final int HUD_ICON_FOREGROUND_INSET = 2;
	private static final int HUD_ICON_GAP = 4;
	private static final int HUD_RIGHT_OFFSET = 6;
	private static final int HUD_BOTTOM_OFFSET = 3;
	private static final int HUD_KEY_HORIZONTAL_PADDING = 6;
	private static final int HUD_KEY_RADIUS = 5;
	private static final int HUD_BORDER_COLOR = 0xE01A2433;
	private static final int HUD_CIRCLE_BACKGROUND_COLOR = 0xA01E242C;
	private static final int HUD_COOLDOWN_COLOR = 0xFF66707A;
	private static final int HUD_COOLDOWN_HIGHLIGHT_COLOR = 0xFF9099A3;
	private static final int HUD_READY_FILL_TOP_COLOR = 0xFF4E86BD;
	private static final int HUD_READY_FILL_BOTTOM_COLOR = 0xFF00C3D0;
	private static final int HUD_KEY_FRAME_COLOR = 0xFF6B7179;
	private static final int HUD_KEY_FACE_COLOR = 0xFF555C64;
	private static final int HUD_KEY_TOP_EDGE_COLOR = 0xFFD6DADF;
	private static final int HUD_KEY_BOTTOM_EDGE_COLOR = 0xFF2E343B;
	private static final int HUD_KEY_FACE_HIGHLIGHT_COLOR = 0xFF7B828B;
	private static final int HUD_TEXT_COLOR = 0xFFF3FAFF;
	private static final ResourceLocation HUD_ICON_COOLDOWN_TEXTURE = ResourceLocation
			.fromNamespaceAndPath(Extradash.MODID, "textures/gui/dodge_icon_cooldown.png");
	private static final ResourceLocation HUD_ICON_READY_TEXTURE = ResourceLocation
			.fromNamespaceAndPath(Extradash.MODID, "textures/gui/dodge_icon_ready.png");
	private static final IGuiOverlay DODGE_BAR_OVERLAY = ClientEvents::renderDodgeHud;

	public static int currentCooldown = 0;

	private static void renderDodgeHud(ForgeGui forgeGui, GuiGraphics guiGraphics, float partialTick, int screenWidth,
			int screenHeight) {
		Minecraft instance = Minecraft.getInstance();
		if (instance.player == null) {
			return;
		}

		float progress = 1.0F - (currentCooldown / (float) ExtradashCommonConfig.FIXED_DODGE_COOLDOWN_TICKS);
		String keyLabel = getBoundKeyLabel();
		int keyBadgeWidth = getKeyBadgeWidth(instance, keyLabel);
		int totalWidth = HUD_ICON_SIZE + HUD_ICON_GAP + keyBadgeWidth;
		int hotbarRight = screenWidth / 2 + HOTBAR_WIDTH / 2;
		int groupX = Mth.clamp(hotbarRight + HUD_RIGHT_OFFSET, 2, Math.max(2, screenWidth - totalWidth - 2));
		int groupY = screenHeight - HUD_ICON_SIZE - HUD_BOTTOM_OFFSET;
		int circleX = groupX;
		int keyX = circleX + HUD_ICON_SIZE + HUD_ICON_GAP;

		renderCooldownIndicator(guiGraphics, instance, circleX, groupY, HUD_ICON_SIZE,
				Mth.clamp(progress, 0.0F, 1.0F));
		renderKeyBadge(guiGraphics, instance, keyX, groupY, keyBadgeWidth, HUD_ICON_SIZE, keyLabel);
	}

	private static void renderCooldownIndicator(GuiGraphics guiGraphics, Minecraft instance, int x, int y, int size,
			float progress) {
		ResourceLocation iconTexture = progress >= 1.0F ? HUD_ICON_READY_TEXTURE : HUD_ICON_COOLDOWN_TEXTURE;
		if (progress >= 1.0F) {
			renderReadyCircle(guiGraphics, x, y, size);
		} else {
			renderCooldownCircleBackground(guiGraphics, x, y, size);
			renderCooldownProgress(guiGraphics, x, y, size, progress);
		}

		if (instance.getResourceManager().getResource(iconTexture).isPresent()) {
			renderCustomCooldownIcon(guiGraphics, iconTexture, x, y, size);
		}
	}

	private static void renderCustomCooldownIcon(GuiGraphics guiGraphics, ResourceLocation texture, int x, int y,
			int size) {
		int iconSize = Math.max(1, size - HUD_ICON_FOREGROUND_INSET * 2);
		int iconX = x + (size - iconSize) / 2;
		int iconY = y + (size - iconSize) / 2;
		guiGraphics.blit(texture, iconX, iconY, iconSize, iconSize, 0.0F, 0.0F, HUD_ICON_TEXTURE_SIZE,
				HUD_ICON_TEXTURE_SIZE, HUD_ICON_TEXTURE_SIZE, HUD_ICON_TEXTURE_SIZE);
	}

	private static void renderCooldownCircleBackground(GuiGraphics guiGraphics, int x, int y, int size) {
		double centerX = x + size / 2.0D;
		double centerY = y + size / 2.0D;
		double outerRadius = size / 2.0D - 0.35D;
		double outerRadiusSq = outerRadius * outerRadius;

		for (int pixelY = y; pixelY < y + size; pixelY++) {
			for (int pixelX = x; pixelX < x + size; pixelX++) {
				double dx = pixelX + 0.5D - centerX;
				double dy = pixelY + 0.5D - centerY;
				double distanceSq = dx * dx + dy * dy;

				if (distanceSq > outerRadiusSq) {
					continue;
				}

				guiGraphics.fill(pixelX, pixelY, pixelX + 1, pixelY + 1, HUD_CIRCLE_BACKGROUND_COLOR);
			}
		}
	}

	private static void renderReadyCircle(GuiGraphics guiGraphics, int x, int y, int size) {
		double centerX = x + size / 2.0D;
		double centerY = y + size / 2.0D;
		double outerRadius = size / 2.0D - 0.35D;
		double outerRadiusSq = outerRadius * outerRadius;

		for (int pixelY = y; pixelY < y + size; pixelY++) {
			float gradientProgress = size <= 1 ? 0.0F : (pixelY - y) / (float) (size - 1);
			int readyColor = lerpColor(HUD_READY_FILL_TOP_COLOR, HUD_READY_FILL_BOTTOM_COLOR, gradientProgress);
			for (int pixelX = x; pixelX < x + size; pixelX++) {
				double dx = pixelX + 0.5D - centerX;
				double dy = pixelY + 0.5D - centerY;
				double distanceSq = dx * dx + dy * dy;

				if (distanceSq > outerRadiusSq) {
					continue;
				}

				guiGraphics.fill(pixelX, pixelY, pixelX + 1, pixelY + 1, readyColor);
			}
		}
	}

	private static void renderCooldownProgress(GuiGraphics guiGraphics, int x, int y, int size, float progress) {
		if (progress <= 0.0F) {
			return;
		}

		double centerX = x + size / 2.0D;
		double centerY = y + size / 2.0D;
		double outerRadius = size / 2.0D - 0.35D;
		double outerRadiusSq = outerRadius * outerRadius;
		double progressAngle = Math.PI * 2.0D * Mth.clamp(progress, 0.0F, 1.0F);

		for (int pixelY = y; pixelY < y + size; pixelY++) {
			for (int pixelX = x; pixelX < x + size; pixelX++) {
				double dx = pixelX + 0.5D - centerX;
				double dy = pixelY + 0.5D - centerY;
				double distanceSq = dx * dx + dy * dy;

				if (distanceSq > outerRadiusSq) {
					continue;
				}

				double angle = (Math.atan2(dy, dx) + Math.PI / 2.0D + Math.PI * 2.0D) % (Math.PI * 2.0D);
				if (angle <= progressAngle) {
					int color = dy < 0.0D ? HUD_COOLDOWN_HIGHLIGHT_COLOR : HUD_COOLDOWN_COLOR;
					guiGraphics.fill(pixelX, pixelY, pixelX + 1, pixelY + 1, color);
				}
			}
		}
	}

	private static int lerpColor(int startColor, int endColor, float progress) {
		float clampedProgress = Mth.clamp(progress, 0.0F, 1.0F);
		int startAlpha = startColor >>> 24 & 0xFF;
		int startRed = startColor >>> 16 & 0xFF;
		int startGreen = startColor >>> 8 & 0xFF;
		int startBlue = startColor & 0xFF;
		int endAlpha = endColor >>> 24 & 0xFF;
		int endRed = endColor >>> 16 & 0xFF;
		int endGreen = endColor >>> 8 & 0xFF;
		int endBlue = endColor & 0xFF;

		int alpha = Mth.floor(Mth.lerp(clampedProgress, startAlpha, endAlpha));
		int red = Mth.floor(Mth.lerp(clampedProgress, startRed, endRed));
		int green = Mth.floor(Mth.lerp(clampedProgress, startGreen, endGreen));
		int blue = Mth.floor(Mth.lerp(clampedProgress, startBlue, endBlue));
		return alpha << 24 | red << 16 | green << 8 | blue;
	}

	private static void renderKeyBadge(GuiGraphics guiGraphics, Minecraft instance, int x, int y, int width, int height,
			String keyLabel) {
		fillRoundedRect(guiGraphics, x, y, width, height, HUD_KEY_RADIUS, HUD_BORDER_COLOR);
		fillRoundedRect(guiGraphics, x + 1, y + 1, width - 2, height - 2, HUD_KEY_RADIUS - 1, HUD_KEY_FRAME_COLOR);
		fillRoundedRect(guiGraphics, x + 2, y + 2, width - 4, height - 4, HUD_KEY_RADIUS - 2,
				HUD_KEY_BOTTOM_EDGE_COLOR);
		fillRoundedRect(guiGraphics, x + 2, y + 2, width - 4, height - 5, HUD_KEY_RADIUS - 2, HUD_KEY_FACE_COLOR);
		fillRoundedRect(guiGraphics, x + 3, y + 3, width - 6, Math.max(4, height / 2), Math.max(1, HUD_KEY_RADIUS - 3),
				HUD_KEY_TOP_EDGE_COLOR);
		fillRoundedRect(guiGraphics, x + 3, y + 4, width - 6, Math.max(4, height - 8), Math.max(1, HUD_KEY_RADIUS - 3),
				HUD_KEY_FACE_HIGHLIGHT_COLOR);
		drawScaledCenteredLabel(guiGraphics, instance, keyLabel, x + width / 2, y + height / 2 + 1,
				width - HUD_KEY_HORIZONTAL_PADDING * 2);
	}

	private static void fillRoundedRect(GuiGraphics guiGraphics, int x, int y, int width, int height, int radius,
			int color) {
		if (width <= 0 || height <= 0) {
			return;
		}

		int clampedRadius = Math.max(0, Math.min(radius, Math.min(width, height) / 2));
		if (clampedRadius == 0) {
			guiGraphics.fill(x, y, x + width, y + height, color);
			return;
		}

		for (int row = 0; row < height; row++) {
			int left = -1;
			int right = -1;

			for (int column = 0; column < width; column++) {
				if (!isInsideRoundedRect(column, row, width, height, clampedRadius)) {
					continue;
				}

				if (left < 0) {
					left = column;
				}
				right = column;
			}

			if (left >= 0) {
				guiGraphics.fill(x + left, y + row, x + right + 1, y + row + 1, color);
			}
		}
	}

	private static boolean isInsideRoundedRect(int column, int row, int width, int height, int radius) {
		int innerLeft = radius;
		int innerRight = width - radius - 1;
		int innerTop = radius;
		int innerBottom = height - radius - 1;
		int nearestX = Mth.clamp(column, innerLeft, innerRight);
		int nearestY = Mth.clamp(row, innerTop, innerBottom);
		int dx = column - nearestX;
		int dy = row - nearestY;
		return dx * dx + dy * dy <= radius * radius;
	}

	private static int getKeyBadgeWidth(Minecraft instance, String keyLabel) {
		return Math.max(HUD_ICON_SIZE, instance.font.width(keyLabel) + HUD_KEY_HORIZONTAL_PADDING * 2);
	}

	private static void drawScaledCenteredLabel(GuiGraphics guiGraphics, Minecraft instance, String label, int centerX,
			int centerY, int maxWidth) {
		int textWidth = Math.max(1, instance.font.width(label));
		float scale = Math.min(1.0F, maxWidth / (float) textWidth);
		float drawX = (centerX / scale) - (textWidth / 2.0F);
		float drawY = (centerY / scale) - (instance.font.lineHeight / 2.0F);

		guiGraphics.pose().pushPose();
		guiGraphics.pose().scale(scale, scale, 1.0F);
		guiGraphics.drawString(instance.font, label, drawX, drawY, HUD_TEXT_COLOR, false);
		guiGraphics.pose().popPose();
	}

	private static String getBoundKeyLabel() {
		String label = KeyBinding.DODGE_KEY.getTranslatedKeyMessage().getString().toUpperCase(Locale.ROOT);
		label = label.replace("LEFT ", "L ").replace("RIGHT ", "R ");
		label = label.replace("CONTROL", "CTRL").replace("SPACE", "SPACE").replace("SHIFT", "SHIFT");
		label = label.replace("RETURN", "ENTER").replace("ESCAPE", "ESC");
		label = label.replace("DELETE", "DEL").replace("INSERT", "INS");

		if (label.startsWith("MOUSE ")) {
			label = "MOUSE " + label.substring("MOUSE ".length()).trim();
		} else if (label.startsWith("BUTTON ")) {
			label = "BTN " + label.substring("BUTTON ".length()).trim();
		} else if (label.startsWith("NUMPAD ")) {
			label = "NUM " + label.substring("NUMPAD ".length()).trim();
		}

		label = label.replace("ARROW", "").replaceAll("\\s+", " ").trim();

		return label.isEmpty() ? "?" : label;
	}

	@Mod.EventBusSubscriber(modid = Extradash.MODID, value = Dist.CLIENT)
	public static class ClientForgeEvents {
		@SubscribeEvent
		public static void onKeyInput(InputEvent.Key event) {
			Minecraft instance = Minecraft.getInstance();
			if (instance.player != null) {
				if (KeyBinding.DODGE_KEY.consumeClick() && !ExtradashClientConfig.DOUBLE_TAP_MODE.get()) {
					InputHandlers.singleTapHandler();
				} else if (ExtradashClientConfig.DOUBLE_TAP_MODE.get()) {
					InputHandlers.doubleTapInputHandler();
				}
			}
		}

		@SubscribeEvent
		public static void clientTickEvents(ClientTickEvent event) {
			Minecraft instance = Minecraft.getInstance();
			if (event.phase == TickEvent.Phase.START && instance.player != null && !instance.isPaused()) {
				if (currentCooldown > 0) {
					currentCooldown--;
				}
			}
		}

	}

	@Mod.EventBusSubscriber(modid = Extradash.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
	public static class ClientModEvents {
		@SubscribeEvent
		public static void onKeyRegistry(RegisterKeyMappingsEvent event) {
			event.register(KeyBinding.DODGE_KEY);
		}

		@SubscribeEvent
		public static void onRegisterGuiOverlays(RegisterGuiOverlaysEvent event) {
			event.registerAboveAll("dodge_bar", DODGE_BAR_OVERLAY);
		}
	}
}
