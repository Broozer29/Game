package net.riezebos.bruus.tbd.visualsandaudio.data.image;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

public class ImageLoader {

    private static ImageLoader instance = new ImageLoader();
    private BufferedImage bufferedImage = null;

    private ImageLoader() {
    }

    public static ImageLoader getInstance() {
        return instance;
    }


    public BufferedImage getImage(ImageEnums image) {
        try {
            String path = convertImageStringToURL(image);
            InputStream stream = this.getClass().getResourceAsStream(path);
            if (stream == null) {
                System.out.println("InputStream is null for path: " + path);
                return null;
            }
            bufferedImage = ImageIO.read(stream);
            if (bufferedImage == null) {
                System.out.println("Loading of path failed: " + path);
                return null;
            }
            return bufferedImage;
        } catch (IOException e) {
            System.out.println("Failed to load image: " + image);
            e.printStackTrace();
            return null;
        }
    }

    public BufferedImage getSpritesheetImage(String spritesheetImageString) {
        try {
            InputStream stream = this.getClass().getResourceAsStream(spritesheetImageString);
            if (stream == null) {
                System.out.println("InputStream is null for path: " + spritesheetImageString);
                return null;
            }
            bufferedImage = ImageIO.read(stream);
            if (bufferedImage == null) {
                System.out.println("This one is broken: " + " with a path of " + spritesheetImageString);
                return null;
            }
            return bufferedImage;
        } catch (IOException e) {
            System.out.println("Failed to load spritesheet image: " + spritesheetImageString);
            e.printStackTrace();
            return null;
        }
    }

    public BufferedImage getSpritesheetImageFromStream(InputStream stream) {
        try {
            return ImageIO.read(stream);
        } catch (IOException e) {
            System.out.println(stream);
            e.printStackTrace();
            return null;
        }
    }

