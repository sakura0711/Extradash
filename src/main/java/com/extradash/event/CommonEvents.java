package com.extradash.event;

import com.extradash.Extradash;
import com.extradash.capability.InvincibleCapability;
import com.extradash.capability.PlayerInvincibilityProvider;
import com.extradash.config.ExtradashCommonConfig;
import com.extradash.networking.ExtradashMessages;
import com.extradash.networking.messages.ConfigSyncSTCPacket;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Extradash.MODID)
public class CommonEvents {

	@SubscribeEvent
	public static void playerTickEvent(PlayerTickEvent event) {
		if (event.side == LogicalSide.SERVER && event.phase == TickEvent.Phase.START) {
			event.player.getCapability(PlayerInvincibilityProvider.PLAYER_INVINCIBILITY).ifPresent(i -> {
				if (i.getInvincibility() > 0) {
					i.subInvincibility(1);
				}
				if (i.getDodgeCooldown() > 0) {
					i.subDodgeCooldown(1);
				}
			});
		}
	}

	@SubscribeEvent
	public static void onPlayerHit(LivingHurtEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			player.getCapability(PlayerInvincibilityProvider.PLAYER_INVINCIBILITY).ifPresent(i -> {
				DamageSource dragonBreath = event.getEntity().level().damageSources().dragonBreath();
				if (i.getInvincibility() > 0 && (event.getSource() == dragonBreath
						|| event.getSource().getEntity() instanceof Mob
						|| event.getSource().getEntity() instanceof ServerPlayer)) {
					event.setCanceled(true);
				}
			});
		}
	}

	@SubscribeEvent
	public static void onPlayerJoinWorld(EntityJoinLevelEvent event) {
		Level level = event.getLevel();
		if (!level.isClientSide && (event.getEntity() instanceof ServerPlayer player)) {
			ExtradashMessages.sendToPlayer(new ConfigSyncSTCPacket(ExtradashCommonConfig.DODGE_WHILST_AIRBORNE.get(),
					ExtradashCommonConfig.DODGE_STRENGTH.get(), ExtradashCommonConfig.DODGE_HEIGHT.get()), player);
		}
	}

	@SubscribeEvent
	public static void onAttachCapabilitiesPlayer(AttachCapabilitiesEvent<Entity> event) {
		if (event.getObject() instanceof Player) {
			if (!event.getObject().getCapability(PlayerInvincibilityProvider.PLAYER_INVINCIBILITY).isPresent()) {
				event.addCapability(Extradash.id("properties"),
						new PlayerInvincibilityProvider());
			}
		}
	}

	@SubscribeEvent
	public static void onPlayerCloned(PlayerEvent.Clone event) {
		if (!event.isWasDeath()) {
			event.getOriginal().getCapability(PlayerInvincibilityProvider.PLAYER_INVINCIBILITY).ifPresent(oldStore -> {
				event.getEntity().getCapability(PlayerInvincibilityProvider.PLAYER_INVINCIBILITY)
						.ifPresent(newStore -> {
							newStore.copyFrom(oldStore);
						});
			});
		}
	}

	@SubscribeEvent
	public static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
		event.register(InvincibleCapability.class);
	}

}