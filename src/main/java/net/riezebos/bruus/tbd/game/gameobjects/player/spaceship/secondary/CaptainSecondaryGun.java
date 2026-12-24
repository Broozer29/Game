package net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.secondary;

import net.riezebos.bruus.tbd.game.gameobjects.missiles.MissileManager;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.specialAttacks.ElectroShred;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.specialAttacks.SpecialAttack;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.specialAttacks.SpecialAttackConfiguration;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerSpecialAttackTypes;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SecondaryPlayerGun;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.PlayerInventory;
import net.riezebos.bruus.tbd.game.items.items.Placeholder;
import net.riezebos.bruus.tbd.game.items.items.captain.AnionInverter;
import net.riezebos.bruus.tbd.game.items.items.captain.ElectricSupercharger;
import net.riezebos.bruus.tbd.game.items.items.captain.ElectroShredding;
import net.riezebos.bruus.tbd.visualsandaudio.data.audio.AudioManager;
import net.riezebos.bruus.tbd.visualsandaudio.data.audio.enums.AudioEnums;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteAnimationConfiguration;

public class CaptainSecondaryGun extends SecondaryPlayerGun {

    @Override
    public void fire(int xCoordinate, int yCoordinate, PlayerSpecialAttackTypes attackType, SpaceShip owner) {
        if (!owner.isAllowedToAttack()) {
            return;
        }
        if (attackOffCooldown(owner)) {
            fireElectroShred(xCoordinate, yCoordinate, owner);
            spendCharge(owner);

            Placeholder placeholder = (Placeholder) PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.Placeholder);
            if (placeholder != null) {
                placeholder.deployDrone(owner);
            }
        }

        if (PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.ElectricSupercharger) != null) {
            ElectricSupercharger electricSupercharger = (ElectricSupercharger) PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.ElectricSupercharger);
            this.electroSizeScaleModifier = 1 + electricSupercharger.getBonusSizeMultiplier();
        }
    }

    public static float electroShredBonusDamageModifier = 1.5f;
    private float electroSizeScaleModifier = 1;
    private void fireElectroShred(int xCoordinate, int yCoordinate, SpaceShip owner) {
        float damage = owner.getSpecialAttackDamage() * electroShredBonusDamageModifier;

        float scale = 1.25f * electroSizeScaleModifier;
        if (PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.AnionInverter) != null) {
            scale *= (1 + AnionInverter.scaleBonus);
        }

        SpriteAnimationConfiguration spriteAnimationConfiguration = createConfig(xCoordinate, yCoordinate, owner.getElectroShredImageEnum(), 1, false);
        spriteAnimationConfiguration.setFrameDelay(3);

        SpecialAttackConfiguration missileConfiguration = new SpecialAttackConfiguration(damage, true, true, false, true, true, true);
        missileConfiguration.setOwnerOrCreator(owner);
        SpecialAttack specialAttack = new ElectroShred(spriteAnimationConfiguration, missileConfiguration);
        specialAttack.setCenteredAroundObject(true);
        specialAttack.setScale(scale);

        if (PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.AnionInverter) != null) {
            specialAttack.setTransparancyAlpha(false, 0.5f, 0);
        }


        ElectroShredding electroShredding = (ElectroShredding) PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.ElectroShredding);
        if(electroShredding != null){
            electroShredding.modifyAttackingObject(owner, specialAttack);
        }

        AudioManager.getInstance().addAudio(AudioEnums.Default_EMP);
        owner.addFollowingSpecialAttack(specialAttack);
        MissileManager.getInstance().addSpecialAttack(specialAttack);

        if (PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.ModuleElectrify) != null) {
            PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.ModuleElectrify).applyEffectToObject(owner);
        }
    }
}
