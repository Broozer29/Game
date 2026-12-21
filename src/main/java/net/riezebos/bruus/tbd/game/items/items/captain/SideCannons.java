package net.riezebos.bruus.tbd.game.items.items.captain;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerClass;
import net.riezebos.bruus.tbd.game.items.Item;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.PlayerInventory;
import net.riezebos.bruus.tbd.game.items.enums.ItemApplicationEnum;

public class SideCannons extends Item {

    public static int additionalMissiles = 2;
    public SideCannons () {
        super(ItemEnums.SideCannons, 1, ItemApplicationEnum.CustomActivation, PlayerClass.Captain);
    }

    @Override
    public void applyEffectToObject (GameObject gameObject) {
    }

    @Override
    public boolean isAvailable () {
        if (!this.itemEnum.isEnabled()) {
            return false;
        }

        return isAllowedForCurrentClass() && PlayerInventory.getInstance().getItemFromInventoryIfExists(this.itemEnum) == null;
    }
}
