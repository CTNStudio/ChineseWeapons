package net.mirrorloong.chineseweapons.network;

import net.minecraft.network.FriendlyByteBuf;
import net.mirrorloong.chineseweapons.client.BedCrossbowClientEvents;

public class BedCrossbowShakePacket implements ModPacket {

    public static final int ID = 6;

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

    @Override
    public int id() {
        return ID;
    }

    @Override
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeFloat(this.strength);
    }

    public static BedCrossbowShakePacket decode(FriendlyByteBuf buffer) {
        return new BedCrossbowShakePacket(buffer);
    }

    public void handleClient() {
        BedCrossbowClientEvents.triggerCrossbowShake(this.strength);
    }
}
