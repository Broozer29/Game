package net.riezebos.bruus.tbd.game.items.items;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.enemytypes.pirates.AlienBomb;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerClass;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerStats;
import net.riezebos.bruus.tbd.game.items.Item;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.effects.DormentExplosionActivationMethods;
import net.riezebos.bruus.tbd.game.items.effects.EffectActivationTypes;
import net.riezebos.bruus.tbd.game.items.effects.EffectIdentifiers;
import net.riezebos.bruus.tbd.game.items.effects.EffectInterface;
import net.riezebos.bruus.tbd.game.items.effects.effectimplementations.DormentExplosion;
import net.riezebos.bruus.tbd.game.items.enums.ItemApplicationEnum;
import net.riezebos.bruus.tbd.visualsandaudio.data.audio.enums.AudioEnums;
import net.riezebos.bruus.tbd.visualsandaudio.data.image.ImageEnums;

public class CannisterOfGasoline extends Item {

    public static float igniteDamageBonus = 0.3f;

    public CannisterOfGasoline() {
        super(ItemEnums.CannisterOfGasoline, 1, ItemApplicationEnum.BeforeCollision, PlayerClass.FireFighter); //Before collision to ensure the explosion goes off even if the target already has 0 HP
    }

    @Override
    public void increaseQuantityOfItem(int amount) {
        this.quantity += amount;
    }

    @Override
    public void applyEffectToObject(GameObject origin, GameObject gameObject) {
        if (gameObject instanceof AlienBomb) { //AlienBombs should be immune to this
            return;
        }

        //If the target already has this effect, refresh it instead of building a new one that addEffect would throw away
        EffectInterface existingExplosion = gameObject.getEffectIfExists(EffectIdentifiers.GasolineDormantExplosion);
        if (existingExplosion != null) {
            gameObject.addEffect(existingExplosion);
            return;
        }

        DormentExplosion dormentExplosion = new DormentExplosion(0, ImageEnums.GasolineExplosion,
                DormentExplosionActivationMethods.OnDeath, false, EffectIdentifiers.GasolineDormantExplosion,
                0, EffectActivationTypes.OnObjectDeath, true, origin.getOwnerOrCreator());
        dormentExplosion.setBurningDamage(PlayerStats.getInstance().getIgniteDamage() * (1 + (this.quantity * igniteDamageBonus))); //todo moeten deze waardes opgehaald worden van spaceship?
        dormentExplosion.setBurningDuration(PlayerStats.getInstance().getIgniteDuration());
        dormentExplosion.setAudioEnums(AudioEnums.Firewall);
        gameObject.addEffect(dormentExplosion);
    }

    @Override
    public boolean isAvailable() {
        if (!this.itemEnum.isEnabled()) {
            return false;
        }

        return isAllowedForCurrentClass();
    }

}
