package net.riezebos.bruus.tbd.game.items.effects.effectimplementations;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.secondary.MutaliskSecondaryGun;
import net.riezebos.bruus.tbd.game.items.effects.EffectActivationTypes;
import net.riezebos.bruus.tbd.game.items.effects.EffectIdentifiers;
import net.riezebos.bruus.tbd.game.items.effects.EffectInterface;
import net.riezebos.bruus.tbd.game.items.items.mutalisk.AdaptiveChitin;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteAnimation;

import java.util.ArrayList;
import java.util.List;

//Permanent effect: whilst charging Vile Eruption it grants damage reduction when standing still or movement speed when moving
public class AdaptiveChitinEffect implements EffectInterface {

    private AdaptiveChitin item;
    private EffectActivationTypes effectActivationType;
    private EffectIdentifiers effectIdentifier;

    //What is currently applied to the object, so exactly that amount can be removed again
    private float appliedDamageReduction = 0;
    private float appliedMovementSpeed = 0;

    private List<SpriteAnimation> animationList = new ArrayList<>();

    public AdaptiveChitinEffect(AdaptiveChitin item) {
        this.item = item;
        this.effectActivationType = EffectActivationTypes.CheckEveryGameTick;
        this.effectIdentifier = EffectIdentifiers.AdaptiveChitin;
    }

    @Override
    public void activateEffect(GameObject gameObject) {
        if (!(gameObject instanceof SpaceShip spaceShip)) {
            return;
        }

        boolean charging = spaceShip.getSecondaryGun() instanceof MutaliskSecondaryGun secondaryGun && secondaryGun.ticksCounted >= 1;
        boolean moving = spaceShip.isMovingFromPlayerInput();

        float wantedDamageReduction = charging && !moving ? item.getDamageReductionRatio() : 0;
        float wantedMovementSpeed = charging && moving ? item.getMovementSpeedBonus() : 0;

        //Floats are compared with a margin, a difference below 0.01 counts as equal
        if (Math.abs(wantedDamageReduction - appliedDamageReduction) >= 0.01f) {
            spaceShip.modifyDamageReductionMultiplier(appliedDamageReduction - wantedDamageReduction);
            appliedDamageReduction = wantedDamageReduction;
        }

        if (Math.abs(wantedMovementSpeed - appliedMovementSpeed) >= 0.01f) {
            spaceShip.modifyMovementSpeedModifier(wantedMovementSpeed - appliedMovementSpeed);
            appliedMovementSpeed = wantedMovementSpeed;
        }
    }

    @Override
    public boolean shouldBeRemoved(GameObject gameObject) {
        return false;
    }

    @Override
    public List<SpriteAnimation> getAnimations() {
        return animationList;
    }

    @Override
    public EffectActivationTypes getEffectTypesEnums() {
        return this.effectActivationType;
    }

    @Override
    public void resetDuration() {
        //Permanent
    }

    @Override
    public void increaseEffectStrength(GameObject gameObject) {
        //Strength is read from the item every activation
    }

    @Override
    public EffectInterface copy() {
        return new AdaptiveChitinEffect(item);
    }

    @Override
    public EffectIdentifiers getEffectIdentifier() {
        return effectIdentifier;
    }

    @Override
    public void removeEffect(GameObject gameObject) {
        if (gameObject != null) {
            gameObject.modifyDamageReductionMultiplier(appliedDamageReduction);
            if (gameObject instanceof SpaceShip spaceShip) {
                spaceShip.modifyMovementSpeedModifier(-appliedMovementSpeed);
            }
        }
        appliedDamageReduction = 0;
        appliedMovementSpeed = 0;
        animationList.clear();
    }
}
