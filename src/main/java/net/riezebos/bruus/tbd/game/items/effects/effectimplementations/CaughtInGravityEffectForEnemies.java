package net.riezebos.bruus.tbd.game.items.effects.effectimplementations;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.Enemy;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerManager;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.items.effects.EffectActivationTypes;
import net.riezebos.bruus.tbd.game.items.effects.EffectIdentifiers;
import net.riezebos.bruus.tbd.game.items.effects.EffectInterface;
import net.riezebos.bruus.tbd.visualsandaudio.data.image.ImageRotator;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteAnimation;

import java.util.ArrayList;
import java.util.List;

/*
    For an enemy that is caught in a gravitational hole (the Gravity Boss's pulled ships) and tries in vain to get away:
    - it faces away from the hole, so it looks like it flies away while the pull drags it backwards;
    - it only fires at the closest player when that player is within attackRange and in front of it, on the side away
      from the hole (within fieldOfViewDegrees of the escape direction). A player between the ship and the hole is behind
      it and safe, so a ship fires back once it has been dragged past the player.
    - a ship that aims at the player (facesTargetWhenFiring) turns towards that player while it may fire. Once the
      player is out of range or behind it, it turns back to the escape direction. Ships that fire all around (Flamer)
      keep facing away.
    The ship's path runs straight at the hole, so the escape direction is worked out once and stays the same.
    Ships that fire without checking allowedToFire (Flamer) fire as usual.
    Effects only update every few ticks, so whoever applies this effect should call updateFacing() every tick, otherwise
    the ship follows the player in jumps.
 */
public class CaughtInGravityEffectForEnemies implements EffectInterface {
    private GameObject pullingObject;
    private int attackRange;
    private float fieldOfViewDegrees;
    private boolean facesTargetWhenFiring;
    private EffectIdentifiers effectIdentifier;

    private Double escapeAngleDegrees = null;
    private boolean hasTarget = false;
    private List<SpriteAnimation> animationList = new ArrayList<>();

    public CaughtInGravityEffectForEnemies(GameObject pullingObject, int attackRange, float fieldOfViewDegrees, boolean facesTargetWhenFiring, EffectIdentifiers effectIdentifier) {
        this.pullingObject = pullingObject;
        this.attackRange = attackRange;
        this.fieldOfViewDegrees = fieldOfViewDegrees;
        this.facesTargetWhenFiring = facesTargetWhenFiring;
        this.effectIdentifier = effectIdentifier;
    }

    @Override
    public void activateEffect(GameObject gameObject) {
        if (gameObject == null || !isPulling()) {
            return;
        }

        if (escapeAngleDegrees == null) {
            escapeAngleDegrees = ImageRotator.getInstance().calculateAngle(pullingObject.getCenterXCoordinate(), pullingObject.getCenterYCoordinate(),
                    gameObject.getCenterXCoordinate(), gameObject.getCenterYCoordinate());
        }

        hasTarget = hasTargetInFront(gameObject);
        if (gameObject instanceof Enemy enemy && !isAttackDisabledByOtherEffect(enemy)) {
            enemy.setAllowedToFire(hasTarget);
        }
        updateFacing(gameObject);
    }

    // Faces the closest player while the ship may fire at him, otherwise away from the hole. Stops the regular "rotate
    // towards the destination or the player" after every move, and undoes any rotation the ship's own code did
    public void updateFacing(GameObject gameObject) {
        if (gameObject == null || escapeAngleDegrees == null || !isPulling()) {
            return;
        }
        gameObject.setAllowedVisualsToRotate(false);

        SpaceShip closestSpaceShip = PlayerManager.getInstance().getClosestSpaceShip(gameObject);
        if (facesTargetWhenFiring && hasTarget && closestSpaceShip != null && closestSpaceShip.isVisible()) {
            gameObject.rotateObjectTowardsAngle(ImageRotator.getInstance().calculateAngle(gameObject.getCenterXCoordinate(), gameObject.getCenterYCoordinate(),
                    closestSpaceShip.getCenterXCoordinate(), closestSpaceShip.getCenterYCoordinate()), true);
        } else {
            gameObject.rotateObjectTowardsAngle(escapeAngleDegrees, true);
        }
    }

    private boolean hasTargetInFront(GameObject gameObject) {
        SpaceShip closestSpaceShip = PlayerManager.getInstance().getClosestSpaceShip(gameObject);
        if (closestSpaceShip == null || !closestSpaceShip.isVisible()) {
            return false;
        }

        double deltaX = closestSpaceShip.getCenterXCoordinate() - gameObject.getCenterXCoordinate();
        double deltaY = closestSpaceShip.getCenterYCoordinate() - gameObject.getCenterYCoordinate();
        if (Math.sqrt(deltaX * deltaX + deltaY * deltaY) > attackRange) {
            return false;
        }

        double angleToTarget = ImageRotator.getInstance().calculateAngle(gameObject.getCenterXCoordinate(), gameObject.getCenterYCoordinate(),
                closestSpaceShip.getCenterXCoordinate(), closestSpaceShip.getCenterYCoordinate());
        double angleDifference = Math.abs(angleToTarget - escapeAngleDegrees) % 360;
        if (angleDifference > 180) {
            angleDifference = 360 - angleDifference;
        }
        return angleDifference <= fieldOfViewDegrees / 2;
    }

    // Freeze and Disable Attack switch allowedToFire off and on themselves, this effect must not switch it back on early
    private boolean isAttackDisabledByOtherEffect(GameObject gameObject) {
        for (EffectInterface effect : gameObject.getEffects()) {
            if (effect instanceof FreezeEffect || effect instanceof DisableAttackEffect) {
                return true;
            }
        }
        return false;
    }

    private boolean isPulling() {
        return pullingObject != null && pullingObject.isVisible() && pullingObject.getCurrentHitpoints() > 0;
    }

    // The direction the ship faces, away from the hole. Null until the effect has been activated once
    public Double getEscapeAngleDegrees() {
        return escapeAngleDegrees;
    }

    @Override
    public boolean shouldBeRemoved(GameObject gameObject) {
        return !isPulling();
    }

    @Override
    public List<SpriteAnimation> getAnimations() {
        return animationList;
    }

    @Override
    public EffectActivationTypes getEffectTypesEnums() {
        return EffectActivationTypes.CheckEveryGameTick;
    }

    @Override
    public void resetDuration() {
        //No duration, lasts as long as the hole pulls
    }

    @Override
    public void increaseEffectStrength(GameObject gameObject) {
        //Being caught twice changes nothing
    }

    @Override
    public EffectIdentifiers getEffectIdentifier() {
        return effectIdentifier;
    }

    // The hole is gone: the ship may fire freely again
    @Override
    public void removeEffect(GameObject gameObject) {
        if (gameObject instanceof Enemy enemy && !isAttackDisabledByOtherEffect(enemy)) {
            enemy.setAllowedToFire(true);
        }
    }

    @Override
    public EffectInterface copy() {
        return new CaughtInGravityEffectForEnemies(pullingObject, attackRange, fieldOfViewDegrees, facesTargetWhenFiring, effectIdentifier);
    }
}
