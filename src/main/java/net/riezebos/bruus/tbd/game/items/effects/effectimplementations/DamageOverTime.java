package net.riezebos.bruus.tbd.game.items.effects.effectimplementations;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.MissileManager;
import net.riezebos.bruus.tbd.game.gameobjects.neutral.Explosion;
import net.riezebos.bruus.tbd.game.gameobjects.neutral.ExplosionConfiguration;
import net.riezebos.bruus.tbd.game.gameobjects.neutral.ExplosionManager;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerManager;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerStats;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.gamestate.GameState;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.PlayerInventory;
import net.riezebos.bruus.tbd.game.items.effects.EffectActivationTypes;
import net.riezebos.bruus.tbd.game.items.effects.EffectIdentifiers;
import net.riezebos.bruus.tbd.game.items.effects.EffectInterface;
import net.riezebos.bruus.tbd.game.items.effects.util.EffectAnimationHelper;
import net.riezebos.bruus.tbd.game.items.items.firefighter.CorrosiveOil;
import net.riezebos.bruus.tbd.game.items.items.firefighter.FireWithoutGasIsAss;
import net.riezebos.bruus.tbd.game.items.items.mutalisk.PoisonedBile;
import net.riezebos.bruus.tbd.game.util.ThornsDamageDealer;
import net.riezebos.bruus.tbd.visualsandaudio.data.image.ImageEnums;
import net.riezebos.bruus.tbd.visualsandaudio.objects.AnimationManager;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteAnimation;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteAnimationConfiguration;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteConfiguration;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


public class DamageOverTime implements EffectInterface {

    private EffectActivationTypes effectTypesEnums;
    private float damage;
    private double durationInSeconds;
    private double startTimeInSeconds;
    private int dotStacks;
    private boolean offsetApplied = false;
    private boolean scaledToTarget = false;

    private List<SpriteAnimation> animationList = new ArrayList<>();
    private EffectIdentifiers effectIdentifier;

    private double lastDamageTime = 0;
    public static final double damageInterval = 0.01;
    private boolean appliedArmorDebuff = false;

    private GameObject objectThatAppliedDebuff; // this will be null in the majority of times, not reliable

    public DamageOverTime(float damage, double durationInSeconds, SpriteAnimation animation, EffectIdentifiers effectIdentifier) {
        this.damage = damage;
        this.durationInSeconds = durationInSeconds;
        this.effectTypesEnums = EffectActivationTypes.CheckEveryGameTick;
        this.dotStacks = 1;
        this.startTimeInSeconds = GameState.getInstance().getGameSeconds();
        if (animation != null) {
            this.animationList.add(animation);
        }
        this.effectIdentifier = effectIdentifier;
        updateForFireWithoutGasIsAss();
    }

    public DamageOverTime(float damage, double durationInSeconds, EffectIdentifiers effectIdentifier) {
        this.damage = damage;
        this.durationInSeconds = durationInSeconds;
        this.effectTypesEnums = EffectActivationTypes.CheckEveryGameTick;
        this.dotStacks = 1;
        this.startTimeInSeconds = GameState.getInstance().getGameSeconds();
        this.animationList.add(initDefaultIgniteAnimation());
        this.effectIdentifier = effectIdentifier;
        updateForFireWithoutGasIsAss();
    }

    private void updateForFireWithoutGasIsAss(){
        //turned off for
//        if(PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.FireWithoutGasIsAss) != null && this.effectIdentifier.equals(EffectIdentifiers.Ignite)) {
//            this.damage *= FireWithoutGasIsAss.reduction;
//        }
    }

    private SpriteAnimation initDefaultIgniteAnimation() {
        SpriteConfiguration spriteConfiguration = new SpriteConfiguration();
        spriteConfiguration.setxCoordinate(-40);
        spriteConfiguration.setyCoordinate(-40);
        spriteConfiguration.setScale(1);
        spriteConfiguration.setImageType(ImageEnums.IgniteBurning);

        SpriteAnimationConfiguration spriteAnimationConfiguration = new SpriteAnimationConfiguration(spriteConfiguration, 2, true);
        return new SpriteAnimation(spriteAnimationConfiguration);
    }


