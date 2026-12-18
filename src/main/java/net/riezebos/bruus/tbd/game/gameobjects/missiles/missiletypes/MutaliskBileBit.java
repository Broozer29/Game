package net.riezebos.bruus.tbd.game.gameobjects.missiles.missiletypes;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.Missile;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.MissileConfiguration;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.MissileCreator;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.MissileEnums;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.PlayerInventory;
import net.riezebos.bruus.tbd.game.items.effects.EffectIdentifiers;
import net.riezebos.bruus.tbd.game.items.effects.effectimplementations.DamageTakenModifierEffect;
import net.riezebos.bruus.tbd.game.movement.Direction;
import net.riezebos.bruus.tbd.game.movement.MovementConfiguration;
import net.riezebos.bruus.tbd.game.movement.Point;
import net.riezebos.bruus.tbd.game.movement.pathfinders.DestinationPathFinder;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteAnimation;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteAnimationConfiguration;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteConfiguration;

public class MutaliskBileBit extends Missile {

    private boolean firstTimeMoved = false;
    private int stepsInPath = 0;
    private int stepsTaken = 0;

    // Shared by every source of bile bits, the SpaceShip's bile bit travel range modifier is applied on top in createBileBit
    public static int minDistanceRange = 90;
    public static int maxDistanceRange = 200;
    public static float baseMovementSpeed = 5.5f;

    public MutaliskBileBit(SpriteAnimationConfiguration spriteConfiguration, MissileConfiguration missileConfiguration, MovementConfiguration movementConfiguration) {
        super(spriteConfiguration, missileConfiguration, movementConfiguration);
        initDestructionAnimation(missileConfiguration);
        this.isDamageable = false;
        this.isDestructable = true;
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
        }
        stepsTaken++;
        float percent = 1.0f - ((float) stepsTaken / (float) stepsInPath);
        percent = Math.max(0.0f, Math.min(1.0f, percent)); // Clamp to [0, 1]

        this.setTransparancyAlpha(false, percent, 0);
        if (this.getAnimation().getTransparancyAlpha() <= 0.05f) {
            this.setVisible(false);
        }
    }

    @Override
    public void handleCollision(GameObject collidedObject) {
        // pierceAndBounce destroys the Bile Bit itself once it has no pierces left, piercing Bile Bits keep flying
        super.pierceAndBounce(collidedObject);
    }

    @Override
    public void dealDamageToGameObject(GameObject target) {
        if (target.getEffectIfExists(EffectIdentifiers.BileIncreasesBileBitDamageModifier) instanceof DamageTakenModifierEffect damageTakenModifierEffect) {
            //Only increase the damage for this hit, piercing Bile Bits can hit other enemies without the effect afterwards
            float originalDamage = this.damage;
            this.damage *= damageTakenModifierEffect.getDamageTakenModifier();
            super.dealDamageToGameObject(target);
            this.damage = originalDamage;
            return;
        }
        super.dealDamageToGameObject(target);
    }

    // Origin is the spawn location of the bile bit, the owner is only used to find the SpaceShip that created it
    public static Missile createBileBit(GameObject owner, Point origin, int minDistanceRange, int maxDistanceRange, float baseMovementSpeed) {
        int centerXCoordinate = origin.getX();
        int centerYCoordinate = origin.getY();
        float scale = 0.25f;

        MissileCreator missileCreator1 = MissileCreator.getInstance();
        SpriteConfiguration spriteConfiguration = missileCreator1.createMissileSpriteConfig(centerXCoordinate, centerYCoordinate,
                MissileEnums.MutaliskBileBit.getImageType(), scale);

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
        MissileConfiguration missileConfiguration = missileCreator1.createMissileConfiguration(MissileEnums.MutaliskBileBit, damage, MissileEnums.MutaliskBileBit.getDeathOrExplosionImageEnum(), isFriendly, isExplosive,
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

        if (PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.PiercingBileBit) != null) {
            missile.setPiercesThroughObjects(true);
            missile.setMaximumAmountOfPierces(99999);
            missile.setAmountOfPiercesLeft(missile.getMaximumAmountOfPierces());
        }

        return missile;
    }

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
}
