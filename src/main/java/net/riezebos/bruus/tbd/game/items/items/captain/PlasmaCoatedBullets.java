package net.riezebos.bruus.tbd.game.items.items.captain;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.missiletypes.PlasmaShot;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerClass;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.gamestate.GameState;
import net.riezebos.bruus.tbd.game.items.Item;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.effects.EffectIdentifiers;
import net.riezebos.bruus.tbd.game.items.effects.EffectInterface;
import net.riezebos.bruus.tbd.game.items.effects.effectimplementations.DamageOverTime;
import net.riezebos.bruus.tbd.game.items.enums.ItemApplicationEnum;
import net.riezebos.bruus.tbd.visualsandaudio.data.image.ImageEnums;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteAnimation;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteAnimationConfiguration;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteConfiguration;

public class PlasmaCoatedBullets extends Item {

    public static float burnDamage = 1f; //The whole burn deals this times base damage, plus the Plasma damage bonus
    public static float plasmaDamageIncrease = 1f; //All Plasma damage per stack, see PlasmaShot.getPlasmaDamageBonus()
    public static double duration = 2f;

    public PlasmaCoatedBullets() {
        super(ItemEnums.PlasmaCoatedBullets, 1, ItemApplicationEnum.AfterCollision, PlayerClass.Captain, PlayerClass.Carrier);
    }

    public void increaseQuantityOfItem(int amount) {
        this.quantity += amount;
    }

    @Override
    public void applyEffectToObject(GameObject applier, GameObject target) {

        if(!target.isVisible() || target.getCurrentHitpoints() <= 0){
            return; //target is already dead
        }

        if(applier.getOwnerOrCreator() != null && applier.getOwnerOrCreator() instanceof SpaceShip spaceship) {
            applyPlasmaBurn(spaceship, target);
        }
    }

    //The Plasma burn, shared with Plasma Barrier. Both use the same identifier, so they refresh the same burn instead of stacking
    public static void applyPlasmaBurn(SpaceShip spaceship, GameObject target) {
        if(!target.isVisible() || target.getCurrentHitpoints() <= 0){
            return; //target is already dead
        }

        //If the target already has this effect, refresh it instead of building a new one that addEffect would throw away
        EffectInterface existingBurn = target.getEffectIfExists(EffectIdentifiers.PlasmaCoatedBulletsBurning);
        if (existingBurn != null) {
            target.addEffect(existingBurn);
            return;
        }

        SpriteConfiguration spriteConfiguration = new SpriteConfiguration();
        spriteConfiguration.setxCoordinate(target.getXCoordinate());
        spriteConfiguration.setyCoordinate(target.getYCoordinate());
        spriteConfiguration.setScale(1);
        spriteConfiguration.setImageType(ImageEnums.PlasmaCoatedDebuff);

        SpriteAnimationConfiguration spriteAnimationConfiguration = new SpriteAnimationConfiguration(spriteConfiguration, 3, true);
        SpriteAnimation spriteAnimation = new SpriteAnimation(spriteAnimationConfiguration);

        //DamageOverTime deals its damage once per game tick, so the total is spread over the ticks in the burn
        float totalDamage = spaceship.getDamage() * (burnDamage + PlasmaShot.getPlasmaDamageBonus());
        double ticksInBurn = duration * 1000 / GameState.getInstance().getDELAY();
        DamageOverTime burningEffect = new DamageOverTime((float) (totalDamage / ticksInBurn), duration, spriteAnimation, EffectIdentifiers.PlasmaCoatedBulletsBurning);
        if (burningEffect.getAnimations().get(0) != null) {
            burningEffect.getAnimations().get(0).setCenterCoordinates(target.getCenterXCoordinate(), target.getCenterYCoordinate());
        }
        target.addEffect(burningEffect);
    }


    @Override
    public boolean isAvailable() {
        if (!this.itemEnum.isEnabled()) {
            return false;
        }

        return isAllowedForCurrentClass();
    }
}
