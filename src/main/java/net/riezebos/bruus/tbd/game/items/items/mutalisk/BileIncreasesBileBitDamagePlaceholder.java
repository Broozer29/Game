package net.riezebos.bruus.tbd.game.items.items.mutalisk;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerClass;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerStats;
import net.riezebos.bruus.tbd.game.items.Item;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.effects.EffectIdentifiers;
import net.riezebos.bruus.tbd.game.items.effects.EffectInterface;
import net.riezebos.bruus.tbd.game.items.effects.effectimplementations.DamageTakenModifierEffect;
import net.riezebos.bruus.tbd.game.items.enums.ItemApplicationEnum;

public class BileIncreasesBileBitDamagePlaceholder extends Item {
    public static float damageModifier = 0.25f;
    public static float duration = 3;

    public BileIncreasesBileBitDamagePlaceholder() {
        super(ItemEnums.BileIncreasesBileBitDamagePlaceholder, 1, ItemApplicationEnum.CustomActivation);
    }

    @Override
    public void applyEffectToObject (GameObject gameObject) {
        gameObject.addEffect(createEffect());
    }

    private EffectInterface createEffect(){
        return new DamageTakenModifierEffect(EffectIdentifiers.BileIncreasesBileBitDamageModifier, duration, 1 + damageModifier * quantity, null);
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

        return PlayerStats.getInstance().getPlayerClass().equals(PlayerClass.Mutalisk);
    }
}
