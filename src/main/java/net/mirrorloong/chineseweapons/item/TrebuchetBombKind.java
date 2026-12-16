package net.mirrorloong.chineseweapons.item;

import net.minecraft.world.item.ItemStack;

public enum TrebuchetBombKind {
    CHINA_CALTROP("china_caltrop", 3.0F, 8.0D, 1.0F, 5.0D, 200, 100),
    IRON_CALTROP("iron_caltrop", 3.0F, 10.0D, 1.0F, 8.0D, 200, 100),
    SMOKE_BALL("traction_trebuchet_shoot", 2.0F, 12.0D, 1.0F, 8.0D, 300, 300);

    private final String id;
    private final float power;
    private final double effectRadius;
    private final float thrownPower;
    private final double thrownRadius;
    private final int effectDurationTicks;
    private final int thrownEffectDurationTicks;

    TrebuchetBombKind(String id, float power, double effectRadius, float thrownPower,
                      double thrownRadius, int effectDurationTicks, int thrownEffectDurationTicks) {
        this.id = id;
        this.power = power;
        this.effectRadius = effectRadius;
        this.thrownPower = thrownPower;
        this.thrownRadius = thrownRadius;
        this.effectDurationTicks = effectDurationTicks;
        this.thrownEffectDurationTicks = thrownEffectDurationTicks;
    }

    public String getId() {
        return this.id;
    }

    public float getPower() {
        return this.power;
    }

    public double getEffectRadius() {
        return this.effectRadius;
    }

    public float getThrownPower() {
        return this.thrownPower;
    }

    public double getThrownRadius() {
        return this.thrownRadius;
    }

    public int getEffectDurationTicks() {
        return this.effectDurationTicks;
    }

    public int getThrownEffectDurationTicks() {
        return this.thrownEffectDurationTicks;
    }

    public static TrebuchetBombKind byId(int id) {
        TrebuchetBombKind[] values = values();
        return id >= 0 && id < values.length ? values[id] : CHINA_CALTROP;
    }

    public static TrebuchetBombKind byItem(ItemStack stack) {
        if (stack.getItem() instanceof TrebuchetBombItem bomb) {
            return bomb.getKind();
        }
        return null;
    }
}
