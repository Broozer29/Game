package net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.secondary;

import net.riezebos.bruus.tbd.game.gameobjects.missiles.Missile;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.MissileManager;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.missiletypes.MutaliskMissile;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.specialAttacks.SpecialAttack;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.specialAttacks.SpecialAttackConfiguration;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerSpecialAttackTypes;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerStats;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SecondaryPlayerGun;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.gamestate.GameState;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.PlayerInventory;
import net.riezebos.bruus.tbd.game.items.effects.EffectIdentifiers;
import net.riezebos.bruus.tbd.game.items.effects.EffectInterface;
import net.riezebos.bruus.tbd.game.items.items.mutalisk.InstantVileEruption;
import net.riezebos.bruus.tbd.game.items.items.mutalisk.VileEruptionBileBits;
import net.riezebos.bruus.tbd.game.items.items.mutalisk.VileEruptionDamageReduction;
import net.riezebos.bruus.tbd.visualsandaudio.data.image.ImageEnums;
import net.riezebos.bruus.tbd.visualsandaudio.objects.AnimationManager;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteAnimation;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteAnimationConfiguration;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteConfiguration;

public class MutaliskSecondaryGun extends SecondaryPlayerGun {

    private SpriteAnimation chargingUpAnimation;
    public static float healthPercentagePerTick = 0.012f;
    private float hitPointsPerTick = 0;
    public static float hitPointCostScalingPerTick = 0.0075f; //every tick costs 0.75% more than the base cost to make it impossible for health regen to permanently overtake it
    public static float damagePerTickBonus = 0.175f;
    public static float damageModifier = 1.5f;
    public int ticksCounted = 0;
    public static float bileBitsMaxChargeSeconds = 2f;
    private double chargeStartTime = 0;


    public MutaliskSecondaryGun() {
        initBlankChargeUpAnim();
        //Fixed cost so max hitpoints lets you charge longer, the cost increases every tick so health regen can never outscale it
        hitPointsPerTick = PlayerStats.mutaliskBaseHitpoints * healthPercentagePerTick;
    }

    private float getHitPointCostOfNextTick() {
        return hitPointsPerTick * (1 + hitPointCostScalingPerTick * ticksCounted);
    }

    private void initBlankChargeUpAnim() {
        SpriteConfiguration spriteConfiguration = new SpriteConfiguration();
        spriteConfiguration.setxCoordinate(-500);
        spriteConfiguration.setyCoordinate(-500);
        spriteConfiguration.setScale(0.75f);
        spriteConfiguration.setImageType(ImageEnums.MutaliskChargeUp);

        SpriteAnimationConfiguration spriteAnimationConfiguration = new SpriteAnimationConfiguration(spriteConfiguration, 0, true);
        this.chargingUpAnimation = new SpriteAnimation(spriteAnimationConfiguration);
    }

    @Override
    public void fire(int xCoordinate, int yCoordinate, PlayerSpecialAttackTypes attackType, SpaceShip owner) {
        if (!owner.isAllowedToAttack()) {
            return;
        }

        if (specialAttackCharges > 0) {
            handleMutaliskSpecialAttack(owner);
        }

    }

    @Override
    public void stopFiring(SpaceShip owner) {
        if (ticksCounted >= 1) {
            createExplosion(owner);
            spendCharge(owner);

            EffectInterface damageReductionEffect = owner.getEffectIfExists(EffectIdentifiers.VileEruptionDamageReduction);
            if (damageReductionEffect != null) {
                damageReductionEffect.removeEffect(owner);
                owner.getEffects().remove(damageReductionEffect);
            }
        }
    }

    @Override
    public void updateFrameCount(SpaceShip owner) {
        super.updateFrameCount(owner);
        if (this.chargingUpAnimation.isVisible() && ticksCounted >= 1) {
            this.chargingUpAnimation.setCenterCoordinates(owner.getCenterXCoordinate(), owner.getCenterYCoordinate());
        }
    }

