package net.riezebos.bruus.tbd.game.gameobjects.friendlies.drones.droneTypes;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.EnemyManager;
import net.riezebos.bruus.tbd.game.gameobjects.friendlies.FriendlyObjectConfiguration;
import net.riezebos.bruus.tbd.game.gameobjects.friendlies.drones.Drone;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.*;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.missiletypes.PlasmaShot;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerStats;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.gamestate.GameState;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.PlayerInventory;
import net.riezebos.bruus.tbd.game.items.items.captain.UpgradeOverload;
import net.riezebos.bruus.tbd.game.movement.Direction;
import net.riezebos.bruus.tbd.game.movement.MovementConfiguration;
import net.riezebos.bruus.tbd.game.movement.Point;
import net.riezebos.bruus.tbd.game.movement.pathfinders.PathFinder;
import net.riezebos.bruus.tbd.game.movement.pathfinders.StraightLinePathFinder;
import net.riezebos.bruus.tbd.visualsandaudio.data.image.ImageEnums;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteAnimationConfiguration;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteConfiguration;

public class MissileDrone extends Drone {

    public MissileDrone(SpriteAnimationConfiguration spriteAnimationConfiguration, FriendlyObjectConfiguration droneConfiguration, MovementConfiguration movementConfiguration) {
        super(spriteAnimationConfiguration, droneConfiguration, movementConfiguration);
    }

    @Override
    public void activateObject() {
        PlayerInventory playerInventory = PlayerInventory.getInstance();
        if (playerInventory.getItemFromInventoryIfExists(ItemEnums.ModuleSynergize) != null) {
            return;
        }

        double currentTime = GameState.getInstance().getGameSeconds();
        if (currentTime >= lastAttackTime + this.getAttackSpeed()) {
            fireAction();
            lastAttackTime = currentTime;
        }
    }

    @Override
    public void fireAction() {
        GameObject target = allowedToAimAtTarget() ? getClosestEnemyToOwner() : null;
        fireAtTarget(target, 7.5f);
    }

    //Used for FocusFire item specifically, as we need a specific target
    @Override
    public void fireAction(GameObject target) {
        fireAtTarget(target, 10f); //10 instead of 7.5 to help with accuracy for the FocusFire item
    }

    //Shared by both fireAction entry points. A null target fires the missile straight ahead
    private void fireAtTarget(GameObject target, float movementSpeed) {
        UpgradeOverload overload = (UpgradeOverload) PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.UpgradeOverload);
        if (overload != null && Math.random() < UpgradeOverload.procChance * overload.getQuantity()) {
            PlasmaShot.createPlasmaShot(this, target, getDroneDamage());
            return; //don't fire a regular missile as we fired a plasma shot
        }

        fireLaserbeam(target, movementSpeed);
    }

    private void fireLaserbeam(GameObject target, float movementSpeed) {
        MissileEnums missileType = MissileEnums.PlayerLaserbeam;
        SpriteConfiguration missileSpriteConfiguration = new SpriteConfiguration();
        missileSpriteConfiguration.setxCoordinate(this.getCenterXCoordinate());
        missileSpriteConfiguration.setyCoordinate(this.getCenterYCoordinate());
        missileSpriteConfiguration.setImageType(missileType.getImageType());
        missileSpriteConfiguration.setScale(1f);

        Direction rotation = Direction.RIGHT;
        PathFinder pathFinder = selectPathFinder();

        MovementConfiguration movementConfiguration = MissileCreator.getInstance().createMissileMovementConfig(
                movementSpeed, pathFinder, rotation
        );
        movementConfiguration.initDefaultSettingsForSpecializedPathFinders();

        boolean isFriendly = true;

        MissileConfiguration missileConfiguration = MissileCreator.getInstance().createMissileConfiguration(missileType,
                getDroneDamage(), ImageEnums.Impact_Explosion_One, isFriendly,
                false, true, false);

        Missile missile = MissileCreator.getInstance().createMissile(missileSpriteConfiguration, missileConfiguration, movementConfiguration);

        missile.setOwnerOrCreator(this);
        missile.setObjectType("Drone Missile");

        missile.resetMovementPath();
        if (target != null) {
            Point point = new Point(target.getCenterXCoordinate(), target.getCenterYCoordinate());
            point.setX(point.getX() - missile.getWidth() / 2);
            point.setY(point.getY() - missile.getHeight() / 2);
            movementConfiguration.setDestination(point);
        }
        missile.setCenterCoordinates(this.getAnimation().getCenterXCoordinate(), this.getAnimation().getCenterYCoordinate());

        missile.rotateObjectTowardsDestination(true);
        missile.setAllowedVisualsToRotate(false); //Prevent it from being rotated again by the SpriteMover

        MissileManager.getInstance().addExistingMissile(missile);
    }

    private float getDroneDamage() {
        float damage = PlayerStats.getInstance().getBaseDroneDamage();
        if (this.ownerOrCreator instanceof SpaceShip spaceShip) {
            damage *= spaceShip.getDroneDamageModifier();
        }
        return damage;
    }

    private GameObject getClosestEnemyToOwner() {
        GameObject spaceship = this.ownerOrCreator;
        return EnemyManager.getInstance().getClosestEnemy(spaceship.getCenterXCoordinate(), spaceship.getCenterYCoordinate());
    }

    private boolean allowedToAimAtTarget() {
        return PlayerInventory.getInstance().getItems().containsKey(ItemEnums.ModuleAccuracy);
    }


    private PathFinder selectPathFinder() {
        return new StraightLinePathFinder();
    }

}
