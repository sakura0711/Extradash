package com.extradash.networking.messages;

import java.util.function.Supplier;

import com.extradash.Extradash;
import com.extradash.client.ExtradashClientStorage;
import com.extradash.client.animation.DodgeAnimator;

import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

public class DodgeAnimationSTCPacket {
	
	private final String direction;
	private final int id;
	
		public DodgeAnimationSTCPacket(String direction, int id) {
			this.direction = direction;
			this.id = id;
		}

		public DodgeAnimationSTCPacket(FriendlyByteBuf buf) {
			this.direction = buf.readUtf();
			this.id = buf.readInt();
		}

		public void toBytes(FriendlyByteBuf buf) {
			buf.writeUtf(direction);
			buf.writeInt(id);
		}

		public boolean handle(Supplier<NetworkEvent.Context> supplier) {
			NetworkEvent.Context context = supplier.get();
			context.enqueueWork(() -> {
				Minecraft instance = Minecraft.getInstance();
				var player = instance.level.getEntity(id);
				animatePlayer(DodgeAnimator.DodgeDirection.valueOf(direction), (AbstractClientPlayer) player);
			});
			return true;
		}
		
		public static void animatePlayer(DodgeAnimator.DodgeDirection direction, AbstractClientPlayer player) {
			if(ExtradashClientStorage.isAnimating()) {
				var animation = DodgeAnimator.animationData.get(player);
				if (animation != null) {
					switch (direction) {
					case FORWARDS:
						animation.setAnimation(new KeyframeAnimationPlayer(PlayerAnimationRegistry
								.getAnimation(Extradash.id("animation.player.dodge"))));
						break;
					case LEFT:
						animation.setAnimation(new KeyframeAnimationPlayer(PlayerAnimationRegistry
								.getAnimation(Extradash.id("animation.player.dodge.left"))));
						break;
					case RIGHT:
						animation.setAnimation(new KeyframeAnimationPlayer(PlayerAnimationRegistry
								.getAnimation(Extradash.id("animation.player.dodge.right"))));
						break;
					case FORWARDS_LEFT:
						animation.setAnimation(new KeyframeAnimationPlayer(PlayerAnimationRegistry
								.getAnimation(Extradash.id("animation.player.dodge.forwardsleft"))));
						break;
					case FORWARDS_RIGHT:
						animation.setAnimation(new KeyframeAnimationPlayer(PlayerAnimationRegistry
								.getAnimation(Extradash.id("animation.player.dodge.forwardsright"))));
					break;
					case BACKWARDS_LEFT:
						animation.setAnimation(new KeyframeAnimationPlayer(PlayerAnimationRegistry
								.getAnimation(Extradash.id("animation.player.dodge.backwardsleft"))));
						break;
					case BACKWARDS_RIGHT:
						animation.setAnimation(new KeyframeAnimationPlayer(PlayerAnimationRegistry
								.getAnimation(Extradash.id("animation.player.dodge.backwardsright"))));
					break;
					default:
						animation.setAnimation(new KeyframeAnimationPlayer(PlayerAnimationRegistry
								.getAnimation(Extradash.id("animation.player.dodge.backwards"))));
						break;
					}
				}
			}
		}
}
