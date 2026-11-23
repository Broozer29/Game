package net.riezebos.bruus.tbd.game.movement;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.movement.pathfinders.BouncingPathFinder;
import net.riezebos.bruus.tbd.game.movement.pathfinders.OrbitPathFinder;
import net.riezebos.bruus.tbd.game.util.OutOfBoundsCalculator;
import net.riezebos.bruus.tbd.visualsandaudio.objects.Sprite;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

public class GameObjectMover {

    //Fraction of the push/pull velocity that remains after each frame. The total distance travelled is about strength / (1 - damping)
    public static float externalForceDamping = 0.85f;

    private static final GameObjectMover instance = new GameObjectMover();

    private GameObjectMover() {
    }

    public static GameObjectMover getInstance() {
        return instance;
    }

    private boolean shouldUpdatePathSettings(GameObject gameObject) {

        MovementConfiguration moveConfig = gameObject.getMovementConfiguration();
        boolean bool = false;
        bool =
                moveConfig.getCurrentPath() == null ||
                        moveConfig.getPathFinder().shouldRecalculatePath(gameObject) ||
                        moveConfig.getMovementSpeed() != moveConfig.getLastUsedMovementSpeed();
        return bool; //This returns TRUE, and thus a new path is generated
    }

    public void moveGameObject(GameObject gameObject, MovementConfiguration moveConfig) {
        if (gameObject.getCurrentLocation() != null && moveConfig.getCurrentLocation() == null) {
            moveConfig.setCurrentLocation(gameObject.getCurrentLocation());
        }

        if (shouldUpdatePathSettings(gameObject)) {
            updatePath(gameObject, moveConfig);
        }
        handleNextWaypointRemoval(moveConfig);
        if (moveConfig.getPathFinder() instanceof BouncingPathFinder) {
            handleBouncingPathFinder(gameObject, moveConfig);
        }
        moveTowardsNextPoint(gameObject, moveConfig);
        applyExternalForce(gameObject, moveConfig);

        handleAdditionalBehaviors(gameObject, moveConfig);
    }

    private void updatePath(GameObject gameObject, MovementConfiguration moveConfig) {
        moveConfig.setCurrentPath(moveConfig.getPathFinder().findPath(gameObject));
        moveConfig.setLastUsedMovementSpeed(moveConfig.getMovementSpeed());
    }

    private boolean handleNextWaypointRemoval(MovementConfiguration moveConfig) {
        // If reached the next point, remove it from the path
        if (!moveConfig.getCurrentPath().getWaypoints().isEmpty() &&
                moveConfig.getCurrentLocation().equals(moveConfig.getCurrentPath().getWaypoints().get(0))) {
            moveConfig.getCurrentPath().getWaypoints().remove(0);
            return true;
        }
        return false;
    }

    private void handleBouncingPathFinder(GameObject gameObject, MovementConfiguration moveConfig) {
        if (!((BouncingPathFinder) moveConfig.getPathFinder()).isAllowedToBounce()) {
            return; //Should maybe be "setVisible(false);
        }

        Direction newDirection = ((BouncingPathFinder) moveConfig.getPathFinder())
                .getNewDirection(gameObject, moveConfig.getRotation());
        if (newDirection != moveConfig.getRotation()) {
            moveConfig.setDirection(newDirection);
            updatePath(gameObject, moveConfig);
            ((BouncingPathFinder) moveConfig.getPathFinder()).increaseBounce();
        }
    }

    private void moveTowardsNextPoint(GameObject gameObject, MovementConfiguration moveConfig) {
        if (gameObject.isAllowedToMove() && !moveConfig.getCurrentPath().getWaypoints().isEmpty()) {
            gameObject.updateCurrentLocation(moveConfig.getCurrentPath().getWaypoints().get(0));
            gameObject.setXCoordinate(moveConfig.getCurrentPath().getWaypoints().get(0).getX());
            gameObject.setYCoordinate(moveConfig.getCurrentPath().getWaypoints().get(0).getY());
            moveConfig.setStepsTaken(moveConfig.getStepsTaken() + 1);
            moveConfig.getCurrentLocation().setX(gameObject.getXCoordinate());
            moveConfig.getCurrentLocation().setY(gameObject.getYCoordinate());
        }
    }

    //*****************PUSH AND PULL*******************************

    public void pullObjectTowards(GameObject gameObject, int xCoordinate, int yCoordinate, float strength) {
        pullObjectTowards(gameObject, xCoordinate, yCoordinate, strength, 0);
    }

    //Pulls the object towards the given point. The object never ends up closer than minimumDistance (center to center) to that point.
    //strength is the starting velocity in pixels per frame, it slows down by externalForceDamping every frame.
    public void pullObjectTowards(GameObject gameObject, int xCoordinate, int yCoordinate, float strength, float minimumDistance) {
        if (!canBeMovedByExternalForce(gameObject) || strength <= 0) {
            return;
        }

        float directionX = xCoordinate - gameObject.getCenterXCoordinate();
        float directionY = yCoordinate - gameObject.getCenterYCoordinate();
        float distance = (float) Math.sqrt(directionX * directionX + directionY * directionY);
        if (distance == 0) {
            return; //Already on the point, there is no direction to pull in
        }

        //Cap the starting velocity so the total travelled distance never brings the object within minimumDistance
        float maxTravelDistance = distance - minimumDistance;
        if (maxTravelDistance <= 0) {
            return;
        }
        float velocity = Math.min(strength, maxTravelDistance * (1 - externalForceDamping));

        gameObject.setExternalForceRemainder(0, 0);
        gameObject.setExternalForceVelocity((directionX / distance) * velocity, (directionY / distance) * velocity);
    }

