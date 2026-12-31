package net.riezebos.bruus.tbd.game.gameobjects.missiles.missiletypes;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.Missile;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.MissileConfiguration;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.MissileManager;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.primary.MutaliskPrimaryGun;
import net.riezebos.bruus.tbd.game.gamestate.GameState;
import net.riezebos.bruus.tbd.game.items.Item;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.PlayerInventory;
import net.riezebos.bruus.tbd.game.items.items.mutalisk.BileTravelPlaceholder;
import net.riezebos.bruus.tbd.game.items.items.mutalisk.RavenousRegeneration;
import net.riezebos.bruus.tbd.game.items.items.mutalisk.SiphoningBile;
import net.riezebos.bruus.tbd.game.movement.MovementConfiguration;
import net.riezebos.bruus.tbd.game.movement.Point;
import net.riezebos.bruus.tbd.visualsandaudio.data.image.ImageEnums;
import net.riezebos.bruus.tbd.visualsandaudio.objects.AnimationManager;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteAnimation;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteAnimationConfiguration;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteConfiguration;

public class MutaliskBile extends Missile {

    private boolean firstTimeMoved = false;
    private int stepsInPath = 0;
    private int stepsTaken = 0;
    private float flatHealValue = 0;
    public static float healAmount = 10f;
    private double gameSecondsSinceLastBileItemActivation = 0;
    private int amountOfBileBits = 20;

    public MutaliskBile(SpriteAnimationConfiguration spriteConfiguration, MissileConfiguration missileConfiguration, MovementConfiguration movementConfiguration) {
        super(spriteConfiguration, missileConfiguration, movementConfiguration);
        initDestructionAnimation(missileConfiguration);
        this.isDamageable = false;
        this.isDestructable = true;
        gameSecondsSinceLastBileItemActivation = GameState.getInstance().getGameSeconds() - 0.25f;
    }

    private void initDestructionAnimation(MissileConfiguration missileConfiguration) {
        if (missileConfiguration.getDestructionType() != null) {
            SpriteAnimationConfiguration destructionAnimation = new SpriteAnimationConfiguration(this.spriteConfiguration, 2, false);
            destructionAnimation.getSpriteConfiguration().setImageEnum(missileConfiguration.getDestructionType());
            this.destructionAnimation = new SpriteAnimation(destructionAnimation);
        }
    }

    public void missileAction() {
        if (!firstTimeMoved) {
            if (movementConfiguration.getCurrentPath() == null) {
                return; // if there is no path, something went wrong and we need to wait for the pathfinder to do its work
            }
            firstTimeMoved = true;
            stepsInPath = movementConfiguration.getCurrentPath().getWaypoints().size();

            SpaceShip spaceShip = (SpaceShip) this.ownerOrCreator;
            this.amountOfBileBits += spaceShip.getBonusBileBits();
            this.flatHealValue = healAmount;

            SiphoningBile siphoningBile = (SiphoningBile) PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.SiphoningBile);
            if (siphoningBile != null) {
                this.setPiercesThroughObjects(true);
                this.setMaximumAmountOfPierces(siphoningBile.getAmountOfPierces());
                this.setAmountOfPiercesLeft(siphoningBile.getAmountOfPierces());
            }
        }
        stepsTaken++;
        float percentOfStepsLeft = 1.0f - ((float) stepsTaken / (float) stepsInPath);
        percentOfStepsLeft = Math.clamp(percentOfStepsLeft, 0.0f, 1.0f); // Clamp to [0, 1]

