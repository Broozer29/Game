package net.riezebos.bruus.tbd.game.gameobjects.missiles.missiletypes;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.MissileConfiguration;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.MissileCreator;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.MissileEnums;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.MissileManager;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerStats;
import net.riezebos.bruus.tbd.game.items.Item;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.PlayerInventory;
import net.riezebos.bruus.tbd.game.items.items.PlasmaBarrier;
import net.riezebos.bruus.tbd.game.items.items.captain.PlasmaCoatedBullets;
import net.riezebos.bruus.tbd.game.items.items.captain.PlasmaLauncher;
import net.riezebos.bruus.tbd.game.items.items.captain.UpgradeOverload;
import net.riezebos.bruus.tbd.game.movement.Direction;
import net.riezebos.bruus.tbd.game.movement.MovementConfiguration;
import net.riezebos.bruus.tbd.game.movement.Point;
import net.riezebos.bruus.tbd.game.movement.pathfinders.StraightLinePathFinder;
import net.riezebos.bruus.tbd.visualsandaudio.data.image.ImageEnums;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteAnimationConfiguration;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteConfiguration;

public class PlasmaShot extends GenericMissile {

    public PlasmaShot(SpriteAnimationConfiguration spriteConfiguration, MissileConfiguration missileConfiguration, MovementConfiguration movementConfiguration) {
        super(spriteConfiguration, missileConfiguration, movementConfiguration);
    }

    //All Plasma damage (Plasma Shots, the Plasma Coated Bullets burn and the Plasma Barrier storm) gains this on top of its base damage:
    //every stack of PlasmaLauncher, UpgradeOverload, PlasmaCoatedBullets and PlasmaBarrier adds its plasmaDamageIncrease
    public static float getPlasmaDamageBonus() {
        return PlasmaLauncher.plasmaDamageIncrease * getQuantity(ItemEnums.PlasmaLauncher)
                + UpgradeOverload.plasmaDamageIncrease * getQuantity(ItemEnums.UpgradeOverload)
                + PlasmaCoatedBullets.plasmaDamageIncrease * getQuantity(ItemEnums.PlasmaCoatedBullets)
                + PlasmaBarrier.plasmaDamageIncrease * getQuantity(ItemEnums.PlasmaBarrier);
    }

    //What a Plasma Shot deals as a multiple of the base damage of whoever fires it: its base (100%) plus the Plasma damage bonus
    public static float getDamageMultiplier() {
        return PlasmaLauncher.damageMultiplier + getPlasmaDamageBonus();
    }

    private static int getQuantity(ItemEnums itemEnum) {
        Item item = PlayerInventory.getInstance().getItemFromInventoryIfExists(itemEnum);
        return item != null ? item.getQuantity() : 0;
    }

    //todo baseDamage moet vervangen worden met spaceship.getDamage(), scaling is nu nog niet consistent
    //Fires a Plasma Shot from the origin (the spaceship or a drone) towards the target, dealing baseDamage * getDamageMultiplier()
    public static PlasmaShot createPlasmaShot(GameObject origin, GameObject target, float baseDamage) {
        SpriteConfiguration spriteConfiguration = new SpriteConfiguration();
        spriteConfiguration.setxCoordinate(origin.getXCoordinate());
        spriteConfiguration.setyCoordinate(origin.getYCoordinate());
        spriteConfiguration.setImageEnum(ImageEnums.PlasmaLauncherMissile);
        spriteConfiguration.setScale(0.6f);

        int movementSpeed = 6;
        StraightLinePathFinder pathFinder = new StraightLinePathFinder();
        MovementConfiguration movementConfiguration = MissileCreator.getInstance().createMissileMovementConfig(
                movementSpeed, pathFinder, Direction.RIGHT
        );
        movementConfiguration.initDefaultSettingsForSpecializedPathFinders();

        boolean isFriendly = true;

        if (target != null) {
            movementConfiguration.setDestination(
                    new Point(
                            target.getCenterXCoordinate(),
                            target.getCenterYCoordinate()
                    ));
        }

        MissileConfiguration missileConfiguration = getMissileConfiguration(baseDamage, isFriendly);

        PlasmaShot missile = (PlasmaShot) MissileCreator.getInstance().createMissile(spriteConfiguration, missileConfiguration, movementConfiguration);
        missile.resetMovementPath();
        missile.getAnimation().changeImagetype(ImageEnums.PlasmaLauncherMissile);
        missile.getAnimation().setAnimationScale(0.6f);
        missile.setCenterCoordinates(origin.getXCoordinate() + origin.getWidth(), origin.getCenterYCoordinate());

        if(target != null) {
            missile.getMovementConfiguration().setDestination(
                    new Point(
                            target.getCenterXCoordinate() - (missile.getWidth() / 2),
                            target.getCenterYCoordinate() - (missile.getHeight() / 2)
                    ));
        }

        missile.setPiercesThroughObjects(true);
        missile.setAmountOfPiercesLeft(99999);
        missile.setOwnerOrCreator(origin);
        missile.rotateObjectTowardsDestination(false);
        missile.setAllowedVisualsToRotate(false);
        MissileManager.getInstance().addExistingMissile(missile);
        return missile;
    }

    //Plasma Shots apply no on-hit effects, so they can't trigger the items that fire them
    private static MissileConfiguration getMissileConfiguration(float baseDamage, boolean isFriendly) {
        ImageEnums impactType = PlayerStats.getInstance().getPlayerMissileImpactImage();
        float damage = baseDamage * getDamageMultiplier();

        return MissileCreator.getInstance().createMissileConfiguration(MissileEnums.PlasmaShot,
                damage, impactType, isFriendly,
                false, false, true);
    }
}
