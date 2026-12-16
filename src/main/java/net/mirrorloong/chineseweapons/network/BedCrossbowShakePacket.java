package net.mirrorloong.chineseweapons.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import net.mirrorloong.chineseweapons.client.BedCrossbowClientEvents;

import java.util.function.Supplier;

public class BedCrossbowShakePacket {

    private final float strength;

    public BedCrossbowShakePacket() {
        this(1.0F);
    }

    public BedCrossbowShakePacket(float strength) {
        this.strength = strength;
    }

    public BedCrossbowShakePacket(FriendlyByteBuf buffer) {
        this.strength = buffer.readFloat();
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeFloat(this.strength);
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            if (context.get().getDirection().getReceptionSide().isClient()) {
                BedCrossbowClientEvents.triggerCrossbowShake(this.strength);
            }
        });
        context.get().setPacketHandled(true);
    }
}
