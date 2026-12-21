package net.riezebos.bruus.tbd.game.items;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerClass;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerStats;
import net.riezebos.bruus.tbd.game.items.enums.ItemApplicationEnum;
import net.riezebos.bruus.tbd.game.items.enums.ItemCategoryEnums;
import net.riezebos.bruus.tbd.game.util.collision.CollisionInfo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public abstract class Item implements ItemInterface{

    protected ItemEnums itemEnum;
    protected int quantity;
    protected ItemApplicationEnum applicationMethod;
    protected ArrayList<PlayerClass> allowedClasses; //The classes that can be offered this item

    //An item without allowed classes is available to every class
    public Item(ItemEnums itemEnum, int quantity, ItemApplicationEnum applicationMethod){
        this(itemEnum, quantity, applicationMethod, PlayerClass.values());
    }

    public Item(ItemEnums itemEnum, int quantity, ItemApplicationEnum applicationMethod, PlayerClass... allowedClasses){
        this.itemEnum = itemEnum;
        this.quantity = quantity;
        this.applicationMethod = applicationMethod;
        this.allowedClasses = new ArrayList<>(Arrays.asList(allowedClasses));
    }

    @Override
    public void applyEffectToObject (GameObject gameObject) {
        //Applies an effect to an object. It often implements the effect interface.
    }

    @Override
    public void modifyAttackingObject (GameObject applier, GameObject target){
        //Should be used to modify the applier, depending on certain conditions
    };

    public void applyEffectToObject (GameObject applier, GameObject target) {
        //Applies an effect to an object, with the applier provided for certain conditions
    }

    @Override
    public void applyEffectToObject (GameObject applier, GameObject target, CollisionInfo collisionInfo) {
        //Applies an effect to an object, with the applier provided for certain conditions
    }

    public ItemEnums getItemEnum () {
        return itemEnum;
    }

    public void setItemEnum (ItemEnums itemEnum) {
        this.itemEnum = itemEnum;
    }

    public int getQuantity () {
        return quantity;
    }

    public void increaseQuantityOfItem(int amount) {
        this.quantity += amount;
    }


    public ItemApplicationEnum getApplicationMethod () {
        return applicationMethod;
    }

    public void setApplicationMethod (ItemApplicationEnum applicationMethod) {
        this.applicationMethod = applicationMethod;
    }

    @Override
    public List<PlayerClass> getAllowedClasses () {
        return allowedClasses;
    }

    @Override
    public ItemCategoryEnums getItemCategory () {
        return itemEnum.getItemCategory();
    }

    //Used by isAvailable() of every item that is limited to certain classes
    public boolean isAllowedForCurrentClass () {
        return allowedClasses.contains(PlayerStats.getInstance().getPlayerClass());
    }

    //An item made for one class only, such as Consume for the Mutalisk. Items that all classes but one can use (Shield Stabilizer) don't count
    public boolean isClassSpecific () {
        return allowedClasses.size() == 1;
    }


}
