package net.riezebos.bruus.tbd.game.gameobjects.missiles.missiletypes;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.*;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.primary.MutaliskPrimaryGun;
import net.riezebos.bruus.tbd.game.gamestate.GameState;
import net.riezebos.bruus.tbd.game.items.Item;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.PlayerInventory;
import net.riezebos.bruus.tbd.game.items.effects.EffectIdentifiers;
import net.riezebos.bruus.tbd.game.items.effects.effectimplementations.DamageTakenModifierEffect;
import net.riezebos.bruus.tbd.game.items.items.mutalisk.BileTravelPlaceholder;
import net.riezebos.bruus.tbd.game.items.items.mutalisk.RavenousRegeneration;
import net.riezebos.bruus.tbd.game.movement.Direction;
import net.riezebos.bruus.tbd.game.movement.MovementConfiguration;
import net.riezebos.bruus.tbd.game.movement.Point;
import net.riezebos.bruus.tbd.game.movement.pathfinders.DestinationPathFinder;
import net.riezebos.bruus.tbd.visualsandaudio.data.image.ImageEnums;
import net.riezebos.bruus.tbd.visualsandaudio.objects.AnimationManager;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteAnimation;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteAnimationConfiguration;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteConfiguration;

public class MutaliskBile extends Missile {

    private boolean firstTimeMoved = false;
    private int stepsInPath = 0;
    private int stepsTaken = 0;
    private boolean isBileBit = false;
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
            destructionAnimation.getSpriteConfiguration().setImageType(missileConfiguration.getDestructionType());
            this.destructionAnimation = new SpriteAnimation(destructionAnimation);
        }
    }

    public void missileAction() {
        if (!firstTimeMoved) {
            if (movementConfiguration.getCurrentPath() == null) {
                return;
            }
            firstTimeMoved = true;
            stepsInPath = movementConfiguration.getCurrentPath().getWaypoints().size();

            if (!this.isBileBit) {
                SpaceShip spaceShip = (SpaceShip) this.ownerOrCreator;
                this.amountOfBileBits += spaceShip.getBonusBileBits();
                this.flatHealValue = healAmount;
            }
        }
        stepsTaken++;
        float percent = 1.0f - ((float) stepsTaken / (float) stepsInPath);
        percent = Math.max(0.0f, Math.min(1.0f, percent)); // Clamp to [0, 1]

        if (PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.BileBitOnTravelPlaceholder) != null &&
                !isBileBit &&
                GameState.getInstance().getGameSeconds() - gameSecondsSinceLastBileItemActivation > BileTravelPlaceholder.timeBetweenExplosion) {
            for (int i = 0; i < amountOfBileBits; i++) {
                createBileBit(this, new Point(this.getCenterXCoordinate(), this.getCenterYCoordinate()), minDistanceRange, maxDistanceRange, baseMovementSpeed);
            }
            gameSecondsSinceLastBileItemActivation = GameState.getInstance().getGameSeconds();
        }


        if (!isBileBit && percent <= 0.15f) {
            detonate();
        } else {
            this.setTransparancyAlpha(false, percent, 0);
            if (this.getAnimation().getTransparancyAlpha() <= 0.05f) {
                this.setVisible(false);
            }
        }
    }

    @Override
    public void handleCollision(GameObject collidedObject) {
        if (!isBileBit) {
            this.ownerOrCreator.heal(flatHealValue, true);
            detonateMissile(collidedObject);

            // Hitting something counts as a detonation, otherwise spitting point blank skips the detonation cooldown
            if (this.ownerOrCreator instanceof SpaceShip spaceShip && spaceShip.getPrimaryGun() instanceof MutaliskPrimaryGun mutaliskPrimaryGun) {
                mutaliskPrimaryGun.applyDetonationCooldown(spaceShip);
            }

            if (PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.RavenousRegeneration) != null && this.ownerOrCreator instanceof SpaceShip spaceShip) {
                RavenousRegeneration ravenousRegeneration = (RavenousRegeneration) PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.RavenousRegeneration);
                spaceShip.addEffect(ravenousRegeneration.createEffect());
            }

            Item bileBitDamageItem = PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.BileIncreasesBileBitDamagePlaceholder);
            if (bileBitDamageItem != null) {
                bileBitDamageItem.applyEffectToObject(collidedObject);
            }
        } else {
            super.pierceAndBounce(collidedObject);
        }
        this.setVisible(false);
    }

    @Override
    public void dealDamageToGameObject(GameObject target) {
        if (isBileBit && target.getEffectIfExists(EffectIdentifiers.BileIncreasesBileBitDamageModifier) instanceof DamageTakenModifierEffect damageTakenModifierEffect) {
            //Only increase the damage for this hit, piercing Bile Bits can hit other enemies without the effect afterwards
            float originalDamage = this.damage;
            this.damage *= damageTakenModifierEffect.getDamageTakenModifier();
            super.dealDamageToGameObject(target);
            this.damage = originalDamage;
            return;
        }
        super.dealDamageToGameObject(target);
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
        spriteConfig.setImageType(ImageEnums.MutaliskMissileExplosion);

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
            MissileManager.getInstance().addExistingMissile(createBileBit(this, new Point(this.getCenterXCoordinate(), this.getCenterYCoordinate()), minDistanceRange, maxDistanceRange, baseMovementSpeed));
        }
    }

    // Origin is the spawn location of the bile bit, the owner is only used to find the SpaceShip that created it
    public static Missile createBileBit(GameObject owner, Point origin, int minDistanceRange, int maxDistanceRange, float baseMovementSpeed) {
        int centerXCoordinate = origin.getX();
        int centerYCoordinate = origin.getY();
        float scale = 0.25f;

        MissileCreator missileCreator1 = MissileCreator.getInstance();
        SpriteConfiguration spriteConfiguration = missileCreator1.createMissileSpriteConfig(centerXCoordinate, centerYCoordinate,
                MissileEnums.MutaliskMissile.getImageType(), scale);

        // Initial speed doesn't matter, will be recalculated after destination is set
        MovementConfiguration movementConfiguration = missileCreator1.createMissileMovementConfig(
                1, new DestinationPathFinder(), Direction.RIGHT
        );
        SpaceShip spaceShip = owner instanceof SpaceShip ship ? ship : (SpaceShip) owner.getOwnerOrCreator();
        Point destination = calculateBileBitDestination(origin,
                Math.round(minDistanceRange * spaceShip.getBileBitTravelRangeModifier()),
                Math.round(maxDistanceRange * spaceShip.getBileBitTravelRangeModifier())
        );
        movementConfiguration.setDestination(destination);

        boolean isFriendly = true;

        // Owner is either the SpaceShip itself (secondary gun) or a missile owned by the SpaceShip

        float damage = spaceShip.getDamage();
        boolean isExplosive = false;
        MissileConfiguration missileConfiguration = missileCreator1.createMissileConfiguration(MissileEnums.MutaliskMissile, damage, MissileEnums.MutaliskMissile.getDeathOrExplosionImageEnum(), isFriendly, isExplosive,
                true, true);

        Missile missile = missileCreator1.createMissile(spriteConfiguration, missileConfiguration, movementConfiguration);

        missile.setAllowedVisualsToRotate(false);
        missile.setOwnerOrCreator(spaceShip);
        missile.resetMovementPath();
        missile.setCenterCoordinates(centerXCoordinate, centerYCoordinate);
        missile.getMovementConfiguration().setDestination(destination);

        // Calculate speed based on distance so all missiles take the same time to reach their destination
        double distance = Math.sqrt(Math.pow(destination.getX() - centerXCoordinate, 2) + Math.pow(destination.getY() - centerYCoordinate, 2));
        float normalizedSpeed = (float) (distance / maxDistanceRange) * baseMovementSpeed;
        missile.getMovementConfiguration().setMovementSpeed(normalizedSpeed);
        MutaliskBile mutaliskBile = (MutaliskBile) missile;
        mutaliskBile.isBileBit = true;

        if (PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.BileBitPiercingPlaceholder) != null) {
            mutaliskBile.setPiercesThroughObjects(true);
            mutaliskBile.setMaximumAmountOfPierces(99999);
            mutaliskBile.setAmountOfPiercesLeft(mutaliskBile.getMaximumAmountOfPierces());
        }

        return missile;
    }

    // Shared by every source of bile bits, the SpaceShip's bile bit travel range modifier is applied on top in createBileBit
    public static int minDistanceRange = 90;
    public static int maxDistanceRange = 200;
    public static float baseMovementSpeed = 5.5f;

    public static Point calculateBileBitDestination(Point origin, int minDistanceRange, int maxDistanceRange) {
        double ownerCenterX = origin.getX();
        double ownerCenterY = origin.getY();

        // Random distance between min and max
        double distance = minDistanceRange + (Math.random() * (maxDistanceRange - minDistanceRange));

        // Random angle in 360 degrees (full circle for grenade explosion effect)
        double angle = Math.random() * 2 * Math.PI;

        // Calculate destination point using trigonometry
        double targetX = ownerCenterX + distance * Math.cos(angle);
        double targetY = ownerCenterY + distance * Math.sin(angle);

        return new Point(targetX, targetY);
    }

    public boolean isBileBit() {
        return isBileBit;
    }
}