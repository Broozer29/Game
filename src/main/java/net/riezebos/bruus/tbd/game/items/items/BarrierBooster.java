package net.riezebos.bruus.tbd.game.items.items;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerClass;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.items.Item;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.enums.ItemApplicationEnum;

public class BarrierBooster extends Item {
    public static float shieldHitpointsModifier = 0.1f;
    public static float shieldRegenModifier = 0.25f;

    public BarrierBooster() {
        super(ItemEnums.BarrierBooster, 1, ItemApplicationEnum.ApplyOnSpaceShipCreation, PlayerClass.Captain, PlayerClass.FireFighter, PlayerClass.Carrier);
    }

    @Override
    public void applyEffectToObject(GameObject gameObject) {
        if (gameObject instanceof SpaceShip spaceShip) {
            spaceShip.setMaxShieldPoints(spaceShip.getMaxShieldPoints() * (1 + shieldHitpointsModifier * quantity * GlassCannon.getGlassCannonModifier()));
            spaceShip.modifyShieldRegenModifier(shieldRegenModifier * quantity);
        }
    }

    public void increaseQuantityOfItem(int amount) {
        this.quantity += amount;
        applyEffectToObject(null);
    }

    @Override
    public boolean isAvailable() {
        if (!this.itemEnum.isEnabled()) {
            return false;
        }

        if (!isAllowedForCurrentClass()) {
            return false;
        }
        return true;
    }
}
