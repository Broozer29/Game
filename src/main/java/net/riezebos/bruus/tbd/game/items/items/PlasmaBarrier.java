package net.riezebos.bruus.tbd.game.items.items;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.missiletypes.PlasmaShot;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerClass;
import net.riezebos.bruus.tbd.game.items.Item;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.enums.ItemApplicationEnum;

public class PlasmaBarrier extends Item {
    public static float hitPointRequirement = 0.01f;
    public static float stormDamageMultiplier = 0f; // set to 0 since the plasmaDamageIncrease is added on top of it, so 1 stack deals 400% dmg
    public static float plasmaDamageIncrease = 4f; //All Plasma damage per stack, see PlasmaShot.getPlasmaDamageBonus()

    public PlasmaBarrier() {
        super(ItemEnums.PlasmaBarrier, 1, ItemApplicationEnum.CustomActivation, PlayerClass.Captain, PlayerClass.Carrier);
    }


    //What the storm deals per second at full shields, as a multiple of the base damage: its base (100%) plus the Plasma damage bonus
    public static float getStormDamageMultiplier() {
        return stormDamageMultiplier + PlasmaShot.getPlasmaDamageBonus();
    }

    @Override
    public void increaseQuantityOfItem(int amount) {
        removeEffect();
        this.quantity += amount;
        applyEffectToObject(null);
    }

    @Override
    public void applyEffectToObject(GameObject gameObject) {
//        if (gameObject != null) {
//            OutOfCombatDamageBonus damageBonusEffect = new OutOfCombatDamageBonus(damageBonus * quantity, EffectIdentifiers.CalmInChaosDamageBonusModifier, cooldown);
//            gameObject.addEffect(damageBonusEffect);
//        }
    }

    private void removeEffect() {
        //not needed as the spaceship will be deleted and recreated
    }


    @Override
    public boolean isAvailable() {
        if (!this.itemEnum.isEnabled()) {
            return false;
        }

        if (!isAllowedForCurrentClass()) {
            return false;
        }

        return true;
    }
}
