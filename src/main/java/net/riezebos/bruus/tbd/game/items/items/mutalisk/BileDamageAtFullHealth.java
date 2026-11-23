package net.riezebos.bruus.tbd.game.items.items.mutalisk;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.missiletypes.MutaliskBile;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerClass;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerStats;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.items.Item;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.enums.ItemApplicationEnum;

public class BileDamageAtFullHealth extends Item {

    public static float bonusDamagePerStack = 2.5f;

    // Bile bits take their damage from the SpaceShip (MutaliskBile.createBileBit), not from the Bile, so this bonus only buffs Bile itself
    public BileDamageAtFullHealth() {
        super(ItemEnums.BileDamageAtFullHealth, 1, ItemApplicationEnum.BeforeCollision);
    }

    @Override
    public void modifyAttackingObject (GameObject applier, GameObject target){
        if (!(applier instanceof MutaliskBile bile) || bile.isBileBit() || !(bile.getOwnerOrCreator() instanceof SpaceShip spaceShip)) {
            return;
        }

        // Bile can overlap several enemies in the same frame, it turns invisible after its first hit so the bonus is only applied once
        if (!bile.isVisible()) {
            return;
        }

        if (spaceShip.getCurrentHitpoints() >= spaceShip.getMaxHitPoints()) {
            bile.modifyBonusDamageMultiplier(bonusDamagePerStack * quantity);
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
