package com.github.c0c0tier.dungeon_defenders.atelier;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.util.GeckoLibUtil;

import com.github.c0c0tier.dungeon_defenders.atelier.Effet;
import com.github.c0c0tier.dungeon_defenders.atelier.FicheProjectile;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The single projectile class shared by every projectile sheet ({@link FicheProjectile}), looked up from the entity type
 * ({@code atelier:projectile_<id>}). Flies like a snowball (gravity and drag of {@link ThrowableProjectile}), leaves its
 * trail effect behind it, and on impact hurts what it hits, plays its impact effect and explodes if it has a radius.
 */
/* Repris de entity/AtelierProjectile.java de l'Atelier. Dans Dungeon Defenders, un tir de monstre ou de tour fait ses
 * dégâts par le jeu (le cristal et les tours sont des blocs) : le projectile n'a alors pas de dégâts, il ne sert qu'à
 * l'image et à l'effet d'impact. */
public class AtelierProjectile extends ThrowableProjectile implements GeoEntity {
    private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);
    private final FicheProjectile fiche;
    /** Damage dealt to the entity it hits, set by the shooter (the {@code tir} of its sheet). */
    private float degats;

    public AtelierProjectile(EntityType<? extends AtelierProjectile> type, Level level) {
        super(type, level);
        this.fiche = Atelier.projectiles().get(EntityType.getKey(type).getPath().substring("projectile_".length()));
    }

    public FicheProjectile fiche() {
        return fiche;
    }

    public void setDegats(float degats) {
        this.degats = degats;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        // Nothing to sync: everything comes from the sheet, which both sides read from the entity type.
    }

    @Override
    protected double getDefaultGravity() {
        return fiche.gravite();
    }

    @Override
    public void tick() {
        super.tick();
        if (!isAlive()) {
            return;
        }
        if (level().isClientSide()) {
            // The trail is drawn by each client along the motion it sees: no packet per tick.
            fiche.trainee().map(Atelier.effets()::get).ifPresent(effet -> effet.playLocally(level(), position()));
        } else if (tickCount > fiche.duree() * 20) {
            discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult hitResult) {
        super.onHitEntity(hitResult);
        if (level() instanceof ServerLevel level && degats > 0) {
            Entity owner = getOwner();
            hitResult.getEntity().hurtServer(level, damageSources().mobProjectile(this, owner instanceof LivingEntity living
                    ? living : null), degats);
        }
    }

    @Override
    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);
        if (!(level() instanceof ServerLevel level) || isRemoved()) {
            return;
        }
        Vec3 at = hitResult.getLocation();
        FicheProjectile.Impact impact = fiche.impact();
        impact.effet().map(Atelier.effets()::get).ifPresent((Effet effet) -> effet.play(level, at));
        if (impact.explosion() > 0) {
            // Never breaks blocks unless asked, and then only where mobGriefing allows it (like a creeper).
            level.explode(this, damageSources().explosion(this, getOwner()), null, at.x, at.y, at.z, impact.explosion(),
                    impact.feu(), impact.casseBlocs() ? Level.ExplosionInteraction.MOB : Level.ExplosionInteraction.NONE);
        }
        discard();
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putFloat("degats", degats);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        degats = input.getFloatOr("degats", 0);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        fiche.animation().ifPresent(name -> controllers.add(new AnimationController<AtelierProjectile>("main",
                test -> test.setAndContinue(RawAnimation.begin().thenLoop(name)))));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animationCache;
    }

    /** Launched towards {@code target} with its sheet's speed; aims higher with distance to make up for gravity. */
    public void aimAt(Vec3 from, LivingEntity target, float uncertainty) {
        aimAt(from, new Vec3(target.getX(), target.getY(0.5), target.getZ()), uncertainty);
    }

    /** Launched from {@code from} towards a point (the crystal, a monster seen by a tower). */
    public void aimAt(Vec3 from, Vec3 to, float uncertainty) {
        setPos(from);
        Vec3 delta = to.subtract(from);
        double ticks = delta.horizontalDistance() / fiche.vitesse();
        shoot(delta.x, delta.y + 0.5 * fiche.gravite() * ticks * ticks, delta.z, fiche.vitesse(), uncertainty);
    }
}
