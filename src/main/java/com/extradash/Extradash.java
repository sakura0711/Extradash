package com.extradash;

import com.extradash.config.ExtradashClientConfig;
import com.extradash.config.ExtradashCommonConfig;
import com.extradash.networking.ExtradashMessages;
import com.extradash.sound.ExtradashSounds;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Extradash.MODID)
public class Extradash {
    public static final String MODID = "extradash";

    public Extradash(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();
        modEventBus.addListener(this::commonSetup);
        
		context.registerConfig(ModConfig.Type.CLIENT, ExtradashClientConfig.SPEC, "extradash-client.toml");
		context.registerConfig(ModConfig.Type.COMMON, ExtradashCommonConfig.SPEC, "extradash-common.toml");
		
		ExtradashSounds.register(modEventBus);

        MinecraftForge.EVENT_BUS.register(this);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
    	event.enqueueWork(() -> {
			ExtradashMessages.register();
		});
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }

}
