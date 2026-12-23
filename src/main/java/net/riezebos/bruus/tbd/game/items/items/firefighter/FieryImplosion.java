package net.riezebos.bruus.tbd.game.items.items.firefighter;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerClass;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerManager;
import net.riezebos.bruus.tbd.game.items.Item;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.PlayerInventory;
import net.riezebos.bruus.tbd.game.items.enums.ItemApplicationEnum;

public class FieryImplosion  extends Item {

    public FieryImplosion() {
        super(ItemEnums.FieryImplosion, 1, ItemApplicationEnum.CustomActivation, PlayerClass.FireFighter);
    }

    @Override
    public void applyEffectToObject(GameObject gameObject) {
        //handled in the FireShield class
    }

    @Override
    public void increaseQuantityOfItem(int amount) {
        this.quantity += amount;
        applyEffectToObject(null);
    }

    @Override
    public boolean isAvailable() {
        if (!this.itemEnum.isEnabled()) {
            return false;
        }

        if(PlayerManager.getInstance().getPlayerCount() > 1){
            return false;
        }
        return (isAllowedForCurrentClass() && PlayerInventory.getInstance().getItemFromInventoryIfExists(this.getItemEnum()) == null);
    }
}
