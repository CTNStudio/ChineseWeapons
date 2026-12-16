package net.mirrorloong.chineseweapons.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.mirrorloong.chineseweapons.entity.TractionTrebuchetEntity;

public class TractionTrebuchetWindPacket implements ModPacket {

    public static final int ID = 7;

    private final boolean winding;

    public TractionTrebuchetWindPacket(boolean winding) {
        this.winding = winding;
    }

    public TractionTrebuchetWindPacket(FriendlyByteBuf buffer) {
        this.winding = buffer.readBoolean();
    }

    @Override
    public int id() {
        return ID;
    }

    @Override
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeBoolean(this.winding);
    }

    public static TractionTrebuchetWindPacket decode(FriendlyByteBuf buffer) {
        return new TractionTrebuchetWindPacket(buffer);
    }

    public void handle(ServerPlayer player) {
        if (player == null) {
            return;
        }
        TractionTrebuchetEntity trebuchet = TractionTrebuchetEntity.findOperating(player);
        if (trebuchet != null) {
            trebuchet.setWinding(this.winding);
        }
    }
}
