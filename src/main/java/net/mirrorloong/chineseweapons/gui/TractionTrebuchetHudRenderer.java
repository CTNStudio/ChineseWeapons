package net.mirrorloong.chineseweapons.gui;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.mirrorloong.chineseweapons.ChineseweaponsMod;
import net.mirrorloong.chineseweapons.entity.TractionTrebuchetEntity;

public final class TractionTrebuchetHudRenderer {

    private static final ResourceLocation DURABILITY_TEXTURE =
            new ResourceLocation(ChineseweaponsMod.MODID,
                    "textures/gui/traction_trebuchet_durability.png");
    private static final int DURABILITY_WIDTH = 45;
    private static final int DURABILITY_HEIGHT = 18;
    private static final int CHARGE_WIDTH = 17;
    private static final int CHARGE_HEIGHT = 5;

    private static boolean registered;

    private TractionTrebuchetHudRenderer() {
    }

    public static void init() {
        if (registered) {
            return;
        }
        registered = true;
        HudRenderCallback.EVENT.register(TractionTrebuchetHudRenderer::onRenderGui);
    }

    private static void onRenderGui(GuiGraphics graphics, float tickDelta) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) {
            return;
        }
        TractionTrebuchetEntity trebuchet = TractionTrebuchetEntity.findOperating(player);
        if (trebuchet == null) {
            return;
        }

        int x = minecraft.getWindow().getGuiScaledWidth() - DURABILITY_WIDTH - 8;
        int y = 8;

        float durability = Mth.clamp(trebuchet.getHealth() / 6000.0F, 0.0F, 1.0F);
        BedCrossbowHudRenderer.renderDurabilityBar(graphics, DURABILITY_TEXTURE,
                x, y, durability);
        String durabilityText = Component.translatable(
                "gui.chineseweapons.bed_crossbow.durability",
                Integer.toString((int) trebuchet.getHealth())).getString();
        graphics.drawString(minecraft.font, durabilityText,
                x - 4 - minecraft.font.width(durabilityText), y + 5,
                0xFFFFFFFF, true);

        boolean hasCaptive = !trebuchet.getPassengers().isEmpty();
        if (!trebuchet.isLoaded() && !hasCaptive) {
            return;
        }

        int chargeX = x + DURABILITY_WIDTH - CHARGE_WIDTH;
        int chargeY = y + DURABILITY_HEIGHT + 6;
        float charge = trebuchet.getChargeRatio();
        BedCrossbowHudRenderer.renderChargeBar(graphics, chargeX, chargeY, charge);

        String percent = Math.round(charge * 100.0F) + "%";
        int textX = chargeX - 4 - minecraft.font.width(percent);
        ItemStack loaded = trebuchet.getLoadedStack();
        if (trebuchet.isLoaded() && !loaded.isEmpty()) {
            graphics.renderItem(loaded, textX - 18, chargeY - 5);
        }
        graphics.drawString(minecraft.font, percent, textX, chargeY - 2, 0xFFFFFFFF, true);
    }
}
