package net.riezebos.bruus.tbd.game.items.items.carrier;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerClass;
import net.riezebos.bruus.tbd.game.items.Item;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.PlayerInventory;
import net.riezebos.bruus.tbd.game.items.enums.ItemApplicationEnum;

public class ArbiterDamage extends Item {

    public static float damageIncreaseMultiplier = 2f;

    public ArbiterDamage() {
        super(ItemEnums.ArbiterDamage, 1, ItemApplicationEnum.UponAcquiring, PlayerClass.Carrier);
    }

    @Override
    public void applyEffectToObject (GameObject gameObject) {
        //doesnt do anything, arbiter handles it
    }

    public void increaseQuantityOfItem(int amount) {
        this.quantity += amount;
    }

    @Override
    public boolean isAvailable(){
        if(!this.itemEnum.isEnabled()){
            return false;
        }
        if(!isAllowedForCurrentClass() || PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.ArbiterDamage) != null){
            return false;
        }

        return true;
    }
}
