package com.extradash.sound;

import com.extradash.Extradash;

import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ExtradashSounds {
	
	public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, Extradash.MODID);

	public static final RegistryObject<SoundEvent> DODGE_SOUND = SOUNDS.register("dodge", () -> SoundEvent.createVariableRangeEvent(Extradash.id("dodge")));
	
	public static void register(IEventBus bus) {
		SOUNDS.register(bus);
	}
	
}
