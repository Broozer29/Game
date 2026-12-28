package net.riezebos.bruus.tbd.game.util.collision;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.laserbeams.Laserbeam;
import net.riezebos.bruus.tbd.game.movement.Point;
import net.riezebos.bruus.tbd.guiboards.background.BackgroundObject;
import net.riezebos.bruus.tbd.visualsandaudio.data.image.RotationGeometry;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteAnimation;

import java.awt.*;
import java.awt.image.BufferedImage;

public class CollisionDetector {

    private static CollisionDetector instance = new CollisionDetector();
    private int threshold = 200;
    private int boardBlockThreshold = 2;

    private CollisionDetector() {

    }

    public static CollisionDetector getInstance() {
        return instance;
    }

    // Public method for GameObject vs. GameObject collision
    public CollisionInfo detectCollision(GameObject gameObject1, GameObject gameObject2) {
        // Objects should not collide with their owners
        if (isOwnerOrCreator(gameObject1, gameObject2) || isOwnerOrCreator(gameObject2, gameObject1)) {
            return null;
        }

        // The box test is much cheaper than the distance check, and most pairs fail it, so it runs first
        Rectangle r1 = gameObject1.getBounds();
        Rectangle r2 = gameObject2.getBounds();

        if (r1.intersects(r2) && isNearby(gameObject1, gameObject2, threshold)) {
            Point collisionPoint = checkPixelCollision(gameObject1, gameObject2);
            if (collisionPoint != null) {
                return new CollisionInfo(true, collisionPoint);
            }
        }
        return null;
    }

    //This should only be used when objects are designed to collide with their owner, only the YellowBoss and GravityBoss should call this! such behaviour as of now
    public CollisionInfo detectCollisionIgnoringOwnerRules(GameObject gameObject1, GameObject gameObject2) {
        Rectangle r1 = gameObject1.getBounds();
        Rectangle r2 = gameObject2.getBounds();

        if (r1.intersects(r2) && isNearby(gameObject1, gameObject2, threshold)) {
            Point collisionPoint = checkPixelCollision(gameObject1, gameObject2);
            if (collisionPoint != null) {
                return new CollisionInfo(true, collisionPoint);
            }
        }
        return null;
    }

    public CollisionInfo detectCollision(BackgroundObject bgo1, BackgroundObject bgo2) {
        // Objects should not collide with their owners
        Rectangle r1 = bgo1.getBounds();
        Rectangle r2 = bgo2.getBounds();

        if (r1.intersects(r2)) {
            Point collisionPoint = checkPixelCollision(bgo1, bgo2);
            if (collisionPoint != null) {
                return new CollisionInfo(true, collisionPoint);
            }
        }
        return null;
    }


    // Public method for GameObject vs. Laserbeam collision
    public CollisionInfo detectCollision(GameObject gameObject, Laserbeam laserbeam) {
        if (laserbeam.getOwner() != null && laserbeam.getOwner().equals(gameObject)) {
            return new CollisionInfo(false, null);
        }

        // Check collision with laser bodies
        for (SpriteAnimation laserSegment : laserbeam.getLaserBodies()) {
            if (!isNearby(gameObject, laserSegment, 50)) {
                continue; // Skip this segment
            }

            CollisionInfo collisionInfo = detectCollision(gameObject, laserSegment);
            if (collisionInfo.isCollided()) {
                return collisionInfo;
            }
        }

        return new CollisionInfo(false, null);
    }


    // Helper method to detect collision between a GameObject and a SpriteAnimation
    private CollisionInfo detectCollision(GameObject gameObject, SpriteAnimation spriteAnimation) {
        // First, check bounding boxes
        Rectangle gameObjectBounds = gameObject.getBounds();
        Rectangle spriteBounds = getSpriteBounds(spriteAnimation);

        if (gameObjectBounds.intersects(spriteBounds)) {
            // Perform pixel-perfect collision detection
            Point collisionPoint = checkPixelCollision(gameObject, spriteAnimation);
            if (collisionPoint != null) {
                return new CollisionInfo(true, collisionPoint);
            }
        }

        return new CollisionInfo(false, null);
    }

    // Private method to check if one GameObject is the owner or creator of another
    private boolean isOwnerOrCreator(GameObject gameObject1, GameObject gameObject2) {
        return gameObject1.getOwnerOrCreator() != null && gameObject1.getOwnerOrCreator().equals(gameObject2);
    }

