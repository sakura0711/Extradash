package com.extradash.networking.messages;

import java.util.function.Supplier;

import com.extradash.capability.InvincibleCapability;
import com.extradash.capability.PlayerInvincibilityProvider;
import com.extradash.config.ExtradashCommonConfig;
import com.extradash.networking.ExtradashMessages;
import com.extradash.sound.ExtradashSounds;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

public class DodgeEffectsCTSPacket {
	
	private final String direction;
	
		public DodgeEffectsCTSPacket(String direction) {
			this.direction = direction;
		}

		public DodgeEffectsCTSPacket(FriendlyByteBuf buf) {
			this.direction = buf.readUtf();
		}

		public void toBytes(FriendlyByteBuf buf) {
			buf.writeUtf(direction);
		}

		public boolean handle(Supplier<NetworkEvent.Context> supplier) {
			NetworkEvent.Context context = supplier.get();
			context.enqueueWork(() -> {
				ServerPlayer sender = context.getSender();
				if (sender == null) {
					return;
				}

				sender.getCapability(PlayerInvincibilityProvider.PLAYER_INVINCIBILITY).ifPresent(capability -> {
					if (!capability.canDodge()) {
						return;
					}

					applyDodgeEffects(sender, capability);
					ExtradashMessages.sendToPlayersNearbyAndSelf(new DodgeAnimationSTCPacket(direction, sender.getId()), sender);
				});
			});
			return true;
		}

		private static void applyDodgeEffects(ServerPlayer sender, InvincibleCapability capability) {
			sender.level().playSound(null, sender.blockPosition(), ExtradashSounds.DODGE_SOUND.get(), SoundSource.PLAYERS,
					1f, 4f + sender.level().random.nextFloat());
			capability.setInvincibility(ExtradashCommonConfig.INVINCIBILITY_TICKS.get());
			capability.setDodgeCooldown(ExtradashCommonConfig.FIXED_DODGE_COOLDOWN_TICKS);
		}
}