    //Pushes the object away from the given point. strength is the starting velocity in pixels per frame.
    public void pushObjectFrom(GameObject gameObject, int xCoordinate, int yCoordinate, float strength) {
        if (!canBeMovedByExternalForce(gameObject) || strength <= 0) {
            return;
        }

        float directionX = gameObject.getCenterXCoordinate() - xCoordinate;
        float directionY = gameObject.getCenterYCoordinate() - yCoordinate;
        float distance = (float) Math.sqrt(directionX * directionX + directionY * directionY);
        if (distance == 0) {
            //Same default as the SpaceShip knockback
            directionX = -1;
            directionY = 0;
            distance = 1;
        }

        gameObject.setExternalForceRemainder(0, 0);
        gameObject.setExternalForceVelocity((directionX / distance) * strength, (directionY / distance) * strength);
    }

    private boolean canBeMovedByExternalForce(GameObject gameObject) {
        if (gameObject == null || !gameObject.isVisible() || !gameObject.isAllowedToMove() || gameObject.getMovementConfiguration() == null) {
            return false;
        }
        //Orbiting objects get their movement from the object they orbit, pushing or pulling them would break the orbit
        return !(gameObject.getMovementConfiguration().getPathFinder() instanceof OrbitPathFinder);
    }

    private void applyExternalForce(GameObject gameObject, MovementConfiguration moveConfig) {
        if (!gameObject.isExternalForceActive()) {
            return;
        }

        //Positions are whole pixels, so keep the leftover fraction for the next frame
        float totalX = gameObject.getExternalForceRemainderX() + gameObject.getExternalForceVelocityX();
        float totalY = gameObject.getExternalForceRemainderY() + gameObject.getExternalForceVelocityY();
        int deltaX = (int) totalX;
        int deltaY = (int) totalY;
        gameObject.setExternalForceRemainder(totalX - deltaX, totalY - deltaY);

        if (deltaX != 0 || deltaY != 0) {
            shiftObjectAndPath(gameObject, moveConfig, deltaX, deltaY);
        }

        float newVelocityX = gameObject.getExternalForceVelocityX() * externalForceDamping;
        float newVelocityY = gameObject.getExternalForceVelocityY() * externalForceDamping;
        if (Math.abs(newVelocityX) < 0.01f && Math.abs(newVelocityY) < 0.01f) {
            gameObject.stopExternalForce();
        } else {
            gameObject.setExternalForceVelocity(newVelocityX, newVelocityY);
        }
    }

    //Moves the object and its entire remaining path by the same offset, so it continues its route from the new position
    //instead of snapping back to the old one.
    private void shiftObjectAndPath(GameObject gameObject, MovementConfiguration moveConfig, int deltaX, int deltaY) {
        //The current location is the same Point instance as the waypoint that was just moved to, so track which
        //instances were already shifted to avoid shifting a shared Point twice
        Set<Point> shiftedPoints = Collections.newSetFromMap(new IdentityHashMap<>());

        if (moveConfig.getCurrentPath() != null) {
            for (Point waypoint : moveConfig.getCurrentPath().getWaypoints()) {
                shiftPoint(waypoint, deltaX, deltaY, shiftedPoints);
            }
        }
        shiftPoint(moveConfig.getCurrentLocation(), deltaX, deltaY, shiftedPoints);
        shiftPoint(moveConfig.getDestination(), deltaX, deltaY, shiftedPoints);

        gameObject.setXCoordinate(gameObject.getXCoordinate() + deltaX);
        gameObject.setYCoordinate(gameObject.getYCoordinate() + deltaY);
    }

    private void shiftPoint(Point point, int deltaX, int deltaY, Set<Point> shiftedPoints) {
        if (point == null || !shiftedPoints.add(point)) {
            return;
        }
        point.setX(point.getX() + deltaX);
        point.setY(point.getY() + deltaY);
    }

    private void handleAdditionalBehaviors(GameObject gameObject, MovementConfiguration moveConfig) {
        gameObject.rotateAfterMovement();


        if (moveConfig.getPathFinder() instanceof OrbitPathFinder) {
            adjustOrbitPath(moveConfig);
        }

        if (OutOfBoundsCalculator.isOutOfBounds(gameObject) && !(moveConfig.getPathFinder() instanceof BouncingPathFinder)) {
            gameObject.setVisible(false);
            gameObject.setAllowedToMove(false);
        }
    }


    private void adjustOrbitPath(MovementConfiguration moveConfig) {
        OrbitPathFinder pathFinder = (OrbitPathFinder) moveConfig.getPathFinder();
        Sprite target = pathFinder.getTarget();
        int deltaX = target.getCenterXCoordinate() - moveConfig.getLastKnownTargetX();
        int deltaY = target.getCenterYCoordinate() - moveConfig.getLastKnownTargetY();

        if (deltaX != 0 || deltaY != 0) {
            moveConfig.setLastKnownTargetX(target.getCenterXCoordinate());
            moveConfig.setLastKnownTargetY(target.getCenterYCoordinate());
            pathFinder.adjustPathForTargetMovement(moveConfig.getCurrentPath(), deltaX, deltaY);
        }
    }
}