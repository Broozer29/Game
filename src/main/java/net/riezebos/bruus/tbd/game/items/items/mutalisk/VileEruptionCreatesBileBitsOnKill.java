package net.riezebos.bruus.tbd.game.items.items.mutalisk;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.MissileManager;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.missiletypes.MutaliskBileBit;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.specialAttacks.VileEruption;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerClass;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerManager;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerStats;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.items.Item;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.enums.ItemApplicationEnum;
import net.riezebos.bruus.tbd.game.movement.Point;

public class VileEruptionCreatesBileBitsOnKill extends Item {

    public static int bileBitsCreatedOnKill = 10;

    public VileEruptionCreatesBileBitsOnKill() {
        super(ItemEnums.VileInfestation, 1, ItemApplicationEnum.AfterCollision);
    }

    public void increaseQuantityOfItem(int amount) {
        this.quantity += amount;
    }

    @Override
    public void applyEffectToObject(GameObject applier, GameObject target) {
        //No visibility check: takeDamage hides the target the moment it dies, before the after-collision items run
        if(applier instanceof VileEruption vileEruption && target.getCurrentHitpoints() <= 0){
            for(int i = 0; i < bileBitsCreatedOnKill * quantity; i++){
                SpaceShip spaceShip = PlayerManager.getInstance().getRandomSpaceShip(); //any spaceship will do since the stats are shared
                // The player stays the owner, but the bile bits spawn from the killed target
                MissileManager.getInstance().addExistingMissile(MutaliskBileBit.createBileBit(vileEruption.getOwnerOrCreator(),
                        new Point(target.getCenterXCoordinate(), target.getCenterYCoordinate()),
                        Math.round(MutaliskBileBit.minDistanceRange * spaceShip.getBileBitTravelRangeModifier()),
                        Math.round(MutaliskBileBit.maxDistanceRange * spaceShip.getBileBitTravelRangeModifier()),
                        MutaliskBileBit.baseMovementSpeed * spaceShip.getBileBitSpeedModifier()));
            }
        }
    }


    @Override
    public boolean isAvailable() {
        if (!this.itemEnum.isEnabled()) {
            return false;
        }

        return PlayerStats.getInstance().getPlayerClass().equals(PlayerClass.Mutalisk);
    }
}
