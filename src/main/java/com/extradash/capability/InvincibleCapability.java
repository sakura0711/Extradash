package com.extradash.capability;

import com.extradash.config.ExtradashCommonConfig;

import net.minecraft.nbt.CompoundTag;

public class InvincibleCapability {
	private int invincibility = 0;
	private int dodgeCooldown = 0;
	private int maxInvincibility = ExtradashCommonConfig.INVINCIBILITY_TICKS.get();
	private final int MIN_INVINCIBILITY = 0;
	private final int MIN_DODGE_COOLDOWN = 0;

	public int getInvincibility() {
		return invincibility;
	}

	public void setInvincibility(int invincibility) {
		this.invincibility = invincibility;
	}

	public void addInvincibility(int invincibility) {
		this.invincibility = Math.min(this.invincibility + invincibility, maxInvincibility);
	}

	public void subInvincibility(int invincibility) {
		this.invincibility = Math.max(this.invincibility - invincibility, MIN_INVINCIBILITY);
	}

	public int getDodgeCooldown() {
		return dodgeCooldown;
	}

	public boolean canDodge() {
		return dodgeCooldown <= MIN_DODGE_COOLDOWN;
	}

	public void setDodgeCooldown(int dodgeCooldown) {
		this.dodgeCooldown = Math.max(dodgeCooldown, MIN_DODGE_COOLDOWN);
	}

	public void subDodgeCooldown(int dodgeCooldown) {
		this.dodgeCooldown = Math.max(this.dodgeCooldown - dodgeCooldown, MIN_DODGE_COOLDOWN);
	}

	public void copyFrom(InvincibleCapability source) {
		this.invincibility = source.invincibility;
		this.dodgeCooldown = source.dodgeCooldown;
	}

	public void saveNBTData(CompoundTag nbt) {
		nbt.putInt("invincibility", this.invincibility);
		nbt.putInt("dodgeCooldown", this.dodgeCooldown);
	}

	public void loadNBTData(CompoundTag nbt) {
		this.invincibility = nbt.getInt("invincibility");
		this.dodgeCooldown = nbt.getInt("dodgeCooldown");
	}
}
