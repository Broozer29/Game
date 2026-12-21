package net.riezebos.bruus.tbd.game.items;

import net.riezebos.bruus.tbd.game.items.enums.ItemRarityEnums;
import net.riezebos.bruus.tbd.visualsandaudio.data.image.ImageEnums;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public enum ItemEnums {

    //Disabled/deprecated stuff
    Thornweaver(ItemRarityEnums.Relic, ImageEnums.ThornWeaver, "Thornweaver", false),
    BarbedAegis(ItemRarityEnums.Rare, ImageEnums.BarbedAegis, "Barbed Aegis", false),
    BarbedMissiles(ItemRarityEnums.Rare, ImageEnums.BarbedMissiles, "Barbed Missiles", false),
    ProtossThorns(ItemRarityEnums.Rare, ImageEnums.Test_Image, "Thorned Ships", false),
    Locked(ItemRarityEnums.Locked, ImageEnums.LockedIcon, "Locked", false),
    RepulsionArmorPlate(ItemRarityEnums.Common, ImageEnums.Starcraft2_Health_Upgrade_2, "Armor Plate", false), //It's boring and never used
    MoneyPrinter(ItemRarityEnums.Rare, ImageEnums.MoneyPrinter, "Loot Box", false), //Completely fucks up the pacing & has broken implementation
    PyrrhicProtocol(ItemRarityEnums.Legendary, ImageEnums.PyrrhicProtocolIcon, "Pyrrhic Protocol", false), //you dont want your beacon to die (unless, beacon build???)
    VengeanceProtocol(ItemRarityEnums.Rare, ImageEnums.VengeanceProtocolIcon, "Vengeance Protocol", false),
    PuncturingPierce(ItemRarityEnums.Legendary, ImageEnums.PuncturingPierces, "Puncturing Pierce", false), //disabled want saai
    Guillotine(ItemRarityEnums.Legendary, ImageEnums.Guillotine, "Guillotine", false), //disabled want fundamenteel niet eens met de spirit van deze item, saaie item en een nachtmerrie om omheen te designen
    RocketLauncher(ItemRarityEnums.Rare, ImageEnums.Starcraft2_Dual_Rockets, "Rocket Launcher", false),
    ArmorPiercingRounds(ItemRarityEnums.Rare, ImageEnums.Starcraft2_Armor_Piercing, "Piercing Rounds", false),
    KineticDynamo(ItemRarityEnums.Legendary, ImageEnums.KineticDynamoIcon, "Kinetic Dynamo", false), //todo multiplayer update broke it and I never fixed it
    EnergySiphon(ItemRarityEnums.Rare, ImageEnums.Starcraft2_Energy_Siphon, "Energy Siphon", false),

    //Shield package: remove this comment before pushing
    BombasticBarrier(ItemRarityEnums.Rare, ImageEnums.BombasticBarrier, "Bombastic Barrier", true),
    BarrierBooster(ItemRarityEnums.Common, ImageEnums.Starcraft2_BatteryUpgrade, "Barrier Booster", true),
    BarrierBackfire(ItemRarityEnums.Legendary, ImageEnums.ReflectiveShielding, "Barrier Backfire", true),
    BlizzardBarrier(ItemRarityEnums.Legendary, ImageEnums.CalmInChaos, "Blizzard Barrier", true),

    //Relics 2.0
    //generic relics
    Placeholder(ItemRarityEnums.Relic, ImageEnums.SmallDroneItemIcon, "Placeholder", true),
    BonusKaart(ItemRarityEnums.Relic, ImageEnums.BonusKaart, "Bonus Kaart", true),
    CashInfusion(ItemRarityEnums.Relic, ImageEnums.CashInfusion, "Cash Infusion", true),
    ShieldStabilizer(ItemRarityEnums.Relic, ImageEnums.ShieldStabilizer, "Shield Stabilizer", true),
    GlassCannon(ItemRarityEnums.Relic, ImageEnums.GlassCannon, "Glass Cannon", true),
    HelpRequested(ItemRarityEnums.Relic, ImageEnums.MoneyPrinter, "Help Requested", true),
    WisdomBall(ItemRarityEnums.Relic, ImageEnums.WondrousWisdomball, "Wondrous Wisdomball", true),
    Stuivie(ItemRarityEnums.Relic, ImageEnums.StuiversBestFriend, "Stuivie", true),

    //captain relics
    ModuleAccuracy(ItemRarityEnums.Relic, ImageEnums.Starcraft2LockOn, "Module: Accuracy", true),
    BouncingLasers(ItemRarityEnums.Relic, ImageEnums.Starcraft2BouncingLaser, "Bouncing Lasers", true),
    ModuleElectrify(ItemRarityEnums.Relic, ImageEnums.ModuleElectrify, "Module: Electric Razor", true),
    ModuleCommand(ItemRarityEnums.Relic, ImageEnums.ModuleCommand, "Module: Synergize", true),
    UpgradeFocusFire(ItemRarityEnums.Relic, ImageEnums.ModuleFocusFire, "Upgrade: Focus Fire", true),
    AnionInverter(ItemRarityEnums.Relic, ImageEnums.AnionInverter, "Anion Inverter", true),
    BigIron(ItemRarityEnums.Relic, ImageEnums.BigIron, "Big Iron", false), //disabled want dit voelt buggy aan en ook niet echt fijn om mee te spelen
    OneShotOneKill(ItemRarityEnums.Relic, ImageEnums.OneShotOneKill, "One shot, one kill", true),
    ElectricDestabilizer(ItemRarityEnums.Relic, ImageEnums.Starcraft2_Protoss_Shield_Disintegrate, "Electric Destabilizer", true),
    SideCannons(ItemRarityEnums.Relic, ImageEnums.SideCannons, "Side Cannons", true),

    //firefighter relics
    ModuleScorch(ItemRarityEnums.Relic, ImageEnums.ModuleScorchIcon, "Module: Scorch", true),
    BeckoningFlames(ItemRarityEnums.Relic, ImageEnums.EntanglingFlames, "Beckoning Flames", true),
    RingOfFire(ItemRarityEnums.Relic, ImageEnums.RingOfFire, "Ring of Fire", true),
    FieryImplosion(ItemRarityEnums.Relic, ImageEnums.FieryImplosion, "Fiery Implosion", true),
    FireWithoutGasIsAss(ItemRarityEnums.Relic, ImageEnums.WithoutGasItsAss, "Without gas it's ass", true),

    //carrier relics
    ArbiterDamage(ItemRarityEnums.Relic, ImageEnums.ArbiterDamage, "Arbit Inversion", true),
    PulsingBeacon(ItemRarityEnums.Relic, ImageEnums.PulsingBeacon, "Pulsing Beacon", true),
    InverseRetrieval(ItemRarityEnums.Relic, ImageEnums.InversionRetrieval, "Inverse Retrieval", true),


    //Mutalisk relics
    Consume(ItemRarityEnums.Relic, ImageEnums.Consume, "Consume", true),
    InstantVileEruption(ItemRarityEnums.Relic, ImageEnums.InstantVileEruption, "Spontaneous Combustion", true),
    ExplosiveBile(ItemRarityEnums.Relic, ImageEnums.ExplosiveBile, "Explosive Bile", true),
    TripleTongue(ItemRarityEnums.Relic, ImageEnums.TripleTongue, "Triple Tongue", true),
    PiercingBileBit(ItemRarityEnums.Relic, ImageEnums.PiercingBileBits, "Piercing Bile Bit", true),
    PoisonedNeedles(ItemRarityEnums.Relic, ImageEnums.PoisonedNeedles, "Poisoned Needles", true),

    //Mutalisk items
    //defensive/healing
    ThickHide(ItemRarityEnums.Common, ImageEnums.ThickHide, "Thick Hide", true),
    RestorativeTissue(ItemRarityEnums.Common, ImageEnums.RestorativeTissue, "Restorative Tissue", true),
    RavenousRegeneration(ItemRarityEnums.Rare, ImageEnums.RavenousRegeneration, "Ravenous Regeneration", true),

    //todo vilehardening has too much overlap with adaptivechitin
    VileHardening(ItemRarityEnums.Rare, ImageEnums.VileHardening, "Vile Hardening", false),

    //offensive/damage
    ToxicEruption(ItemRarityEnums.Legendary, ImageEnums.ToxicEruption, "Toxic Eruption", true),
    FragmentationSacs(ItemRarityEnums.Common, ImageEnums.FragmentationSacs, "Fragmentation Sacs", true),
    PoisonedBile(ItemRarityEnums.Rare, ImageEnums.PoisonedBile, "Poisoned Bile", true),
    DigestiveCoating(ItemRarityEnums.Rare, ImageEnums.DigestiveCoating, "Digestive Coating", true),
    ForcefulDetonation(ItemRarityEnums.Rare, ImageEnums.ForcefulDetonation, "Forceful Detonation", true),
    VileInfestation(ItemRarityEnums.Legendary, ImageEnums.VileInfestation, "Vile Infestation", true),
    VileReverberation(ItemRarityEnums.Legendary, ImageEnums.VileReverberation, "Vile Reverberation", true),
    PredatoryMetabolism(ItemRarityEnums.Common, ImageEnums.PredatoryMetabolism, "Predatory Metabolism", true),
    SiphoningBile(ItemRarityEnums.Legendary, ImageEnums.SiphoningBile, "Siphoning Bile", true),
    Carnivorism(ItemRarityEnums.Common, ImageEnums.Carnivorism, "Carnivorism", true),
    AdaptiveChitin(ItemRarityEnums.Common, ImageEnums.VileHardening, "Adaptive Chitin", true),
    ViolentRestitution(ItemRarityEnums.Legendary, ImageEnums.ViolentRestitution, "Violent Restitution", true),

    //other/utlity
    CentripetalExplosion(ItemRarityEnums.Legendary, ImageEnums.CentripetalExplosion, "Centripetal Explosion", true),
    ForcefulSpit(ItemRarityEnums.Common, ImageEnums.ForcefulSpit, "Forceful Spit", true),


    //-----------------------------
    LeechingLasers(ItemRarityEnums.Rare, ImageEnums.LeechingLasers, "Leeching Lasers", false),
    ElectroShredding(ItemRarityEnums.Legendary, ImageEnums.Electroshedding, "Electro Shredding", true),
    PlasmaCoatedBullets(ItemRarityEnums.Common, ImageEnums.Starcraft2_Blue_Flame, "Plasma Bullets", true),
    Recycler(ItemRarityEnums.Rare, ImageEnums.Recycler, "Recycler", true),
    PhotonPiercer(ItemRarityEnums.Common, ImageEnums.Starcraft2_Concussive_Shells, "Photon Piercer", true),
    CannisterOfGasoline(ItemRarityEnums.Rare, ImageEnums.CannisterOfGasoline, "Gasoline", true),
    RegenerativeSteel(ItemRarityEnums.Common, ImageEnums.Starcraft2_Heal, "Regenerative Steel", true),
    Battery(ItemRarityEnums.Rare, ImageEnums.Starcraft2_Battery, "Battery", true),
    FocusCrystal(ItemRarityEnums.Common, ImageEnums.Starcraft2Keystone, "Focus Crystal", true),
    AdvancedOptics(ItemRarityEnums.Common, ImageEnums.Starcraft2_Advanced_Optics, "Advanced Optics", true),
    PlatinumSponge(ItemRarityEnums.Rare, ImageEnums.Starcraft2_Platinum_Sponge, "Platinum Sponge", true),
    EmergencyRepairBot(ItemRarityEnums.Common, ImageEnums.Starcraft2_Vespene_Drone, "Repair Bot", true),
    Overclock(ItemRarityEnums.Rare, ImageEnums.Starcraft2_Overclock, "Overclock", true),
    PlasmaLauncher(ItemRarityEnums.Rare, ImageEnums.Starcraft2_Focused_Crystal, "Plasma Launcher", true),
    GuardianDrone(ItemRarityEnums.Common, ImageEnums.Starcraft2_Seeker_Missile, "Guardian Drone", true),
    UpgradeOverload(ItemRarityEnums.Rare, ImageEnums.Starcraft2_Auto_Tracking, "Upgrade: Overload", true),
    UpgradePrecision(ItemRarityEnums.Legendary, ImageEnums.UpgradePrecision, "Upgrade: Precision", true),
    UpgradeSpeed(ItemRarityEnums.Rare, ImageEnums.UpgradeSpeed, "Upgrade: Speed", true),
    PiercingMissiles(ItemRarityEnums.Legendary, ImageEnums.PiercingLaser, "Piercing Lasers", true),
    VIPTicket(ItemRarityEnums.Legendary, ImageEnums.VIPTicket, "VIP Ticket", true),
    ElectricSupercharger(ItemRarityEnums.Legendary, ImageEnums.Starcraft2_Psi_Storm2, "Electric Supercharger", true),
    Adrenaline(ItemRarityEnums.Legendary, ImageEnums.Adrenaline, "Adrenaline", true),
    ExplosiveLaserbeams(ItemRarityEnums.Legendary, ImageEnums.ExplosiveLaserbeams, "Explosive Laserbeams", true),
    ExplosiveGreed(ItemRarityEnums.Legendary, ImageEnums.ExplosiveGreed, "Explosive Greed", true),
    Contract(ItemRarityEnums.Common, ImageEnums.Contract, "Contract", true),
    StickyOil(ItemRarityEnums.Rare, ImageEnums.StickyOilIcon, "Sticky Oil", true),
    CorrosiveOil(ItemRarityEnums.Legendary, ImageEnums.CorrosiveOil, "Corrosive Oil", true),
    ScorchingFury(ItemRarityEnums.Common, ImageEnums.Starcraft2RepairBeam, "Scorching Fury", true),
    FlameDetonation(ItemRarityEnums.Legendary, ImageEnums.Starcraft2_MineExplosion, "Flame Detonation", true),
    EscalatingFlames(ItemRarityEnums.Common, ImageEnums.EscalatingFlames, "Escalating Flames", true),
    FuelCannister(ItemRarityEnums.Legendary, ImageEnums.FuelCannister, "Fuel Cannister", true),
    BargainBucket(ItemRarityEnums.Legendary, ImageEnums.BargainBucket, "Bargain Bucket", true),
    ProtossScout(ItemRarityEnums.Common, ImageEnums.ScoutItem, "Hangar Bay: Scout", true),
    ProtossArbiter(ItemRarityEnums.Rare, ImageEnums.ArbiterItem, "Hangar Bay: Arbiter", true),
    ProtossShuttle(ItemRarityEnums.Common, ImageEnums.ShuttleItem, "Hangar Bay: Shuttle", true),
    ProtossCorsair(ItemRarityEnums.Rare, ImageEnums.CorsairItemIcon, "Hangar Bay: Corsair", true),
    HangarBayUpgrade(ItemRarityEnums.Legendary, ImageEnums.HangarBayIcon, "Hangar Bay Upgrade", true),
    RallyTheFleet(ItemRarityEnums.Rare, ImageEnums.RallyTheFleetIcon, "Rally the Fleet", true),
    Martyrdom(ItemRarityEnums.Legendary, ImageEnums.FrenzyIcon, "Martyrdom", true),
    ArbiterMultiTargeting(ItemRarityEnums.Rare, ImageEnums.ArbiterMultiTargetIcon, "Arbiter Multi Targeting", true),
    ConstructionKit(ItemRarityEnums.Legendary, ImageEnums.ConstructionKitIcon, "Construction Kit", true),
    SynergeticLink(ItemRarityEnums.Legendary, ImageEnums.SynergeticLinkIcon, "Synergetic Link", false),
    EmergencyRepairs(ItemRarityEnums.Rare, ImageEnums.EmergencyRepairsIcon, "Emergency Repairs", true),
    StickyDynamite(ItemRarityEnums.Common, ImageEnums.StickyDynamite, "Sticky Dynamite", true),
    EternaFlame(ItemRarityEnums.Legendary, ImageEnums.Eternaflame, "EternaBurn", true),
    EphemeralBlaze(ItemRarityEnums.Rare, ImageEnums.EphemeralBlaze, "Ephemeral Blaze", true),
    AimAssist(ItemRarityEnums.Legendary, ImageEnums.AimAssist, "Aim Assist", true),
    HighVelocityLasers(ItemRarityEnums.Rare, ImageEnums.HighVelocityLasers, "High Velocity Lasers", false),
    InfernalPreIgniter(ItemRarityEnums.Legendary, ImageEnums.InfernalPreIgniter, "Infernal Pre-igniter", true),
    DistributedHeat(ItemRarityEnums.Relic, ImageEnums.DistributedHeatIcon, "Distributed Heat", true);

    private ItemRarityEnums itemRarity;
    private ImageEnums itemIcon;
    private String itemName;
    private boolean enabled;

    ItemEnums(ItemRarityEnums itemRarity, ImageEnums imageEnums, String itemName, boolean enabled) {
        this.itemRarity = itemRarity;
        this.itemIcon = imageEnums;
        this.itemName = itemName;
        this.enabled = enabled;
    }

    public static ItemEnums getRandomItemByRarity(ItemRarityEnums category) {
        List<ItemEnums> matchingItems = new ArrayList<>();
        if (category.equals(ItemRarityEnums.Locked)) {
            return ItemEnums.Locked;
        }

        // Loop through all ItemEnums and add those that match the given category
        for (ItemEnums item : ItemEnums.values()) {
            if (!item.equals(ItemEnums.Locked) && item.getItemRarity() == category) {
                matchingItems.add(item);
            }
        }

        // If there are no items in the category, return null or throw an exception
        if (matchingItems.isEmpty()) {
            return getRandomItemByRarity(ItemRarityEnums.Common);
        }

        // Select a random item from the list
        Random rand = new Random();
        return matchingItems.get(rand.nextInt(matchingItems.size()));
    }

    public ItemRarityEnums getItemRarity() {
        return this.itemRarity;
    }


    public ImageEnums getItemIcon() {
        return itemIcon;
    }

    public String getItemName() {
        return itemName;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public static boolean isRelicAvailable() {
        // Check every relic item
        for (ItemEnums item : ItemEnums.values()) {
            if (item.getItemRarity() == ItemRarityEnums.Relic) {
                // If this relic is not in the player's inventory,
                // then there is still a relic available to obtain.
                if (PlayerInventory.getInstance().getItemFromInventoryIfExists(item) == null) {
                    return true;
                }
            }
        }

        // All relics are already in the inventory.
        return false;
    }
}
