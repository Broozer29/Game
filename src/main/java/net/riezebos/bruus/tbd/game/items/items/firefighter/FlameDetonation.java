package net.riezebos.bruus.tbd.game.items.items.firefighter;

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
import net.riezebos.bruus.tbd.visualsandaudio.data.image.ImageEnums;

import java.util.Objects;

public class FlameDetonation extends Item {

    private float explosionDamage;
    private float burningDamage;
    public static float duration = 4;

    public FlameDetonation () {
        super(ItemEnums.FlameDetonation, 1, ItemApplicationEnum.BeforeCollision, PlayerClass.FireFighter); //Before collision to ensure the explosion goes off even if the target already has 0 HP
        this.explosionDamage = 0;
        this.burningDamage = calculateBurningDamage(quantity);
    }

    public void increaseQuantityOfItem (int amount) {
        this.quantity += amount;
        this.burningDamage = calculateBurningDamage(quantity);
    }

    private float calculateBurningDamage (int quantity) {
        PlayerClass currentPlayerClass = PlayerStats.getInstance().getPlayerClass();
        if (Objects.requireNonNull(currentPlayerClass) == PlayerClass.FireFighter) {
            return PlayerStats.getInstance().getIgniteDamage();
        }
        return PlayerStats.getInstance().getBaseDamage() * 0.01f * quantity;
    }




    @Override
    public void applyEffectToObject (GameObject origin, GameObject gameObject) {
        if (gameObject instanceof AlienBomb) { //AlienBombs should be immune to this
            return;
        }

        //If the target already has this effect, refresh it instead of building a new one that addEffect would throw away
        EffectInterface existingExplosion = gameObject.getEffectIfExists(EffectIdentifiers.FlameDetonationDormentExplosion);
        if (existingExplosion != null) {
            gameObject.addEffect(existingExplosion);
            return;
        }

        DormentExplosion dormentExplosion = new DormentExplosion(explosionDamage, ImageEnums.LingeringFlameLooping,
                DormentExplosionActivationMethods.OnDeath, false, EffectIdentifiers.FlameDetonationDormentExplosion,
                0, EffectActivationTypes.OnObjectDeath, true, origin.getOwnerOrCreator());
        dormentExplosion.setBurningDamage(burningDamage);
        dormentExplosion.setBurningDuration(duration * quantity);
        gameObject.addEffect(dormentExplosion);
    }

    @Override
    public boolean isAvailable () {
        if (!this.itemEnum.isEnabled()) {
            return false;
        }
        return isAllowedForCurrentClass();
    }

    public float getDuration () {
        return duration;
    }
}