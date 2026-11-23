package net.riezebos.bruus.tbd.game.items.items.mutalisk;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.MissileManager;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.missiletypes.MutaliskBile;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.specialAttacks.VileEruption;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerClass;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerStats;
import net.riezebos.bruus.tbd.game.items.Item;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.PlayerInventory;
import net.riezebos.bruus.tbd.game.items.enums.ItemApplicationEnum;
import net.riezebos.bruus.tbd.game.movement.Point;

public class VileEruptionCreatesBileBitsOnKill extends Item {

    public static int bileBitsCreatedOnKill = 10;

    public VileEruptionCreatesBileBitsOnKill() {
        super(ItemEnums.VileEruptionCreatesBileBitsOnKill, 1, ItemApplicationEnum.AfterCollision);
    }

    public void increaseQuantityOfItem(int amount) {
        this.quantity += amount;
    }

    @Override
    public void applyEffectToObject(GameObject applier, GameObject target) {
        if(applier instanceof VileEruption vileEruption && target.getCurrentHitpoints() <= 0 && target.isVisible()){
            for(int i = 0; i < bileBitsCreatedOnKill * quantity; i++){
                // The player stays the owner, but the bile bits spawn from the killed target
                MissileManager.getInstance().addExistingMissile(MutaliskBile.createBileBit(vileEruption.getOwnerOrCreator(),
                        new Point(target.getCenterXCoordinate(), target.getCenterYCoordinate()),
                        MutaliskBile.minDistanceRange, MutaliskBile.maxDistanceRange, MutaliskBile.baseMovementSpeed));
            }
        }
    }


    @Override
    public boolean isAvailable() {
        if (!this.itemEnum.isEnabled()) {
            return false;
        }

        if(PlayerInventory.getInstance().getItemFromInventoryIfExists(this.itemEnum) != null){
            return false;
        }

        return PlayerStats.getInstance().getPlayerClass().equals(PlayerClass.Mutalisk);
    }
}
