package com.extradash.util;

import com.extradash.client.ExtradashClientStorage;
import com.extradash.client.animation.DodgeAnimator;
import com.extradash.client.animation.DodgeAnimator.DodgeDirection;
import com.extradash.config.ExtradashCommonConfig;
import com.extradash.event.ClientEvents;
import com.extradash.networking.ExtradashMessages;
import com.extradash.networking.messages.DodgeEffectsCTSPacket;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

public class DodgeHandler {

	public static void handleDodge(DodgeAnimator.DodgeDirection direction) {
		Minecraft instance = Minecraft.getInstance();
		if (instance.player != null && (instance.player.onGround() || ExtradashClientStorage.allowAirborne())
				&& !instance.player.isPassenger() && !instance.player.isCrouching()
				&& ClientEvents.currentCooldown == 0 && instance.screen == null && !instance.player.isSwimming()
				&& (instance.player.getFoodData().getFoodLevel() > 6) && !instance.player.isBlocking()) {

			String animationDirection = DodgeDirection.BACKWARDS.name();

			double power = ExtradashClientStorage.getPower();
			double verticality = ExtradashClientStorage.getVerticality();

			Vec3 look = instance.player.getLookAngle().multiply(power, 0, power).normalize();
			Vec3 forwards = new Vec3(look.x, verticality, look.z);
			Vec3 backwards = new Vec3(-look.x, verticality, -look.z);
			Vec3 left = new Vec3(look.z, verticality, -look.x);
			Vec3 right = new Vec3(-look.z, verticality, look.x);
			
			Vec3 forwardsLeft = forwards.add(left).scale(0.5);
			Vec3 forwardsRight = forwards.add(right).scale(0.5);
			Vec3 backwardsLeft = backwards.add(left).scale(0.5);
			Vec3 backwardsRight = backwards.add(right).scale(0.5);

			switch (direction) {
			case FORWARDS:
				instance.player.push(forwards.x, forwards.y, forwards.z);
				animationDirection = DodgeDirection.FORWARDS.name();
				break;
			case BACKWARDS:
				instance.player.push(backwards.x, backwards.y, backwards.z);
				animationDirection = DodgeDirection.BACKWARDS.name();
				break;
			case LEFT:
				instance.player.push(left.x, left.y, left.z);
				animationDirection = DodgeDirection.LEFT.name();
				break;
			case RIGHT:
				instance.player.push(right.x, right.y, right.z);
				animationDirection = DodgeDirection.RIGHT.name();
				break;
			case BACKWARDS_LEFT:
				instance.player.push(backwardsLeft.x, backwardsLeft.y, backwardsLeft.z);
				animationDirection = DodgeDirection.BACKWARDS_LEFT.name();
				break;
			case BACKWARDS_RIGHT:
				instance.player.push(backwardsRight.x, backwardsRight.y, backwardsRight.z);
				animationDirection = DodgeDirection.BACKWARDS_RIGHT.name();
				break;
			case FORWARDS_LEFT:
				instance.player.push(forwardsLeft.x, forwardsLeft.y, forwardsLeft.z);
				animationDirection = DodgeDirection.FORWARDS_LEFT.name();
				break;
			case FORWARDS_RIGHT:
				instance.player.push(forwardsRight.x, forwardsRight.y, forwardsRight.z);
				animationDirection = DodgeDirection.FORWARDS_RIGHT.name();
				break;
			}

			ClientEvents.currentCooldown = ExtradashCommonConfig.FIXED_DODGE_COOLDOWN_TICKS;
			ExtradashMessages.sendToServer(new DodgeEffectsCTSPacket(animationDirection));
		}
	}

}