    // A geometry means the image is the unrotated picture, drawn rotated: its size and solid pixels come from the geometry
    private Point checkPixelCollision(BufferedImage img1, RotationGeometry.Geometry geo1, int x1, int y1, BufferedImage img2, RotationGeometry.Geometry geo2, int x2, int y2) {
        if (img1 == null || img2 == null) {
            return null; // One of the images is missing; assume no collision
        }

        AlphaMask mask1 = geo1 == null ? AlphaMask.of(img1) : null;
        AlphaMask mask2 = geo2 == null ? AlphaMask.of(img2) : null;
        RotatedMask rotated1 = geo1 != null ? new RotatedMask(img1, geo1) : null;
        RotatedMask rotated2 = geo2 != null ? new RotatedMask(img2, geo2) : null;

        int w1 = geo1 != null ? geo1.width : img1.getWidth();
        int h1 = geo1 != null ? geo1.height : img1.getHeight();
        int w2 = geo2 != null ? geo2.width : img2.getWidth();
        int h2 = geo2 != null ? geo2.height : img2.getHeight();

        int xStart = Math.max(x1, x2);
        int yStart = Math.max(y1, y2);
        int xEnd = Math.min(x1 + w1, x2 + w2);
        int yEnd = Math.min(y1 + h1, y2 + h2);

        for (int y = yStart; y < yEnd; y++) {
            for (int x = xStart; x < xEnd; x++) {
                boolean solid1 = rotated1 != null ? rotated1.isSolid(x - x1, y - y1) : mask1.isOpaque(x - x1, y - y1);
                boolean solid2 = rotated2 != null ? rotated2.isSolid(x - x2, y - y2) : mask2.isOpaque(x - x2, y - y2);
                if (solid1 && solid2) {
                    return new Point(x, y);
                }
            }
        }
        return null;
    }

    // RotationGeometry.isSolid with the unrotated picture's cached alpha mask instead of getRGB, and the inverse rotation read once:
    // the same answer per pixel, without a pixel read and an allocation for every pixel tested
    private static final class RotatedMask {
        private final AlphaMask mask;
        private final RotationGeometry.Geometry geometry;
        private final int baseWidth;
        private final int baseHeight;
        private final double m00, m01, m02, m10, m11, m12;

        private RotatedMask(BufferedImage base, RotationGeometry.Geometry geometry) {
            this.mask = AlphaMask.of(base);
            this.geometry = geometry;
            this.baseWidth = base.getWidth();
            this.baseHeight = base.getHeight();
            this.m00 = geometry.inverse.getScaleX();
            this.m01 = geometry.inverse.getShearX();
            this.m02 = geometry.inverse.getTranslateX();
            this.m10 = geometry.inverse.getShearY();
            this.m11 = geometry.inverse.getScaleY();
            this.m12 = geometry.inverse.getTranslateY();
        }

        private boolean isSolid(int copyX, int copyY) {
            if (copyX < 0 || copyY < 0 || copyX >= geometry.width || copyY >= geometry.height) {
                return false;
            }
            double x = copyX + 0.5;
            double y = copyY + 0.5;
            int sourceX = (int) Math.floor(m00 * x + m01 * y + m02);
            int sourceY = (int) Math.floor(m10 * x + m11 * y + m12);
            if (sourceX < 0 || sourceY < 0 || sourceX >= baseWidth || sourceY >= baseHeight) {
                return false;
            }
            return mask.isOpaque(sourceX, sourceY);
        }
    }

    // Refactored pixel-perfect collision between two GameObjects
    private Point checkPixelCollision(GameObject gameObject1, GameObject gameObject2) {
        BufferedImage img1 = getGameObjectImage(gameObject1);
        BufferedImage img2 = getGameObjectImage(gameObject2);

        int x1 = getGameObjectXCoordinate(gameObject1);
        int y1 = getGameObjectYCoordinate(gameObject1);

        int x2 = getGameObjectXCoordinate(gameObject2);
        int y2 = getGameObjectYCoordinate(gameObject2);

        return checkPixelCollision(img1, getGameObjectGeometry(gameObject1), x1, y1, img2, getGameObjectGeometry(gameObject2), x2, y2);
    }

    private Point checkPixelCollision(BackgroundObject bgo1, BackgroundObject bgo2) {
        BufferedImage img1 = bgo1.getImage();
        BufferedImage img2 = bgo2.getImage();

        int x1 = bgo1.getXCoordinate();
        int y1 = bgo1.getYCoordinate();

        int x2 = bgo2.getXCoordinate();
        int y2 = bgo2.getYCoordinate();

        return checkPixelCollision(img1, null, x1, y1, img2, null, x2, y2);
    }

