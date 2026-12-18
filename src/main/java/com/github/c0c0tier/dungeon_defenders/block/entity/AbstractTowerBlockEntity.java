package com.github.c0c0tier.dungeon_defenders.block.entity;

import com.geckolib.animatable.GeoBlockEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.util.GeckoLibUtil;
import com.github.c0c0tier.dungeon_defenders.atelier.Atelier;
import com.github.c0c0tier.dungeon_defenders.atelier.AtelierEntities;
import com.github.c0c0tier.dungeon_defenders.atelier.AtelierProjectile;
import com.github.c0c0tier.dungeon_defenders.atelier.Effet;
import com.github.c0c0tier.dungeon_defenders.atelier.FicheTour;
import com.github.c0c0tier.dungeon_defenders.atelier.ViseeTour;
import com.github.c0c0tier.dungeon_defenders.atelier.Pose;
import com.github.c0c0tier.dungeon_defenders.atelier.ReturningAnimationController;
import java.util.Optional;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import com.github.c0c0tier.dungeon_defenders.init.BalanceValue;
import com.github.c0c0tier.dungeon_defenders.init.GameBalance;
import com.github.c0c0tier.dungeon_defenders.init.ModAttachments;
import com.github.c0c0tier.dungeon_defenders.init.TowerDefinition;
import com.github.c0c0tier.dungeon_defenders.init.TowerStat;
import com.github.c0c0tier.dungeon_defenders.init.TowerStats;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

// Base commune à TOUTES les catégories de tours (Blockade, Turret, et les suivantes) : PV,
// coût en mana à la pose, persistance et synchronisation client. Extraite quand une deuxième
// catégorie concrète (Turret, voir AbstractTurretBlockEntity) a fait apparaître une vraie
// duplication avec AbstractBlockadeBlockEntity — pas devinée à l'avance, voir
// doc/05-etat-et-problemes-connus.md. Chaque catégorie ajoute ensuite ce qui est spécifique à
// sa façon d'agir (dégâts de contact pour Blockade, portée + cône + tir pour Turret).
//
// implements AiAttackTarget : damage(int) est déjà ce qu'il faut, getAiPriority() reste
// abstrait — chaque catégorie décide de sa propre priorité (voir AiAttackTarget pour le
// détail des paliers).
public abstract class AbstractTowerBlockEntity extends BlockEntity implements AiAttackTarget, GeoBlockEntity {

    // Quelle tour du catalogue est ce block entity : c'est par elle qu'il lit ses chiffres
    // (PV max, coût, dégâts, portée...), data-driven depuis le 2026-11-10 — voir
    // init/TowerStatsRegistry. Jamais recopiés dans des champs : un /reload s'applique ainsi aux
    // tours déjà posées, sans les reposer.
    private final TowerDefinition definition;

    private int health;
    // Niveau d'amélioration, 1 à la pose (voir upgrade()). Persistant et synchronisé : le client
    // en a besoin pour les PV max de la barre de vie et pour l'affichage de l'inspection.
    private int towerLevel = 1;

