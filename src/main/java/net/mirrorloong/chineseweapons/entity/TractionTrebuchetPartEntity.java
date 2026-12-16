package net.mirrorloong.chineseweapons.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.mirrorloong.chineseweapons.init.ChineseweaponsModEntities;

public class TractionTrebuchetPartEntity extends Entity {

    private static final EntityDataAccessor<Integer> DATA_PARENT =
            SynchedEntityData.defineId(TractionTrebuchetPartEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> DATA_PART =
            SynchedEntityData.defineId(TractionTrebuchetPartEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Float> DATA_OFFSET_X =
            SynchedEntityData.defineId(TractionTrebuchetPartEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_OFFSET_Y =
            SynchedEntityData.defineId(TractionTrebuchetPartEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_OFFSET_Z =
            SynchedEntityData.defineId(TractionTrebuchetPartEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_WIDTH =
            SynchedEntityData.defineId(TractionTrebuchetPartEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_HEIGHT =
            SynchedEntityData.defineId(TractionTrebuchetPartEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_LENGTH =
            SynchedEntityData.defineId(TractionTrebuchetPartEntity.class, EntityDataSerializers.FLOAT);

    private int parentId = -1;
    private String partName = "body";
    private Vec3 localOffset = Vec3.ZERO;
    private float width = 1.0F;
    private float height = 1.0F;
    private float length = 1.0F;

    public TractionTrebuchetPartEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = false;
    }

    public void bind(TractionTrebuchetEntity parent, String partName, Vec3 offset,
                     float width, float height, float length) {
        this.parentId = parent.getId();
        this.partName = partName;
        this.localOffset = offset;
        this.width = width;
        this.height = height;
        this.length = length;
        this.entityData.set(DATA_PARENT, parent.getId());
        this.entityData.set(DATA_PART, partName);
        this.entityData.set(DATA_OFFSET_X, (float) offset.x);
        this.entityData.set(DATA_OFFSET_Y, (float) offset.y);
        this.entityData.set(DATA_OFFSET_Z, (float) offset.z);
        this.entityData.set(DATA_WIDTH, width);
        this.entityData.set(DATA_HEIGHT, height);
        this.entityData.set(DATA_LENGTH, length);
        this.updatePosition(parent);
    }

    private TractionTrebuchetEntity getParent() {
        Entity entity = this.level().getEntity(this.entityData.get(DATA_PARENT));
        return entity instanceof TractionTrebuchetEntity trebuchet ? trebuchet : null;
    }

    private Vec3 getLocalOffset() {
        return new Vec3(this.entityData.get(DATA_OFFSET_X),
                this.entityData.get(DATA_OFFSET_Y), this.entityData.get(DATA_OFFSET_Z));
    }

    private void updatePosition(TractionTrebuchetEntity parent) {
        Vec3 offset = this.getLocalOffset();
        Vec3 right = new Vec3(Math.cos(Math.toRadians(parent.getYRot())), 0.0D,
                Math.sin(Math.toRadians(parent.getYRot())));
        Vec3 forward = parent.getForward();
        Vec3 pos = parent.position()
                .add(right.scale(offset.x))
                .add(forward.scale(offset.z))
                .add(0.0D, offset.y, 0.0D);
        this.setYRot(parent.getYRot());
        this.setPos(pos.x, pos.y, pos.z);
    }

    @Override
    public void tick() {
        super.tick();
        TractionTrebuchetEntity parent = this.getParent();
        if (parent == null || parent.isRemoved()) {
            //客户端同步
            if (this.tickCount > 20) {
                this.discard();
            }
            return;
        }
        this.updatePosition(parent);
    }

    @Override
    protected AABB makeBoundingBox() {
        float w = this.entityData.get(DATA_WIDTH);
        float h = this.entityData.get(DATA_HEIGHT);
        float l = this.entityData.get(DATA_LENGTH);
        double yaw = Math.toRadians(this.getYRot());
        double c = Math.abs(Math.cos(yaw));
        double s = Math.abs(Math.sin(yaw));
        double halfX = (w * c + l * s) / 2.0D;
        double halfZ = (w * s + l * c) / 2.0D;
        return new AABB(
                this.getX() - halfX,
                this.getY() - h / 2.0D,
                this.getZ() - halfZ,
                this.getX() + halfX,
                this.getY() + h / 2.0D,
                this.getZ() + halfZ);
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        TractionTrebuchetEntity parent = this.getParent();
        if (parent == null) {
            return InteractionResult.PASS;
        }
        return parent.interactPart(player, hand, this.entityData.get(DATA_PART));
    }

    public int getParentId() {
        return this.entityData.get(DATA_PARENT);
    }

    public String getPartName() {
        return this.entityData.get(DATA_PART);
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        TractionTrebuchetEntity parent = this.getParent();
        return parent != null && parent.hurt(source, amount);
    }

    @Override
    public boolean canBeCollidedWith() {
        TractionTrebuchetEntity parent = this.getParent();
        if (parent != null && parent.hasOperator()) {
            return false;
        }
        return !"rope_main".equals(this.entityData.get(DATA_PART));
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void push(Entity entity) {
    }

    @Override
    public void push(double x, double y, double z) {
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DATA_PARENT, -1);
        this.entityData.define(DATA_PART, "body");
        this.entityData.define(DATA_OFFSET_X, 0.0F);
        this.entityData.define(DATA_OFFSET_Y, 0.0F);
        this.entityData.define(DATA_OFFSET_Z, 0.0F);
        this.entityData.define(DATA_WIDTH, 1.0F);
        this.entityData.define(DATA_HEIGHT, 1.0F);
        this.entityData.define(DATA_LENGTH, 1.0F);
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    public static TractionTrebuchetPartEntity create(Level level, TractionTrebuchetEntity parent,
                                                     String name, Vec3 offset,
                                                     float width, float height, float length) {
        TractionTrebuchetPartEntity part = ChineseweaponsModEntities.TRACTION_TREBUCHET_PART.get().create(level);
        if (part == null) {
            return null;
        }
        part.bind(parent, name, offset, width, height, length);
        return part;
    }
}
