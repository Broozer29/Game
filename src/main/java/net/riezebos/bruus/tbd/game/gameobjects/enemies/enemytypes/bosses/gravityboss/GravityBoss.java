package net.riezebos.bruus.tbd.game.gameobjects.enemies.enemytypes.bosses.gravityboss;

import net.riezebos.bruus.tbd.game.gameobjects.enemies.Enemy;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.EnemyConfiguration;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.enemytypes.bosses.BossActionable;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerManager;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.gamestate.GameState;
import net.riezebos.bruus.tbd.game.movement.MovementConfiguration;
import net.riezebos.bruus.tbd.game.util.WithinVisualBoundariesCalculator;
import net.riezebos.bruus.tbd.visualsandaudio.data.image.ImageEnums;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteAnimation;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteAnimationConfiguration;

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

    // The pull as a fraction of each player's own movement speed. Below 1, so the player can always move away.
    // Relative to the player's speed, so movement speed items or the slower Carrier don't change the balance
    private float pullStrengthFraction = 0.75f;

    public GravityBoss(SpriteAnimationConfiguration spriteConfiguration, EnemyConfiguration enemyConfiguration, MovementConfiguration movementConfiguration) {
        super(spriteConfiguration, enemyConfiguration, movementConfiguration);

        SpriteAnimationConfiguration destroyedExplosionfiguration = new SpriteAnimationConfiguration(spriteConfiguration.getSpriteConfiguration(), 2, false);
        destroyedExplosionfiguration.getSpriteConfiguration().setImageType(ImageEnums.BossExplosion);
        destroyedExplosionfiguration.getSpriteConfiguration().setScale(4);
        this.destructionAnimation = new SpriteAnimation(destroyedExplosionfiguration);
        this.allowedVisualsToRotate = false;
        this.knockbackStrength = 10; // Moderate, so the player can regain control after bumping into it
        this.setAllowedToMove(false); // Warps into the centre and stays there

        finishedAttackTime = GameState.getInstance().getGameSeconds();

        // The behaviours are added here once they exist, see the design doc

        bossBehaviourList = bossBehaviourList.stream()
                .sorted(Comparator.comparingInt(BossActionable::getPriority).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public void fireAction() {
        if (WithinVisualBoundariesCalculator.isWithinBoundaries(this)) {
            this.allowedToFire = true; // Boss is allowed to fire
        }

        if (allowedToFire && this.isVisible() && this.getCurrentHitpoints() > 0) {
            pullPlayers();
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

    // The spaceship only keeps the pull for one update, so this runs every tick and the pull stops when the boss dies
    private void pullPlayers() {
        for (SpaceShip spaceShip : PlayerManager.getInstance().getAllSpaceShips()) {
            if (!spaceShip.isVisible()) {
                continue;
            }
            float strength = spaceShip.getMovementSpeed() * pullStrengthFraction;
            spaceShip.applyGravityPull(this.getCenterXCoordinate(), this.getCenterYCoordinate(), strength);
        }
    }
}