        if (PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.ExplosiveBile) != null &&
                GameState.getInstance().getGameSeconds() - gameSecondsSinceLastBileItemActivation > BileTravelPlaceholder.timeBetweenExplosion) {
            SpaceShip ship = (SpaceShip) this.ownerOrCreator;
            for (int i = 0; i < amountOfBileBits; i++) {
                MissileManager.getInstance().addExistingMissile(MutaliskBileBit.createBileBit(this, new Point(this.getCenterXCoordinate(), this.getCenterYCoordinate()), MutaliskBileBit.minDistanceRange, MutaliskBileBit.maxDistanceRange, MutaliskBileBit.baseMovementSpeed * ship.getBileBitSpeedModifier()));
            }
            gameSecondsSinceLastBileItemActivation = GameState.getInstance().getGameSeconds();
        }


        //detonate when it becomes too transparent to see
        if (percentOfStepsLeft <= 0.15f) {
            detonate();
        } else {
            this.setTransparancyAlpha(false, percentOfStepsLeft, 0);
            if (this.getAnimation().getTransparancyAlpha() <= 0.05f) {
                this.setVisible(false);
            }
        }
    }

    @Override
    public void handleCollision(GameObject collidedObject) {
        boolean passedThrough = false;
        this.ownerOrCreator.heal(flatHealValue, true);
        detonateMissile(collidedObject);

        if(!super.collidedObjects.contains(collidedObject)) {
            Item bileBitDamageItem = PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.DigestiveCoating);
            if (bileBitDamageItem != null) {
                bileBitDamageItem.applyEffectToObject(collidedObject);
            }
        }

        boolean siphoning = PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.SiphoningBile) != null;
        if (siphoning && piercesThroughObjects && amountOfPiercesLeft > 0) {
            // Siphoning Bile: pass through this enemy and keep travelling, the ball detonates later as usual
            addCollidedObject(collidedObject);
            amountOfPiercesLeft--;
            passedThrough = true;
        } else if (siphoning) {
            // Out of pierces, Siphoning Bile still detonates into Bile Bits instead of just vanishing
            createBileBits();
        }

        // Hitting something counts as a detonation, otherwise spitting point blank skips the detonation cooldown
        if (!passedThrough && this.ownerOrCreator instanceof SpaceShip spaceShip && spaceShip.getPrimaryGun() instanceof MutaliskPrimaryGun mutaliskPrimaryGun) {
            mutaliskPrimaryGun.applyDetonationCooldown(spaceShip);
        }

        if (PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.RavenousRegeneration) != null && this.ownerOrCreator instanceof SpaceShip spaceShip) {
            RavenousRegeneration ravenousRegeneration = (RavenousRegeneration) PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.RavenousRegeneration);
            spaceShip.addEffect(ravenousRegeneration.createEffect());
        }

        if (!passedThrough) {
            this.setVisible(false);
        }
    }

    private void detonateMissile(GameObject collidedObject) {
        this.dealDamageToGameObject(collidedObject);
        playDetonationAnimation();
    }

    private void playDetonationAnimation() {
        SpriteConfiguration spriteConfig = new SpriteConfiguration();
        spriteConfig.setxCoordinate(-500);
        spriteConfig.setyCoordinate(-500);
        spriteConfig.setScale(0.35f);
        spriteConfig.setImageEnum(ImageEnums.MutaliskMissileExplosion);

        SpriteAnimationConfiguration spriteAnimationConfiguration = new SpriteAnimationConfiguration(spriteConfig, 1, false);
        SpriteAnimation spriteAnimation = new SpriteAnimation(spriteAnimationConfiguration);
        spriteAnimation.setCenterCoordinates(this.getCenterXCoordinate(), this.getCenterYCoordinate());
        AnimationManager.getInstance().addUpperAnimation(spriteAnimation);
    }

    public void detonate() {
        createBileBits();
        this.setVisible(false);
    }

    public void createBileBits() {
        for (int i = 0; i < amountOfBileBits; i++) {
            MissileManager.getInstance().addExistingMissile(MutaliskBileBit.createBileBit(this, new Point(this.getCenterXCoordinate(), this.getCenterYCoordinate()), MutaliskBileBit.minDistanceRange, MutaliskBileBit.maxDistanceRange, MutaliskBileBit.baseMovementSpeed));
        }
    }
}
