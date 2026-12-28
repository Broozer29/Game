package net.riezebos.bruus.tbd.game.gameobjects.enemies.enemytypes.bosses.gravityboss.behaviour;


import net.riezebos.bruus.tbd.game.gameobjects.enemies.Enemy;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.enemytypes.bosses.BossActionable;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.enemytypes.bosses.gravityboss.GravityBoss;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.MissileManager;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.laserbeams.AngledLaserBeam;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.laserbeams.Laserbeam;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.laserbeams.LaserbeamConfiguration;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.laserbeams.LaserbeamIndicator;
import net.riezebos.bruus.tbd.game.gamestate.GameState;
import net.riezebos.bruus.tbd.game.movement.Point;
import net.riezebos.bruus.tbd.game.util.WithinVisualBoundariesCalculator;
import net.riezebos.bruus.tbd.visualsandaudio.data.audio.AudioManager;
import net.riezebos.bruus.tbd.visualsandaudio.data.audio.enums.AudioEnums;
import net.riezebos.bruus.tbd.visualsandaudio.data.image.ImageEnums;
import net.riezebos.bruus.tbd.visualsandaudio.objects.AnimationManager;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteAnimation;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteAnimationConfiguration;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteConfiguration;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class GravityBossRotatingLaserbeam implements BossActionable {
    private double lastAttackedTime = 0;
    private double attackCooldown = 15; // Placeholder value
    private int priority = 4; // Placeholder value
    private double startedFiringTime = 0;
    private int attackDuration = 5; // Placeholder value, same as the Space Station
    private boolean isFiringLaserbeams = false;

    // One starting angle per laserbeam, add an angle for an extra laserbeam
    private List<Integer> startingAngleDegrees = new ArrayList<>(List.of(0, 120, 240));
    private List<Double> currentAngleDegrees = new ArrayList<>();
    private float rotationPerUpdate = 0.7f; // Placeholder value, degrees added to every laserbeam each update. Negative turns the other way
    private int laserbeamBodyAmount = 25;

    private List<Laserbeam> laserbeamList = new LinkedList<>();
    private SpriteAnimation chargingAnimation;
    private List<LaserbeamIndicator> laserbeamIndicators = new LinkedList<>();

    public GravityBossRotatingLaserbeam() {
        createChargingAnimation();
    }

    @Override
    public boolean activateBehaviour(Enemy enemy) {
        double currentTime = GameState.getInstance().getGameSeconds();

        if (enemy.isAllowedToFire() && currentTime >= lastAttackedTime + attackCooldown && WithinVisualBoundariesCalculator.isWithinBoundaries(enemy)) {

            //Charging up/preparing to attack phase
            if (!chargingAnimation.isPlaying() && !isFiringLaserbeams) {
                resetAngles();
                updateChargingAnimationLocation(enemy);
                chargingAnimation.refreshAnimation();
                AnimationManager.getInstance().addUpperAnimation(chargingAnimation);
                enemy.setAttacking(true);
                AudioManager.getInstance().addAudio(AudioEnums.ChargingLaserbeam);

                createLaserbeamIndicators(enemy);

                for (LaserbeamIndicator laserbeamIndicator : laserbeamIndicators) {
                    MissileManager.getInstance().addLaserbeamIndicator(laserbeamIndicator);
                }
            }

            // The beams already rotate while charging, so the indicators show exactly where the beams will appear
            if (!isFiringLaserbeams) {
                rotateAngles();
            }
            updateChargingAnimationLocation(enemy);

            if (!laserbeamIndicators.isEmpty()) {
                updateLaserbeamIndicators(enemy);
            }


            if (chargingAnimation.isPlaying() && !isFiringLaserbeams &&
                    chargingAnimation.getCurrentFrame() == chargingAnimation.getTotalFrames() - 1) {
                createLaserbeams(enemy);
                updateLaserbeamCoordinates(enemy);
                isFiringLaserbeams = true;
                startedFiringTime = currentTime;

                for (LaserbeamIndicator laserbeamIndicator : laserbeamIndicators) {
                    laserbeamIndicator.setActive(false);
                }
                laserbeamIndicators.clear();
            }

        }

        //Attacking phase
        if (isFiringLaserbeams) {
            rotateAngles();
            updateLaserbeamCoordinates(enemy);
            if (attackIsFinished(currentTime)) {
                for (Laserbeam laserbeam : laserbeamList) {
                    laserbeam.setVisible(false);
                }
                laserbeamList.clear();
                enemy.setAttacking(false);
                isFiringLaserbeams = false;
                lastAttackedTime = currentTime;
                return true;
            }
            return false;
        }

        return isFiringLaserbeams;
    }

    private boolean attackIsFinished(double currenttime) {
        return currenttime >= startedFiringTime + attackDuration;
    }

    private void resetAngles() {
        currentAngleDegrees.clear();
        for (int startingAngle : startingAngleDegrees) {
            currentAngleDegrees.add((double) startingAngle);
        }
    }

    // Turns every laserbeam by rotationPerUpdate, wrapping around below 0 and above 360
    private void rotateAngles() {
        for (int i = 0; i < currentAngleDegrees.size(); i++) {
            double newAngle = currentAngleDegrees.get(i) + rotationPerUpdate;
            if (newAngle < 0) {
                newAngle += 360;
            } else if (newAngle > 360) {
                newAngle -= 360;
            }
            currentAngleDegrees.set(i, newAngle);
        }
    }

    // Laserbeams and indicators draw from their top-left corner, so they start half a body width up and left of the centre
    private Point getLaserbeamOriginPoint(Enemy enemy) {
        return new Point(enemy.getCenterXCoordinate() - Laserbeam.bodyWidth / 2,
                enemy.getCenterYCoordinate() - Laserbeam.bodyWidth / 2);
    }

    private void createLaserbeams(Enemy enemy) {
        for (int i = 0; i < currentAngleDegrees.size(); i++) {
            LaserbeamConfiguration laserbeamConfiguration = new LaserbeamConfiguration(false, enemy.getDamage() / 2);
            laserbeamConfiguration.setAmountOfLaserbeamSegments(laserbeamBodyAmount);
            laserbeamConfiguration.setOriginPoint(getLaserbeamOriginPoint(enemy));
            laserbeamConfiguration.setAngleDegrees(currentAngleDegrees.get(i));

            Laserbeam laserbeam = new AngledLaserBeam(laserbeamConfiguration);
            laserbeamList.add(laserbeam);
            laserbeam.setOwner(enemy);
            MissileManager.getInstance().addLaserBeam(laserbeam);
        }
    }

    private void updateLaserbeamCoordinates(Enemy enemy) {
        for (int i = 0; i < laserbeamList.size(); i++) {
            laserbeamList.get(i).setAngleDegrees(currentAngleDegrees.get(i));
            laserbeamList.get(i).setOriginPoint(getLaserbeamOriginPoint(enemy));
        }
    }

    private void createLaserbeamIndicators(Enemy enemy) {
        Point origin = getLaserbeamOriginPoint(enemy);
        int distance = (laserbeamBodyAmount + 2) * Laserbeam.bodyWidth;
        for (int i = 0; i < currentAngleDegrees.size(); i++) {
            int angle = Math.toIntExact(Math.round(currentAngleDegrees.get(i)));
            LaserbeamIndicator indicator = new LaserbeamIndicator(origin.getX(), origin.getY(), angle, distance, enemy);
            laserbeamIndicators.add(indicator);
        }
    }

    private void updateLaserbeamIndicators(Enemy enemy) {
        Point origin = getLaserbeamOriginPoint(enemy);
        int distance = (laserbeamBodyAmount + 2) * Laserbeam.bodyWidth;
        for (int i = 0; i < laserbeamIndicators.size(); i++) {
            laserbeamIndicators.get(i).setCurrentAngleDegrees(currentAngleDegrees.get(i), distance);
            laserbeamIndicators.get(i).setStartingXCoordinate(origin.getX());
            laserbeamIndicators.get(i).setStartingYCoordinate(origin.getY());
        }
    }

    private void createChargingAnimation() {
        SpriteConfiguration spriteConfiguration = new SpriteConfiguration();
        spriteConfiguration.setScale(1);
        spriteConfiguration.setxCoordinate(0);
        spriteConfiguration.setyCoordinate(0);
        spriteConfiguration.setImageEnum(ImageEnums.LaserbeamCharging);

        SpriteAnimationConfiguration spriteAnimationConfiguration = new SpriteAnimationConfiguration(spriteConfiguration, 10, false);
        chargingAnimation = new SpriteAnimation(spriteAnimationConfiguration);
    }

    // The charging animation sits on the boss centre, where all laserbeams start
    private void updateChargingAnimationLocation(Enemy enemy) {
        chargingAnimation.setCenterCoordinates(enemy.getCenterXCoordinate(), enemy.getCenterYCoordinate());
    }

    @Override
    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    @Override
    public boolean isAvailable(Enemy enemy) {
        if (enemy instanceof GravityBoss gravityBoss) {
            return gravityBoss.isAllowedToFire()
                    && GameState.getInstance().getGameSeconds() >= lastAttackedTime + attackCooldown
                    && WithinVisualBoundariesCalculator.isWithinBoundaries(gravityBoss);
        }
        return false;
    }

}
