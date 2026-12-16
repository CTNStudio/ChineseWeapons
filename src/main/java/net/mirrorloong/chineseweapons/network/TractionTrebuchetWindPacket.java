package net.mirrorloong.chineseweapons.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.mirrorloong.chineseweapons.entity.TractionTrebuchetEntity;

import java.util.function.Supplier;

public class TractionTrebuchetWindPacket {

    private final boolean winding;

    public TractionTrebuchetWindPacket(boolean winding) {
        this.winding = winding;
    }

    public TractionTrebuchetWindPacket(FriendlyByteBuf buffer) {
        this.winding = buffer.readBoolean();
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeBoolean(this.winding);
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayer player = context.get().getSender();
            if (player == null) {
                return;
            }
            TractionTrebuchetEntity trebuchet = TractionTrebuchetEntity.findOperating(player);
            if (trebuchet != null) {
                trebuchet.setWinding(this.winding);
            }
        });
        context.get().setPacketHandled(true);
    }
}
