package net.riezebos.bruus.tbd.game.gameobjects.missiles.specialAttacks;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerStats;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.items.items.PlasmaBarrier;
import net.riezebos.bruus.tbd.game.items.items.captain.PlasmaCoatedBullets;
import net.riezebos.bruus.tbd.game.util.VisualLayer;
import net.riezebos.bruus.tbd.visualsandaudio.data.image.ImageEnums;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteAnimationConfiguration;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteConfiguration;

public class PlasmaBarrierStorm extends SpecialAttack {


    private PlasmaBarrierStorm(SpriteAnimationConfiguration spriteAnimationConfiguration, SpecialAttackConfiguration missileConfiguration) {
        super(spriteAnimationConfiguration, missileConfiguration);
        this.allowRepeatedDamage = true;
        this.appliesOnHitEffects = false;
        this.destroysMissiles = false;
        this.damagesMissiles = false;
        this.visualLayer = VisualLayer.Lower;
        this.setTransparancyAlpha(true, 0.05f, 0.025f);
        this.centeredAroundObject = true;
    }


    @Override
    public void updateSpecialAttack() {
        if(!isDissipating && this.getTransparancyAlpha() >= 0.4f){
            this.setTransparancyAlpha(false, 0.4f, 0);
        }
        if ((ownerOrCreator == null || ownerOrCreator.getCurrentShieldPoints() < (getOwnerMaxShieldPoints() * PlasmaBarrier.hitPointRequirement)) && !isDissipating) {
            startDissipation();
        }

        if(!isDissipating && ownerOrCreator != null && ownerOrCreator.getCurrentShieldPoints() >= (getOwnerMaxShieldPoints() * PlasmaBarrier.hitPointRequirement)){
            this.setDamage(getFullShieldDamagePerTick() * (ownerOrCreator.getCurrentShieldPoints() / getOwnerMaxShieldPoints()));
        }

    }

    @Override
    public void dealDamageToGameObject(GameObject target) {
        super.dealDamageToGameObject(target);
        if (!target.isFriendly() && this.ownerOrCreator instanceof SpaceShip spaceShip) {
            PlasmaCoatedBullets.applyPlasmaBurn(spaceShip, target); //Same burn as Plasma Coated Bullets, they refresh each other
        }
    }

    //Plasma damage like the other Plasma items: base damage * (storm base + Plasma damage bonus) per second, dealt once every internal tick.
    //Read every update, so Plasma items bought later count right away
    private static float getFullShieldDamagePerTick() {
        return (float) (PlayerStats.getInstance().getBaseDamage() * PlasmaBarrier.getStormDamageMultiplier() * defaultInternalTickCooldown);
    }

    private float getOwnerMaxShieldPoints() {
        return ((SpaceShip) ownerOrCreator).getTotalMaxShieldPoints();
    }

    public void startDissipation() {
        this.setTransparancyAlpha(true, 1, -0.075f);
        super.isDissipating = true;
    }

    public static PlasmaBarrierStorm createEffect(SpaceShip owner) {
        SpriteConfiguration spriteConfiguration = new SpriteConfiguration();
        spriteConfiguration.setImageType(ImageEnums.CalmInChaosEffect);
        spriteConfiguration.setxCoordinate(-500);
        spriteConfiguration.setyCoordinate(-500);
        spriteConfiguration.setScale(1);
        SpriteAnimationConfiguration spriteAnimationConfiguration = new SpriteAnimationConfiguration(spriteConfiguration, 0, true);
        SpecialAttackConfiguration specialAttackConfiguration = new SpecialAttackConfiguration(
                getFullShieldDamagePerTick(),
                true,
                true,
                false,
                true,
                false,
                false
        );
        specialAttackConfiguration.setOwnerOrCreator(owner);

        PlasmaBarrierStorm plasmaBarrierStorm = new PlasmaBarrierStorm(spriteAnimationConfiguration, specialAttackConfiguration);
        plasmaBarrierStorm.addYOffset(10);
        return plasmaBarrierStorm;
    }

}
