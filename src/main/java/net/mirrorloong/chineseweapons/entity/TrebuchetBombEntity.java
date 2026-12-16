package net.mirrorloong.chineseweapons.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.mirrorloong.chineseweapons.ChineseweaponsMod;
import net.mirrorloong.chineseweapons.init.ChineseWeaponsModEffects;
import net.mirrorloong.chineseweapons.init.ChineseweaponsModEntities;
import net.mirrorloong.chineseweapons.item.TrebuchetBombItem;
import net.mirrorloong.chineseweapons.item.TrebuchetBombKind;
import net.mirrorloong.chineseweapons.network.BedCrossbowShakePacket;
import net.minecraftforge.network.NetworkDirection;

import java.util.List;

public class TrebuchetBombEntity extends Entity {

    public static final byte STATE_DOCKED = 0;
    public static final byte STATE_ROLLING = 1;
    public static final byte STATE_PROJECTILE = 2;

    private static final EntityDataAccessor<Byte> DATA_KIND =
            SynchedEntityData.defineId(TrebuchetBombEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> DATA_STATE =
            SynchedEntityData.defineId(TrebuchetBombEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Integer> DATA_FUSE =
            SynchedEntityData.defineId(TrebuchetBombEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_FUSE_MAX =
            SynchedEntityData.defineId(TrebuchetBombEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_ROLL =
            SynchedEntityData.defineId(TrebuchetBombEntity.class, EntityDataSerializers.FLOAT);

    private java.util.UUID ownerUUID;
    private int parentId = -1;
    private int excludedTrebuchetId = -1;
    private int fuseMax = 140;
    private int launchGraceTicks;
    private boolean fuseStarted;
    private boolean exploded;
    private boolean trebuchetShot;

    public TrebuchetBombEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = false;
    }

    public TrebuchetBombEntity(Level level, LivingEntity owner, TrebuchetBombKind kind) {
        this(ChineseweaponsModEntities.TREBUCHET_BOMB.get(), level);
        this.ownerUUID = owner.getUUID();
        this.setKind(kind);
        this.setBombState(STATE_ROLLING);
        this.fuseMax = 130 + this.random.nextInt(31);
        this.entityData.set(DATA_FUSE_MAX, this.fuseMax);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DATA_KIND, (byte) 0);
        this.entityData.define(DATA_STATE, STATE_DOCKED);
        this.entityData.define(DATA_FUSE, 0);
        this.entityData.define(DATA_FUSE_MAX, 140);
        this.entityData.define(DATA_ROLL, 0.0F);
    }

    public TrebuchetBombKind getKind() {
        return TrebuchetBombKind.byId(this.entityData.get(DATA_KIND));
    }

    public void setKind(TrebuchetBombKind kind) {
        this.entityData.set(DATA_KIND, (byte) kind.ordinal());
    }

    public byte getBombState() {
        return this.entityData.get(DATA_STATE);
    }

    private void setBombState(byte state) {
        this.entityData.set(DATA_STATE, state);
    }

    public int getFuse() {
        return this.entityData.get(DATA_FUSE);
    }

    public int getFuseMax() {
        return this.entityData.get(DATA_FUSE_MAX);
    }

    public float getRollAngle() {
        return this.entityData.get(DATA_ROLL);
    }

    private void addRoll(double horizontalSpeed) {
        this.entityData.set(DATA_ROLL,
                (this.getRollAngle() + (float) (horizontalSpeed * 120.0D)) % 360.0F);
    }

    private void setFuseMax(int value) {
        this.fuseMax = value;
        this.entityData.set(DATA_FUSE_MAX, value);
    }

    public float getFuseProgress() {
        return this.getFuseMax() <= 0 ? 0.0F
                : Math.min(1.0F, this.getFuse() / (float) this.getFuseMax());
    }

    public void setDocked(TractionTrebuchetEntity parent) {
        this.setBombState(STATE_DOCKED);
        this.parentId = parent.getId();
        this.setPos(parent.getPouchPos().x, parent.getPouchPos().y, parent.getPouchPos().z);
        this.setDeltaMovement(Vec3.ZERO);
        this.noPhysics = true;
    }

    public void setRolling(Vec3 velocity) {
        this.setBombState(STATE_ROLLING);
        this.entityData.set(DATA_FUSE, 0);
        this.entityData.set(DATA_ROLL, 0.0F);
        this.setDeltaMovement(velocity);
        this.noPhysics = false;
        this.fuseStarted = true;
    }

    public void setExcludedTrebuchet(TractionTrebuchetEntity trebuchet) {
        this.excludedTrebuchetId = trebuchet == null ? -1 : trebuchet.getId();
    }

    public void setOwner(LivingEntity owner) {
        this.ownerUUID = owner == null ? null : owner.getUUID();
    }

    private boolean isExcluded(Entity entity) {
        if (entity == this) {
            return true;
        }
        if (this.ownerUUID != null && this.ownerUUID.equals(entity.getUUID())) {
            return true;
        }
        if (entity instanceof TractionTrebuchetEntity trebuchet
                && trebuchet.getId() == this.excludedTrebuchetId) {
            return true;
        }
        return entity instanceof TractionTrebuchetPartEntity part
                && part.getParentId() == this.excludedTrebuchetId;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canCollideWith(Entity other) {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    public void push(double x, double y, double z) {
        //pass
    }

    public void setTrebuchetShot(boolean trebuchetShot) {
        this.trebuchetShot = trebuchetShot;
    }

    public void launch(Vec3 velocity) {
        this.setBombState(STATE_PROJECTILE);
        this.entityData.set(DATA_FUSE, 0);
        this.entityData.set(DATA_ROLL, 0.0F);
        this.setDeltaMovement(velocity);
        this.noPhysics = true;
        this.launchGraceTicks = 8;
        this.fuseStarted = false;
        this.setFuseMax(4 + this.random.nextInt(7));
    }

    public void setInitialFuse(int ticks) {
        this.setFuseMax(Math.max(0, ticks));
        this.entityData.set(DATA_FUSE, 0);
        this.fuseStarted = true;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (this.level().isClientSide || this.getBombState() == STATE_DOCKED
                || player.isSpectator() || !player.getItemInHand(hand).isEmpty()) {
            return InteractionResult.PASS;
        }
        int remaining = Math.max(1, this.getFuseMax() - this.getFuse());
        ItemStack stack = TrebuchetBombItem.createStack(this.getKind());
        TrebuchetBombItem.setFuseTicks(stack, remaining);
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 1));
        this.level().playSound(null, this.blockPosition(), SoundEvents.ITEM_PICKUP,
                SoundSource.PLAYERS, 1.0F, 1.0F);
        this.discard();
        return InteractionResult.SUCCESS;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        if (this.getBombState() == STATE_DOCKED) {
            Entity parent = this.level().getEntity(this.parentId);
            if (!(parent instanceof TractionTrebuchetEntity trebuchet) || !trebuchet.isAlive()) {
                if (this.tickCount > 60) {
                    this.discard();
                }
                return;
            }
            Vec3 pouch = trebuchet.getState() == TractionTrebuchetEntity.STATE_FIRING
                    ? trebuchet.getReleaseArcPos()
                    : trebuchet.getPouchPos();
            this.setPos(pouch.x, pouch.y, pouch.z);
            return;
        }

        if (this.getBombState() == STATE_ROLLING) {
            this.tickRolling();
        } else if (this.getBombState() == STATE_PROJECTILE) {
            this.tickProjectile();
        }
    }

    private void tickRolling() {
        this.entityData.set(DATA_FUSE, this.getFuse() + 1);
        Vec3 motion = this.getDeltaMovement();
        double horizontalSpeed = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
        if (horizontalSpeed > 0.01D) {
            this.setYRot((float) (Math.atan2(-motion.x, motion.z) * 180.0D / Math.PI));
            this.setXRot(0.0F);
            this.addRoll(horizontalSpeed);
        }
        this.setDeltaMovement(motion.x * 0.99D, motion.y - 0.04D, motion.z * 0.99D);
        this.move(MoverType.SELF, this.getDeltaMovement());
        if (this.horizontalCollision) {
            this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
        }
        if (this.onGround()) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.96D, 0.0D, 0.96D));
        }
        this.checkEntityImpact(true);
        if (this.getFuse() >= this.fuseMax) {
            this.explode(true);
        }
    }

    private void tickProjectile() {
        if (this.launchGraceTicks > 0) {
            this.launchGraceTicks--;
            this.noPhysics = true;
        } else {
            this.noPhysics = false;
        }
        Vec3 motion = this.getDeltaMovement();
        double horizontalSpeed = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
        if (horizontalSpeed > 0.01D) {
            this.setYRot((float) (Math.atan2(-motion.x, motion.z) * 180.0D / Math.PI));
            this.setXRot((float) (-Math.atan2(motion.y, horizontalSpeed) * 180.0D / Math.PI));
            this.addRoll(horizontalSpeed);
        }
        this.setDeltaMovement(motion.add(0.0D, -0.04D, 0.0D));
        this.move(MoverType.SELF, this.getDeltaMovement());

        if (this.checkEntityImpact(false)) {
            return;
        }
        boolean ground = this.onGround() || this.verticalCollision;
        if (ground) {
            double bounce = 0.25D;
            this.setDeltaMovement(this.getDeltaMovement().x * 0.6D,
                    Math.abs(this.getDeltaMovement().y) * bounce,
                    this.getDeltaMovement().z * 0.6D);
            if (!this.fuseStarted) {
                this.fuseStarted = true;
                this.setFuseMax(4 + this.random.nextInt(7));
            }
        }
        if (this.fuseStarted) {
            this.entityData.set(DATA_FUSE, this.getFuse() + 1);
            if (this.getFuse() >= this.fuseMax) {
                this.explode(false);
            }
        }
    }

    private boolean checkEntityImpact(boolean rolling) {
        AABB area = this.getBoundingBox().inflate(0.25D);
        List<Entity> entities = this.level().getEntitiesOfClass(Entity.class, area,
                e -> e.isAlive() && !this.isExcluded(e)
                        && (!(e instanceof Player player) || !player.isSpectator()));
        for (Entity entity : entities) {
            if (entity instanceof LivingEntity) {
                this.explode(rolling);
                return true;
            }
            if (entity.canBeCollidedWith()) {
                this.bounceOff(entity);
                return true;
            }
        }
        return false;
    }

    private void bounceOff(Entity entity) {
        Vec3 motion = this.getDeltaMovement();
        Vec3 normal = this.position().subtract(entity.position());
        if (normal.lengthSqr() < 1.0E-4D) {
            normal = motion.lengthSqr() > 1.0E-4D ? motion.scale(-1.0D)
                    : new Vec3(0.0D, 1.0D, 0.0D);
        }
        normal = normal.normalize();
        Vec3 reflected = motion.subtract(normal.scale(2.0D * motion.dot(normal)));
        if (reflected.lengthSqr() < 0.01D) {
            reflected = normal.scale(0.4D);
        }
        this.setDeltaMovement(reflected.scale(0.8D));
        this.setPos(this.getX() + normal.x * 0.25D,
                this.getY() + Math.max(0.0D, normal.y) * 0.25D,
                this.getZ() + normal.z * 0.25D);
        this.hurtMarked = true;
        this.level().playSound(null, this.blockPosition(), SoundEvents.SHIELD_BLOCK,
                SoundSource.PLAYERS, 0.8F, 1.0F);
    }

    public void explode(boolean thrown) {
        if (this.exploded || this.level().isClientSide) {
            return;
        }
        this.exploded = true;
        TrebuchetBombKind kind = this.getKind();
        double radius = thrown ? kind.getThrownRadius() : kind.getEffectRadius();
        float power = thrown ? kind.getThrownPower() : kind.getPower();
        int effectDuration = thrown
                ? kind.getThrownEffectDurationTicks()
                : kind.getEffectDurationTicks();
        Entity excluded = this.level().getEntity(this.excludedTrebuchetId);
        if (excluded instanceof TractionTrebuchetEntity trebuchet) {
            trebuchet.shieldExplosions(10);
        }
        List<LivingEntity> targets = this.level().getEntitiesOfClass(LivingEntity.class,
                this.getBoundingBox().inflate(radius),
                e -> e.isAlive() && !e.isSpectator());
        float[] healthBefore = new float[targets.size()];
        for (int i = 0; i < targets.size(); i++) {
            healthBefore[i] = targets.get(i).getHealth();
        }

        if (kind == TrebuchetBombKind.SMOKE_BALL) {
            this.level().playSound(null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE,
                    SoundSource.BLOCKS, 1.0F, 1.2F);
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                        this.getX(), this.getY() + 0.3D, this.getZ(),
                        (int) (radius * 8), radius * 0.35D, 0.25D, radius * 0.35D, 0.02D);
                serverLevel.sendParticles(ParticleTypes.EXPLOSION,
                        this.getX(), this.getY() + 0.2D, this.getZ(),
                        (int) Math.max(4, power * 4), 0.4D, 0.2D, 0.4D, 0.02D);
            }
            AreaEffectCloud cloud = new AreaEffectCloud(this.level(),
                    this.getX(), this.getY(), this.getZ());
            cloud.setRadius((float) radius);
            cloud.setDuration(300);
            cloud.setWaitTime(0);
            cloud.setRadiusPerTick(-(float) radius / 300.0F);
            cloud.addEffect(new MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON, 300, 0));
            if (this.getOwner() instanceof LivingEntity livingOwner) {
                cloud.setOwner(livingOwner);
            }
            this.level().addFreshEntity(cloud);
            this.placeFire();
        } else {
            this.level().explode(this, this.getX(), this.getY(), this.getZ(), power,
                    false, Level.ExplosionInteraction.NONE);
            this.applyCaltropEffects(radius, effectDuration);
            this.placeFire();
            this.grantSelfBombAdvancement(radius);
        }

        boolean hitSomething = false;
        for (int i = 0; i < targets.size(); i++) {
            LivingEntity target = targets.get(i);
            if (!target.isAlive() || target.getHealth() < healthBefore[i]) {
                hitSomething = true;
                break;
            }
        }
        if (!hitSomething) {
            this.grantMissAdvancement();
        }

        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.EXPLOSION,
                    this.getX(), this.getY() + 0.2D, this.getZ(),
                    (int) Math.max(3, radius), 0.4D, 0.2D, 0.4D, 0.02D);
        }
        this.triggerCameraShake(radius);
        this.discard();
    }

    private void grantMissAdvancement() {
        if (!this.trebuchetShot || this.ownerUUID == null
                || !(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        ServerPlayer owner = serverLevel.getServer().getPlayerList().getPlayer(this.ownerUUID);
        if (owner != null) {
            TractionTrebuchetEntity.awardAdvancement(owner, "artillery_academy_graduate");
        }
    }

    private void grantSelfBombAdvancement(double radius) {
        if (!(this.level() instanceof ServerLevel serverLevel) || this.ownerUUID == null) {
            return;
        }
        ServerPlayer owner = serverLevel.getServer().getPlayerList().getPlayer(this.ownerUUID);
        if (owner == null || owner.isSpectator() || owner.hurtTime <= 0
                || owner.distanceToSqr(this) > radius * radius) {
            return;
        }
        var advancement = serverLevel.getServer().getAdvancements().getAdvancement(
                new ResourceLocation(ChineseweaponsMod.MODID, "awa"));
        if (advancement != null) {
            owner.getAdvancements().award(advancement, "code");
        }
    }

    private void applyCaltropEffects(double radius, int effectDuration) {
        List<LivingEntity> entities = this.level().getEntitiesOfClass(LivingEntity.class,
                this.getBoundingBox().inflate(radius),
                e -> e.isAlive() && !e.isSpectator());
        for (LivingEntity living : entities) {
            double distance = Math.sqrt(living.distanceToSqr(this.getX(), this.getY(), this.getZ()));
            if (distance > radius) {
                continue;
            }
            living.addEffect(new MobEffectInstance(
                    ChineseWeaponsModEffects.BleedEffectSupplier.get(), effectDuration, 0, false, true));
            living.addEffect(new MobEffectInstance(
                    ChineseWeaponsModEffects.CusEffectSupplier.get(), effectDuration, 0, false, true));
        }
    }

    private void placeFire() {
        BlockPos center = this.blockPosition();
        int count = 3 + this.random.nextInt(4);
        for (int i = 0; i < count; i++) {
            int dx = this.random.nextInt(5) - 2;
            int dz = this.random.nextInt(5) - 2;
            BlockPos pos = center.offset(dx, 0, dz);
            BlockState fire = BaseFireBlock.getState(this.level(), pos);
            if (this.level().getBlockState(pos).isAir() && fire.canSurvive(this.level(), pos)) {
                this.level().setBlockAndUpdate(pos, fire);
            }
        }
    }

    private void triggerCameraShake(double explosionRadius) {
        double threshold = explosionRadius + 6.0D;
        List<ServerPlayer> players = this.level().getEntitiesOfClass(ServerPlayer.class,
                this.getBoundingBox().inflate(threshold),
                p -> p.isAlive() && !p.isSpectator()
                        && p.distanceToSqr(this) <= threshold * threshold);
        for (ServerPlayer player : players) {
            double distance = Math.sqrt(player.distanceToSqr(this));
            float strength = (float) Math.max(0.0D, 1.0D - distance / threshold);
            if (strength <= 0.0F) {
                continue;
            }
            ChineseweaponsMod.CHANNEL.sendTo(new BedCrossbowShakePacket(strength),
                    player.connection.connection, NetworkDirection.PLAY_TO_CLIENT);
        }
    }

    public Entity getOwner() {
        return this.ownerUUID == null ? null : this.level().getPlayerByUUID(this.ownerUUID);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.setKind(TrebuchetBombKind.byId(tag.getByte("Kind")));
        this.setBombState(tag.getByte("State"));
        this.entityData.set(DATA_FUSE, tag.getInt("Fuse"));
        this.setFuseMax(tag.getInt("FuseMax"));
        this.fuseStarted = tag.getBoolean("FuseStarted");
        this.parentId = tag.getInt("Parent");
        this.excludedTrebuchetId = tag.getInt("ExcludedTrebuchet");
        if (tag.hasUUID("Owner")) {
            this.ownerUUID = tag.getUUID("Owner");
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putByte("Kind", this.entityData.get(DATA_KIND));
        tag.putByte("State", this.getBombState());
        tag.putInt("Fuse", this.getFuse());
        tag.putInt("FuseMax", this.fuseMax);
        tag.putBoolean("FuseStarted", this.fuseStarted);
        tag.putInt("Parent", this.parentId);
        tag.putInt("ExcludedTrebuchet", this.excludedTrebuchetId);
        if (this.ownerUUID != null) {
            tag.putUUID("Owner", this.ownerUUID);
        }
    }

    public ItemStack getItemStack() {
        return new ItemStack(switch (this.getKind()) {
            case CHINA_CALTROP -> net.mirrorloong.chineseweapons.init.ChineseweaponsModItems.CHINA_CALTROP.get();
            case IRON_CALTROP -> net.mirrorloong.chineseweapons.init.ChineseweaponsModItems.IRON_CALTROP.get();
            case SMOKE_BALL -> net.mirrorloong.chineseweapons.init.ChineseweaponsModItems.TRACTION_TREBUCHET_SHOOT.get();
        });
    }

    @Override
    public boolean shouldBeSaved() {
        return this.getBombState() != STATE_DOCKED;
    }

    @Override
    public boolean isPickable() {
        return true;
    }
}
