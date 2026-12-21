package net.riezebos.bruus.tbd.game.items.items.captain;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerClass;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerStats;
import net.riezebos.bruus.tbd.game.items.Item;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.PlayerInventory;
import net.riezebos.bruus.tbd.game.items.enums.ItemApplicationEnum;

public class ModuleCommand extends Item {

    public static int maxDronesCapacity = 12;
    public ModuleCommand () {
        super(ItemEnums.ModuleSynergize, 1, ItemApplicationEnum.UponAcquiring, PlayerClass.Captain);
    }

    @Override
    public void applyEffectToObject (GameObject gameObject) {
        PlayerStats.getInstance().setMaximumAmountOfDrones(maxDronesCapacity);
    }

    @Override
    public boolean isAvailable () {
        if (!this.itemEnum.isEnabled()) {
            return false;
        }

        return isAllowedForCurrentClass() && PlayerInventory.getInstance().getItemFromInventoryIfExists(this.itemEnum) == null;
    }
}
