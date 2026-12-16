package net.mirrorloong.chineseweapons.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.mirrorloong.chineseweapons.ChineseweaponsMod;
import net.mirrorloong.chineseweapons.entity.TractionTrebuchetEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class TractionTrebuchetWindPacket implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<TractionTrebuchetWindPacket> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath(ChineseweaponsMod.MODID, "traction_trebuchet_wind"));

    public static final StreamCodec<FriendlyByteBuf, TractionTrebuchetWindPacket> STREAM_CODEC =
            StreamCodec.of(
                    (buffer, packet) -> buffer.writeBoolean(packet.winding),
                    buffer -> new TractionTrebuchetWindPacket(buffer.readBoolean())
            );

    private final boolean winding;

    public TractionTrebuchetWindPacket(boolean winding) {
        this.winding = winding;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(TractionTrebuchetWindPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            TractionTrebuchetEntity trebuchet = TractionTrebuchetEntity.findOperating(player);
            if (trebuchet != null) {
                trebuchet.setWinding(packet.winding);
            }
        });
    }
}
