package net.riezebos.bruus.tbd.game.items.items.mutalisk;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerClass;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerStats;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.items.Item;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.effects.EffectIdentifiers;
import net.riezebos.bruus.tbd.game.items.effects.EffectInterface;
import net.riezebos.bruus.tbd.game.items.effects.effectimplementations.DamageReductionEffect;
import net.riezebos.bruus.tbd.game.items.enums.ItemApplicationEnum;

public class VileEruptionDamageReduction extends Item {

    public static float damageReductionPercentage = 0.2f; //25% this should not have lineair scaling but diminishing returns, meaning 100% should NEVER be reached

    public VileEruptionDamageReduction() {
        super(ItemEnums.VileEruptionDamageReduction, 1, ItemApplicationEnum.CustomActivation);
    }

    public void increaseQuantityOfItem(int amount) {
        this.quantity += amount;
    }

    @Override
    public void applyEffectToObject(GameObject target) {
        if (target instanceof SpaceShip spaceShip) {
            spaceShip.addEffect(createDamageReductionEffect());
        }
    }

    private EffectInterface createDamageReductionEffect() {
        DamageReductionEffect damageReductionEffect = new DamageReductionEffect(EffectIdentifiers.VileEruptionDamageReduction, 10000, getDamageReductionRatio(), null);
        return damageReductionEffect;
    }

    //Every stack reduces the REMAINING damage by damageReductionPercentage
    public float getDamageReductionRatio() {
        return 1 - (float) Math.pow(1 - damageReductionPercentage, quantity);
    }

    @Override
    public boolean isAvailable() {
        if (!this.itemEnum.isEnabled()) {
            return false;
        }

        return PlayerStats.getInstance().getPlayerClass().equals(PlayerClass.Mutalisk);
    }
}
