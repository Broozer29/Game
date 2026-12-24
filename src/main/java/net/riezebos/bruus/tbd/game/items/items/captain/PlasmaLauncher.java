package net.riezebos.bruus.tbd.game.items.items.captain;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.missiletypes.PlasmaShot;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerClass;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerStats;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.items.Item;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.enums.ItemApplicationEnum;

import java.util.Random;

public class PlasmaLauncher extends Item {

    public static float procChance = 0.1f;
    public static float damageMultiplier = 1f; //Base damage of a Plasma Shot, see PlasmaShot.getDamageMultiplier()
    public static float plasmaDamageIncrease = 2.5f; //All Plasma damage per stack, see PlasmaShot.getPlasmaDamageBonus()
    private Random rand;

    public PlasmaLauncher() {
        super(ItemEnums.PlasmaLauncher, 1, ItemApplicationEnum.AfterCollision, PlayerClass.Captain);
        rand = new Random();
    }

    public void increaseQuantityOfItem(int amount) {
        this.quantity += amount;
    }

    @Override
    public void applyEffectToObject(GameObject origin, GameObject gameObject) {
        if(origin == null || gameObject == null){
            return; //we cant activate this if the origin or target does not exist
        }

        if(!(origin.getOwnerOrCreator() instanceof SpaceShip)){
            return; //if the owner is not explicitly the spaceship (player) do not activate, only direct attacks/effects should be able to proc this item
        }

        float chance = rand.nextFloat(0.0f, 1.01f); // Generates a float between 0.0 (inclusive) and 1.0 (exclusive)
        if (chance <= procChance) {
            PlasmaShot.createPlasmaShot(origin.getOwnerOrCreator(), gameObject, PlayerStats.getInstance().getBaseDamage());
        }
    }

    @Override
    public boolean isAvailable() {
        if (!this.itemEnum.isEnabled()) {
            return false;
        }
        return isAllowedForCurrentClass();
    }
}
