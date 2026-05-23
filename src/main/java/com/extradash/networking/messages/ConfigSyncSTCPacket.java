package com.extradash.networking.messages;

import java.util.function.Supplier;

import com.extradash.client.ExtradashClientStorage;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

public class ConfigSyncSTCPacket {
	private final boolean airborne;
	private final double power;
	private final double verticality;
	
	public ConfigSyncSTCPacket(boolean airborne, double power, double verticality) {
		this.airborne = airborne;
		this.power = power;
		this.verticality = verticality;
	}

	public ConfigSyncSTCPacket(FriendlyByteBuf buf) {
		this.airborne = buf.readBoolean();
		this.power = buf.readDouble();
		this.verticality = buf.readDouble();
	}

	public void toBytes(FriendlyByteBuf buf) {
		buf.writeBoolean(airborne);
		buf.writeDouble(power);
		buf.writeDouble(verticality);
	}

	public boolean handle(Supplier<NetworkEvent.Context> supplier) {
		NetworkEvent.Context context = supplier.get();
		context.enqueueWork(() -> {
			ExtradashClientStorage.setAirborne(airborne);
			ExtradashClientStorage.setPower(power);
			ExtradashClientStorage.setVerticality(verticality);
		});
		return true;
	}
}
