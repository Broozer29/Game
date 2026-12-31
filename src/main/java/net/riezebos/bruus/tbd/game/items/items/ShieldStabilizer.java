package net.riezebos.bruus.tbd.game.items.items;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerClass;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.items.Item;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.PlayerInventory;
import net.riezebos.bruus.tbd.game.items.enums.ItemApplicationEnum;

public class ShieldStabilizer extends Item {
    public static float shieldRegenMultiplier = 0.75f;
    public ShieldStabilizer () {
        super(ItemEnums.ShieldStabilizer, 1, ItemApplicationEnum.ApplyOnSpaceShipCreation, PlayerClass.Captain, PlayerClass.FireFighter, PlayerClass.Carrier);
    }

    @Override
    public void applyEffectToObject (GameObject gameObject) {
        if(gameObject instanceof SpaceShip spaceShip) {
            spaceShip.setContinueShieldRegenThroughDamage(true);
//            if(GlassCannon.getGlassCannonModifier() < 0.9999){
//                spaceShip.modifyShieldRegenModifier(-0.875f); //todo sloppy fix, if shieldRegenMultiplier ever changes, the diff between 1.0 and the actual multiplier is not properly halved
//            } else {
                spaceShip.modifyShieldRegenModifier(-shieldRegenMultiplier);
//            }

        }
    }

    @Override
    public boolean isAvailable () {
        if (!this.itemEnum.isEnabled()) {
            return false;
        }

        if (!isAllowedForCurrentClass()) {
            return false;
        }

        return PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.ShieldStabilizer) == null;
    }
}