    protected AbstractTowerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state,
            TowerDefinition definition) {
        super(type, pos, state);
        this.definition = definition;
        this.health = getMaxHealth();
    }

    public TowerDefinition definition() {
        return this.definition;
    }

    /**
     * Les chiffres en vigueur pour cette tour, du bon côté : la copie client si ce block entity
     * vit dans un monde client, celle du serveur sinon (y compris avant d'avoir une Level, le
     * temps de sa construction).
     */
    protected TowerStats stats() {
        return this.definition.stats(this.level != null && this.level.isClientSide());
    }

    public int getHealth() {
        return this.health;
    }

    public int getMaxHealth() {
        return (int) Math.round(stats().intValue(TowerStat.MAX_HEALTH) * levelMultiplier());
    }

    /** Coût en mana à la pose, consommé par ModEvents.onTowerPlace (générique à toute catégorie). */
    public int getManaCost() {
        return stats().intValue(TowerStat.MANA_COST);
    }

    // --- AMÉLIORATION ---
    // Idée du backlog ("4 niveaux par tour, comme le jeu de référence"), faite le 2026-11-10.
    // Une tour posée est niveau 1 ; chaque niveau coûte une part de son coût de pose et ajoute
    // un bonus à ses PV max et à ses dégâts. Les trois réglages sont data-driven
    // (balance/towers.json : max_level, upgrade_cost_ratio, upgrade_stat_bonus). Portée et
    // cadence ne changent pas avec le niveau.

    public int getTowerLevel() {
        return this.towerLevel;
    }

    private boolean isClientSide() {
        return this.level != null && this.level.isClientSide();
    }

    public int getMaxTowerLevel() {
        return Math.max(1, GameBalance.getInt(BalanceValue.TOWER_MAX_LEVEL, isClientSide()));
    }

    public boolean canUpgrade() {
        return this.towerLevel < getMaxTowerLevel();
    }

    /** Multiplicateur de PV max et de dégâts au niveau actuel : x1 au niveau 1. */
    public double levelMultiplier() {
        return 1.0D + (this.towerLevel - 1) * GameBalance.get(BalanceValue.TOWER_UPGRADE_STAT_BONUS, isClientSide());
    }

    // --- BONUS DE DÉGÂTS TEMPORAIRE ---
    // Posé par le Pylône catalyseur et par le sort Catalyse de l'Alchimiste, qui le renouvellent
    // tant qu'ils agissent : il expire seul. Jamais persisté ni synchronisé (purement serveur),
    // et les bonus ne se cumulent pas : seul le plus fort compte.
    private double boostFactor = 1.0D;
    private long boostUntil = Long.MIN_VALUE / 2;

    /** Multiplie les dégâts de cette tour par {@code factor} jusqu'au tick {@code untilGameTime}. */
    public void applyDamageBoost(double factor, long untilGameTime) {
        long now = this.level == null ? 0L : this.level.getGameTime();
        if (now < this.boostUntil && factor < this.boostFactor) {
            return;
        }
        this.boostFactor = factor;
        this.boostUntil = untilGameTime;
    }

    /** Bonus de dégâts temporaire en vigueur : 1 s'il n'y en a pas ou s'il a expiré. */
    public double damageBoost() {
        return this.level != null && this.level.getGameTime() < this.boostUntil ? this.boostFactor : 1.0D;
    }

    // --- FIGÉE, RALENTIE (Ambreval) ---
    // Figée par le Résinier figé : elle n'agit plus du tout jusqu'à frozenUntil, et le client dessine sa coque d'ambre
    // (synchronisé). Ralentie par le crachat du Scarabée-Reliquaire : ses intervalles d'attaque sont multipliés.
    // Ni l'un ni l'autre n'est persisté : un redémarrage les efface, comme le bonus de dégâts.
    private long frozenUntil = Long.MIN_VALUE / 2;
    private double slowFactor = 1.0D;
    private long slowUntil = Long.MIN_VALUE / 2;

    public void freeze(ServerLevel level, int ticks) {
        this.frozenUntil = Math.max(this.frozenUntil, level.getGameTime() + ticks);
        setChanged();
        level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    public boolean isFrozen() {
        return this.level != null && this.level.getGameTime() < this.frozenUntil;
    }

    public void slowAttacks(double factor, long untilGameTime) {
        if (this.level != null && this.level.getGameTime() >= this.slowUntil || factor >= this.slowFactor) {
            this.slowFactor = factor;
        }
        this.slowUntil = Math.max(this.slowUntil, untilGameTime);
    }

    /** Multiplicateur des intervalles d'attaque (1 sans ralentissement). */
    public double attackIntervalFactor() {
        return this.level != null && this.level.getGameTime() < this.slowUntil ? this.slowFactor : 1.0D;
    }

    /** Vrai si la tour ne doit rien faire ce tick : détruite, ou figée. */
    public boolean isDisabled() {
        return isDying() || isFrozen();
    }

    // --- MAÎTRISE DES TOURS DU POSEUR ---
    // Caractéristique "Maîtrise des tours" (init/HeroStat) du joueur qui a posé la tour, relevée
    // à la pose puis à chaque amélioration (ModNetworking). C'est un instantané : des points
    // dépensés plus tard ne profitent aux tours déjà posées qu'à leur prochaine amélioration.
    // Persisté (la tour doit le garder après un redémarrage), jamais synchronisé.
    private double ownerBonus = 1.0D;

    public void setOwnerBonus(double ownerBonus) {
        this.ownerBonus = Math.max(1.0D, ownerBonus);
        setChanged();
    }

    public double ownerBonus() {
        return this.ownerBonus;
    }

    /** Multiplicateur à appliquer aux DÉGÂTS : niveau, maîtrise du poseur et bonus temporaire. */
    public double damageMultiplier() {
        return levelMultiplier() * this.ownerBonus * damageBoost();
    }

    /**
     * Appelé côté serveur quand les monstres viennent de réduire la tour à 0 PV, juste avant que
     * le bloc ne disparaisse. Rien par défaut ; la Cuve instable y explose.
     */
    protected void onDestroyedByMonsters(ServerLevel level) {
    }

    /** Prix en mana du prochain niveau : une part fixe du coût de pose, quel que soit le niveau. */
    public int getUpgradeCost() {
        return (int) Math.round(getManaCost() * GameBalance.get(BalanceValue.TOWER_UPGRADE_COST_RATIO, isClientSide()));
    }

    /** Tout le mana investi dans cette tour (pose + améliorations) : la base du remboursement. */
    public int getInvestedMana() {
        return getManaCost() + (this.towerLevel - 1) * getUpgradeCost();
    }

    /**
     * Passe au niveau suivant (serveur). Les PV gagnés en PV max sont aussi ajoutés aux PV
     * actuels : améliorer une tour entamée ne la soigne pas entièrement, mais ne la laisse pas
     * non plus plus abîmée qu'avant en proportion.
     *
     * @return faux si la tour est déjà au niveau maximum.
     */
    public boolean upgrade() {
        if (!canUpgrade()) {
            return false;
        }
        int previousMaxHealth = getMaxHealth();
        this.towerLevel++;
        this.health = Math.min(getMaxHealth(), this.health + (getMaxHealth() - previousMaxHealth));
        setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
            playRole("upgrade");
        }
        return true;
    }

    @Override
    public abstract int getAiPriority();

    // --- BOUCLIER TEMPORAIRE ---
    // Posé par le sort Champ de force de l'Ingénieur, même principe que le bonus de dégâts : il
    // est renouvelé tant que le sort agit et expire seul. Tant qu'il tient, les coups des
    // monstres ne retirent aucun PV. Purement serveur.
    private long shieldUntil = Long.MIN_VALUE / 2;

    /** Rend la tour insensible aux dégâts jusqu'au tick {@code untilGameTime}. */
    public void applyShield(long untilGameTime) {
        this.shieldUntil = Math.max(this.shieldUntil, untilGameTime);
    }

    public boolean isShielded() {
        return this.level != null && this.level.getGameTime() < this.shieldUntil;
    }

    /** Rend {@code amount} PV à la tour, sans dépasser ses PV max. */
    public void repair(int amount) {
        setHealth(Math.min(getMaxHealth(), this.health + amount));
    }

    /** Retire {@code amount} PV à la tour (rien si un bouclier la protège). */
    @Override
    public void damage(int amount) {
        if (isShielded() || isDying()) {
            return;
        }
        setHealth(this.health - amount);
        if (this.level instanceof ServerLevel serverLevel && !isRemoved() && !isDying()) {
            playRole("hurt");
            onDamaged(serverLevel);
        }
    }

    /** Appelé côté serveur après un coup encaissé, si la tour tient encore. Rien par défaut. */
    protected void onDamaged(ServerLevel level) {
    }

    public void setHealth(int health) {
        int clamped = Math.max(0, health);
        if (clamped == this.health) {
            return;
        }

        this.health = clamped;
        setChanged();

        if (this.level == null || this.level.isClientSide()) {
            return;
        }

        this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);

        // Une Bouture chargée à portée (Résinière) fait repousser la tour au lieu de la laisser tomber.
        if (this.health <= 0 && this.level instanceof ServerLevel savingLevel && CuttingBlockEntity.trySave(savingLevel, this)) {
            setHealth(getMaxHealth());
            return;
        }
        if (this.health <= 0) {
            // Une tour détruite par les monstres pendant la vague : plus de multiplicateur
            // "aucune tour perdue" sur le bonus de fin de vague (voir ScoreKeeper). Un retrait
            // volontaire par le joueur ne passe jamais par ici.
            this.level.setData(ModAttachments.WAVE_TOWER_LOST, true);
            // Avec un modèle animé qui a son rôle destroy : la tour le joue, son effet tombe à l'impact, puis elle
            // disparaît (TowerDestructions).
            playSon("destroy");
            if (this.level instanceof ServerLevel dyingLevel && fiche().flatMap(f -> f.animation("destroy")).isPresent()) {
                startDying(dyingLevel);
                return;
            }
            if (this.level instanceof ServerLevel serverLevel) {
                onDestroyedByMonsters(serverLevel);
            }
            // Le false empêche le drop de l'item : une tour détruite au combat ne se
            // récupère pas, comme le Cristal d'Eternia.
            this.level.destroyBlock(this.worldPosition, false);
        }
    }

    // --- SYNCHRONISATION CLIENT ---

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    // --- PERSISTANCE ---

    // --- Le modèle animé de l'Atelier (doc/ATELIER.md, « Les tours animées ») -------------------------------------------

    /** Le contrôleur GeckoLib de la tour. */
    public static final String CONTROLLER = "tour";
    private static final int TRANSITION_TICKS = 4;
    private static final long NOT_YET = -1L;
    private static final double MUZZLE_FORWARD = 0.6D;
    private static final double MUZZLE_HEIGHT = 1.0D;

    private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);
    /** Tick de la pose (synchronisé : le client joue build tant qu'elle est récente) ; NOT_YET avant d'être dans un monde. */
    private long builtAt = NOT_YET;
    /** Tick où elle est tombée à 0 PV (synchronisé : le client joue destroy) ; NOT_YET tant qu'elle tient. */
    private long dyingSince = NOT_YET;
    /** L'entité que la tour vise (synchronisée : le client tourne son os de visée vers elle) ; -1 sans cible. */
    private int aimTarget = -1;
    /** Fin du geste d'attaque en cours (serveur) : une tour plus rapide que son geste ne le recommence pas. */
    private long attackAnimUntil = Long.MIN_VALUE / 2;
    /** Relue depuis la sauvegarde en pleine destruction : sa file d'attente (TowerDestructions) est perdue. */
    private boolean reloadedDying;

    /** Le modèle animé de cette tour, si l'Atelier l'a déployé. */
    public Optional<FicheTour> fiche() {
        return Atelier.tour(this.definition.id());
    }

    public boolean isDying() {
        return this.dyingSince != NOT_YET;
    }

    public long builtAt() {
        return this.builtAt;
    }

    /** L'id de l'entité visée, -1 sans cible (côté client : pour l'os de visée). */
    public int aimTarget() {
        return this.aimTarget;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        // Une tour qui vient d'être posée (jamais sauvegardée) : sa pose commence maintenant.
        // Rechargée en pleine destruction (serveur arrêté entre-temps) : la file est perdue, elle disparaît tout de suite.
        if (this.level instanceof ServerLevel serverLevel && this.reloadedDying) {
            this.reloadedDying = false;
            TowerDestructions.schedule(serverLevel, this.worldPosition, Long.MAX_VALUE, serverLevel.getGameTime());
        }
        if (this.level instanceof ServerLevel && this.builtAt == NOT_YET) {
            this.builtAt = this.level.getGameTime();
            setChanged();
            this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    /** Durée d'un rôle de la tour, transition comprise, en ticks (0 sans ce rôle). */
    public int roleTicks(String role) {
        return fiche().flatMap(f -> f.animation(role))
                .map(name -> TRANSITION_TICKS + Math.round(Atelier.impactTour(this.definition.id(), role).longueur() * 20.0F))
                .orElse(0);
    }

    /** Vrai tant que le geste {@code attack} joue (serveur). */
    public boolean isPlayingAttack() {
        return this.level != null && this.level.getGameTime() < this.attackAnimUntil;
    }

    /** Joue le son d'un rôle de la fiche (serveur), s'il y en a un ; rien sinon. */
    public final void playSon(String role) {
        if (!(this.level instanceof ServerLevel serverLevel)) {
            return;
        }
        fiche().flatMap(f -> f.son(role).map(f::evenementSon)).map(com.github.c0c0tier.dungeon_defenders.atelier.AtelierSounds::get)
                .ifPresent(sound -> serverLevel.playSound(null, this.worldPosition, sound,
                        net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 1.0F));
    }

    /** Joue une fois un rôle de la tour (serveur) ; rien sans modèle animé ou sans ce rôle. */
    protected final void playRole(String role) {
        if (this.level instanceof ServerLevel && !isDying()) {
            playSon(role);
        }
        if (!(this.level instanceof ServerLevel) || isDying() || fiche().flatMap(f -> f.animation(role)).isEmpty()) {
            return;
        }
        if (role.equals("attack")) {
            long now = this.level.getGameTime();
            // Pas de geste recommencé avant sa fin : une boucle pour une tour qui frappe sans arrêt (Slice N Dice).
            if (now < this.attackAnimUntil) {
                return;
            }
            this.attackAnimUntil = now + roleTicks("attack");
        }
        triggerAnim(CONTROLLER, role);
    }

    /**
     * Le geste d'attaque de la tour vers {@code target} (null : sans cible particulière), à appeler quand elle frappe :
     * l'animation {@code attack}, l'os de visée tourné vers la cible, et le projectile ou l'effet de sa fiche. Les dégâts
     * restent ceux de la tour : le projectile n'en fait pas.
     *
     * @return vrai si le modèle animé a lancé son propre projectile (la tour n'a plus à lancer sa flèche provisoire)
     */
    public final boolean animateAttack(ServerLevel level, @Nullable Entity target) {
        return animateAttack(level, target, true);
    }

    /** Comme {@link #animateAttack(ServerLevel, Entity)} ; sans {@code withProjectile}, seulement le geste et la visée. */
    public final boolean animateAttack(ServerLevel level, @Nullable Entity target, boolean withProjectile) {
        Optional<FicheTour> fiche = fiche();
        if (fiche.isEmpty() || isDying()) {
            return false;
        }
        playRole("attack");
        setAimTarget(target);
        Vec3 muzzle = muzzle(target);
        if (fiche.get().projectile().isPresent() && target != null && withProjectile) {
            AtelierProjectile projectile = new AtelierProjectile(AtelierEntities.projectileType(fiche.get().projectile().get()), level);
            projectile.aimAt(muzzle, new Vec3(target.getX(), target.getY(0.5D), target.getZ()), 1.0F);
            level.addFreshEntity(projectile);
            return true;
        }
        if (withProjectile) {
            fiche.get().effet().map(Atelier.effets()::get).ifPresent(effet -> playEffect(level, effet, muzzle, target));
        }
        return false;
    }

    /** Un effet sur la cible, relié à la bouche par un trait d'étincelles (l'éclair) ; sans cible, à la bouche (le jet). */
    private static void playEffect(ServerLevel level, Effet effet, Vec3 muzzle, @Nullable Entity target) {
        if (target == null) {
            effet.play(level, muzzle);
            return;
        }
        Vec3 to = new Vec3(target.getX(), target.getY(0.5D), target.getZ());
        Vec3 step = to.subtract(muzzle);
        int points = Math.max(2, (int) Math.ceil(step.length() * 3.0D));
        for (int i = 0; i <= points; i++) {
            Vec3 at = muzzle.add(step.scale((double) i / points));
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 1, 0.02D, 0.02D, 0.02D, 0.0D);
        }
        effet.play(level, to);
    }

    /**
     * D'où part le tir : le locator {@code bouche} du modèle animé, posé à l'instant d'impact de {@code attack} et l'os de
     * visée tourné vers {@code target} comme au rendu ; sans locator, devant la tour à hauteur de sa tête.
     */
    public final Vec3 muzzle(@Nullable Entity target) {
        BlockState state = getBlockState();
        Direction facing = state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)
                ? state.getValue(BlockStateProperties.HORIZONTAL_FACING) : Direction.NORTH;
        Optional<FicheTour> fiche = fiche();
        Pose pose = fiche.isEmpty() ? null : Atelier.poseTour(this.definition.id());
        if (pose != null && fiche.get().bouche().isPresent()) {
            FicheTour.Visee visee = fiche.get().visee().orElse(null);
            float[] aim = visee == null || target == null ? new float[2] : ViseeTour.angles(visee, this.worldPosition, facing,
                    new Vec3(target.getX(), target.getY(0.5D), target.getZ()));
            String animation = fiche.get().animation("attack").orElse(null);
            float time = animation == null ? 0.0F : Atelier.impactTour(this.definition.id(), "attack").secondes();
            Optional<Vec3> bouche = pose.locator(animation, fiche.get().bouche().get(), time,
                    visee == null ? null : visee.os(), aim[0], aim[1])
                    .map(point -> Pose.toWorldBlock(point, this.worldPosition.getX(), this.worldPosition.getY(),
                            this.worldPosition.getZ(), ViseeTour.facingYaw(facing)));
            if (bouche.isPresent()) {
                return bouche.get();
            }
        }
        return new Vec3(this.worldPosition.getX() + 0.5D + facing.getStepX() * MUZZLE_FORWARD,
                this.worldPosition.getY() + MUZZLE_HEIGHT,
                this.worldPosition.getZ() + 0.5D + facing.getStepZ() * MUZZLE_FORWARD);
    }

    private void setAimTarget(@Nullable Entity target) {
        int id = target == null ? -1 : target.getId();
        if (id != this.aimTarget && this.level != null) {
            this.aimTarget = id;
            this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    /** À 0 PV, avec une animation destroy : la tour la joue, son effet tombe à l'impact, puis le bloc disparaît. */
    private void startDying(ServerLevel level) {
        this.dyingSince = level.getGameTime();
        setChanged();
        level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        int impact = TRANSITION_TICKS + Math.round(Atelier.impactTour(this.definition.id(), "destroy").secondes() * 20.0F);
        // Retiré un tick avant la fin : le modèle ne revient jamais à idle sous les yeux des joueurs.
        TowerDestructions.schedule(level, this.worldPosition, this.dyingSince + impact,
                this.dyingSince + Math.max(impact + 1, roleTicks("destroy") - 1));
    }

    /** Appelé par TowerDestructions à l'impact de destroy (l'explosion de la Cuve instable). */
    final void destroyImpact(ServerLevel level) {
        onDestroyedByMonsters(level);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        Optional<FicheTour> fiche = fiche();
        if (fiche.isEmpty()) {
            return;
        }
        FicheTour f = fiche.get();
        String idleName = f.animation("idle").orElseThrow();
        RawAnimation idle = RawAnimation.begin().thenLoop(idleName);
        RawAnimation built = f.animation("build").map(build -> RawAnimation.begin().thenPlay(build).thenLoop(idleName)).orElse(idle);
        RawAnimation destroy = f.animation("destroy").map(name -> RawAnimation.begin().thenPlayAndHold(name)).orElse(null);
        int buildTicks = roleTicks("build");
        AnimationController<AbstractTowerBlockEntity> controller = new ReturningAnimationController<>(CONTROLLER, TRANSITION_TICKS,
                test -> {
                    if (isDying() && destroy != null) {
                        return test.setAndContinue(destroy);
                    }
                    long age = this.level == null || this.builtAt == NOT_YET ? Long.MAX_VALUE : this.level.getGameTime() - this.builtAt;
                    return test.setAndContinue(age < buildTicks ? built : idle);
                });
        // Keyframes de son des animations (« sound_effects ») : build, attack, hurt, destroy…, joués côté client à la tour.
        controller.setSoundKeyframeHandler(new com.geckolib.animation.keyframehandler.AutoPlayingSoundKeyframeHandler<>());
        // Tous les rôles ponctuels de la fiche (attack, hurt, upgrade, repair, et ceux propres à une tour comme le
        // « repousse » de la Bouture) ; idle, build et destroy sont gérés au-dessus.
        f.rolesAnimation().forEach((role, name) -> {
            if (!java.util.Set.of("idle", "build", "destroy").contains(role)) {
                controller.triggerableAnim(role, RawAnimation.begin().thenPlay(name));
            }
        });
        controllers.add(controller);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.animationCache;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putLong("BuiltAt", this.builtAt);
        output.putLong("DyingSince", this.dyingSince);
        output.putInt("AimTarget", this.aimTarget);
        output.putInt("Health", this.health);
        output.putInt("TowerLevel", this.towerLevel);
        output.putDouble("OwnerBonus", this.ownerBonus);
        // Pour le client seulement (coque d'ambre) : relu, mais périmé après un redémarrage puisque le temps a avancé.
        output.putLong("FrozenUntil", this.frozenUntil);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        // Le niveau d'abord : il entre dans le calcul des PV max, donc du repli des PV.
        this.towerLevel = Math.max(1, input.getIntOr("TowerLevel", 1));
        this.health = input.getIntOr("Health", getMaxHealth());
        this.ownerBonus = Math.max(1.0D, input.getDoubleOr("OwnerBonus", 1.0D));
        // Une tour sauvegardée avant les modèles animés n'a pas de BuiltAt : posée depuis longtemps, pas de build.
        this.builtAt = input.getLongOr("BuiltAt", 0L);
        this.dyingSince = input.getLongOr("DyingSince", NOT_YET);
        this.reloadedDying = isDying();
        this.aimTarget = input.getIntOr("AimTarget", -1);
        this.frozenUntil = input.getLongOr("FrozenUntil", Long.MIN_VALUE / 2);
    }
}