    private void createExplosion(SpaceShip owner) {
        float damage = (owner.getSpecialAttackDamage() * damageModifier) * (1 + damagePerTickBonus * ticksCounted);

        SpriteConfiguration spriteConfiguration = new SpriteConfiguration();
        spriteConfiguration.setxCoordinate(owner.getCenterXCoordinate());
        spriteConfiguration.setyCoordinate(owner.getCenterYCoordinate());
        spriteConfiguration.setScale(2.75f);
        spriteConfiguration.setImageType(ImageEnums.MutaliskExplosion);

        SpriteAnimationConfiguration spriteAnimationConfiguration = new SpriteAnimationConfiguration(spriteConfiguration, 0, false);
        SpecialAttackConfiguration specialAttackConfiguration = new SpecialAttackConfiguration(damage, true, true, false, false, false, true);
        SpecialAttack specialAttack = new SpecialAttack(spriteAnimationConfiguration, specialAttackConfiguration);
        specialAttack.setDamagesMissiles(true);
        specialAttack.setCenterCoordinates(owner.getCenterXCoordinate(), owner.getCenterYCoordinate());

        chargingUpAnimation.setVisible(false);
        ticksCounted = 0;
        MissileManager.getInstance().addSpecialAttack(specialAttack);
        handleVileEruptionBileBits(owner);
    }

    private void handleVileEruptionBileBits(SpaceShip owner) {
        VileEruptionBileBits vileEruptionBileBits = (VileEruptionBileBits) PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.VileEruptionBileBits);
        if (vileEruptionBileBits != null) {
            double secondsCharged = GameState.getInstance().getGameSeconds() - chargeStartTime;
            float chargeRatio = Math.clamp((float) secondsCharged / bileBitsMaxChargeSeconds, 0f, 1f);
            int bileBitCount = Math.round(1 + ((VileEruptionBileBits.maxBileBits - 1) * vileEruptionBileBits.getQuantity()) * chargeRatio);

            for (int i = 0; i < bileBitCount; i++) {
                Missile bileBit = MutaliskMissile.createBileBit(owner, 200, 375, 4f);
                MissileManager.getInstance().addExistingMissile(bileBit);
            }
        }
    }


    private void handleMutaliskSpecialAttack(SpaceShip owner) {
        if (!owner.isVisible() || owner.getCurrentHitpoints() <= 0) {
            stopFiring(owner);
            return;
        }

        if (PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.InstantVileEruption) != null) {
            handleInstantSecondaryCharge(owner);
            return; //intentionally break early
        }


        //if the owner would DIE from this tick, release it instead
        if (owner.getCurrentHitpoints() - getHitPointCostOfNextTick() <= 1) {
            stopFiring(owner);
            return;
        }

        if (!this.chargingUpAnimation.isVisible() || !this.chargingUpAnimation.isPlaying()) {
            chargingUpAnimation.refreshAnimation();
        }

        if (!AnimationManager.getInstance().getUpperAnimations().contains(chargingUpAnimation)) {
            AnimationManager.getInstance().addUpperAnimation(chargingUpAnimation);
        }

        chargingUpAnimation.setCenterCoordinates(owner.getCenterXCoordinate(), owner.getCenterYCoordinate());
        owner.setCurrentHitpoints(owner.getCurrentHitpoints() - getHitPointCostOfNextTick());
        if (ticksCounted == 0) {
            chargeStartTime = GameState.getInstance().getGameSeconds();
            if (PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.VileEruptionDamageReduction) != null) {
                VileEruptionDamageReduction vileEruptionDamageReduction = (VileEruptionDamageReduction) PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.VileEruptionDamageReduction);
                vileEruptionDamageReduction.applyEffectToObject(owner);
            }
        }
        ticksCounted += 1;
    }


    private void handleInstantSecondaryCharge(SpaceShip owner) {
        if (owner.getCurrentHitpoints() - (owner.getMaxHitPoints() * (InstantVileEruption.hitpointsPerUse)) <= 1) {
            return; //dont fire as it would kill us
        }

        float healthCost = owner.getMaxHitPoints() * (InstantVileEruption.hitpointsPerUse);

        ticksCounted = Math.round(InstantVileEruption.hitpointsPerUse / healthPercentagePerTick);
        owner.setCurrentHitpoints(owner.getCurrentHitpoints() - healthCost);
        stopFiring(owner);
    }


}
