package net.riezebos.bruus.tbd.game.items.effects.effectimplementations;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.Enemy;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.enums.EnemyCategory;
import net.riezebos.bruus.tbd.game.gamestate.GameState;
import net.riezebos.bruus.tbd.game.items.effects.EffectActivationTypes;
import net.riezebos.bruus.tbd.game.items.effects.EffectIdentifiers;
import net.riezebos.bruus.tbd.game.items.effects.EffectInterface;
import net.riezebos.bruus.tbd.game.items.effects.util.EffectAnimationHelper;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteAnimation;

import java.util.ArrayList;
import java.util.List;

public class FreezeEffect implements EffectInterface {

    private double durationInSeconds;
    private double startTimeInSeconds;


    private boolean scaledToTarget = false;
    private List<SpriteAnimation> animationList = new ArrayList<>();
    private EffectIdentifiers effectIdentifier;
    private EffectActivationTypes effectTypesEnums;

    public FreezeEffect(double durationInSeconds, SpriteAnimation animation){
        this.effectIdentifier = EffectIdentifiers.ElectricDestabilizerFreeze;
        this.durationInSeconds = durationInSeconds;
        this.effectTypesEnums = EffectActivationTypes.CheckEveryGameTick;
        if(animation != null) {
            this.animationList.add(animation);
        }
        this.startTimeInSeconds = GameState.getInstance().getGameSeconds();
    }
    //Called when the effect is applied to a target, so the animation never shows unscaled for a tick
    public void scaleToTarget(GameObject target) {
        if (!scaledToTarget && !this.animationList.isEmpty() && this.animationList.get(0) != null) {
            EffectAnimationHelper.scaleAnimation(target, this.animationList.get(0));
            scaledToTarget = true;
            this.animationList.get(0).setCenterCoordinates(target.getCenterXCoordinate(), target.getCenterYCoordinate());
        }
    }

    @Override
    public void activateEffect (GameObject target) {
        if(target instanceof Enemy enemy){
            if(enemy.getEnemyType().getEnemyCategory().equals(EnemyCategory.Boss)){
                //Bosses should be immune to this
                return;
            }
        }


        double currentTime = GameState.getInstance().getGameSeconds();
        if (!this.animationList.isEmpty() && this.animationList.get(0) != null) {
            if (!scaledToTarget) {
                EffectAnimationHelper.scaleAnimation(target, this.animationList.get(0));
                scaledToTarget = true;
                this.animationList.get(0).setCenterCoordinates(target.getCenterXCoordinate(), target.getCenterYCoordinate());
            }
        }

        if (currentTime - startTimeInSeconds < durationInSeconds) {
            target.setAllowedToMove(false);
            if(target instanceof Enemy enemy){
                enemy.setAllowedToFire(false);
            }
        }
    }



    @Override
    public boolean shouldBeRemoved (GameObject gameObject) {
        if (GameState.getInstance().getGameSeconds() - startTimeInSeconds >= durationInSeconds) {
            return true;
        } else return false;

    }

    private void deleteEffect(GameObject gameObject){
        if(gameObject != null) {
            gameObject.setAllowedToMove(true);
            if (gameObject instanceof Enemy) {
                ((Enemy) gameObject).setAllowedToFire(true);
            }
        }
    }

    @Override
    public List<SpriteAnimation> getAnimations() {
        return animationList;
    }

    @Override
    public EffectActivationTypes getEffectTypesEnums () {
        return this.effectTypesEnums;
    }

    @Override
    public void resetDuration () {
        // Reset the start time to the current game time
        this.startTimeInSeconds = GameState.getInstance().getGameSeconds();
    }

    @Override
    public void increaseEffectStrength (GameObject gameObject) {
//does nothing
    }

    @Override
    public EffectIdentifiers getEffectIdentifier () {
        return effectIdentifier;
    }

    @Override
    public EffectInterface copy () {
        SpriteAnimation animation = null;
        if (!this.animationList.isEmpty() && this.animationList.get(0) != null) {
            animation = this.animationList.get(0);
        }
        SpriteAnimation clonedAnimation = (animation != null) ? animation.clone() : null;

        FreezeEffect copiedEffect = new FreezeEffect(this.durationInSeconds, clonedAnimation);
        // Copy other necessary fields
        copiedEffect.startTimeInSeconds = this.startTimeInSeconds;
        copiedEffect.effectIdentifier = this.effectIdentifier;
        // Note: startTimeInSeconds may need special handling depending on desired behavior
        return copiedEffect;
    }

    @Override
    public void removeEffect (GameObject gameObject){
        if(!this.animationList.isEmpty() && this.animationList.get(0) != null){
            this.animationList.get(0).setInfiniteLoop(false);
            this.animationList.get(0).setVisible(false);
        }

        deleteEffect(gameObject);
        this.animationList.clear();
    }

}
