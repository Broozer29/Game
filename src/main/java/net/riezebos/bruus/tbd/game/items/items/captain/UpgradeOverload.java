package net.riezebos.bruus.tbd.game.items.items.captain;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.friendlies.drones.Drone;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerClass;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerStats;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.items.Item;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.PlayerInventory;
import net.riezebos.bruus.tbd.game.items.enums.ItemApplicationEnum;

import java.util.Random;

//When a drone strikes a target it may fire a Plasma Shot at it. Every stack also raises all Plasma damage, see PlasmaShot.getPlasmaDamageBonus()
public class UpgradeOverload extends Item {
    public static float procChance = 0.1f;
    public static float plasmaDamageIncrease = 0; //Plasma dmg increase per stack disabled for now (0)
    private Random rand;

    public UpgradeOverload() {
        super(ItemEnums.UpgradeOverload, 1, ItemApplicationEnum.AfterCollision, PlayerClass.Captain);
        rand = new Random();
    }

    @Override
    public void applyEffectToObject (GameObject origin, GameObject target) {
        if (origin == null || target == null) {
            return; //we cant activate this if the origin or target does not exist
        }

        if (!(origin.getOwnerOrCreator() instanceof Drone drone)) {
            return; //Only attacks made by a drone can proc this item
        }

        //new rework, commented to disable it's old functionality
//        if (rand.nextFloat() < (origin.getOwnerOrCreator() instanceof PlaceholderDrone ? (procChance * quantity) * 2 : (procChance * quantity))) {
//            PlasmaShot.createPlasmaShot(drone, target, getDroneBaseDamage(drone));
//        }
    }

    //The damage of a drone's own attack, the same base the RocketLauncher's rockets use
    private float getDroneBaseDamage (Drone drone) {
        float damage = PlayerStats.getInstance().getBaseDroneDamage();
        if (drone.getOwnerOrCreator() instanceof SpaceShip spaceShip) {
            damage *= spaceShip.getDroneDamageModifier();
        }
        return damage;
    }

    public void increaseQuantityOfItem (int amount) {
        this.quantity += amount;
    }

    @Override
    public boolean isAvailable(){
        if(!this.itemEnum.isEnabled()){
            return false;
        }

        if(PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.GuardianDrone) == null){
            return false;
        }

        if(this.quantity * procChance >= 1.0f){
            return false; //already has a 100% proc chance
        }

        return isAllowedForCurrentClass();
    }

}