    private String convertImageStringToURL(ImageEnums image) {
        switch (image) {
            case ForcefulSpit:
                return "/images/Icons/forcefulspit.png";
            case CentripetalExplosion:
                return "/images/Icons/centripetalexplosion.png";
            case ViolentRestitution:
                return "/images/Icons/violentrestitution.png";
            case SiphoningBile:
                return "/images/Icons/siphoningbile.png";
            case PredatoryMetabolism:
                return "/images/Icons/predatorymetabolism.png";
            case VileReverberation:
                return "/images/Icons/vilereverberation.png";
            case VileInfestation:
                return "/images/Icons/vileinfestation.png";
            case ForcefulDetonation:
                return "/images/Icons/forcefuldetonation.png";
            case DigestiveCoating:
                return "/images/Icons/digestivecoating.png";
            case PoisonedBile:
                return "/images/Icons/poisonedbile.png";
            case FragmentationSacs:
                return "/images/Icons/fragmentationsacs.png";
            case ToxicEruption:
                return "/images/Icons/toxiceruption.png";
            case VileHardening:
                return "/images/Icons/vilehardening.png";
            case RavenousRegeneration:
                return "/images/Icons/ravenousregeneration.png";
            case ThickHide:
                return "/images/Icons/thickhide.png";
            case PoisonedNeedles:
                return "/images/Icons/poisonedneedles.png";
            case PiercingBileBits:
                return "/images/Icons/piercingbilebits.png";
            case TripleTongue:
                return "/images/Icons/tripletongue.png";
            case ExplosiveBile:
                return "/images/Icons/explosivebile.png";
            case RestorativeTissue:
                return "/images/Icons/restorativetissue.png";
            case UIDamageOverlay:
                return "/images/UI/Damage Overlay.png";
            case InformationCard:
                return "/images/UI/Cards/InformationCard.png";
            case ProgressBar:
                return "/images/UI/progressbar.png";
            case ProgressBarFilling:
                return "/images/UI/progressbarfilling.png";
            case Test_Image:
                return "/images/background/star.png";
            case Alien_Bomb:
                return "/images/Alien bomb.png";
            case Moon:
                return "/images/background/moon1.png";
            case RedNebula:
                return "/images/background/RedNebula.png";
            case RedNebula2:
                return "/images/background/RedNebula2.png";
            case RedNebula3:
                return "/images/background/RedNebula3.png";
            case RedNebula4:
                return "/images/background/RedNebula4.png";
            case RedNebula5:
                return "/images/background/RedNebula5.png";
            case Lava_Planet:
                return "/images/background/lavaplanet1.png";
            case Mars_Planet:
                return "/images/background/marsplanet1.png";
            case Planet_One:
                return "/images/background/planet1.png";
            case Planet_Two:
                return "/images/background/planet2.png";
            case Planet_Three:
                return "/images/background/planet3.png";
            case Star:
                return "/images/background/star.png";
            case Player_Spaceship_Model_3:
                return "/images/Ships/Player Ships/TM_3_Better_Model_Upgrade.png";
            case SpaceStationAlly:
                return "/images/Ships/Player Ships/smalldrone.png";
            case FireFighter:
                return "/images/Ships/Player Ships/FireFighter.png";
            case Frame:
                return "/images/UI/Frame.png";
            case Gold_Filling:
                return "/images/UI/GoldFilling.png";
            case Blue_Filling:
                return "/images/UI/BlueFilling.png";
            case Red_Filling:
                return "/images/UI/RedFilling.png";
            case Blue_Nebula_1:
                return "/images/background/Blue Nebula 1 - 1024x1024.png";
            case Blue_Nebula_2:
                return "/images/background/Blue Nebula 2 - 1024x1024.png";
            case Blue_Nebula_3:
                return "/images/background/Blue Nebula 3 - 1024x1024.png";
            case Blue_Nebula_4:
                return "/images/background/Blue Nebula 4 - 1024x1024.png";
            case Blue_Nebula_5:
                return "/images/background/Blue Nebula 5 - 1024x1024.png";
            case Blue_Nebula_6:
                return "/images/background/Blue Nebula 6 - 1024x1024.png";
            case Blue_Nebula_7:
                return "/images/background/Blue Nebula 7 - 1024x1024.png";
            case Blue_Nebula_8:
                return "/images/background/Blue Nebula 8 - 1024x1024.png";
            case Blue_Nebula_9:
                return "/images/background/BlueNebula9.png";
            case DiverseNebula:
                return "/images/background/DiverseNebula.png";
            case Green_Nebula_1:
                return "/images/background/Green Nebula 1 - 1024x1024.png";
            case Green_Nebula_2:
                return "/images/background/Green Nebula 2 - 1024x1024.png";
            case Green_Nebula_3:
                return "/images/background/Green Nebula 3 - 1024x1024.png";
            case Green_Nebula_4:
                return "/images/background/Green Nebula 4 - 1024x1024.png";
            case Green_Nebula_5:
                return "/images/background/Green Nebula 5 - 1024x1024.png";
            case Green_Nebula_6:
                return "/images/background/Green Nebula 6 - 1024x1024.png";
            case Green_Nebula_7:
                return "/images/background/Green Nebula 7 - 1024x1024.png";
            case Purple_Nebula_1:
                return "/images/background/Purple Nebula 1 - 1024x1024.png";
            case Purple_Nebula_2:
                return "/images/background/Purple Nebula 2 - 1024x1024.png";
            case Purple_Nebula_3:
                return "/images/background/Purple Nebula 3 - 1024x1024.png";
            case Purple_Nebula_4:
                return "/images/background/Purple Nebula 4 - 1024x1024.png";
            case Purple_Nebula_5:
                return "/images/background/Purple Nebula 5 - 1024x1024.png";
            case Purple_Nebula_6:
                return "/images/background/Purple Nebula 6 - 1024x1024.png";
            case Purple_Nebula_7:
                return "/images/background/Purple Nebula 7 - 1024x1024.png";
            case Purple_Nebula_8:
                return "/images/background/Purple Nebula 8 - 1024x1024.png";
            case Star_Field_1:
                return "/images/background/Starfield1.png";
            case Star_Field_2:
                return "/images/background/Starfield2.png";
            case Star_Field_3:
                return "/images/background/Starfield3.png";
            case Star_Field_4:
                return "/images/background/Starfield4.png";
            case DistributedHeatIcon:
                return "/images/Icons/DistributedHeat.png";
            case SmallDroneItemIcon:
                return "/images/Icons/smalldroneicon.jpg";
            case Consume:
                return "/images/Icons/consume.png";
            case Carnivorism:
                return "/images/Icons/carnivorism.png";
            case InstantVileEruption:
                return "/images/Icons/instantviraleruption.png";
            case VileEruptionIcon:
                return "/images/Icons/viraleruption.png";
            case BileIcon:
                return "/images/Icons/bile.png";
            case CashInfusion:
                return "/images/Icons/cashinfusion.png";
            case RingOfFire:
                return "/images/Icons/ringoffire.png";
            case Starcraft2_Auto_Tracking:
                return "/images/Icons/Starcraft2 Auto Tracking.png";
            case BarrierBackfire:
                return "/images/Icons/reflectiveshielding.png";
            case BombasticBarrier:
                return "/images/Icons/bombasticbarrier.png";
            case UpgradePrecision:
                return "/images/Icons/upradeprecision.png";
            case UpgradeSpeed:
                return "/images/Icons/upgradespeed.png";
            case Starcraft2_Blue_Flame:
                return "/images/Icons/Starcraft2 Blue Flame.png";
            case Starcraft2_Concussive_Shells:
                return "/images/Icons/Starcraft2 Concussive Shells.png";
            case Starcraft2_Dual_Rockets:
                return "/images/Icons/Starcraft2 Dual Rockets.png";
            case SideCannons:
                return "/images/Icons/sidecannons.png";
            case Starcraft2ConcentratedLaser:
                return "/images/Icons/Starcraft2 Concentrated Laser.png";
            case Starcraft2_Energy_Siphon:
                return "/images/Icons/Starcraft2 Energy Siphon.png";
            case Starcraft2BouncingLaser:
                return "/images/Icons/Starcraft2 Bouncing Laser.png";
            case Starcraft2_Fire_Hardened_Shields:
                return "/images/Icons/Starcraft2 Fire Hardened Shields.png";
            case InfernalPreIgniter:
                return "/images/Icons/InfernalPreIgniter.png";
            case FuelCannister:
                return "/images/Icons/FuelCannister.png";
            case ModuleCommand:
                return "/images/Icons/ModuleCommand.png";
            case ModuleElectrify:
                return "/images/Icons/Starcraft2 Module Electrify.png";
            case EntanglingFlames:
                return "/images/Icons/EntanglingFlames.png";
            case EscalatingFlames:
                return "/images/Icons/EscalatingFlames.png";
            case Contract:
                return "/images/Icons/Contract.png";
            case Starcraft2_Health_Upgrade_2:
                return "/images/Icons/Starcraft2 Health Upgrade 2.png";
            case Starcraft2_Protoss_Shield_Disintegrate:
                return "/images/Icons/Starcraft2 Protoss Shield Disintegration.png";
            case Starcraft2_Psi_Storm2:
                return "/images/Icons/Starcraft2 Psi Storm2.png";
            case Starcraft2_Seeker_Missile:
                return "/images/Icons/Starcraft2 Seeker Missile.png";
            case Recycler:
                return "/images/Icons/recycler.png";
            case Starcraft2_Vespene_Drone:
                return "/images/Icons/Starcraft2 Drone Vespene Siphon.png";
            case Starcraft2_Heal:
                return "/images/Icons/Starcraft2 Heal.png";
            case BargainBucket:
                return "/images/Icons/bargainbucket.png";
            case Starcraft2_Electric_Field:
                return "/images/Icons/Starcraft2 Electric Field.png";
            case Starcraft2Keystone:
                return "/images/Icons/Starcraft2 Keystone.png";
            case Starcraft2RepairBeam:
                return "/images/Icons/Starcraft2 Repair Beam.png";
            case Adrenaline:
                return "/images/Icons/adrenaline.png";
            case FireShieldIcon:
                return "/images/Icons/fireshieldicon.png";
            case ModuleScorchIcon:
                return "/images/Icons/modulescorch.png";
            case CorrosiveOil:
                return "/images/Icons/corrosiveoil.png";
            case Letter_A:
                return "/images/Letters/Letter-A.png";
            case Letter_B:
                return "/images/Letters/Letter-B.png";
            case Letter_C:
                return "/images/Letters/Letter-C.png";
            case Letter_Closing_Bracket:
                return "/images/Letters/Letter-].png";
            case Letter_Dot:
                return "/images/Letters/Letter-Dot.png";
            case Letter_D:
                return "/images/Letters/Letter-D.png";
            case Letter_E:
                return "/images/Letters/Letter-E.png";
            case Letter_F:
                return "/images/Letters/Letter-F.png";
            case Letter_G:
                return "/images/Letters/Letter-G.png";
            case Letter_H:
                return "/images/Letters/Letter-H van Hooi.png";
            case Letter_I:
                return "/images/Letters/Letter-I.png";
            case Letter_J:
                return "/images/Letters/Letter-J.png";
            case Letter_K:
                return "/images/Letters/Letter-K.png";
            case Letter_L:
                return "/images/Letters/Letter-L.png";
            case Letter_M:
                return "/images/Letters/Letter-M.png";
            case Letter_N:
                return "/images/Letters/Letter-N.png";
            case Letter_O:
                return "/images/Letters/Letter-O.png";
            case Letter_Open_Bracket:
                return "/images/Letters/Letter-[.png";
            case Letter_P:
                return "/images/Letters/Letter-P.png";
            case Letter_Q:
                return "/images/Letters/Letter-Q.png";
            case Letter_R:
                return "/images/Letters/Letter-R.png";
            case Letter_S:
                return "/images/Letters/Letter-S.png";
            case Letter_T:
                return "/images/Letters/Letter-T.png";
            case Letter_U:
                return "/images/Letters/Letter-U.png";
            case Letter_V:
                return "/images/Letters/Letter-V.png";
            case Letter_W:
                return "/images/Letters/Letter-W.png";
            case Letter_X:
                return "/images/Letters/Letter-X.png";
            case Letter_Y:
                return "/images/Letters/Letter-Y.png";
            case Letter_Z:
                return "/images/Letters/Letter-Z.png";
            case Electroshedding:
                return "/images/Icons/electroshedding.png";
            case FieryImplosion:
                return "/images/Icons/fieryimplosion.png";
            case WithoutGasItsAss:
                return "/images/Icons/withoutgasitsass.png";
            case PulsingBeacon:
                return "/images/Icons/pulsingbeacon.png";
            case Letter_a:
                return "/images/Letters/Letter-LowercaseA.png";
            case Letter_b:
                return "/images/Letters/Letter-LowercaseB.png";
            case Letter_c:
                return "/images/Letters/Letter-LowercaseC.png";
            case Letter_d:
                return "/images/Letters/Letter-LowercaseD.png";
            case Letter_double_points:
                return "/images/Letters/Letter-DubbelePunt.png";
            case Letter_e:
                return "/images/Letters/Letter-LowercaseE.png";
            case Letter_equals:
                return "/images/Letters/Letter-Equals.png";
            case Letter_f:
                return "/images/Letters/Letter-LowercaseF.png";
            case Letter_g:
                return "/images/Letters/Letter-LowercaseG.png";
            case Letter_greater_than:
                return "/images/Letters/Letter-GreaterThan.png";
            case Letter_h:
                return "/images/Letters/Letter-LowercaseH.png";
            case Letter_i:
                return "/images/Letters/Letter-LowercaseI.png";
            case Letter_j:
                return "/images/Letters/Letter-LowercaseJ.png";
            case Letter_k:
                return "/images/Letters/Letter-LowercaseK.png";
            case Letter_l:
                return "/images/Letters/Letter-LowercaseL.png";
            case Letter_m:
                return "/images/Letters/Letter-LowercaseM.png";
            case Letter_n:
                return "/images/Letters/Letter-LowercaseN.png";
            case Letter_o:
                return "/images/Letters/Letter-LowercaseO.png";
            case Letter_p:
                return "/images/Letters/Letter-LowercaseP.png";
            case Letter_point_comma:
                return "/images/Letters/Letter-PuntKomma.png";
            case Letter_q:
                return "/images/Letters/Letter-LowercaseQ.png";
            case Letter_r:
                return "/images/Letters/Letter-LowercaseR.png";
            case Letter_s:
                return "/images/Letters/Letter-LowercaseS.png";
            case Letter_smaller_than:
                return "/images/Letters/Letter-SmallerThan.png";
            case Letter_t:
                return "/images/Letters/Letter-LowercaseT.png";
            case Letter_u:
                return "/images/Letters/Letter-LowercaseU.png";
            case Letter_v:
                return "/images/Letters/Letter-LowercaseV.png";
            case Letter_w:
                return "/images/Letters/Letter-LowercaseW.png";
            case Letter_x:
                return "/images/Letters/Letter-LowercaseX.png";
            case Letter_y:
                return "/images/Letters/Letter-LowercaseY.png";
            case Letter_z:
                return "/images/Letters/Letter-LowercaseZ.png";
            case Title_Image:
                return "/images/TitleImage.png";
            case SelectClass:
                return "/images/selectclass.png";
            case SelectBoons:
                return "/images/selectboons.png";
            case ChooseOne:
                return "/images/UI/chooseone.png";
            case ChooseDifficulty:
                return "/images/UI/choosedifficulty.png";
            case Long_Card:
                return "/images/UI/Cards/Long Card.png";
            case Square_Card:
                return "/images/UI/Cards/Square Card.png";
            case Invisible:
                System.out.println("Loading a star.png for INVISIBLE");
                return "/images/background/star.png";
//			return "/images/invisible.png";
            case Wide_Card:
                return "/images/UI/Cards/Wide Card.png";
            case Letter_Percentage:
                return "/images/Letters/percent.png";
            case Letter_Komma:
                return "/images/Letters/komma.png";
            case Letter_One:
                return "/images/Letters/Letter_One.png";
            case Letter_Two:
                return "/images/Letters/Letter_Two.png";
            case Letter_Three:
                return "/images/Letters/Letter_Three.png";
            case Letter_Four:
                return "/images/Letters/Letter_Four.png";
            case Letter_Five:
                return "/images/Letters/Letter_Five.png";
            case Letter_Six:
                return "/images/Letters/Letter_Six.png";
            case Letter_Seven:
                return "/images/Letters/Letter_Seven.png";
            case Letter_Eight:
                return "/images/Letters/Letter_Eight.png";
            case Letter_Nine:
                return "/images/Letters/Letter_Nine.png";
            case Letter_Zero:
                return "/images/Letters/Letter_Zero.png";
            case Starcraft2FireBatWeapon:
                return "/images/Icons/Starcraft2 Firebat Weapon.png";
            case VengeanceProtocolIcon:
                return "/images/Icons/VengeanceProtocol.png";
            case BigIron:
                return "/images/Icons/bigiron.png";
            case EmergencyRepairsIcon:
                return "/images/Icons/EmergencyRepairs.png";
            case ExplosiveLaserbeams:
                return "/images/Icons/explosivelaserbeams.png";
            case ExplosiveGreed:
                return "/images/Icons/explosivegreed.png";
            case Guillotine:
                return "/images/Icons/guillotine.png";
            case ModuleFocusFire:
                return "/images/Icons/focusfire.png";
            case OneShotOneKill:
                return "/images/Icons/oneshotonekill.png";
            case ConstructionKitIcon:
                return "/images/Icons/ConstructionKit.png";
            case SynergeticLinkIcon:
                return "/images/Icons/SynergeticLink.png";
            case Starcraft2_Advanced_Optics:
                return "/images/Icons/Starcraft2 AdvancedOptics.png";
            case CannisterOfGasoline:
                return "/images/Icons/CannisterOfGasoline.png";
            case Starcraft2_Battery:
                return "/images/Icons/Starcraft2 Battery.png";
            case Starcraft2_BatteryUpgrade:
                return "/images/Icons/Starcraft2 Battery Upgrade 3.png";
            case Starcraft2_Focused_Crystal:
                return "/images/Icons/Starcraft2 FocusedCrystal.png";
            case Starcraft2_Platinum_Sponge:
                return "/images/Icons/Starcraft2 Platinum Sponge.png";
            case Starcraft2_MineExplosion:
                return "/images/Icons/Starcraft2 Mine Explosion.png";
            case StickyOilIcon:
                return "/images/Icons/stickyoil.png";
            case StuiversBestFriend:
                return "/images/Icons/stuiversbestfriend.png";
            case ArbiterDamage:
                return "/images/Icons/arbiterdamage.png";
            case EphemeralBlaze:
                return "/images/Icons/ephemeralblaze.png";
            case HighVelocityLasers:
                return "/images/Icons/highvelocitylasers.png";
            case Eternaflame:
                return "/images/Icons/eternaflame.png";
            case LeechingLasers:
                return "/images/Icons/leechinglasers.png";
            case GlassCannon:
                return "/images/Icons/glasscannon.png";
            case Starcraft2_Overclock:
                return "/images/Icons/Starcraft2 Overclock.png";
            case Starcraft2_Armor_Piercing:
                return "/images/Icons/Starcraft2 Armor Piercing.png";
            case MoneyPrinter:
                return "/images/Icons/moneyprinter.png";
            case PuncturingPierces:
                return "/images/Icons/puncturingpierces.png";
            case StickyDynamite:
                return "/images/Icons/stickydynamite.png";
            case BonusKaart:
                return "/images/Icons/bonuskaart.png";
            case Star_Blue1:
                return "/images/background/LargeStars/star_blue01.png";
            case Star_Blue2:
                return "/images/background/LargeStars/star_blue02.png";
            case Star_Blue3:
                return "/images/background/LargeStars/star_blue03.png";
            case Star_Blue4:
                return "/images/background/LargeStars/star_blue04.png";
            case Star_Orange1:
                return "/images/background/LargeStars/star_orange01.png";
            case Star_Orange2:
                return "/images/background/LargeStars/star_orange02.png";
            case Star_Orange3:
                return "/images/background/LargeStars/star_orange03.png";
            case Star_Orange4:
                return "/images/background/LargeStars/star_orange04.png";
            case Star_Yellow1:
                return "/images/background/LargeStars/star_yellow01.png";
            case Star_Yellow2:
                return "/images/background/LargeStars/star_yellow02.png";
            case Star_Yellow3:
                return "/images/background/LargeStars/star_yellow03.png";
            case Star_Yellow4:
                return "/images/background/LargeStars/star_yellow04.png";
            case Star_White1:
                return "/images/background/LargeStars/star_white01.png";
            case Star_White2:
                return "/images/background/LargeStars/star_white02.png";
            case Star_White3:
                return "/images/background/LargeStars/star_white03.png";
            case Star_White4:
                return "/images/background/LargeStars/star_white04.png";
            case Star_Red1:
                return "/images/background/LargeStars/star_red01.png";
            case Star_Red2:
                return "/images/background/LargeStars/star_red02.png";
            case Star_Red3:
                return "/images/background/LargeStars/star_red03.png";
            case Star_Red4:
                return "/images/background/LargeStars/star_red04.png";
            case Moon2:
                return "/images/background/Moon 2.png";
            case Moon3:
                return "/images/background/Moon 3.png";
            case Moon4:
                return "/images/background/Moon 4.png";
            case Moon5:
                return "/images/background/Moon 5.png";
            case SpaceClouds1:
                return "/images/background/Clouds1.png";
            case SpaceClouds2:
                return "/images/background/Clouds2.png";
            case SpaceClouds3:
                return "/images/background/Clouds3.png";
            case SpaceClouds4:
                return "/images/background/Clouds4.png";
            case GreenPlanet1:
                return "/images/background/Green planet 1.png";
            case GreenPlanet2:
                return "/images/background/Green planet 2.png";
            case BluePlanet1:
                return "/images/background/Blue planet 1.png";
            case BluePlanet2:
                return "/images/background/Blue planet 2.png";
            case BluePlanet3:
                return "/images/background/Blue planet 3.png";
            case BluePlanet4:
                return "/images/background/Blue planet 4.png";
            case BluePlanet5:
                return "/images/background/Blue planet 5.png";
            case BluePlanet6:
                return "/images/background/Blue planet 6.png";
            case BluePlanet7:
                return "/images/background/Blue planet 7.png";
            case BluePlanet8:
                return "/images/background/Blue planet 8.png";
            case BluePlanet9:
                return "/images/background/Blue planet 9.png";
            case RedPlanet1:
                return "/images/background/Red planet 1.png";
            case RedPlanet2:
                return "/images/background/Red planet 2.png";
            case RedPlanet3:
                return "/images/background/Red planet 3.png";
            case RedPlanet4:
                return "/images/background/Red planet 4.png";
            case RedPlanet5:
                return "/images/background/Red planet 5.png";
            case RedPlanet6:
                return "/images/background/Red planet 6.png";
            case RedPlanet7:
                return "/images/background/Red planet 7.png";
            case RedPlanet8:
                return "/images/background/Red planet 8.png";
            case GreenPlanet3:
                return "/images/background/Green planet 3.png";
            case GreenPlanet4:
                return "/images/background/Green planet 4.png";
            case GreenPlanet5:
                return "/images/background/Green planet 5.png";
            case BossHealthBarBackground:
                return "/images/UI/boss healthbar background.png";
            case BossHealthBarFront:
                return "/images/UI/boss healthbar front.png";
            case BossHealthBarRed:
                return "/images/UI/boss healthbar red.png";
            case BlueWings1:
                return "/images/UI/Wings/Blue/01.png";
            case BlueWings2:
                return "/images/UI/Wings/Blue/02.png";
            case BlueWings3:
                return "/images/UI/Wings/Blue/03.png";
            case BlueWings4:
                return "/images/UI/Wings/Blue/04.png";
            case BlueWings5:
                return "/images/UI/Wings/Blue/05.png";
            case PurpleWings1:
                return "/images/UI/Wings/Purple/01.png";
            case PurpleWings2:
                return "/images/UI/Wings/Purple/02.png";
            case PurpleWings3:
                return "/images/UI/Wings/Purple/03.png";
            case PurpleWings4:
                return "/images/UI/Wings/Purple/04.png";
            case PurpleWings5:
                return "/images/UI/Wings/Purple/05.png";
            case YellowWings1:
                return "/images/UI/Wings/Yellow/01.png";
            case YellowWings2:
                return "/images/UI/Wings/Yellow/02.png";
            case YellowWings3:
                return "/images/UI/Wings/Yellow/03.png";
            case YellowWings4:
                return "/images/UI/Wings/Yellow/04.png";
            case YellowWings5:
                return "/images/UI/Wings/Yellow/05.png";
            case RedWings1:
                return "/images/UI/Wings/Red/01.png";
            case RedWings2:
                return "/images/UI/Wings/Red/02.png";
            case RedWings3:
                return "/images/UI/Wings/Red/03.png";
            case RedWings4:
                return "/images/UI/Wings/Red/04.png";
            case RedWings5:
                return "/images/UI/Wings/Red/05.png";
            case LockedIcon:
                return "/images/Icons/Locked.png";
            case FrenzyIcon:
                return "/images/Icons/frenzyicon.png";
            case ShieldStabilizer:
                return "/images/Icons/shieldstabilizer.png";
            case PyrrhicProtocolIcon:
                return "/images/Icons/pyrrhicprotocolicon.png";
            case RallyTheFleetIcon:
                return "/images/Icons/rallythefleeticon.png";
            case HangarBayIcon:
                return "/images/Icons/hangarbayicon.png";
            case KineticDynamoIcon:
                return "/images/Icons/kineticdynamo.png";
            case InversionRetrieval:
                return "/images/Icons/inversionretrieval.png";
            case ArbiterMultiTargetIcon:
                return "/images/Icons/arbitermultitarget.png";
            case TopazGem7:
                return "/images/Icons/Money/Topaz Gem07.png";
            case EmeraldGem5:
                return "/images/Icons/Money/Emerald Gem05.png";
            case VIPTicket:
                return "/images/Icons/VIPTicket.png";
            case PiercingLaser:
                return "/images/Icons/PiercingLaser.png";
            case Starcraft2LockOn:
                return "/images/Icons/Starcraft2 LockOn.png";
            case LaserBullet:
                return "/images/laserbullet.png";
            case CashCarrier:
                return "/images/Ships/Enemy Ships/CashCarrier.png";
            case GradeBronze:
                return "/images/Icons/grade bronze copy.png";
            case GradeSilver:
                return "/images/Icons/grade silver copy.png";
            case GradeGold:
                return "/images/Icons/grade gold copy.png";
            case GradePlatinum:
                return "/images/Icons/grade platinum copy.png";
            case GradeDiamond:
                return "/images/Icons/grade diamond copy.png";
            case GradeMaster:
                return "/images/Icons/grade master copy.png";
            case GradeGrandMaster:
                return "/images/Icons/grade grandmaster copy.png";
            case UIYouDied:
                return "/images/UI/youdiedlight.png";
            case BountyHunterUnlock:
                return "/images/UI/BountyHunterUnlock.png";
            case FireFighterUnlock:
                return "/images/UI/firefighterunlock.png";
            case NepotismUnlock:
                return "/images/UI/nepotismunlock.png";
            case MutaliskUnlock:
                return "/images/UI/mutaliskunlocked.png";
            case CarrierUnlock:
                return "/images/UI/unlockCarrier.png";
            case ClubAcessUnlock:
                return "/images/UI/ClubAccessUnlock.png";
            case TreasureHunterUnlock:
                return "/images/UI/TreasureHunterUnlock.png";
            case CompoundWealthUnlock:
                return "/images/UI/CompoundWealthUnlock.png";
            case UILevelComplete:
                return "/images/UI/levelcompletelight.png";
            case UIVictory:
                return "/images/UI/victory.png";
            case UIScoreTextCard:
                return "/images/UI/gradelight.png";
            case ProtossCarrierWithoutEngine:
                return "/images/Ships/Player Ships/noenginecarrier.png";
            case InputMapping:
                return "/images/UI/inputmapping.png";
            case UpWhite:
                return "/images/Icons/upwhite.png";
            case CarrierPlaceDroneIcon:
                return "/images/Icons/CarrierDroneIcon.png";
            case CalmInChaos:
                return "/images/Icons/calminchaos.png";
            case WondrousWisdomball:
                return "/images/Icons/wisdomball.png";
            case CarrierSwitchGearsIcon:
                return "/images/Icons/CarrierSwitchGearsIcon.png";
            case UpOrange:
                return "/images/Icons/uporange.png";
            case UpGrey:
                return "/images/Icons/upgrey.png";
            case UpgradeSelectedCheck:
                return "/images/Icons/upgradeSelected.png";
            case ProtossShipAmountIcon:
                return "/images/Icons/protossShipAmountIcon.png";
            case peepoDeepFriedSadge:
                return "/images/Icons/Pepeicons/deepFriedSadge.png";
            case peepoFeelsCringeMan:
                return "/images/Icons/Pepeicons/feelsCringeMan.png";
            case peepoFeelsRetardedMan:
                return "/images/Icons/Pepeicons/feelsretardedman.png";
            case peepoHmmm:
                return "/images/Icons/Pepeicons/Hmmm.png";
            case peepoLookingDown:
                return "/images/Icons/Pepeicons/lookingDown.png";
            case peepoMonkaHmmm:
                return "/images/Icons/Pepeicons/monkaHmmm.png";
            case peepoMonkaLaugh:
                return "/images/Icons/Pepeicons/MonkaLaugh.png";
            case peepoPauseChamp:
                return "/images/Icons/Pepeicons/PauseChamp.png";
            case peepoClown:
                return "/images/Icons/Pepeicons/peepoClown.png";
            case peepoCringe:
                return "/images/Icons/Pepeicons/peepoCringe.png";
            case peepoLaugh:
                return "/images/Icons/Pepeicons/peepoLaugh.png";
            case peepoLyingSadge:
                return "/images/Icons/Pepeicons/peepoLyingSadge.png";
            case peepoOkay:
                return "/images/Icons/Pepeicons/peepoOkay.png";
            case peepoSad:
                return "/images/Icons/Pepeicons/peeposad.png";
            case peepoSad2:
                return "/images/Icons/Pepeicons/peeposad2.png";
            case peepoShrug:
                return "/images/Icons/Pepeicons/peeposhrug.png";
            case peepoSmadge:
                return "/images/Icons/Pepeicons/peepoSmadge.png";
            case peepoSmokedge:
                return "/images/Icons/Pepeicons/peepoSmokedge.png";
            case peepoSmug:
                return "/images/Icons/Pepeicons/peepoSmug.png";
            case peepoStare:
                return "/images/Icons/Pepeicons/peepostare.png";
            case peepoUhm:
                return "/images/Icons/Pepeicons/peepoUhm.png";
            case peepoAngy:
                return "/images/Icons/Pepeicons/pepeAngy.png";
            case peepoBruh:
                return "/images/Icons/Pepeicons/pepebruh.png";
            case peepoCoffee:
                return "/images/Icons/Pepeicons/pepeCoffee.png";
            case peepoConfused:
                return "/images/Icons/Pepeicons/pepeConfused.png";
            case peepoGottem:
                return "/images/Icons/Pepeicons/pepeGottem.png";
            case peepoHands:
                return "/images/Icons/Pepeicons/pepehands.png";
            case peepoLaugh2:
                return "/images/Icons/Pepeicons/PepeLaugh.png";
            case peepoPointLaugh:
                return "/images/Icons/Pepeicons/pepePointLaugh.png";
            case peepoW:
                return "/images/Icons/Pepeicons/pepeW.png";
            case peepoSadClown:
                return "/images/Icons/Pepeicons/sadClown.png";
            case peepoSadge:
                return "/images/Icons/Pepeicons/sadge.png";
            case peepoSadgeCry:
                return "/images/Icons/Pepeicons/sadgeCry.png";
            case peepoShruge:
                return "/images/Icons/Pepeicons/shruge.png";
            case peepoSkillIssue:
                return "/images/Icons/Pepeicons/skillissue.png";
            case GUIRefresh:
                return "/images/Icons/refresh.png";
            case GUIFreeze:
                return "/images/Icons/FreezeShop.png";
            case ThornWeaver:
                return "/images/Icons/Thornweaver.png";
            case Thornedplates:
                return "/images/Icons/ThornedPlates.png";
            case BarbedAegis:
                return "/images/Icons/BarbedAegis.png";
            case BarbedMissiles:
                return "/images/Icons/Barbed Missiles.png";
            case ScoutItem:
                return "/images/Icons/scoutitem.png";
            case AnionInverter:
                return "/images/Icons/anioninverter.png";
            case ArbiterItem:
                return "/images/Icons/arbiteritem.png";
            case ShuttleItem:
                return "/images/Icons/shuttleitem.png";
            case CorsairItemIcon:
                return "/images/Icons/corsairItem.png";
            case AimAssist:
                return "/images/Icons/aimassist.png";
            case CircularMiniBoss:
                return "/images/Ships/Enemy Ships/CircularMiniBoss/0.png";
            case FourDirectionalDrone:
                return "/images/Ships/Enemy Ships/FourDirectionDrone.png";
            case SpaceStationBoss:
                return "/images/Ships/Enemy Ships/SpaceStation/spriteimage.png";
            default:
                return "No path was given!";
        }
    }

}