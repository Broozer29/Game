package net.riezebos.bruus.tbd.game.gameobjects.friendlies;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.EnemyManager;
import net.riezebos.bruus.tbd.game.gameobjects.friendlies.drones.droneTypes.protoss.ProtossUtils;
import net.riezebos.bruus.tbd.game.gamestate.GameState;
import net.riezebos.bruus.tbd.game.items.items.Placeholder;
import net.riezebos.bruus.tbd.game.movement.MovementConfiguration;
import net.riezebos.bruus.tbd.visualsandaudio.data.image.ImageEnums;
import net.riezebos.bruus.tbd.visualsandaudio.objects.AnimationManager;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteAnimation;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteAnimationConfiguration;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteConfiguration;

import java.awt.*;

public class PlaceholderDrone extends GameObject {
    protected FriendlyObjectEnums friendlyObjectType;
    private GameObject target;
    private SpriteAnimation targetMarker;
    private int attackRange = 275;
    private float hitpointsLostPerTick;

    protected PlaceholderDrone(SpriteConfiguration spriteConfiguration, FriendlyObjectConfiguration droneConfiguration, MovementConfiguration movementConfiguration) {
        super(spriteConfiguration);

        SpriteAnimationConfiguration destroyedExplosionfiguration = new SpriteAnimationConfiguration(spriteConfiguration, 2, false);
        destroyedExplosionfiguration.getSpriteConfiguration().setImageType(ImageEnums.WarpIn);
        this.destructionAnimation = new SpriteAnimation(destroyedExplosionfiguration);
        this.destructionAnimation.setAnimationScale(0.25f);
        this.maxHitPoints = 100;
        this.currentHitpoints = maxHitPoints;
        //Spread the max hitpoints over the lifetime, so the drone dies after Placeholder.droneLifetimeSeconds if nothing damages it
        this.hitpointsLostPerTick = maxHitPoints * ((float) GameState.getInstance().getDELAY() / 1000) / Placeholder.droneLifetimeSeconds;

        this.friendlyObjectType = droneConfiguration.getFriendlyType();
        this.setFriendly(true);
        if (movementConfiguration != null) {
            initMovementConfiguration(movementConfiguration);
        }
        this.setAllowedToMove(false);
    }

    private double lastGameSecondsCheckedForTarget = 0;
    private double checkingTargetCooldown = (double) (GameState.getInstance().getDELAY() * 3) / 1000; //every 3 gameticks
    public void activateObject() {
        this.currentHitpoints -= hitpointsLostPerTick;
        this.setAllowedToMove(false);
        if(target == null && GameState.getInstance().getGameSeconds() >= lastGameSecondsCheckedForTarget + checkingTargetCooldown){
            target = EnemyManager.getInstance().getClosestEnemyTargetWithinDistance(this.getCenterXCoordinate(), this.getCenterYCoordinate(), attackRange);
            lastGameSecondsCheckedForTarget = GameState.getInstance().getGameSeconds();
        }

        if(this.currentHitpoints <= this.maxHitPoints){
            showHealthBar = true;
        }

        if(target != null){
            if(isTooFarAway() || isTargetDeadOrInvisible()){
                clearTarget();
                this.setAllowedVisualsToRotate(true); //Allow for rotation towards destination again
                this.rotateObjectTowardsDestination(true);
                this.setAllowedVisualsToRotate(false);
            } else {
                this.setAllowedVisualsToRotate(true);
                this.rotateGameObjectTowards(target.getCenterXCoordinate(), target.getCenterYCoordinate(), true);
                this.setAllowedVisualsToRotate(false);
                updateTargetMarker();
            }
        }
    }

    //The enemy this drone has locked on to, or null. CaptainPrimaryGun fires a missile at it every time the player fires.
    public GameObject getTarget() {
        if (target == null || isTooFarAway() || isTargetDeadOrInvisible()) {
            return null;
        }
        return target;
    }

    private boolean isTargetDeadOrInvisible(){
        return target != null && (!target.isVisible() || target.getCurrentHitpoints() <= 0);
    }


    private boolean isTooFarAway() {
        Rectangle targetBounds = target.getBounds(); // Get target's bounding box
        double distance = ProtossUtils.getDistanceToRectangle(this.getCenterXCoordinate(), this.getCenterYCoordinate(), targetBounds);

        return distance > attackRange;
    }

    private void updateTargetMarker() {
        if (targetMarker == null) {
            SpriteConfiguration markerSpriteConfiguration = new SpriteConfiguration();
            markerSpriteConfiguration.setxCoordinate(target.getCenterXCoordinate());
            markerSpriteConfiguration.setyCoordinate(target.getCenterYCoordinate());
            markerSpriteConfiguration.setScale(1);
            markerSpriteConfiguration.setImageType(ImageEnums.LockedOn);
            targetMarker = new SpriteAnimation(new SpriteAnimationConfiguration(markerSpriteConfiguration, 2, true));
            AnimationManager.getInstance().addUpperAnimation(targetMarker);
        }
        targetMarker.setCenterCoordinates(target.getCenterXCoordinate(), target.getCenterYCoordinate());
    }

    private void clearTarget() {
        target = null;
        if (targetMarker != null) {
            targetMarker.setVisible(false);
            targetMarker = null;
        }
    }

    @Override
    public void setVisible(boolean visible) {
        super.setVisible(visible);
        if (!visible) {
            clearTarget(); //Remove the target marker when the drone dies or the level resets
        }
    }

    public void triggerOnDeathActions() {
        super.triggerOnDeathActions();
    }
}
