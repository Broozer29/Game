package net.riezebos.bruus.tbd.game.gameobjects.enemies.enemytypes.bosses.gravityboss;

import net.riezebos.bruus.tbd.game.gameobjects.enemies.Enemy;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.EnemyConfiguration;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.enemytypes.bosses.BossActionable;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.enemytypes.bosses.gravityboss.behaviour.*;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerManager;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.gamestate.GameState;
import net.riezebos.bruus.tbd.game.movement.MovementConfiguration;
import net.riezebos.bruus.tbd.game.util.WithinVisualBoundariesCalculator;
import net.riezebos.bruus.tbd.visualsandaudio.data.image.ImageEnums;
import net.riezebos.bruus.tbd.visualsandaudio.objects.AnimationManager;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteAnimation;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteAnimationConfiguration;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteConfiguration;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/*
    Sits in the centre of the screen and constantly pulls the players towards itself. The player moves slightly faster
    than the pull, so he can always get away, but moving inwards makes him shoot forward.
    Design: docs/design/boss-design.md, "Design in progress: a third first boss".
 */
public class GravityBoss extends Enemy {

    private List<BossActionable> bossBehaviourList = new ArrayList<>();
    private BossActionable currentActiveBehavior = null;
    private double finishedAttackTime = 0;

    private float minimumPullStrengthFraction = 0.35f;
    private float maximumPullStrengthFraction = 0.85f;
    private float pullFalloffDistance = 900; // Beyond this distance from the boss the pull stays at the minimum

    private SpriteAnimation gravitationalPull;

    private GravityBossEdgeProjectiles edgeProjectiles = new GravityBossEdgeProjectiles();
    private GravityBossOrbStream orbStream = new GravityBossOrbStream();
    private GravityBossSpawnPulledShips spawnPulledShips = new GravityBossSpawnPulledShips();

    public GravityBoss(SpriteAnimationConfiguration spriteConfiguration, EnemyConfiguration enemyConfiguration, MovementConfiguration movementConfiguration) {
        super(spriteConfiguration, enemyConfiguration, movementConfiguration);

        SpriteAnimationConfiguration destroyedExplosionfiguration = new SpriteAnimationConfiguration(spriteConfiguration.getSpriteConfiguration(), 2, false);
        destroyedExplosionfiguration.getSpriteConfiguration().setImageEnum(ImageEnums.BossExplosion);
        destroyedExplosionfiguration.getSpriteConfiguration().setScale(4);
        this.destructionAnimation = new SpriteAnimation(destroyedExplosionfiguration);
        this.allowedVisualsToRotate = false;
        this.knockbackStrength = 12; // Moderate, so the player can regain control after bumping into it
        this.setAllowedToMove(false); // Warps into the centre and stays there

        finishedAttackTime = GameState.getInstance().getGameSeconds();

        GravityBossPush gravityBossPush = new GravityBossPush();
        bossBehaviourList.add(gravityBossPush);
        GravityBossRotatingLaserbeam gravityBossRotatingLaserbeam = new GravityBossRotatingLaserbeam();
        bossBehaviourList.add(gravityBossRotatingLaserbeam);
        bossBehaviourList.add(spawnPulledShips);

        SpriteConfiguration gravPullConfig = new SpriteConfiguration();
        gravPullConfig.setyCoordinate(-500);
        gravPullConfig.setxCoordinate(-500);
        gravPullConfig.setScale(2);
        gravPullConfig.setImageEnum(ImageEnums.GravitationalPull);

        gravitationalPull = new SpriteAnimation(new SpriteAnimationConfiguration(gravPullConfig, 2, true));
        gravitationalPull.setCenterCoordinates(this.getCenterXCoordinate(), this.getCenterYCoordinate());
        gravitationalPull.setTransparancyAlpha(false, 0.5f, 0);
        gravitationalPull.setAnimationScale(2);
        bossBehaviourList = bossBehaviourList.stream()
                .sorted(Comparator.comparingInt(BossActionable::getPriority).reversed())
                .collect(Collectors.toList());

    }

    @Override
    public void fireAction() {
        if (WithinVisualBoundariesCalculator.isWithinBoundaries(this)) {
            this.allowedToFire = true; // Boss is allowed to fire
        }

        if(!AnimationManager.getInstance().getLowerAnimations().contains(gravitationalPull)){
            AnimationManager.getInstance().addLowerAnimation(gravitationalPull);
        }

        if (allowedToFire && this.isVisible() && this.getCurrentHitpoints() > 0) {
            pullPlayers();
            edgeProjectiles.rain(this);
            orbStream.activateBehaviour(this);
            spawnPulledShips.detonateShipsTouchingBoss(this);
            gravitationalPull.setCenterCoordinates(this.getCenterXCoordinate(), this.getCenterYCoordinate());

        }

        // If there's an active behavior, try to execute it
        if (currentActiveBehavior != null) {
            boolean isCompleted = currentActiveBehavior.activateBehaviour(this);
            if (isCompleted) {
                currentActiveBehavior = null; // Behavior finished, reset for next one
                finishedAttackTime = GameState.getInstance().getGameSeconds();
            } else {
                return; // If current behavior is still ongoing, stop further actions
            }
        }

        //Wait 0.5 seconds between attacks
        if (finishedAttackTime + 0.5 <= GameState.getInstance().getGameSeconds()) {
            // If no current behavior is active, find the next behavior to execute
            for (BossActionable bossActionable : bossBehaviourList) {
                // Attempt to execute the behavior, if available
                if (bossActionable.isAvailable(this)) {
                    boolean isCompleted = bossActionable.activateBehaviour(this);
                    if (!isCompleted) {
                        currentActiveBehavior = bossActionable; // Set this as the current active behavior
                        break; // Stop looking at other behaviors, only execute one at a time
                    }
                }
            }
        }
    }

    @Override
    protected void activateOnDeathEffects() {
        super.activateOnDeathEffects();
        this.gravitationalPull.setTransparancyAlpha(true, gravitationalPull.getTransparancyAlpha(), -0.075f);
    }

    // The spaceship only keeps the pull for one update, so this runs every tick and the pull stops when the boss dies
    private void pullPlayers() {
        for (SpaceShip spaceShip : PlayerManager.getInstance().getAllSpaceShips()) {
            if (!spaceShip.isVisible()) {
                continue;
            }
            float strength = spaceShip.getMovementSpeed() * getPullStrengthFraction(spaceShip);
            spaceShip.applyGravityPull(this.getCenterXCoordinate(), this.getCenterYCoordinate(), strength);
        }
    }

    // Squared, so the pull stays mild at a distance and climbs quickly close to the boss, like gravity
    private float getPullStrengthFraction(SpaceShip spaceShip) {
        float distanceX = spaceShip.getCenterXCoordinate() - this.getCenterXCoordinate();
        float distanceY = spaceShip.getCenterYCoordinate() - this.getCenterYCoordinate();
        float distance = (float) Math.sqrt(distanceX * distanceX + distanceY * distanceY);
        float closeness = 1 - Math.min(1, distance / pullFalloffDistance);
        return minimumPullStrengthFraction + (maximumPullStrengthFraction - minimumPullStrengthFraction) * closeness * closeness;
    }
}