    public void scaleToTarget(GameObject target) {
        if (!scaledToTarget && !this.animationList.isEmpty() && this.animationList.get(0) != null) {
            EffectAnimationHelper.scaleAnimation(target, this.animationList.get(0));
            scaledToTarget = true;
        }
    }

    @Override
    public void activateEffect(GameObject target) {
        double currentTime = GameState.getInstance().getGameSeconds();
        //Initial animation can't be scaled/offset at init since the target isnt provided yet, so we do it here
        if (!this.animationList.isEmpty() && this.animationList.get(0) != null) {
            if (!scaledToTarget) {
                EffectAnimationHelper.scaleAnimation(target, this.animationList.get(0));
                scaledToTarget = true;
            }
            if (!offsetApplied) {
                EffectAnimationHelper.applyRandomOffset(target, this.animationList.get(0));
                offsetApplied = true;
            }

            if (!appliedArmorDebuff) {
                applyCorrosiveOil(target); //Apply it once upon creation
                appliedArmorDebuff = true;
            }
        }

        //Deal actual damage
        if (currentTime - startTimeInSeconds < durationInSeconds && dotStacks > 0) {
            if (currentTime - lastDamageTime >= damageInterval) {

                if(this.effectIdentifier.equals(EffectIdentifiers.Ignite) && target.hasEffect(EffectIdentifiers.WithoutGasItsAssDamageBonus)){
                    target.takeDamage((this.damage * dotStacks * FireWithoutGasIsAss.increase) * GameObject.EFFECT_UPDATE_INTERVAL);
                } else if(this.effectIdentifier.equals(EffectIdentifiers.PoisonedBileDoT)){
                    PoisonedBile poisonedNeedles = (PoisonedBile) PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.PoisonedBile);
                    float damageTaken = Math.min(5, (target.getMaxHitPoints() * (poisonedNeedles.getQuantity() * PoisonedBile.hpDamageRatio)) * GameObject.EFFECT_UPDATE_INTERVAL);
                    target.takeDamage(damageTaken);
                    if(objectThatAppliedDebuff != null && objectThatAppliedDebuff.getCurrentHitpoints() <= objectThatAppliedDebuff.getMaxHitPoints()) {
                        objectThatAppliedDebuff.heal(damageTaken, false);
                    }
                }
                else {
                    target.takeDamage((this.damage * dotStacks) * GameObject.EFFECT_UPDATE_INTERVAL);
                }
                lastDamageTime = currentTime; // Update the last damage time

                if (this.effectIdentifier.equals(EffectIdentifiers.Ignite)) {
                    fireBeckoningFlames(target);
                }
            }
        } else {
            if (this.dotStacks > 0) {
                this.dotStacks = 0;
            }
        }
    }

    @Override
    public boolean shouldBeRemoved(GameObject gameObject) {
        return this.dotStacks == 0;
    }

    @Override
    public void resetDuration() {
        this.startTimeInSeconds = GameState.getInstance().getGameSeconds();
    }

    @Override
    public void increaseEffectStrength(GameObject gameObject) {
        if (this.effectIdentifier.equals(EffectIdentifiers.Ignite) &&
                this.dotStacks < PlayerStats.getInstance().getMaxIgniteStacks()) {
            this.dotStacks += 1;
            applyCorrosiveOil(gameObject);

            if (animationList.size() < 5) {
                SpriteAnimation animation = initDefaultIgniteAnimation();
                EffectAnimationHelper.scaleAnimation(gameObject, animation);
                EffectAnimationHelper.applyRandomOffset(gameObject, animation);
                this.animationList.add(animation);
                gameObject.addEffectAnimation(animation);
                AnimationManager.getInstance().addUpperAnimation(animation);
            }

            if(this.dotStacks >= PlayerStats.getInstance().getMaxIgniteStacks() && PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.FieryImplosion) != null){
                explodeIgnite(gameObject);
            }
        }
    }

    private void explodeIgnite(GameObject gameObject){
        SpriteConfiguration spriteConfiguration = new SpriteConfiguration();
        spriteConfiguration.setyCoordinate(gameObject.getYCoordinate());
        spriteConfiguration.setxCoordinate(gameObject.getXCoordinate());
        spriteConfiguration.setScale(0.7f);
        spriteConfiguration.setImageType(ImageEnums.Explosion3);

        double remainingDuration = durationInSeconds - (GameState.getInstance().getGameSeconds() - startTimeInSeconds);
        float damage = (float) ((remainingDuration / damageInterval) * (this.damage * this.dotStacks)); //
        SpriteAnimationConfiguration spriteAnimationConfiguration = new SpriteAnimationConfiguration(spriteConfiguration, 0, false);
        ExplosionConfiguration explosionConfiguration = new ExplosionConfiguration(true, damage, true);
        Explosion explosion = new Explosion(spriteAnimationConfiguration, explosionConfiguration);
        explosion.setCenterCoordinates(gameObject.getCenterXCoordinate(), gameObject.getCenterYCoordinate());

        explosion.setTransparancyAlpha(false, 0.45f, 0);
        ExplosionManager.getInstance().addExplosion(explosion);


        this.dotStacks = 0;
    }

    private double lastTimeBeckoningFlamesFired = 0;

    private void fireBeckoningFlames(GameObject target) {
        if (PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.BeckoningFlames) != null && (lastTimeBeckoningFlamesFired + 0.75f) < GameState.getInstance().getGameSeconds()) {
            for (SpaceShip spaceShip : PlayerManager.getInstance().getAllSpaceShips()) {
                MissileManager.getInstance().addExistingMissile(
                        ThornsDamageDealer.getInstance().createMissile(spaceShip, target));
            }
//            ThornsDamageDealer.getInstance().addDelayedThornsDamageToObject(target, PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.EntanglingFlames).getQuantity());
            lastTimeBeckoningFlamesFired = GameState.getInstance().getGameSeconds();
        }
    }

    private void applyCorrosiveOil(GameObject gameObject) {
        if (!this.effectIdentifier.equals(EffectIdentifiers.Ignite)) {
            return;
        }

        CorrosiveOil item = (CorrosiveOil) PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.CorrosiveOil);
        if (item != null) {
            gameObject.adjustArmorBonus(-item.getArmorReductionPerStack());
        }
    }

    @Override
    public EffectInterface copy() {
        SpriteAnimation animation = null;
        if (!this.animationList.isEmpty() && this.animationList.get(0) != null) {
            animation = this.animationList.get(0);
        }
        SpriteAnimation clonedAnimation = (animation != null) ? animation.clone() : null;

        DamageOverTime copiedEffect = new DamageOverTime(this.damage, this.durationInSeconds, clonedAnimation, effectIdentifier);
        // Copy other necessary fields
//        copiedEffect.dotStacks = this.dotStacks;  Not copying stacks, cause its probably a bit too OP and doesnt work with multiple animations
        return copiedEffect;
    }

    @Override
    public List<SpriteAnimation> getAnimations() {
        return animationList;
    }

    public EffectActivationTypes getEffectTypesEnums() {
        return effectTypesEnums;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DamageOverTime that = (DamageOverTime) o;
        return Float.compare(damage, that.damage) == 0 && Double.compare(durationInSeconds, that.durationInSeconds) == 0 && Double.compare(startTimeInSeconds, that.startTimeInSeconds) == 0 && dotStacks == that.dotStacks && offsetApplied == that.offsetApplied && effectTypesEnums == that.effectTypesEnums;
    }

    @Override
    public int hashCode() {
        return Objects.hash(effectTypesEnums);
    }

    @Override
    public EffectIdentifiers getEffectIdentifier() {
        return effectIdentifier;
    }

    @Override
    public void removeEffect(GameObject gameObject) {
        for (SpriteAnimation animation : animationList) {
            animation.setInfiniteLoop(false);
            animation.setVisible(false);
        }
        this.animationList.clear();
    }

    public int getDotStacks() {
        return dotStacks;
    }

    public GameObject getObjectThatAppliedDebuff() {
        return objectThatAppliedDebuff;
    }

    public void setObjectThatAppliedDebuff(GameObject objectThatAppliedDebuff) {
        this.objectThatAppliedDebuff = objectThatAppliedDebuff;
    }
}
