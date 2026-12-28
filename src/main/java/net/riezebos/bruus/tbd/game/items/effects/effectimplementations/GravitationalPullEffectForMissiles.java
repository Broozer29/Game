package net.riezebos.bruus.tbd.game.items.effects.effectimplementations;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gamestate.GameState;
import net.riezebos.bruus.tbd.game.items.effects.EffectActivationTypes;
import net.riezebos.bruus.tbd.game.items.effects.EffectIdentifiers;
import net.riezebos.bruus.tbd.game.items.effects.EffectInterface;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteAnimation;

import java.util.ArrayList;
import java.util.List;

/*
    Pulls an object into a gravitational hole, such as the Gravity Boss's centre: the longer the hole pulls, the faster
    the object moves, and once it reaches the centre it disappears. The object keeps its own path, this effect only
    speeds it up, so give it a path towards the pulling object's centre.
    Effects are only checked every GameObject.EFFECT_UPDATE_INTERVAL ticks, so the speed goes up in small steps and the
    object disappears as soon as it would reach the centre before the next check, instead of flying through it.
 */
public class GravitationalPullEffectForMissiles implements EffectInterface {
    private GameObject pullingObject;
    private float speedModifierPerSecond; // Movement speed modifier added for every second of pulling
    private float maximumSpeedModifier; // The pull stops speeding the object up beyond this modifier
    private float centreRadius; // The object disappears within this distance of the centre

    private double startTimeInSeconds;
    private float appliedSpeedModifier = 0;
    private EffectIdentifiers effectIdentifier;
    private List<SpriteAnimation> animationList = new ArrayList<>();

    public GravitationalPullEffectForMissiles(GameObject pullingObject, float speedModifierPerSecond, float maximumSpeedModifier, float centreRadius, EffectIdentifiers effectIdentifier) {
        this.pullingObject = pullingObject;
        this.speedModifierPerSecond = speedModifierPerSecond;
        this.maximumSpeedModifier = maximumSpeedModifier;
        this.centreRadius = centreRadius;
        this.effectIdentifier = effectIdentifier;
        this.startTimeInSeconds = GameState.getInstance().getGameSeconds();
    }

    @Override
    public void activateEffect(GameObject gameObject) {
        if (gameObject == null || !isPulling()) {
            return;
        }

        double secondsPulled = GameState.getInstance().getGameSeconds() - startTimeInSeconds;
        float speedModifier = (float) Math.min(maximumSpeedModifier, secondsPulled * speedModifierPerSecond);
        if (speedModifier != appliedSpeedModifier) {
            gameObject.modifyMovementSpeedModifier(speedModifier - appliedSpeedModifier);
            appliedSpeedModifier = speedModifier;
        }

        float deltaX = gameObject.getCenterXCoordinate() - pullingObject.getCenterXCoordinate();
        float deltaY = gameObject.getCenterYCoordinate() - pullingObject.getCenterYCoordinate();
        double distanceToCentre = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
        // The distance the object covers before the next check, so it never flies through the centre between two checks
        float distanceUntilNextCheck = gameObject.getMovementConfiguration().getMovementSpeed() * GameObject.EFFECT_UPDATE_INTERVAL;
        if (distanceToCentre <= Math.max(centreRadius, distanceUntilNextCheck)) {
            gameObject.setVisible(false);
        }
    }

    private boolean isPulling() {
        return pullingObject != null && pullingObject.isVisible() && pullingObject.getCurrentHitpoints() > 0;
    }

    // When the pulling object dies the effect ends and the object keeps the speed it had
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
        //The pull has no duration
    }

    @Override
    public void increaseEffectStrength(GameObject gameObject) {
        //Being pulled twice does not pull harder
    }

    @Override
    public EffectIdentifiers getEffectIdentifier() {
        return effectIdentifier;
    }

    @Override
    public void removeEffect(GameObject gameObject) {
        //Nothing to undo, the object keeps the speed it was pulled to
    }

    @Override
    public EffectInterface copy() {
        return new GravitationalPullEffectForMissiles(pullingObject, speedModifierPerSecond, maximumSpeedModifier, centreRadius, effectIdentifier);
    }
}
