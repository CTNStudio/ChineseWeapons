package net.mirrorloong.chineseweapons.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.mirrorloong.chineseweapons.ChineseweaponsMod;
import net.mirrorloong.chineseweapons.entity.BedCrossbowEntity;

@Mod.EventBusSubscriber(modid = ChineseweaponsMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class BedCrossbowHudRenderer {

    private static final ResourceLocation DURABILITY_TEXTURE =
            new ResourceLocation(ChineseweaponsMod.MODID, "textures/gui/bed_crossbow_durability.png");
    private static final ResourceLocation CHARGE_TEXTURE =
            new ResourceLocation(ChineseweaponsMod.MODID, "textures/gui/bed_crossbow_charge_up.png");

    private static final int DURABILITY_WIDTH = 45;
    private static final int DURABILITY_HEIGHT = 18;
    private static final int CHARGE_WIDTH = 17;
    private static final int CHARGE_HEIGHT = 5;

    private BedCrossbowHudRenderer() {
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) {
            return;
        }
        BedCrossbowEntity crossbow = BedCrossbowEntity.findOperating(player);
        if (crossbow == null) {
            return;
        }

        GuiGraphics graphics = event.getGuiGraphics();
        int screenWidth = event.getWindow().getGuiScaledWidth();
        int x = screenWidth - DURABILITY_WIDTH - 8;
        int y = 8;

        float durability = Mth.clamp(
                crossbow.getHealth() / BedCrossbowEntity.MAX_HEALTH, 0.0F, 1.0F);
        renderDurabilityBar(graphics, x, y, durability);

        String durabilityText = Component.translatable(
                "gui.chineseweapons.bed_crossbow.durability",
                Integer.toString((int) crossbow.getHealth())).getString();
        graphics.drawString(minecraft.font, durabilityText,
                x - 4 - minecraft.font.width(durabilityText), y + 5,
                0xFFFFFFFF, true);

        if (!crossbow.hasLoadedBolt()) {
            return;
        }

        int chargeX = x + DURABILITY_WIDTH - CHARGE_WIDTH;
        int chargeY = y + DURABILITY_HEIGHT + 6;
        float charge = Mth.clamp(crossbow.getCharge(), 0.0F, 1.0F);
        graphics.blit(CHARGE_TEXTURE, chargeX, chargeY, 0, 0,
                CHARGE_WIDTH, CHARGE_HEIGHT, CHARGE_WIDTH, CHARGE_HEIGHT);
        maskChargeBar(graphics, chargeX, chargeY, charge);

        String chargeText = Component.translatable(
                "gui.chineseweapons.bed_crossbow.charge",
                Math.round(charge * 100.0F) + "%").getString();
        int chargeTextX = chargeX - 4 - minecraft.font.width(chargeText);
        ItemStack loaded = crossbow.getLoadedStack();
        if (!loaded.isEmpty()) {
            graphics.renderItem(loaded, chargeTextX - 18, chargeY - 5);
        }
        graphics.drawString(minecraft.font, chargeText,
                chargeTextX, chargeY - 2, 0xFFFFFFFF, true);
    }

    public static void renderDurabilityBar(GuiGraphics graphics, int x, int y, float durability) {
        renderDurabilityBar(graphics, DURABILITY_TEXTURE, x, y, durability);
    }

    public static void renderDurabilityBar(GuiGraphics graphics, ResourceLocation texture,
                                           int x, int y, float durability) {
        graphics.blit(texture, x, y, 0, 0,
                DURABILITY_WIDTH, DURABILITY_HEIGHT, DURABILITY_WIDTH, DURABILITY_HEIGHT);
        maskDurabilityBar(graphics, x, y, Mth.clamp(durability, 0.0F, 1.0F));
    }

    private static void maskDurabilityBar(GuiGraphics graphics, int x, int y, float ratio) {
        int barX = x + 16;
        int barY = y + 7;
        int width = 28;
        float cutoff = width * ratio;
        int emptyColor = 0xFF3A2118;

        for (int col = 0; col < width; col++) {
            if (col + 1 <= cutoff) {
                continue;
            }
            int top = col == 0 ? 4 : (col == 1 ? 3 : 0);
            int from = barX + Math.max(col, (int) Math.ceil(cutoff));
            if (from < barX + col + 1) {
                graphics.fill(from, barY + top, barX + col + 1, barY + 5, emptyColor);
            }
        }
    }

    private static void maskChargeBar(GuiGraphics graphics, int x, int y, float ratio) {
        int barX = x + 1;
        int barY = y + 1;
        int width = 15;
        float cutoff = width * ratio;
        int emptyColor = 0xFF18202A;

        for (int col = 0; col < width; col++) {
            if (col + 1 <= cutoff) {
                continue;
            }
            int from = barX + Math.max(col, (int) Math.ceil(cutoff));
            if (from < barX + col + 1) {
                graphics.fill(from, barY, barX + col + 1, barY + 3, emptyColor);
            }
        }
    }

    public static void renderChargeBar(GuiGraphics graphics, int x, int y, float charge) {
        float ratio = Mth.clamp(charge, 0.0F, 1.0F);
        graphics.blit(CHARGE_TEXTURE, x, y, 0, 0,
                CHARGE_WIDTH, CHARGE_HEIGHT, CHARGE_WIDTH, CHARGE_HEIGHT);
        maskChargeBar(graphics, x, y, ratio);
    }
}
