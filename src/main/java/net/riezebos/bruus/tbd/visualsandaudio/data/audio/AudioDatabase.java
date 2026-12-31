package net.riezebos.bruus.tbd.visualsandaudio.data.audio;

import net.riezebos.bruus.tbd.game.util.performancelogger.PerformanceLogger;
import net.riezebos.bruus.tbd.game.util.performancelogger.PerformanceLoggerManager;
import net.riezebos.bruus.tbd.visualsandaudio.data.audio.enums.AudioEnums;
import net.riezebos.bruus.tbd.visualsandaudio.data.audio.enums.MusicPlace;
import net.riezebos.bruus.tbd.visualsandaudio.data.audio.enums.MusicTrack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AudioDatabase {

    private static AudioDatabase instance = new AudioDatabase();
    private PerformanceLogger performanceLogger = null;

    private List<AudioEnums> clipsWithThresholds = new ArrayList<>();

    private List<CustomAudioClip> allActiveClips = new ArrayList<>();

    private Map<AudioEnums, List<CustomAudioClip>> audioClipsMap = new HashMap<>();

    //One pooled clip per song that is not a LEVEL song; level songs get a fresh clip for each play
    private Map<MusicTrack, List<CustomAudioClip>> musicClipsMap = new HashMap<>();

    private Map<AudioEnums, Integer> clipSizeConfig = new HashMap<>() {{
        put(AudioEnums.GodRunDetected, 1);
        put(AudioEnums.GenericError, 3);
        put(AudioEnums.ScarabExplosion, 2);
        put(AudioEnums.CoinCollected, 2);
        put(AudioEnums.AchievementUnlocked, 2);
        put(AudioEnums.QueenDeath, 2);
        put(AudioEnums.OverlordDeath, 2);
        put(AudioEnums.MutaliskBirth, 2);
        put(AudioEnums.MutaliskDeath, 3);
        put(AudioEnums.ProtossShipDeath, 5);
        put(AudioEnums.ClassCarrierSlowingDown, 4);
        put(AudioEnums.ClassCarrierSpeedingUp, 2);
        put(AudioEnums.DistressCall, 1);

        put(AudioEnums.FinalBossMock1, 1);
        put(AudioEnums.FinalBossMock2, 1);
        put(AudioEnums.FinalBossMock3, 1);
        put(AudioEnums.FinalBossMock4, 1);
        put(AudioEnums.FinalBossMock5, 1);
        put(AudioEnums.FinalBossMock6, 1);
        put(AudioEnums.FinalBossMock7, 1);
        put(AudioEnums.FinalBossMock8, 1);
        put(AudioEnums.FinalBossGreeting, 1);
        put(AudioEnums.FinalBossTaunt1, 1);
        put(AudioEnums.FinalBossTaunt2, 1);
        put(AudioEnums.FinalBossTaunt3, 1);
        put(AudioEnums.FinalBossTaunt4WhenLowHp, 1);
        put(AudioEnums.FinalBossPhaseTransition1, 1);
        put(AudioEnums.FinalBossPhaseTransition2, 1);
        put(AudioEnums.FinalBossPhaseTransition3, 1);
        put(AudioEnums.FinalBossPhaseTransition4, 1);
        put(AudioEnums.FinalBossPhaseTransition5, 1);
        put(AudioEnums.FinalBossOh, 1);
        put(AudioEnums.FinalBossManyBulletsTaunt1, 1);
        put(AudioEnums.FinalBossManyBulletsTaunt2, 1);
        put(AudioEnums.FinalBossManyBulletsTaunt3, 1);
        put(AudioEnums.FinalBossFemaleGreeting, 1);
        put(AudioEnums.FinalBossFemaleIdk1, 1);
        put(AudioEnums.FinalBossFemaleIdk2, 1);
        put(AudioEnums.FinalBossFemaleMock1, 1);
        put(AudioEnums.FinalBossFemaleMock2, 1);
        put(AudioEnums.FinalBossFemaleMock3, 1);
        put(AudioEnums.FinalBossFemaleMock4, 1);
        put(AudioEnums.FinalBossFemaleMock5, 1);
        put(AudioEnums.FinalBossFemalePhaseTransition1, 1);
        put(AudioEnums.FinalBossFemalePhaseTransition2, 1);
        put(AudioEnums.FinalBossFemalePhaseTransition3, 1);
        put(AudioEnums.FinalBossFemalePhaseTransition4, 1);
        put(AudioEnums.FinalBossFemalePhaseTransition5, 1);
        put(AudioEnums.FinalBossFemaleTaunt1, 1);
        put(AudioEnums.FinalBossFemaleTaunt2, 1);
        put(AudioEnums.FinalBossFemaleTaunt3, 1);
        put(AudioEnums.FinalBossFemaleTaunt4, 1);
        put(AudioEnums.FinalBossFemaleTaunt5, 1);
        put(AudioEnums.FinalBossFemaleTaunt6, 1);
        put(AudioEnums.FinalBossFemaleTaunt7, 1);

        put(AudioEnums.AlarakBossDeath1, 1);
        put(AudioEnums.AlarakBossDeath2, 1);
        put(AudioEnums.AlarakBossDeath3, 1);
        put(AudioEnums.AlarakBossDeath4, 1);
        put(AudioEnums.AlarakBossDeath5, 1);
        put(AudioEnums.AlarakBossDeath6, 1);
        put(AudioEnums.AlarakBossDeath7, 1);
        put(AudioEnums.AlarakBossDeath8, 1);
        put(AudioEnums.AlarakBossDeath9, 1);
        put(AudioEnums.AlarakBossDeath10, 1);
        put(AudioEnums.AlarakBossDeath11, 1);
        put(AudioEnums.AlarakBossDeath12, 1);
        put(AudioEnums.AlarakBossDeath13, 1);
        put(AudioEnums.AlarakBossDeath14, 1);
        put(AudioEnums.AlarakBossDeath15, 1);

        put(AudioEnums.AlarakBossSpawn1, 1);
        put(AudioEnums.AlarakBossSpawn2, 1);
        put(AudioEnums.AlarakBossSpawn3, 1);
        put(AudioEnums.AlarakBossSpawn4, 1);
        put(AudioEnums.AlarakBossSpawn5, 1);
        put(AudioEnums.AlarakBossSpawn6, 1);
        put(AudioEnums.AlarakBossSpawn7, 1);
        put(AudioEnums.AlarakBossSpawn8, 1);
        put(AudioEnums.AlarakBossSpawn9, 1);
        put(AudioEnums.AlarakBossSpawn10, 1);

        put(AudioEnums.AlarakClassSelect1, 1);
        put(AudioEnums.AlarakClassSelect2, 1);
        put(AudioEnums.AlarakClassSelect3, 1);
        put(AudioEnums.AlarakClassSelect4, 1);
        put(AudioEnums.AlarakClassSelect5, 1);
        put(AudioEnums.AlarakClassSelect6, 1);
        put(AudioEnums.AlarakClassSelect7, 1);
        put(AudioEnums.AlarakClassSelectCaptain, 1);
        put(AudioEnums.AlarakClassSelectMutalisk, 1);

        put(AudioEnums.AlarakLevelFinished1, 1);
        put(AudioEnums.AlarakLevelFinished2, 1);
        put(AudioEnums.AlarakLevelFinished3, 1);
        put(AudioEnums.AlarakLevelFinished4, 1);
        put(AudioEnums.AlarakLevelFinished5, 1);
        put(AudioEnums.AlarakLevelFinished6, 1);
        put(AudioEnums.AlarakLevelFinished7, 1);
        put(AudioEnums.AlarakLevelFinished8, 1);
        put(AudioEnums.AlarakLevelFinished9, 1);
        put(AudioEnums.AlarakLevelFinished10, 1);
        put(AudioEnums.AlarakLevelFinished11, 1);
        put(AudioEnums.AlarakLevelFinishedZerg, 1);

        put(AudioEnums.AlarakLevelStart1, 1);
        put(AudioEnums.AlarakLevelStart2, 1);
        put(AudioEnums.AlarakLevelStart3, 1);
        put(AudioEnums.AlarakLevelStart4, 1);
        put(AudioEnums.AlarakLevelStart5, 1);
        put(AudioEnums.AlarakLevelStart6, 1);
        put(AudioEnums.AlarakLevelStart7, 1);
        put(AudioEnums.AlarakLevelStart8, 1);
        put(AudioEnums.AlarakLevelStart9, 1);
        put(AudioEnums.AlarakLevelStart10, 1);
        put(AudioEnums.AlarakLevelStart11, 1);
        put(AudioEnums.AlarakLevelStart12, 1);
        put(AudioEnums.AlarakLevelStart13, 1);
        put(AudioEnums.AlarakLevelStart14, 1);
        put(AudioEnums.AlarakLevelStartZerg, 1);

        put(AudioEnums.AlarakPlayerDeath1, 1);
        put(AudioEnums.AlarakPlayerDeath2, 1);
        put(AudioEnums.AlarakPlayerDeath3, 1);
        put(AudioEnums.AlarakPlayerDeath4, 1);
        put(AudioEnums.AlarakPlayerDeath5, 1);
        put(AudioEnums.AlarakPlayerDeath6, 1);
        put(AudioEnums.AlarakPlayerDeath7, 1);
        put(AudioEnums.AlarakPlayerDeath8, 1);
        put(AudioEnums.AlarakPlayerDeath9, 1);
        put(AudioEnums.AlarakPlayerDeath10, 1);
        put(AudioEnums.AlarakPlayerDeath11, 1);
        put(AudioEnums.AlarakPlayerDeath12, 1);
        put(AudioEnums.AlarakPlayerDeath13, 1);
        put(AudioEnums.AlarakPlayerDeath14, 1);
        put(AudioEnums.AlarakPlayerDeath15, 1);
        put(AudioEnums.AlarakPlayerDeath16, 1);
        put(AudioEnums.AlarakPlayerDeath17, 1);
        put(AudioEnums.AlarakPlayerDeath18, 1);
        put(AudioEnums.AlarakPlayerDeath19, 1);
        put(AudioEnums.AlarakPlayerDeath20, 1);
        put(AudioEnums.AlarakPlayerDeath21, 1);
        put(AudioEnums.AlarakPlayerDeath22, 1);
        put(AudioEnums.AlarakPlayerDeath23, 1);
        put(AudioEnums.AlarakPlayerDeath24, 1);
        put(AudioEnums.AlarakPlayerDeath25, 1);

        put(AudioEnums.AlarakRelicSelect1, 1);
        put(AudioEnums.AlarakRelicSelect2, 1);
        put(AudioEnums.AlarakRelicSelect3, 1);
        put(AudioEnums.AlarakRelicSelect4, 1);
        put(AudioEnums.AlarakRelicSelect5, 1);
        put(AudioEnums.AlarakRelicSelect6, 1);
        put(AudioEnums.AlarakRelicSelect7, 1);
        put(AudioEnums.AlarakRelicSelect8, 1);

        put(AudioEnums.AlarakEnterShop1, 1);
        put(AudioEnums.AlarakEnterShop2, 1);
        put(AudioEnums.AlarakEnterShop3, 1);
        put(AudioEnums.AlarakEnterShop4, 1);
        put(AudioEnums.AlarakEnterShop5, 1);
        put(AudioEnums.AlarakEnterShop6, 1);

        put(AudioEnums.AlarakIdleInShop1, 1);
        put(AudioEnums.AlarakIdleInShop2, 1);
        put(AudioEnums.AlarakIdleInShop3, 1);
        put(AudioEnums.AlarakIdleInShop4, 1);
        put(AudioEnums.AlarakIdleInShop5, 1);
        put(AudioEnums.AlarakIdleInShop6, 1);

        put(AudioEnums.AlarakItemPurchased1, 1);
        put(AudioEnums.AlarakItemPurchased2, 1);
        put(AudioEnums.AlarakItemPurchased3, 1);
        put(AudioEnums.AlarakItemPurchased4, 1);
        put(AudioEnums.AlarakItemPurchased5, 1);

        put(AudioEnums.AlarakNotEnoughMinerals1, 1);
        put(AudioEnums.AlarakNotEnoughMinerals2, 1);
        put(AudioEnums.AlarakNotEnoughMinerals3, 1);
        put(AudioEnums.AlarakNotEnoughMinerals4, 1);

        put(AudioEnums.AlarakRandomMenu1, 1);
        put(AudioEnums.AlarakRandomMenu2, 1);
        put(AudioEnums.AlarakRandomMenu3, 1);
        put(AudioEnums.AlarakRandomMenu4, 1);
        put(AudioEnums.AlarakRandomMenu5, 1);
        put(AudioEnums.AlarakRandomMenu6, 1);
        put(AudioEnums.AlarakRandomMenu7, 1);
        put(AudioEnums.AlarakRandomMenu8, 1);
        put(AudioEnums.AlarakRandomMenu9, 1);
        put(AudioEnums.AlarakRandomMenu10, 1);
        put(AudioEnums.AlarakRandomMenu11, 1);
        put(AudioEnums.AlarakRandomMenu12, 1);
        put(AudioEnums.AlarakRandomMenu13, 1);
        put(AudioEnums.AlarakRandomMenu14, 1);
        put(AudioEnums.AlarakRandomMenuNeedsEdit1, 1);
        put(AudioEnums.AlarakRandomMenuNeedsEdit2, 1);
        put(AudioEnums.AlarakRandomMenuNeedsEdit3, 1);

        put(AudioEnums.AlarakIdk, 1);


        put(AudioEnums.PMutalisk1, 1);
        put(AudioEnums.PMutalisk2, 1);
        put(AudioEnums.PMutalisk3, 1);
        put(AudioEnums.PMutalisk4, 1);
        put(AudioEnums.PMutalisk5, 1);

        put(AudioEnums.CarrierRdy0, 1);
        put(AudioEnums.CarrierWhat0, 1);
        put(AudioEnums.CarrierWhat1, 1);
        put(AudioEnums.CarrierYes0, 1);
        put(AudioEnums.CarrierYes1, 1);
        put(AudioEnums.CarrierYes2, 1);
        put(AudioEnums.CarrierYes3, 1);

        put(AudioEnums.CaptainMisc0, 1);
        put(AudioEnums.CaptainMisc1, 1);
        put(AudioEnums.CaptainRdy0, 1);
        put(AudioEnums.CaptainWhat0, 1);
        put(AudioEnums.CaptainWhat1, 1);
        put(AudioEnums.CaptainWhat2, 1);
        put(AudioEnums.CaptainWhat3, 1);
        put(AudioEnums.CaptainYes0, 1);
        put(AudioEnums.CaptainYes1, 1);
        put(AudioEnums.CaptainYes2, 1);

        put(AudioEnums.FireFighterMisc0, 1);
        put(AudioEnums.FireFighterMisc1, 1);
        put(AudioEnums.FireFighterYes0, 1);
        put(AudioEnums.FireFighterYes1, 1);
        put(AudioEnums.FireFighterYes2, 1);
        put(AudioEnums.FireFighterYes3, 1);

        put(AudioEnums.DevourerBirth, 3);
        put(AudioEnums.DevourerHit, 3);
        put(AudioEnums.DevourerDeath, 3);
        put(AudioEnums.ScourgeCollision, 3);
        put(AudioEnums.ScourgeDeath, 3);
        put(AudioEnums.ScourgeNoticed, 3);
        put(AudioEnums.GuardianBirth, 3);
        put(AudioEnums.GuardianDeath, 3);
        put(AudioEnums.ChargingLaserbeam, 6);
        put(AudioEnums.Player_Laserbeam, 1);
        put(AudioEnums.Destroyed_Explosion, 5);
        put(AudioEnums.Alien_Bomb_Destroyed, 3);
        put(AudioEnums.Alien_Bomb_Impact, 3);
        put(AudioEnums.Alien_Spaceship_Destroyed, 5);
        put(AudioEnums.Large_Ship_Destroyed, 5);
        put(AudioEnums.Default_EMP, 2);
        put(AudioEnums.GenericSelect, 5);
        put(AudioEnums.Firewall, 2);
        put(AudioEnums.Rocket_Launcher, 3);
        put(AudioEnums.Flamethrower, 1);
        put(AudioEnums.NotEnoughMinerals, 3);
        put(AudioEnums.StickyGrenadeExplosion, 3);
        put(AudioEnums.ChargingBigIronLaserbeam, 4);
        put(AudioEnums.NewPlayerLaserbeam, 9);
        put(AudioEnums.PlayerTakesDamage, 5);
        put(AudioEnums.SpecialAttackFinishedCharging, 2);
        put(AudioEnums.SpaceStationBlastingOff, 3);
        put(AudioEnums.SpaceStationChargingUpMovement, 3);
        put(AudioEnums.GravityBossPush, 2);
    }};

    private AudioDatabase() {
        this.performanceLogger = new PerformanceLogger("Audio Manager");
        initializeAudiofiles();
        resetAudio();
    }

    public static AudioDatabase getInstance() {
        return instance;
    }

    public void resetAudio() {
        resetClips(audioClipsMap.values());
        resetClips(musicClipsMap.values());
        allActiveClips.clear();
        performanceLogger.reset();
    }

    private void initializeAudiofiles() {
        clipsWithThresholds.add(AudioEnums.Large_Ship_Destroyed);
        clipsWithThresholds.add(AudioEnums.Destroyed_Explosion);
        clipsWithThresholds.add(AudioEnums.Alien_Bomb_Impact);
        loadSoundEffects();
    }


    public void updateGameTick() {
        PerformanceLoggerManager.timeAndLog(performanceLogger, "Reset Clips", this::resetClips);
    }

    private void resetClips(Iterable<List<CustomAudioClip>> clipLists) {
        for (List<CustomAudioClip> clipList : clipLists) {
            for (CustomAudioClip clip : clipList) {
                if (clip.hasStartedSinceReset()) {
                    clip.clearStartedSinceReset();
                    clip.setPlaybackPosition(0);
                    clip.stopClip();
                }
            }
        }
    }

    private void resetClips() {
        allActiveClips.removeIf(clip -> {
            if (clip.isFinished()) {
                clip.setPlaybackPosition(0);
                clip.stopClip();
                return true; // Remove from list
            }
            return false; // Keep in list
        });
    }

    private void loadSoundEffects() {
        for (Map.Entry<AudioEnums, Integer> entry : clipSizeConfig.entrySet()) {
            AudioEnums audioType = entry.getKey();
            int listSize = entry.getValue();
            List<CustomAudioClip> clipList = new ArrayList<>();

            for (int i = 0; i < listSize; i++) {
                CustomAudioClip clip = new CustomAudioClip(audioType);
                clipList.add(clip);
            }

            audioClipsMap.put(audioType, clipList);
        }

        for (MusicTrack track : MusicTrack.values()) {
            if (track.getPlace() != MusicPlace.LEVEL) {
                List<CustomAudioClip> clipList = new ArrayList<>();
                clipList.add(new CustomAudioClip(track, false));
                musicClipsMap.put(track, clipList);
            }
        }
    }

    //Return a Clip which is not running
    private CustomAudioClip getAvailableClip(AudioEnums clipType) {
        List<CustomAudioClip> clipList = audioClipsMap.get(clipType);
        if (clipList != null) {
            for (CustomAudioClip clip : clipList) {
                if (!clip.isRunning()) {
                    allActiveClips.add(clip);
                    return clip;
                }
            }
        }
        return null;
    }


    public CustomAudioClip getAudioClip(AudioEnums audioType) {
        return getAvailableClip(audioType);
    }

    //Return the pooled clip of a non-LEVEL song when it is not running, otherwise null
    public CustomAudioClip getMusicClip(MusicTrack track) {
        List<CustomAudioClip> clipList = musicClipsMap.get(track);
        if (clipList != null) {
            for (CustomAudioClip clip : clipList) {
                if (!clip.isRunning()) {
                    allActiveClips.add(clip);
                    return clip;
                }
            }
        }
        return null;
    }


    public List<CustomAudioClip> getAllActiveClips() {
        return allActiveClips;
    }

    public void removeClipFromActiveClips(CustomAudioClip clip) {
        if (allActiveClips.contains(clip)) {
            clip.setPlaybackPosition(0);
            clip.stopClip();
            allActiveClips.remove(clip);
        }
    }

    public PerformanceLogger getPerformanceLogger() {
        return this.performanceLogger;
    }
}
