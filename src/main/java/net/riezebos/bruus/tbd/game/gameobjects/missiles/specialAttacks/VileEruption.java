package net.riezebos.bruus.tbd.game.gameobjects.missiles.specialAttacks;

import net.riezebos.bruus.tbd.game.gameobjects.GameObject;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.Enemy;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.EnemyManager;
import net.riezebos.bruus.tbd.game.gameobjects.enemies.enums.EnemyCategory;
import net.riezebos.bruus.tbd.game.items.ItemEnums;
import net.riezebos.bruus.tbd.game.items.PlayerInventory;
import net.riezebos.bruus.tbd.game.items.items.mutalisk.VileEruptionPull;
import net.riezebos.bruus.tbd.game.movement.GameObjectMover;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteAnimationConfiguration;

public class VileEruption extends SpecialAttack {

    private float pullRangeModifier = 0.85f;
    private int pullMinimumDistance = 40;

    private float pullStrength = 0; //0 means no pull
    private boolean hasPulled = false;

    public VileEruption(SpriteAnimationConfiguration spriteAnimationConfiguration, SpecialAttackConfiguration specialAttackConfiguration) {
        super(spriteAnimationConfiguration, specialAttackConfiguration);
        appliesOnHitEffects = true;

        VileEruptionPull vileEruptionPull = (VileEruptionPull) PlayerInventory.getInstance().getItemFromInventoryIfExists(ItemEnums.CentripetalExplosion);
        if (vileEruptionPull != null) {
            pullStrength = VileEruptionPull.pullStrength + ((vileEruptionPull.getQuantity() - 1) * (VileEruptionPull.pullStrength * (1 + VileEruptionPull.pullRangeModifierBonus * vileEruptionPull.getQuantity())));
            pullRangeModifier += (vileEruptionPull.getQuantity() - 1) * VileEruptionPull.pullRangeModifierBonus;
        }
    }

    @Override
    public void updateSpecialAttack() {
        //Pull once, on the first update, so the attack has its final position and size
        if (!hasPulled) {
            hasPulled = true;
            if (pullStrength > 0) {
                pullEnemiesTowardsCenter();
            }
        }
    }

    private void pullEnemiesTowardsCenter() {
        int centerX = this.getCenterXCoordinate();
        int centerY = this.getCenterYCoordinate();
        //The animation is circular, so the pull range is a circle as well
        float pullRadius = this.getWidth() * pullRangeModifier;

        for (Enemy enemy : EnemyManager.getInstance().getEnemies()) {
            EnemyCategory enemyCategory = enemy.getEnemyType().getEnemyCategory();
            if (!enemy.isVisible() || enemy.getCurrentHitpoints() <= 0 ||
                    enemyCategory.equals(EnemyCategory.Boss) || enemyCategory.equals(EnemyCategory.MiniBoss)) {
                continue;
            }

            float distanceX = enemy.getCenterXCoordinate() - centerX;
            float distanceY = enemy.getCenterYCoordinate() - centerY;
            float distance = (float) Math.sqrt(distanceX * distanceX + distanceY * distanceY);
            if (distance > pullRadius || distance == 0) {
                continue;
            }

            float minimumDistance = calculateMinimumDistance(enemy, distanceX / distance, distanceY / distance);
            GameObjectMover.getInstance().pullObjectTowards(enemy, centerX, centerY, pullStrength, minimumDistance);
        }
    }

    private float calculateMinimumDistance(GameObject enemy, float directionX, float directionY) {
        int ownerWidth = ownerOrCreator != null ? ownerOrCreator.getWidth() : 0;
        int ownerHeight = ownerOrCreator != null ? ownerOrCreator.getHeight() : 0;
        float halfWidths = (ownerWidth + enemy.getWidth()) / 2f + pullMinimumDistance;
        float halfHeights = (ownerHeight + enemy.getHeight()) / 2f + pullMinimumDistance;

        float distanceToClearX = directionX != 0 ? halfWidths / Math.abs(directionX) : Float.MAX_VALUE;
        float distanceToClearY = directionY != 0 ? halfHeights / Math.abs(directionY) : Float.MAX_VALUE;
        return Math.min(distanceToClearX, distanceToClearY);
    }
}
