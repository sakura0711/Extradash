package com.extradash.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class ExtradashCommonConfig {
	public static final int FIXED_DODGE_COOLDOWN_TICKS = 100;

	public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
	public static final ForgeConfigSpec SPEC;

	public static final ForgeConfigSpec.ConfigValue<Integer> INVINCIBILITY_TICKS;

	public static final ForgeConfigSpec.ConfigValue<Double> DODGE_STRENGTH;
	public static final ForgeConfigSpec.ConfigValue<Double> DODGE_HEIGHT;

	
	public static final ForgeConfigSpec.ConfigValue<Boolean> DODGE_WHILST_AIRBORNE;
	
	//TODO: Add the tutorial back!
	static {
		BUILDER.push("extradash Common Config");
		
		INVINCIBILITY_TICKS = BUILDER.comment("How many ticks the player is invincible for after dodging")
				.define("Invincibility Ticks", 6);
		
		DODGE_STRENGTH = BUILDER.comment("How far the player moves when dodging")
				.define("Dodge Strength", 0.25d);
		DODGE_HEIGHT = BUILDER.comment("How high the player moves when dodging")
				.define("Dodge Height", 0.2d);
		
		
		DODGE_WHILST_AIRBORNE = BUILDER.comment("Whether the player can dodge in mid-air").define("Dodge Whilst Airborne", false);

		BUILDER.pop();
		SPEC = BUILDER.build();
	}
}
