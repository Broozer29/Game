package net.riezebos.bruus.tbd.game.items.items;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.friendlies.FriendlyCreator;
import net.riezebos.bruus.tbd.game.gameobjects.friendlies.FriendlyManager;
import net.riezebos.bruus.tbd.game.gameobjects.friendlies.PlaceholderDrone;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerClass;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.items.Item;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.PlayerInventory;
import net.riezebos.bruus.tbd.game.items.enums.ItemApplicationEnum;
import net.riezebos.bruus.tbd.game.movement.Point;

public class Placeholder extends Item {

    public static int maxStations = 4; //per player
    public static float droneLifetimeSeconds = 12.5f;

    public Placeholder() {
        super(ItemEnums.Placeholder, 1, ItemApplicationEnum.CustomActivation, PlayerClass.Captain); //drones are characteristic of the captain class, not the firefighter or carrier
    }

    public void increaseQuantityOfItem(int amount) {
        this.quantity += amount;
    }

    @Override
    public void applyEffectToObject(GameObject gameObject) {
    }

    //Called every time Electroshred is fired. Only places a drone if the player has capacity left, Electroshred itself is never blocked.
    public void deployDrone(SpaceShip owner) {
        long ownedDrones = FriendlyManager.getInstance().getFriendlyStations().stream()
                .filter(station -> station.isVisible() && station.getOwnerOrCreator() == owner)
                .count();
        if (ownedDrones >= maxStations) {
            return;
        }

        PlaceholderDrone drone = FriendlyCreator.createFriendlyStation(owner, new Point(owner.getCenterXCoordinate(), owner.getCenterYCoordinate()));
        FriendlyManager.getInstance().addFriendlyStation(drone);
    }


    @Override
    public boolean isAvailable() {
        if (!this.itemEnum.isEnabled()) {
            return false;
        }


        if(PlayerInventory.getInstance().getItemFromInventoryIfExists(this.itemEnum) != null){
            return false;
        }

        return isAllowedForCurrentClass();
    }
}