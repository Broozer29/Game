package net.riezebos.bruus.tbd.game.items.items.mutalisk;


import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerClass;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.items.Item;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.effects.effectimplementations.AdaptiveChitinEffect;
import net.riezebos.bruus.tbd.game.items.enums.ItemApplicationEnum;
import net.riezebos.bruus.tbd.game.items.items.GlassCannon;

public class AdaptiveChitin extends Item {

    public static float damageReductionPercentage = 0.1f; //diminishing returns like VileEruptionDamageReduction, so 100% is never reached
    public static float movementSpeedBonus = 0.15f;

    public AdaptiveChitin() {
        super(ItemEnums.AdaptiveChitin, 1, ItemApplicationEnum.ApplyOnSpaceShipCreation, PlayerClass.Mutalisk);
    }

    @Override
    public void applyEffectToObject (GameObject gameObject) {
        //The effect checks every tick whether the player is charging Vile Eruption and moving or standing still
        if (gameObject instanceof SpaceShip spaceShip) {
            spaceShip.addEffect(new AdaptiveChitinEffect(this));
        }
    }

    //Every stack reduces the REMAINING damage by damageReductionPercentage
    public float getDamageReductionRatio() {
        return 1 - (float) Math.pow(1 - (damageReductionPercentage * GlassCannon.getGlassCannonModifier()), quantity);
    }

    public float getMovementSpeedBonus() {
        return (movementSpeedBonus * GlassCannon.getGlassCannonModifier()) * quantity;
    }

    @Override
    public void increaseQuantityOfItem(int amount) {
        this.quantity += amount;
    }


    @Override
    public boolean isAvailable(){
        if(!this.itemEnum.isEnabled()){
            return false;
        }

        return isAllowedForCurrentClass();
    }
}
