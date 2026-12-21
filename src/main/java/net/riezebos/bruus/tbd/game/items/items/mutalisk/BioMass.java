package net.riezebos.bruus.tbd.game.items.items.mutalisk;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.EnemyCreator;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.missiletypes.MutaliskBile;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.missiletypes.MutaliskBileBit;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.specialAttacks.VileEruption;
import net.riezebos.bruus.tbd.game.gameobjects.neutral.interactable.BioMassOrb;
import net.riezebos.bruus.tbd.game.gameobjects.neutral.interactable.InteractableManager;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerClass;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.items.Item;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.enums.ItemApplicationEnum;
import net.riezebos.bruus.tbd.game.items.items.GlassCannon;
import net.riezebos.bruus.tbd.game.movement.Direction;
import net.riezebos.bruus.tbd.game.movement.MovementConfiguration;
import net.riezebos.bruus.tbd.game.movement.pathfinders.BouncingPathFinder;
import net.riezebos.bruus.tbd.visualsandaudio.data.image.ImageEnums;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteAnimationConfiguration;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteConfiguration;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

public class BioMass extends Item {

    public static float spawnChancePerStack = 0.1f;
    public static float healAmount = 8f;
    public static int maxOrbsOnField = 5;

    //A dead enemy can still be hit by other Bile Bits in the same tick, every kill should only roll once
    private Set<GameObject> rolledKills = Collections.newSetFromMap(new WeakHashMap<>());

    public BioMass() {
        super(ItemEnums.Carnivorism, 1, ItemApplicationEnum.AfterCollision, PlayerClass.Mutalisk);
    }

    @Override
    public void applyEffectToObject (GameObject applier, GameObject target) {
        if (!(applier instanceof MutaliskBile) && !(applier instanceof MutaliskBileBit) && !(applier instanceof VileEruption)) {
            return;
        }

        if (!(applier.getOwnerOrCreator() instanceof SpaceShip) || target.getCurrentHitpoints() > 0 || !rolledKills.add(target)) {
            return;
        }

        if (Math.random() < getSpawnChance() && InteractableManager.getInstance().getCurrentAmountOfBioMass() < maxOrbsOnField) {
            InteractableManager.getInstance().addInteractable(createOrb(target));
        }
    }

    public float getSpawnChance() {
        return Math.min(1f, spawnChancePerStack * quantity * GlassCannon.getGlassCannonModifier());
    }

    private BioMassOrb createOrb(GameObject target) {
        SpriteConfiguration spriteConfiguration = new SpriteConfiguration();
        spriteConfiguration.setxCoordinate(target.getCenterXCoordinate());
        spriteConfiguration.setyCoordinate(target.getCenterYCoordinate());
        spriteConfiguration.setScale(0.8f);
        spriteConfiguration.setImageType(ImageEnums.BioMassOrb);

        BouncingPathFinder bouncingPathFinder = new BouncingPathFinder();
        bouncingPathFinder.setMaxBounces(BioMassOrb.maxBounces);
        SpriteAnimationConfiguration spriteAnimationConfiguration = new SpriteAnimationConfiguration(spriteConfiguration, 3, true);
        MovementConfiguration movementConfiguration = EnemyCreator.createMovementConfiguration(
                spriteConfiguration.getxCoordinate(), spriteConfiguration.getyCoordinate(), Direction.getRandomDiagonalDirection(),
                BioMassOrb.defaultMovementSpeed, bouncingPathFinder
        );

        BioMassOrb bioMass = new BioMassOrb(spriteAnimationConfiguration, movementConfiguration, healAmount);
        bioMass.setAllowedVisualsToRotate(false);
        bioMass.resetMovementPath();
        bioMass.setCenterCoordinates(target.getCenterXCoordinate(), target.getCenterYCoordinate());
        return bioMass;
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

        return isAllowedForCurrentClass();
    }
}
