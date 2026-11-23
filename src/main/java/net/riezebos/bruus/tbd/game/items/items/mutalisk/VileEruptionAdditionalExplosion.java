package net.riezebos.bruus.tbd.game.items.items.mutalisk;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerClass;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerStats;
import net.riezebos.bruus.tbd.game.items.Item;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.enums.ItemApplicationEnum;

public class VileEruptionAdditionalExplosion extends Item {

    public static int additionalExplosionPerStack = 1;
    public static float damageModifier = 0.5f;

    public VileEruptionAdditionalExplosion() {
        super(ItemEnums.VileEruptionAdditionalExplosion, 1, ItemApplicationEnum.CustomActivation);
    }

    @Override
    public void applyEffectToObject(GameObject applier, GameObject target) {
        //not handled here
    }

    public int getBonusExplosionAmount(){
        return additionalExplosionPerStack * quantity;
    }

    public float getBonusExplosionDamageModifier(){
        return damageModifier;
    }


    @Override
    public boolean isAvailable() {
        if (!this.itemEnum.isEnabled()) {
            return false;
        }

        return PlayerStats.getInstance().getPlayerClass().equals(PlayerClass.Mutalisk);
    }
}
