package net.riezebos.bruus.tbd.game.items.items.mutalisk;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.missiletypes.MutaliskBileBit;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerClass;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.items.Item;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.PlayerInventory;
import net.riezebos.bruus.tbd.game.items.effects.EffectIdentifiers;
import net.riezebos.bruus.tbd.game.items.effects.EffectInterface;
import net.riezebos.bruus.tbd.game.items.effects.effectimplementations.DamageOverTime;
import net.riezebos.bruus.tbd.game.items.enums.ItemApplicationEnum;
import net.riezebos.bruus.tbd.visualsandaudio.data.image.ImageEnums;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteAnimation;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteAnimationConfiguration;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteConfiguration;

public class PoisonedBile extends Item {

    public static float hpDamageRatio = 0.0005f; // 0.0005 = 5%, it DOES stack with quantity but is not calculated here

    public PoisonedBile() {
        super(ItemEnums.PoisonedBile, 1, ItemApplicationEnum.AfterCollision, PlayerClass.Mutalisk);
    }

    public void increaseQuantityOfItem(int amount) {
        this.quantity += amount;
    }

    @Override
    public void applyEffectToObject(GameObject applier, GameObject target) {

        if(!target.isVisible() || target.getCurrentHitpoints() <= 0){
            return; //target is already dead
        }

        if (applier instanceof MutaliskBileBit && PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.PoisonedNeedles) == null) {
            return; //don't apply if its a bilebit, unless the player has the relic
        }

        if(applier.getOwnerOrCreator() != null && applier.getOwnerOrCreator() instanceof SpaceShip) {
            //If the target already has this effect, refresh it instead of building a new one that addEffect would throw away
            EffectInterface existingPoison = target.getEffectIfExists(EffectIdentifiers.PoisonedBileDoT);
            if (existingPoison != null) {
                target.addEffect(existingPoison);
                return;
            }

            SpriteConfiguration spriteConfiguration = new SpriteConfiguration();
            spriteConfiguration.setxCoordinate(target.getXCoordinate());
            spriteConfiguration.setyCoordinate(target.getYCoordinate());
            spriteConfiguration.setScale(1);
            spriteConfiguration.setImageType(ImageEnums.MutaliskPoison);

            SpriteAnimationConfiguration spriteAnimationConfiguration = new SpriteAnimationConfiguration(spriteConfiguration, 3, true);
            SpriteAnimation spriteAnimation = new SpriteAnimation(spriteAnimationConfiguration);

            //damage is overwritten because its HP% based
            DamageOverTime poisonEffect = new DamageOverTime(0, 999999999, spriteAnimation, EffectIdentifiers.PoisonedBileDoT);
            if (poisonEffect.getAnimations().get(0) != null) {
                poisonEffect.getAnimations().get(0).setCenterCoordinates(target.getCenterXCoordinate(), target.getCenterYCoordinate());
            }
            poisonEffect.setObjectThatAppliedDebuff(applier.getOwnerOrCreator());
            target.addEffect(poisonEffect);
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
