package net.mirrorloong.chineseweapons.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.mirrorloong.chineseweapons.init.ChineseweaponsModEntities;

import java.util.List;
import java.util.UUID;

/**
 * A vanilla 1x1x1 block that can be thrown as a projectile.
 * Damage at impact is hardness (capped at 10), divided by distance from the
 * impact center. Range is 20 * hardness, capped at 100 blocks.
 */
public class BlockDisguiseEntity extends Entity {

    private static final double EFFECT_RADIUS = 17.0D;
    private static final int EFFECT_DURATION_TICKS = 200;

    private static final EntityDataAccessor<BlockState> DATA_BLOCK =
            SynchedEntityData.defineId(BlockDisguiseEntity.class, EntityDataSerializers.BLOCK_STATE);

    private CompoundTag blockNbt = new CompoundTag();
    private BlockPos originPos = BlockPos.ZERO;
    private UUID ownerUUID;
    private boolean launched;
    private boolean restored;
    private float hardness;
    private int dockedParentId = -1;

    public BlockDisguiseEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = false;
        this.setNoGravity(false);
        this.setInvulnerable(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_BLOCK, Blocks.AIR.defaultBlockState());
    }

    public static BlockDisguiseEntity throwBlock(ServerLevel level, BlockPos origin,
                                                  BlockState state, LivingEntity owner,
                                                  float yaw, float pitch) {
        BlockDisguiseEntity entity = ChineseweaponsModEntities.BLOCK_DISGUISE.get().create(level);
        if (entity == null) {
            return null;
        }
        float hardness = Math.max(0.0F, state.getDestroySpeed(level, origin));
        float range = state.is(BlockTags.LEAVES)
                ? 0.0F : Math.min(100.0F, hardness * 20.0F);
        entity.setBlockState(state);
        entity.setBlockNbt(level.getBlockEntity(origin) != null
                ? level.getBlockEntity(origin).saveWithoutMetadata(level.registryAccess()) : new CompoundTag());
        entity.setOriginPos(origin);
        entity.setOwner(owner);
        entity.noPhysics = false;
        entity.setNoGravity(false);
        entity.moveTo(origin.getX() + 0.5D, origin.getY() + 0.5D, origin.getZ() + 0.5D, yaw, pitch);
        entity.launch(range, hardness, yaw);
        level.removeBlock(origin, false);
        if (!level.addFreshEntity(entity)) {
            level.setBlock(origin, state, 3);
            return null;
        }
        return entity;
    }

    public static BlockDisguiseEntity spawnFromTrebuchet(ServerLevel level, BlockState state,
                                                          LivingEntity owner, Vec3 pos, Vec3 velocity) {
        BlockDisguiseEntity entity = ChineseweaponsModEntities.BLOCK_DISGUISE.get().create(level);
        if (entity == null) {
            return null;
        }
        entity.setBlockState(state);
        entity.setOwner(owner);
        entity.setOriginPos(BlockPos.containing(pos));
        entity.hardness = Math.max(0.0F, state.getDestroySpeed(level, BlockPos.containing(pos)));
        entity.launched = true;
        entity.noPhysics = false;
        entity.setNoGravity(false);
        entity.moveTo(pos.x, pos.y, pos.z, 0.0F, 0.0F);
        entity.setDeltaMovement(state.is(BlockTags.LEAVES) ? Vec3.ZERO : velocity);
        level.addFreshEntity(entity);
        return entity;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || this.restored) {
            return;
        }
        if (this.dockedParentId >= 0) {
            Entity parent = this.level().getEntity(this.dockedParentId);
            if (!(parent instanceof TractionTrebuchetEntity trebuchet) || !trebuchet.hasBlockAmmo()) {
                this.discard();
                return;
            }
            Vec3 pos = trebuchet.getPouchPos().add(0.0D, -0.5D, 0.0D);
            this.setPos(pos.x, pos.y, pos.z);
            this.setDeltaMovement(Vec3.ZERO);
            this.noPhysics = true;
            this.setNoGravity(true);
            return;
        }
        Vec3 motion = this.getDeltaMovement();
        this.noPhysics = false;
        this.setNoGravity(false);
        if (this.getBlockState().is(Blocks.AMETHYST_BLOCK) && this.tickCount % 4 == 0) {
            this.level().playSound(null, this.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.BLOCKS, 0.45F, 1.0F);
        }
        this.setDeltaMovement(motion.x, motion.y - 0.04D, motion.z);
        this.move(MoverType.SELF, this.getDeltaMovement());

        LivingEntity hit = this.findEntityHit();
        if (hit != null) {
            this.impact(hit.position(), hit);
            return;
        }
        if (this.horizontalCollision || this.verticalCollision) {
            this.impact(this.position(), null);
        }
    }

    private LivingEntity findEntityHit() {
        List<LivingEntity> entities = this.level().getEntitiesOfClass(LivingEntity.class,
                this.getBoundingBox().inflate(0.35D),
                e -> e.isAlive() && !e.isSpectator()
                        && (this.ownerUUID == null || !e.getUUID().equals(this.ownerUUID)));
        return entities.isEmpty() ? null : entities.get(0);
    }

    private void impact(Vec3 center, LivingEntity hit) {
        BlockState state = this.getBlockState();
        if (state.is(Blocks.AMETHYST_BLOCK)) {
            this.level().playSound(null, BlockPos.containing(center), SoundEvents.AMETHYST_BLOCK_BREAK,
                    SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        if (state.is(Blocks.TNT)) {
            LivingEntity owner = this.ownerUUID == null ? null
                    : this.level().getPlayerByUUID(this.ownerUUID);
            PrimedTnt tnt = new PrimedTnt(this.level(), center.x, center.y, center.z, owner);
            this.level().addFreshEntity(tnt);
            this.level().playSound(null, tnt.blockPosition(), SoundEvents.TNT_PRIMED,
                    SoundSource.BLOCKS, 1.0F, 1.0F);
            this.finishWithoutBlock();
            return;
        }

        if (state.is(Blocks.GLOWSTONE)) {
            if (hit != null) {
                for (LivingEntity target : this.livingAround(center, 5.0D)) {
                    target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 300, 0));
                }
                this.finishWithoutBlock();
            } else {
                this.placeAt(center);
            }
            return;
        }

        if (state.is(Blocks.CARVED_PUMPKIN)) {
            if (hit != null && this.equipRandomHead(center, state)) {
                this.finishWithoutBlock();
            } else {
                this.placeAt(center);
            }
            return;
        }

        if (state.is(Blocks.MAGMA_BLOCK)) {
            if (hit != null) {
                for (LivingEntity target : this.livingAround(center, EFFECT_RADIUS)) {
                    double distance = Math.sqrt(target.distanceToSqr(center));
                    int ticks = this.falloffTicks(EFFECT_DURATION_TICKS, distance, EFFECT_RADIUS);
                    target.igniteForSeconds(Math.max(1, ticks / 20));
                }
                this.finishWithoutBlock();
            } else {
                this.placeAt(center);
            }
            return;
        }

        if (state.is(Blocks.ICE) || state.is(Blocks.BLUE_ICE) || state.is(Blocks.PACKED_ICE)) {
            if (hit != null) {
                for (LivingEntity target : this.livingAround(center, EFFECT_RADIUS)) {
                    double distance = Math.sqrt(target.distanceToSqr(center));
                    int ticks = this.falloffTicks(EFFECT_DURATION_TICKS, distance, EFFECT_RADIUS);
                    target.setTicksFrozen(Math.max(target.getTicksFrozen(), ticks));
                }
                this.awardIceAdvancement();
                this.finishWithoutBlock();
            } else {
                this.placeAt(center);
            }
            return;
        }

        if (state.is(Blocks.OBSIDIAN) || state.is(Blocks.CRYING_OBSIDIAN)) {
            if (hit != null) {
                hit.hurt(this.thrownSource(), Math.min(10.0F, this.hardness));
                this.finishWithoutBlock();
            } else {
                this.placeAt(center);
            }
            return;
        }

        if (state.is(Blocks.BEE_NEST) || state.is(Blocks.BEEHIVE)) {
            if (!this.hasBeeData()) {
                this.placeAt(center);
                return;
            }
            this.spawnBees(center);
            if (state.is(Blocks.BEEHIVE)) {
                this.placeAt(center);
            } else {
                this.finishWithoutBlock();
            }
            return;
        }

        if (state.is(Blocks.SOUL_SAND) || state.is(Blocks.SOUL_SOIL)) {
            this.repelSoulMobs(center);
            this.finishWithoutBlock();
            return;
        }

        if (state.is(Blocks.REDSTONE_BLOCK)) {
            this.placeAt(center);
            BlockPos base = BlockPos.containing(center);
            for (BlockPos pos : BlockPos.betweenClosed(base.offset(-2, -1, -2),
                    base.offset(2, 1, 2))) {
                BlockPos immutable = pos.immutable();
                BlockState current = this.level().getBlockState(immutable);
                if (current.is(Blocks.REDSTONE_WIRE)) {
                    this.level().setBlock(immutable,
                            current.setValue(RedStoneWireBlock.POWER, 15), 3);
                } else if (current.is(Blocks.REDSTONE_LAMP)) {
                    this.level().setBlock(immutable,
                            current.setValue(RedstoneLampBlock.LIT, true), 3);
                }
                this.level().updateNeighborsAt(immutable, Blocks.REDSTONE_BLOCK);
            }
            return;
        }

        if (state.is(BlockTags.LEAVES)) {
            this.spawnAtLocation(new ItemStack(state.getBlock()));
            this.finishWithoutBlock();
            return;
        }

        if (state.is(Blocks.GOLD_BLOCK)) {
            this.placeAt(center);
            for (Piglin piglin : this.level().getEntitiesOfClass(Piglin.class,
                    new AABB(center, center).inflate(10.0D),
                    e -> e.isAlive() && !e.isSpectator())) {
                piglin.getNavigation().moveTo(center.x, center.y, center.z, 1.2D);
            }
            return;
        }

        if (state.getBlock() instanceof net.minecraft.world.level.block.SkullBlock) {
            if (hit != null && this.equipRandomHead(center, state)) {
                this.finishWithoutBlock();
            } else {
                this.placeAt(center);
            }
            return;
        }

        if (state.is(Blocks.SCULK_SHRIEKER)) {
            this.sculkShriek(center);
            this.placeAt(center);
            return;
        }

        if (state.is(Blocks.SLIME_BLOCK) || state.is(Blocks.HONEY_BLOCK)) {
            for (LivingEntity target : this.livingAround(center, EFFECT_RADIUS)) {
                double distance = Math.sqrt(target.distanceToSqr(center));
                int ticks = this.falloffTicks(EFFECT_DURATION_TICKS, distance, EFFECT_RADIUS);
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,
                        ticks, 1));
            }
            this.finishWithoutBlock();
            return;
        }

        if (state.is(Blocks.SAND) || state.is(Blocks.RED_SAND)) {
            for (LivingEntity target : this.livingAround(center, EFFECT_RADIUS)) {
                double distance = Math.sqrt(target.distanceToSqr(center));
                int ticks = this.falloffTicks(EFFECT_DURATION_TICKS, distance, EFFECT_RADIUS);
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, ticks, 0));
            }
            this.finishWithoutBlock();
            return;
        }

        if (state.is(Blocks.NOTE_BLOCK) || state.is(Blocks.JUKEBOX)) {
            this.placeAt(center);
            this.level().playSound(null, BlockPos.containing(center), SoundEvents.NOTE_BLOCK_PLING.value(),
                    SoundSource.RECORDS, 3.0F, state.is(Blocks.JUKEBOX) ? 0.8F : 1.4F);
            for (Monster monster : this.level().getEntitiesOfClass(Monster.class,
                    new AABB(center, center).inflate(16.0D),
                    e -> e.isAlive() && !e.isSpectator())) {
                monster.getNavigation().moveTo(center.x, center.y, center.z, 1.2D);
            }
            return;
        }

        float baseDamage = Math.min(10.0F, this.hardness);
        if (baseDamage > 0.0F) {
            for (LivingEntity target : this.livingAround(center, 5.0D)) {
                double distance = Math.max(1.0D, Math.sqrt(target.distanceToSqr(center)));
                target.hurt(this.thrownSource(), (float) (baseDamage / distance));
            }
        }
        this.placeAt(center);
    }

    private List<LivingEntity> livingAround(Vec3 center, double radius) {
        return this.level().getEntitiesOfClass(LivingEntity.class,
                new AABB(center, center).inflate(radius),
                e -> e.isAlive() && !e.isSpectator()
                        && (this.ownerUUID == null || !e.getUUID().equals(this.ownerUUID)));
    }

    private int falloffTicks(int baseTicks, double distance, double radius) {
        return Math.max(20, (int) (baseTicks * (1.0D - distance / radius)));
    }

    private DamageSource thrownSource() {
        Entity owner = this.ownerUUID == null ? null : this.level().getPlayerByUUID(this.ownerUUID);
        return this.damageSources().thrown(this,
                owner instanceof LivingEntity living ? living : null);
    }

    private void placeAt(Vec3 center) {
        this.restoreAt(this.findRestorePos(center));
    }

    private void finishWithoutBlock() {
        this.restored = true;
        this.discard();
    }

    private boolean equipRandomHead(Vec3 center, BlockState state) {
        List<LivingEntity> targets = this.livingAround(center, 5.0D);
        if (targets.isEmpty()) {
            return false;
        }
        LivingEntity target = targets.get(this.random.nextInt(targets.size()));
        if (target.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
            target.setItemSlot(EquipmentSlot.HEAD, new ItemStack(state.getBlock()));
            return true;
        }
        return false;
    }

    private void awardIceAdvancement() {
        if (this.ownerUUID != null
                && this.level().getPlayerByUUID(this.ownerUUID) instanceof ServerPlayer player) {
            TractionTrebuchetEntity.awardAdvancement(player, "bing_bing_bing");
        }
    }

    private boolean hasBeeData() {
        if (this.blockNbt.isEmpty()) {
            return false;
        }
        ListTag bees = this.blockNbt.getList("Bees", 10);
        return !bees.isEmpty();
    }

    private void spawnBees(Vec3 center) {
        int count = 3;
        if (!this.blockNbt.isEmpty()) {
            ListTag bees = this.blockNbt.getList("Bees", 10);
            if (!bees.isEmpty()) {
                count = bees.size();
            }
        }
        for (int i = 0; i < count; i++) {
            Bee bee = EntityType.BEE.create(this.level());
            if (bee == null) {
                break;
            }
            bee.moveTo(center.x, center.y, center.z, this.random.nextFloat() * 360.0F, 0.0F);
            LivingEntity target = this.level().getEntitiesOfClass(LivingEntity.class,
                            new AABB(center, center).inflate(16.0D),
                            e -> e.isAlive() && !e.isSpectator() && !(e instanceof Bee))
                    .stream().findFirst().orElse(null);
            if (target != null) {
                bee.setTarget(target);
                bee.setPersistentAngerTarget(target.getUUID());
                bee.setRemainingPersistentAngerTime(600);
            }
            this.level().addFreshEntity(bee);
        }
    }

    private void repelSoulMobs(Vec3 center) {
        for (Mob mob : this.level().getEntitiesOfClass(Mob.class,
                new AABB(center, center).inflate(2.5D),
                e -> e.isAlive() && !e.isSpectator())) {
            if (!(mob instanceof Piglin) && !(mob instanceof PiglinBrute)
                    && !(mob instanceof Hoglin)) {
                continue;
            }
            Vec3 away = mob.position().subtract(center);
            if (away.lengthSqr() < 1.0E-4D) {
                away = new Vec3(1.0D, 0.0D, 0.0D);
            }
            away = away.normalize().scale(0.8D);
            mob.setDeltaMovement(away.x, 0.4D, away.z);
            mob.hurtMarked = true;
            mob.setTarget(null);
        }
    }

    private void sculkShriek(Vec3 center) {
        java.util.Set<UUID> hitOnce = new java.util.HashSet<>();
        List<LivingEntity> targets = this.livingAround(center, 5.0D);
        for (int i = 1; i <= 5; i++) {
            for (Vec3 point : new Vec3[]{
                    center.add(i, 0.0D, 0.0D), center.add(-i, 0.0D, 0.0D),
                    center.add(0.0D, 0.0D, i), center.add(0.0D, 0.0D, -i)}) {
                for (LivingEntity target : targets) {
                    if (target.position().distanceToSqr(point) <= 1.0D
                            && hitOnce.add(target.getUUID())) {
                        target.hurt(this.damageSources().sonicBoom(this), 10.0F);
                    }
                }
            }
        }
        for (LivingEntity target : this.livingAround(center, EFFECT_RADIUS)) {
            double distance = Math.sqrt(target.distanceToSqr(center));
            int ticks = this.falloffTicks(EFFECT_DURATION_TICKS, distance, EFFECT_RADIUS);
            target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, ticks, 0));
        }
        this.level().playSound(null, BlockPos.containing(center), SoundEvents.WARDEN_SONIC_BOOM,
                SoundSource.HOSTILE, 1.0F, 1.0F);
        if (this.level() instanceof ServerLevel serverLevel) {
            for (int i = 1; i <= 5; i++) {
                for (Vec3 point : new Vec3[]{
                        center.add(i, 0.0D, 0.0D), center.add(-i, 0.0D, 0.0D),
                        center.add(0.0D, 0.0D, i), center.add(0.0D, 0.0D, -i)}) {
                    serverLevel.sendParticles(ParticleTypes.SONIC_BOOM,
                            point.x, point.y, point.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                }
            }
        }
    }

    private BlockPos findRestorePos(Vec3 center) {
        BlockPos base = BlockPos.containing(center);
        if (this.level().getBlockState(base).canBeReplaced()) {
            return base;
        }
        for (BlockPos pos : new BlockPos[]{base.above(), base.north(), base.south(),
                base.east(), base.west(), base.below()}) {
            if (this.level().getBlockState(pos).canBeReplaced()) {
                return pos;
            }
        }
        return base;
    }

    private void restoreAt(BlockPos pos) {
        if (this.level().isClientSide || this.restored) {
            return;
        }
        this.restored = true;
        BlockState state = this.getBlockState();
        if (!state.isAir() && this.level().getBlockState(pos).canBeReplaced()) {
            this.placeBlock(pos, state);
        } else if (!state.isAir()) {
            this.spawnAtLocation(new ItemStack(state.getBlock()));
        }
        this.discard();
    }

    private void placeBlock(BlockPos pos, BlockState state) {
        this.level().setBlock(pos, state, 3);
        if (!this.blockNbt.isEmpty()) {
            var blockEntity = this.level().getBlockEntity(pos);
            if (blockEntity != null) {
                blockEntity.loadWithComponents(this.blockNbt.copy(), this.level().registryAccess());
                blockEntity.setChanged();
            }
        }
    }

    @Override
    public void onRemovedFromLevel() {
        super.onRemovedFromLevel();
        if (this.level().isClientSide || this.restored) {
            return;
        }
        if (this.dockedParentId >= 0) {
            return;
        }
        this.restored = true;
        BlockState state = this.getBlockState();
        if (state.isAir()) {
            return;
        }
        BlockPos pos = this.launched
                ? this.findRestorePos(this.position())
                : this.findRestorePos(this.originPos.offset(1, 0, 0).getCenter());
        if (this.level().getBlockState(pos).canBeReplaced()) {
            this.placeBlock(pos, state);
        }
    }

    private void launch(float range, float hardness, float yaw) {
        this.hardness = Math.max(0.0F, hardness);
        this.launched = true;
        double speed = Math.sqrt(Math.max(0.0F, range) * 0.04D);
        double horizontal = speed * Math.cos(Math.PI / 4.0D);
        double vertical = speed * Math.sin(Math.PI / 4.0D);
        float radians = yaw * (float) Math.PI / 180.0F;
        this.setDeltaMovement(-Math.sin(radians) * horizontal, vertical,
                Math.cos(radians) * horizontal);
    }

    public BlockState getBlockState() {
        return this.entityData.get(DATA_BLOCK);
    }

    public void setBlockState(BlockState state) {
        this.entityData.set(DATA_BLOCK, state == null ? Blocks.AIR.defaultBlockState() : state);
    }

    public CompoundTag getBlockNbt() {
        return this.blockNbt;
    }

    public void setBlockNbt(CompoundTag nbt) {
        this.blockNbt = nbt == null ? new CompoundTag() : nbt.copy();
    }

    public BlockPos getOriginPos() {
        return this.originPos;
    }

    public void setOriginPos(BlockPos pos) {
        this.originPos = pos == null ? BlockPos.ZERO : pos.immutable();
    }

    public UUID getOwnerUUID() {
        return this.ownerUUID;
    }

    public void setOwner(LivingEntity owner) {
        this.ownerUUID = owner == null ? null : owner.getUUID();
    }

    public void setDocked(TractionTrebuchetEntity trebuchet) {
        this.dockedParentId = trebuchet == null ? -1 : trebuchet.getId();
        this.launched = false;
        this.noPhysics = trebuchet != null;
        this.setNoGravity(trebuchet != null);
    }

    public int getDockedParentId() {
        return this.dockedParentId;
    }

    @Override
    public boolean shouldBeSaved() {
        return this.dockedParentId < 0;
    }

    @Override
    public Component getName() {
        BlockState state = this.getBlockState();
        return state.isAir() ? Component.translatable("entity.chineseweapons.block_disguise")
                : state.getBlock().getName();
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public boolean ignoreExplosion(Explosion explosion) {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("BlockState")) {
            this.setBlockState(NbtUtils.readBlockState(
                    this.level().holderLookup(Registries.BLOCK), tag.getCompound("BlockState")));
        }
        this.setBlockNbt(tag.getCompound("BlockNbt"));
        this.hardness = tag.getFloat("Hardness");
        this.launched = tag.getBoolean("Launched");
        this.restored = tag.getBoolean("Restored");
        this.dockedParentId = tag.getInt("DockedParent");
        if (tag.contains("Origin")) {
            NbtUtils.readBlockPos(tag, "Origin").ifPresent(this::setOriginPos);
        }
        if (tag.hasUUID("Owner")) {
            this.ownerUUID = tag.getUUID("Owner");
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.put("BlockState", NbtUtils.writeBlockState(this.getBlockState()));
        tag.put("BlockNbt", this.blockNbt);
        tag.putFloat("Hardness", this.hardness);
        tag.putBoolean("Launched", this.launched);
        tag.putBoolean("Restored", this.restored);
        tag.putInt("DockedParent", this.dockedParentId);
        tag.put("Origin", NbtUtils.writeBlockPos(this.originPos));
        if (this.ownerUUID != null) {
            tag.putUUID("Owner", this.ownerUUID);
        }
    }
}
