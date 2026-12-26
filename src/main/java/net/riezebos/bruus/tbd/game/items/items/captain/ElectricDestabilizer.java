package net.riezebos.bruus.tbd.game.items.items.captain;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.Enemy;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.enums.EnemyCategory;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.specialAttacks.ElectroShred;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerClass;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerStats;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.items.Item;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.PlayerInventory;
import net.riezebos.bruus.tbd.game.items.effects.DormentExplosionActivationMethods;
import net.riezebos.bruus.tbd.game.items.effects.EffectActivationTypes;
import net.riezebos.bruus.tbd.game.items.effects.EffectIdentifiers;
import net.riezebos.bruus.tbd.game.items.effects.EffectInterface;
import net.riezebos.bruus.tbd.game.items.effects.effectimplementations.DormentExplosion;
import net.riezebos.bruus.tbd.game.items.effects.effectimplementations.FreezeEffect;
import net.riezebos.bruus.tbd.game.items.enums.ItemApplicationEnum;
import net.riezebos.bruus.tbd.visualsandaudio.data.image.ImageEnums;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteAnimation;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteAnimationConfiguration;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteConfiguration;

public class ElectricDestabilizer extends Item {
    public static float duration = 2;
    public static float explosionDamageMultiplier = 1f; //Multiplier of the players base damage
    public static float explosionScale = 0.65f;

    public ElectricDestabilizer () {
        super(ItemEnums.ElectricDestabilizer, 1, ItemApplicationEnum.AfterCollision, PlayerClass.Captain);
    }

    @Override
    public void applyEffectToObject (GameObject applier, GameObject target) {
        if (target instanceof Enemy enemy && enemy.getEnemyType().getEnemyCategory().equals(EnemyCategory.Boss)) {
            return;
        }

        if(applier.getOwnerOrCreator() != null && !(applier.getOwnerOrCreator() instanceof SpaceShip)){
            return; //If the electroshreds owner is NOT the player, return
        }


        if (applier instanceof ElectroShred) {
            //If the target already has an effect, refresh it instead of building a new one that addEffect would throw away
            EffectInterface existingFreeze = target.getEffectIfExists(EffectIdentifiers.ElectricDestabilizerFreeze);
            target.addEffect(existingFreeze != null ? existingFreeze : createFreezeEffect(target.getXCoordinate(), target.getYCoordinate()));

            EffectInterface existingExplosion = target.getEffectIfExists(EffectIdentifiers.ElectricDestabilizerDormentExplosion);
            target.addEffect(existingExplosion != null ? existingExplosion : createDormentExplosion(applier.getOwnerOrCreator()));
        }
    }

    public FreezeEffect createFreezeEffect (int xCoordinate, int yCoordinate) {
        SpriteConfiguration spriteConfiguration = new SpriteConfiguration();
        spriteConfiguration.setxCoordinate(xCoordinate);
        spriteConfiguration.setyCoordinate(yCoordinate);
        spriteConfiguration.setScale(1);
        spriteConfiguration.setImageType(ImageEnums.FreezeEffect);

        SpriteAnimationConfiguration spriteAnimationConfiguration = new SpriteAnimationConfiguration(spriteConfiguration, 0, true);
        SpriteAnimation spriteAnimation = new SpriteAnimation(spriteAnimationConfiguration);

        return new FreezeEffect(duration * quantity, spriteAnimation);
    }

    //Explodes on death, but only while the target is still affected by the freeze. The explosion spreads both effects again
    public DormentExplosion createDormentExplosion (GameObject ownerOrCreator) {
        float explosionDamage = PlayerStats.getInstance().getBaseDamage() * explosionDamageMultiplier;
        DormentExplosion dormentExplosion = new DormentExplosion(explosionDamage, ImageEnums.Explosion5,
                DormentExplosionActivationMethods.OnDeath, false, EffectIdentifiers.ElectricDestabilizerDormentExplosion,
                0, EffectActivationTypes.OnObjectDeath, false, ownerOrCreator);
        dormentExplosion.setRequiredEffectIdentifier(EffectIdentifiers.ElectricDestabilizerFreeze);
        return dormentExplosion;
    }


    public void increaseQuantityOfItem (int amount) {
        this.quantity += amount;
    }


    @Override
    public boolean isAvailable(){
        if(!this.itemEnum.isEnabled()){
            return false;
        }

        if(PlayerInventory.getInstance().getItemFromInventoryIfExists(this.itemEnum) != null || PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.AnionInverter) != null){
            return false;
        }

        return isAllowedForCurrentClass();
    }
}
