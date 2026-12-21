package net.riezebos.bruus.tbd.game.items.items;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.items.Item;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.PlayerInventory;
import net.riezebos.bruus.tbd.game.items.enums.ItemApplicationEnum;
import net.riezebos.bruus.tbd.game.items.enums.ItemCategoryEnums;
import net.riezebos.bruus.tbd.game.items.enums.ItemRarityEnums;

public class GlassCannon extends Item {
    public static float damagePerOffensiveItem = 0.05f;
    public static float glassCannonModifier = 0.5f; //What Defensive items multiply their scaling value with while the player has Glass Cannon

    public GlassCannon(){
        super(ItemEnums.GlassCannon, 1, ItemApplicationEnum.ApplyOnSpaceShipCreation);
    }

    public static float getGlassCannonModifier() {
        return PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.GlassCannon) != null ? glassCannonModifier : 1f;
    }

    public static int getOffensiveItemCount() {
        int count = 0;
        for (Item item : PlayerInventory.getInstance().getItems().values()) {
            if (item.getItemCategory() == ItemCategoryEnums.Offensive) {
                count++;
            }
        }
        return count;
    }

    @Override
    public void applyEffectToObject (GameObject gameObject) {
        if (gameObject instanceof SpaceShip spaceShip) {
            spaceShip.modifyBonusDamageMultiplier(damagePerOffensiveItem * getOffensiveItemCount());
        }
    }

    public void increaseQuantityOfItem(int amount) {
        //its a relic, shouldnt do anything
    }

    @Override
    public boolean isAvailable(){
        if(!this.itemEnum.isEnabled()){
            return false;
        }

        if(this.itemEnum.getItemRarity().equals(ItemRarityEnums.Relic) && PlayerInventory.getInstance().getItemFromInventoryIfExists(this.itemEnum) != null){
            return false;
        }
        return true;
    }
}
