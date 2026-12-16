package net.mirrorloong.chineseweapons.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.mirrorloong.chineseweapons.ChineseweaponsMod;
import net.mirrorloong.chineseweapons.client.BedCrossbowClientEvents;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record BedCrossbowShakePacket(float strength) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<BedCrossbowShakePacket> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath(ChineseweaponsMod.MODID, "bed_crossbow_shake"));

    public static final StreamCodec<FriendlyByteBuf, BedCrossbowShakePacket> STREAM_CODEC =
            StreamCodec.of(
                    (buffer, packet) -> buffer.writeFloat(packet.strength),
                    buffer -> new BedCrossbowShakePacket(buffer.readFloat())
            );

    public BedCrossbowShakePacket() {
        this(1.0F);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(BedCrossbowShakePacket packet, IPayloadContext context) {
        context.enqueueWork(() -> BedCrossbowClientEvents.triggerCrossbowShake(packet.strength));
    }
}