    // Refactored pixel-perfect collision between a GameObject and a SpriteAnimation
    private Point checkPixelCollision(GameObject gameObject, SpriteAnimation spriteAnimation) {
        BufferedImage gameObjectImage = getGameObjectImage(gameObject);
        BufferedImage spriteImage = spriteAnimation.getCurrentFrameImage(false); // Get rotated image

        int x1 = getGameObjectXCoordinate(gameObject);
        int y1 = getGameObjectYCoordinate(gameObject);

        int x2 = spriteAnimation.getXCoordinate();
        int y2 = spriteAnimation.getYCoordinate();

        return checkPixelCollision(gameObjectImage, getGameObjectGeometry(gameObject), x1, y1, spriteImage, null, x2, y2);
    }

    // Helper methods to get GameObject image and coordinates
    private BufferedImage getGameObjectImage(GameObject gameObject) {
        if (gameObject.getAnimation() != null) {
            return gameObject.getAnimation().getCurrentFrameImage(false);
        } else {
            return gameObject.getImage();
        }
    }

    private RotationGeometry.Geometry getGameObjectGeometry(GameObject gameObject) {
        return gameObject.getAnimation() != null ? gameObject.getAnimation().getCurrentGeometry() : gameObject.getDrawGeometry();
    }

    private int getGameObjectXCoordinate(GameObject gameObject) {
        return gameObject.getAnimation() != null ? gameObject.getAnimation().getXCoordinate() : gameObject.getXCoordinate();
    }

    private int getGameObjectYCoordinate(GameObject gameObject) {
        return gameObject.getAnimation() != null ? gameObject.getAnimation().getYCoordinate() : gameObject.getYCoordinate();
    }

    // Helper method to get the bounds of a SpriteAnimation
    private Rectangle getSpriteBounds(SpriteAnimation spriteAnimation) {
        int x = spriteAnimation.getXCoordinate();
        int y = spriteAnimation.getYCoordinate();
        BufferedImage image = spriteAnimation.getCurrentFrameImage(false); // Get rotated image
        int width = image.getWidth();
        int height = image.getHeight();
        return new Rectangle(x, y, width, height);
    }

    // Helper method to check if two GameObjects are nearby
    public boolean isNearby(GameObject gameObject1, GameObject gameObject2, int rangeThreshold) {
        if (!isWithinBoardBlockThreshold(gameObject1, gameObject2)) {
            return false;
        }
        int actualRangeUsed = rangeThreshold;
        if (isLargeObject(gameObject1) || isLargeObject(gameObject2)) {
            actualRangeUsed *= 4;
        }

        if (gameObject1.getWidth() > actualRangeUsed || gameObject1.getHeight() > actualRangeUsed) {
            actualRangeUsed = Math.max(gameObject1.getWidth(), gameObject1.getHeight());
        }

        if (gameObject2.getWidth() > actualRangeUsed || gameObject2.getHeight() > actualRangeUsed) {
            actualRangeUsed = Math.max(gameObject2.getWidth(), gameObject2.getHeight());
        }

        int x1 = getGameObjectXCoordinate(gameObject1);
        int y1 = getGameObjectYCoordinate(gameObject1);

        int x2 = getGameObjectXCoordinate(gameObject2);
        int y2 = getGameObjectYCoordinate(gameObject2);


        return isWithinRange(x1 - x2, y1 - y2, actualRangeUsed);
    }

    // Helper method to check if a GameObject and SpriteAnimation are nearby
    private boolean isNearby(GameObject gameObject, SpriteAnimation spriteAnimation, int rangeThreshold) {
        int x1 = getGameObjectXCoordinate(gameObject);
        int y1 = getGameObjectYCoordinate(gameObject);

        int x2 = spriteAnimation.getXCoordinate();
        int y2 = spriteAnimation.getYCoordinate();

        return isWithinRange(x1 - x2, y1 - y2, rangeThreshold);
    }

    // Same answer as Math.hypot(dx, dy) < range for whole numbers, without the slow square root
    private boolean isWithinRange(int dx, int dy, int range) {
        return (long) dx * dx + (long) dy * dy < (long) range * range;
    }

    // Helper method to check if two GameObjects are within board block threshold
    public boolean isWithinBoardBlockThreshold(GameObject gameObject1, GameObject gameObject2) {
        gameObject1.updateBoardBlock();
        gameObject2.updateBoardBlock();

        int blockDifference = Math.abs(gameObject1.getCurrentBoardBlock() - gameObject2.getCurrentBoardBlock());
        if (isLargeObject(gameObject1) || isLargeObject(gameObject2)) {
            return blockDifference <= boardBlockThreshold * 2;
        }
        return blockDifference <= boardBlockThreshold;
    }

    private boolean isLargeObject(GameObject gameObject) {
        if (gameObject.getWidth() >= 300 || gameObject.getHeight() >= 300) {
            return true;
        }
        return false;
    }

}
