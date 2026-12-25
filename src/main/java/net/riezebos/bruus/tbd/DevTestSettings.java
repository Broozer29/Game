package net.riezebos.bruus.tbd;

public class DevTestSettings {

    public static boolean blockDirectors = false; // if true: prevents ALL enemies from spawning
    public static boolean blockMusic = false; // if true: does NOT activate music during levels, making it impossible to
                                              // end the level too and breaks localfiles audio
    public static boolean useItunes = false;
    public static boolean macOSPlayerUsesSpotify = false; // if true: the macOS media player controls the Spotify desktop app instead of Apple Music
    public static boolean useWindowsSpotify = false; // if true: music comes from the Spotify desktop app on Windows, through the Windows media controls
    public static boolean stressTestSpawns = false; // if true: directors receive 5x spawn credits, for memory and performance test runs
    public static boolean enablePlayerMovingPastBoundaries = false; // if true: allow the player to move outside the
                                                                    // screen
    public static boolean devTestMuteMode = false; // if true: mutes all audio after starting a level
    public static boolean onlyBossLevels = false; // if true: all levels are boss levels
    public static boolean infiniteMoney = false; // if true: add 9999999 money to the inventory
    public static boolean freeReroll = false; // if true; set reroll discount to 99
    public static boolean spawnTargetDummy = false; // if true, spawns a target dummy at the start of a level
    public static boolean instantlySpawnPortal = false; // spawns a portla at the start of the level
    public static boolean enablePortalCheatKey = false; // If true, pressing Y spawns the portal (ends the level); off so Y can be bound to an action
    public static boolean instaKill = false; // multiplies basedamage by 100
    public static boolean playerIsImmune = false ; // makes the player invincible by preventing takeDamage being executed
    public static boolean alloweSuicidebutton = false; // Enables the suicide button, causing 9999999 damage to the
                                                       // player(s)
    public static boolean rollFullShop = false; // If true, all 3 rows in the shop are available
    public static boolean exportPerformanceLogs = false; // If true, exports logs after each level to help analyze performance
    public static boolean exportCachePerformance = false;
    public static boolean enableMutalisk = false; // If true, enables the mutalisk class
    public static boolean enableDirectShopAccess = false; // If true, enables direct access to the shop
    public static boolean disableImageCacheBudget = false; // If true, the rotated/resized image cache has no memory budget and never evicts, to compare old and new behaviour
    public static boolean verifyRotateWhileDrawing = false; // If true, every rotation of a sprite kind that is drawn rotated is also checked against the real rotated copy (logs rotate-verify MISMATCH)

    public static boolean testFinalBossMode = false; // If true, spawns the final boss instead of any other boss
    public static boolean enableAlarakBarker = false;

    public static boolean enablePlayerRevivers = false; // todo dit is nog bugged en crashed wanneer het true is, vereist een lading bug fixes, misschien niet overwegen om dit te introduceren als feature
}
