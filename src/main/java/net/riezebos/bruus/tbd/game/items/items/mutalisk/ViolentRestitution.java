package net.riezebos.bruus.tbd.game.items.items.mutalisk;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.specialAttacks.VileEruption;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerClass;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.secondary.MutaliskSecondaryGun;
import net.riezebos.bruus.tbd.game.items.Item;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.enums.ItemApplicationEnum;
import net.riezebos.bruus.tbd.game.items.items.GlassCannon;

import java.util.*;

public class ViolentRestitution extends Item {

    public static float healPerKill = 3;
    public static float cooldownReduction = 0.5f;

    //The cast (game second the Vile Eruption was released) that last reduced the cooldown, per player, so it procs only once per cast
    private Map<SpaceShip, Double> lastProccedCast = new HashMap<>();
    private Set<GameObject> rolledKills = Collections.newSetFromMap(new WeakHashMap<>());

    public ViolentRestitution() {
        super(ItemEnums.ViolentRestitution, 1, ItemApplicationEnum.AfterCollision, PlayerClass.Mutalisk);
    }

    @Override
    public void applyEffectToObject (GameObject applier, GameObject target) {
        if (!(applier instanceof VileEruption) || target.getCurrentHitpoints() > 0 || rolledKills.contains(target)) {
            return;
        }

        if (!(applier.getOwnerOrCreator() instanceof SpaceShip spaceShip)) {
            return;
        }

        spaceShip.heal(healPerKill * quantity * GlassCannon.getGlassCannonModifier(), true);
        rolledKills.add(target);
        if (spaceShip.getCurrentHitpoints() >= spaceShip.getMaxHitPoints() && spaceShip.getSecondaryGun() instanceof MutaliskSecondaryGun secondaryGun) {
            double castTime = secondaryGun.getLastSecondsSpecialAttackUsed();
            Double lastCast = lastProccedCast.get(spaceShip);
            if (lastCast == null || lastCast != castTime) {
                lastProccedCast.put(spaceShip, castTime);
                secondaryGun.reduceCurrentCooldown(spaceShip, cooldownReduction);
            }
        }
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
