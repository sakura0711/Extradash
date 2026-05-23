package com.extradash.client;

import com.extradash.config.ExtradashClientConfig;

public class ExtradashClientStorage {

	private static boolean airborne;
	private static double power;
	private static double verticality;
	private static boolean animating = ExtradashClientConfig.DISPLAY_ANIMATION.get();

	public static boolean allowAirborne() {
		return airborne;
	}
	public static void setAirborne(boolean airborne) {
		ExtradashClientStorage.airborne = airborne;
	}
	public static double getVerticality() {
		return verticality;
	}
	public static void setVerticality(double verticality) {
		ExtradashClientStorage.verticality = verticality;
	}
	public static double getPower() {
		return power;
	}
	public static void setPower(double power) {
		ExtradashClientStorage.power = power;
	}
	public static boolean isAnimating() {
		return animating;
	}
	
	
}
