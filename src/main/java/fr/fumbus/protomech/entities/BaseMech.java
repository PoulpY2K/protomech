package fr.fumbus.protomech.entities;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.util.GeckoLibUtil;
import lombok.Getter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;

import java.util.Optional;

/**
 * @author Jérémy Laurent <poulpy2k>
 * @see "https://github.com/poulpy2k"
 */

// Preserve Minecraft's entity equality based on the runtime entity ID.
@SuppressWarnings("java:S2160")
public class BaseMech extends Entity implements GeoEntity {

    public static final double GRAVITY = 0.08;
    private static final float STEP_HEIGHT = 2.0F;
    private static final float MAX_SPEED = 0.16f;
    private static final float ACCELERATION = 0.04f;
    private static final float FRICTION = 0.92f;
    private static final float TURN_SPEED = 8.0f;
    private static final float STOP_SPEED = 0.001F;
    private static final float DAMAGE_TO_DESTROY = 4.0F;

    @Getter
    private final @NonNull AnimatableInstanceCache animatableInstanceCache = GeckoLibUtil.createInstanceCache(this);

    @Getter
    private float damageTaken;

    public BaseMech(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    public void registerControllers(AnimatableManager.@NonNull ControllerRegistrar controllers) {
        // The Scout uses its rest pose for the static prototype.
    }

    @Override
    protected double getDefaultGravity() {
        return GRAVITY;
    }

    @Override
    public float maxUpStep() {
        return STEP_HEIGHT;
    }

    @Override
    public void tick() {
        super.tick();

        if (this.isRemoved() || !this.canSimulateMovement()) {
            return;
        }

        Optional<ServerPlayer> pilot = Optional.ofNullable(getFirstPassenger())
                .filter(ServerPlayer.class::isInstance)
                .map(ServerPlayer.class::cast);

        pilot.ifPresent(player -> {
            float yaw = Mth.approachDegrees(getYRot(), player.getYRot(), TURN_SPEED);
            setYRot(Mth.wrapDegrees(yaw));
        });

        this.applyGravity();

        if (this.onGround()) {
            Vec3 velocity = this.getDeltaMovement();
            Vec3 groundMotion = pilot
                    .map(player -> updateGroundDrive(
                            player.getLastClientInput(),
                            new Vec3(velocity.x, 0.0, velocity.z)
                    ))
                    .orElse(Vec3.ZERO);

            this.setDeltaMovement(groundMotion.x, velocity.y, groundMotion.z);
        }

        this.move(MoverType.SELF, this.getDeltaMovement());

        Vec3 resolved = this.getDeltaMovement();
        this.setDeltaMovement(resolved.x, resolved.y * getAirDrag(), resolved.z);
    }

    private Vec3 updateGroundDrive(Input input, Vec3 horizontalMotion) {
        int z = Boolean.compare(input.forward(), input.backward());
        int x = Boolean.compare(input.left(), input.right());

        if (isNotMoving(z, x)) {
            return slowDownNaturally(horizontalMotion);
        }

        Vec3 inputDirection = new Vec3(x, 0.0, z);
        Vec3 targetMotion = getInputVector(inputDirection, MAX_SPEED, this.getYRot());
        return accelerateToward(horizontalMotion, targetMotion);
    }

    private boolean isNotMoving(int z, int x) {
        return z == 0 && x == 0;
    }

    private Vec3 slowDownNaturally(Vec3 horizontalMotion) {
        Vec3 slowedMotion = horizontalMotion.scale(FRICTION);

        double stopSpeedSquared = Math.pow(STOP_SPEED, 2);
        if (slowedMotion.lengthSqr() < stopSpeedSquared) {
            return Vec3.ZERO;
        }

        return slowedMotion;
    }

    private Vec3 accelerateToward(Vec3 currentMotion, Vec3 targetMotion) {
        Vec3 change = targetMotion.subtract(currentMotion);
        double distance = change.length();

        if (distance <= ACCELERATION) {
            return targetMotion;
        }

        return currentMotion.add(scaleChangeToAcceleration(change, distance));
    }

    private Vec3 scaleChangeToAcceleration(Vec3 change, double distance) {
        return change.scale(ACCELERATION / distance);
    }

    @Override
    protected void positionRider(@NonNull Entity passenger, Entity.@NonNull MoveFunction moveFunction) {
        super.positionRider(passenger, moveFunction);

        if (passenger instanceof Player pilot) {
            pilot.setYBodyRot(pilot.getYHeadRot());
            pilot.yBodyRotO = pilot.yHeadRotO;
        }
    }

    @Override
    protected @NonNull InterpolationHandler createInterpolationHandler() {
        return LinearInterpolationHandler.create(this, 3);
    }

    @Override
    public boolean hurtClient(@NonNull DamageSource source) {
        return true;
    }

    @Override
    public boolean hurtServer(@NonNull ServerLevel level, @NonNull DamageSource source, float damage) {
        if (isRemoved()) {
            return true;
        }

        if (isInvulnerableToBase(source)) {
            return false;
        }

        damageTaken += damage;
        markHurt();
        gameEvent(GameEvent.ENTITY_DAMAGE, source.getEntity());

        if (source.getEntity() instanceof Player pilot && pilot.getAbilities().instabuild) {
            discard();
        } else if (damageTaken > DAMAGE_TO_DESTROY) {
            destroyMech(level);
        }

        return true;
    }

    protected void destroyMech(@NonNull ServerLevel level) {
        kill(level);
        if (Boolean.TRUE.equals(level.getGameRules().get(GameRules.ENTITY_DROPS))) {
            ItemStack drop = new ItemStack(getDropItem());
            drop.set(DataComponents.CUSTOM_NAME, getCustomName());
            spawnAtLocation(level, drop);
        }
    }

    protected @NonNull Item getDropItem() {
        return Items.IRON_BLOCK;
    }

    @Override
    public boolean ignoreExplosion(@NonNull Explosion explosion) {
        return explosion.getIndirectSourceEntity() instanceof Mob
                && !explosion.level().getGameRules().get(GameRules.MOB_GRIEFING);
    }

    @Override
    protected boolean canAddPassenger(@NonNull Entity passenger) {
        return passenger instanceof Player && super.canAddPassenger(passenger);
    }

    @Override
    public @NonNull InteractionResult interact(@NonNull Player pilot, @NonNull InteractionHand hand, @NonNull Vec3 hit) {
        if (pilot.isSpectator() || pilot.isSecondaryUseActive() || !canAddPassenger(pilot)) {
            return InteractionResult.PASS;
        }
        if (level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        return pilot.startRiding(this) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    @Override
    public int getDimensionChangingDelay() {
        return 10;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NonNull Builder builder) {
        // BaseMech has no custom data to sync to clients yet.
    }

    @Override
    protected void readAdditionalSaveData(@NonNull ValueInput input) {
        // BaseMech has no custom data to restore from the world save yet.
    }

    @Override
    protected void addAdditionalSaveData(@NonNull ValueOutput output) {
        // BaseMech has no custom data to write to the world save yet.
    }
}
