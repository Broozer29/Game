package net.riezebos.bruus.tbd.game.gameobjects.neutral.interactable;

import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.gamestate.GameState;
import net.riezebos.bruus.tbd.game.movement.MovementConfiguration;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteAnimationConfiguration;

public class BioMassOrb extends Interactable {

    public static float defaultMovementSpeed = 0.3f; //drifts slightly
    public static int maxBounces = 2;
    public static double lifetimeSeconds = 6;
    public static float minimumTransparancyAlpha = 0.3f; //alpha right before the orb dissipates

    private float healAmount;
    private double spawnTime;
    private boolean activated = false;

    public BioMassOrb(SpriteAnimationConfiguration spriteAnimationConfiguration, MovementConfiguration movementConfiguration, float healAmount) {
        super(spriteAnimationConfiguration, movementConfiguration);
        this.healAmount = healAmount;
        this.spawnTime = GameState.getInstance().getGameSeconds();
    }

    @Override
    public void activateObject(SpaceShip activator) {
        if (!activated) {
            activated = true;
            activator.heal(healAmount, true);
            this.setVisible(false);
        }
    }

    @Override
    public void updateObject() {
        double currentTime = GameState.getInstance().getGameSeconds();
        if (currentTime - spawnTime >= lifetimeSeconds) {
            this.setVisible(false);
            return;
        }

        //Fade out over the lifetime, so orbs that are about to dissipate stand out from ones that just spawned in
        float lifetimeLeft = (float) (1 - (currentTime - spawnTime) / lifetimeSeconds);
        this.setTransparancyAlpha(false, minimumTransparancyAlpha + (1 - minimumTransparancyAlpha) * lifetimeLeft, 0);
    }
}
