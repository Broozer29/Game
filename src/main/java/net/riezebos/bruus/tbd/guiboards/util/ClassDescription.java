package net.riezebos.bruus.tbd.guiboards.util;

import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerClass;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerStats;

import java.util.HashMap;
import java.util.Map;

public class ClassDescription {

    private static final Map<PlayerClass, ClassDescription> cache = new HashMap<>();  // Static map to store instances

    private String title;
    private String description;
    private int maxHitpoints;
    private String difficulty;
    private String unlockCondition;
    private float attackSpeed;

    private ClassDescription(PlayerClass playerClass) {
        updateClassDescriptionBox(playerClass);
    }

    public static ClassDescription getInstance(PlayerClass playerClass) {
        if (!cache.containsKey(playerClass)) {
            cache.put(playerClass, new ClassDescription(playerClass));
        }
        return cache.get(playerClass);
    }

    private void updateClassDescriptionBox(PlayerClass playerClass) {
        title = "";
        description = "";
        switch (playerClass) {
            case FireFighter:
                title = "Fire Fighter";
                description = "The Fire Fighter utilizes a flamethrower to burn enemies nearby. The attacks of the Fire Fighter apply Ignite up to 3 times which damages enemies over time. " +
                        "The Fire Fighter specializes in applying damage over time effects but has a very short attack range.";
                maxHitpoints = PlayerStats.fireFighterHitpoints;
                difficulty = "Hard";
                attackSpeed = PlayerStats.fireFighterAttackSpeed;
                unlockCondition = "Defeat 2 bosses in a single run";
                break;
            case Captain:
                title = "Captain";
                description = "The Captain shoots laserbeams and uses a rapidly recharging EMP to destroy any nearby missiles or enemies. ";
                maxHitpoints = PlayerStats.captainBaseHitpoints;
                attackSpeed = PlayerStats.captainBaseAttackSpeed;
                difficulty = "Medium";
                break;
            case Carrier:
                title = "Carrier";
                description = "The Carrier cannot attack. The Carrier creates an armada of Protoss ships to fight around him. " +
                        "The Carrier can deploy a destructable beacon, Protoss ships will prioritize flying around the beacon. Switching gears allows the Carrier to rebuild destroyed Protoss ships or " +
                        "rapidly move away from danger.";
                maxHitpoints = PlayerStats.carrierBaseHitpoints;
                attackSpeed = PlayerStats.carrierBaseAttackSpeed;
                difficulty = "Easy";
                unlockCondition = "Encounter and defeat the Carrier boss";
                break;
            case Mutalisk:
                title = "Mutalisk";
                description = "There is no good Zerg but a dead one. This little goober being the exception. The Mutalisk is a biological creature and has no shields, but enjoys a strong constant health regeneration instead. The Mutalisk can spend hitpoints to dramatically increase the damage of Vile Eruption and use Bile to either restore health or deal damage by detonating it into Bile Bits.";
                maxHitpoints = PlayerStats.mutaliskBaseHitpoints;
                attackSpeed = PlayerStats.mutaliskBaseAttackSpeed;
                difficulty = "Very Difficult";
                unlockCondition = "Defeat the Final Boss as the Captain before defeating 2 bosses.";
            default:
                break;
        }
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }


    public void setDescription(String description) {
        this.description = description;
    }

    public int getMaxHitpoints() {
        return maxHitpoints;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getUnlockCondition() {
        return unlockCondition;
    }

    public Float getAttackSpeed() {
        return attackSpeed;
    }
}
