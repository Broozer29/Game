package net.riezebos.bruus.tbd.game.items;

import com.fasterxml.jackson.annotation.JsonAlias;
import net.riezebos.bruus.tbd.game.items.enums.ItemCategoryEnums;
import net.riezebos.bruus.tbd.game.items.enums.ItemRarityEnums;
import net.riezebos.bruus.tbd.visualsandaudio.data.image.ImageEnums;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public enum ItemEnums {

    //Disabled/deprecated stuff
    Thornweaver(ItemRarityEnums.Relic, ImageEnums.ThornWeaver, "Thornweaver", false, null),
    BarbedAegis(ItemRarityEnums.Rare, ImageEnums.BarbedAegis, "Barbed Aegis", false, null),
    BarbedMissiles(ItemRarityEnums.Rare, ImageEnums.BarbedMissiles, "Barbed Missiles", false, null),
    ProtossThorns(ItemRarityEnums.Rare, ImageEnums.Test_Image, "Thorned Ships", false, null),
    Locked(ItemRarityEnums.Locked, ImageEnums.LockedIcon, "Locked", false, null),
    RepulsionArmorPlate(ItemRarityEnums.Common, ImageEnums.Starcraft2_Health_Upgrade_2, "Armor Plate", false, null), //It's boring and never used
    MoneyPrinter(ItemRarityEnums.Rare, ImageEnums.MoneyPrinter, "Loot Box", false, null), //Completely fucks up the pacing & has broken implementation
    PyrrhicProtocol(ItemRarityEnums.Legendary, ImageEnums.PyrrhicProtocolIcon, "Pyrrhic Protocol", false, null), //you dont want your beacon to die (unless, beacon build???)
    VengeanceProtocol(ItemRarityEnums.Rare, ImageEnums.VengeanceProtocolIcon, "Vengeance Protocol", false, null),
    PuncturingPierce(ItemRarityEnums.Legendary, ImageEnums.PuncturingPierces, "Puncturing Pierce", false, null), //disabled want saai
    Guillotine(ItemRarityEnums.Legendary, ImageEnums.Guillotine, "Guillotine", false, null), //disabled want fundamenteel niet eens met de spirit van deze item, saaie item en een nachtmerrie om omheen te designen
    RocketLauncher(ItemRarityEnums.Rare, ImageEnums.Starcraft2_Dual_Rockets, "Rocket Launcher", false, null),
    ArmorPiercingRounds(ItemRarityEnums.Rare, ImageEnums.Starcraft2_Armor_Piercing, "Piercing Rounds", false, null),
    KineticDynamo(ItemRarityEnums.Legendary, ImageEnums.KineticDynamoIcon, "Kinetic Dynamo", false, null), //todo multiplayer update broke it and I never fixed it
    EnergySiphon(ItemRarityEnums.Rare, ImageEnums.Starcraft2_Energy_Siphon, "Energy Siphon", false, null),

    BombasticBarrier(ItemRarityEnums.Rare, ImageEnums.BombasticBarrier, "Bombastic Barrier", false, ItemCategoryEnums.Defensive),
    BarrierBooster(ItemRarityEnums.Common, ImageEnums.Starcraft2_BatteryUpgrade, "Barrier Booster", true, ItemCategoryEnums.Defensive),
    BarrierBackfire(ItemRarityEnums.Legendary, ImageEnums.BarrierBackfire, "Barrier Backfire", true, ItemCategoryEnums.Defensive),
    @JsonAlias("BlizzardBarrier") //Its old name, so saves from before the rename still load
    PlasmaBarrier(ItemRarityEnums.Legendary, ImageEnums.CalmInChaos, "Plasma Barrier", true, ItemCategoryEnums.Offensive),

    //Relics 2.0
    //generic relics
    Placeholder(ItemRarityEnums.Relic, ImageEnums.SmallDroneItemIcon, "Placeholder", true, ItemCategoryEnums.Offensive),
    BonusKaart(ItemRarityEnums.Relic, ImageEnums.BonusKaart, "Bonus Kaart", true, ItemCategoryEnums.Utility),
    CashInfusion(ItemRarityEnums.Relic, ImageEnums.CashInfusion, "Cash Infusion", true, ItemCategoryEnums.Utility),
    ShieldStabilizer(ItemRarityEnums.Relic, ImageEnums.ShieldStabilizer, "Shield Stabilizer", true, ItemCategoryEnums.Defensive),
    GlassCannon(ItemRarityEnums.Relic, ImageEnums.GlassCannon, "Glass Cannon", true, ItemCategoryEnums.Offensive),
    HelpRequested(ItemRarityEnums.Relic, ImageEnums.MoneyPrinter, "Help Requested", true, ItemCategoryEnums.Utility),
    WisdomBall(ItemRarityEnums.Relic, ImageEnums.WondrousWisdomball, "Wondrous Wisdomball", true, ItemCategoryEnums.Utility),
    Stuivie(ItemRarityEnums.Relic, ImageEnums.StuiversBestFriend, "Stuivie", true, ItemCategoryEnums.Defensive),

    //captain relics
    ModuleAccuracy(ItemRarityEnums.Relic, ImageEnums.Starcraft2LockOn, "Module: Accuracy", true, ItemCategoryEnums.Offensive),
    BouncingLasers(ItemRarityEnums.Relic, ImageEnums.Starcraft2BouncingLaser, "Bouncing Lasers", true, ItemCategoryEnums.Utility),
    ModuleElectrify(ItemRarityEnums.Relic, ImageEnums.ModuleElectrify, "Module: Electric Razor", true, ItemCategoryEnums.Utility),
    ModuleSynergize(ItemRarityEnums.Relic, ImageEnums.ModuleCommand, "Module: Synergize", true, ItemCategoryEnums.Utility),
    UpgradeFocusFire(ItemRarityEnums.Relic, ImageEnums.ModuleFocusFire, "Upgrade: Focus Fire", true, ItemCategoryEnums.Offensive),
    AnionInverter(ItemRarityEnums.Relic, ImageEnums.AnionInverter, "Anion Inverter", true, ItemCategoryEnums.Utility),
    BigIron(ItemRarityEnums.Relic, ImageEnums.BigIron, "Big Iron", false, null), //disabled want dit voelt buggy aan en ook niet echt fijn om mee te spelen
    OneShotOneKill(ItemRarityEnums.Relic, ImageEnums.OneShotOneKill, "One shot, one kill", true, ItemCategoryEnums.Offensive),
    ElectricDestabilizer(ItemRarityEnums.Relic, ImageEnums.Starcraft2_Protoss_Shield_Disintegrate, "Electric Destabilizer", true, ItemCategoryEnums.Utility),
    SideCannons(ItemRarityEnums.Relic, ImageEnums.SideCannons, "Side Cannons", true, ItemCategoryEnums.Offensive),

    //firefighter relics
    ModuleScorch(ItemRarityEnums.Relic, ImageEnums.ModuleScorchIcon, "Module: Scorch", true, ItemCategoryEnums.Utility),
    BeckoningFlames(ItemRarityEnums.Relic, ImageEnums.EntanglingFlames, "Beckoning Flames", true, ItemCategoryEnums.Offensive),
    RingOfFire(ItemRarityEnums.Relic, ImageEnums.RingOfFire, "Ring of Fire", true, ItemCategoryEnums.Offensive),
    FieryImplosion(ItemRarityEnums.Relic, ImageEnums.FieryImplosion, "Fiery Implosion", true, ItemCategoryEnums.Offensive),
    FireWithoutGasIsAss(ItemRarityEnums.Relic, ImageEnums.WithoutGasItsAss, "Without gas it's ass", true, ItemCategoryEnums.Offensive),

    //carrier relics
    ArbiterDamage(ItemRarityEnums.Relic, ImageEnums.ArbiterDamage, "Arbit Inversion", true, ItemCategoryEnums.Offensive),
    PulsingBeacon(ItemRarityEnums.Relic, ImageEnums.PulsingBeacon, "Pulsing Beacon", true, ItemCategoryEnums.Offensive),
    InverseRetrieval(ItemRarityEnums.Relic, ImageEnums.InversionRetrieval, "Inverse Retrieval", true, ItemCategoryEnums.Utility),


    //Mutalisk relics
    Consume(ItemRarityEnums.Relic, ImageEnums.Consume, "Consume", true, ItemCategoryEnums.Utility),
    InstantVileEruption(ItemRarityEnums.Relic, ImageEnums.InstantVileEruption, "Spontaneous Combustion", true, ItemCategoryEnums.Utility),
    ExplosiveBile(ItemRarityEnums.Relic, ImageEnums.ExplosiveBile, "Explosive Bile", true, ItemCategoryEnums.Offensive),
    TripleTongue(ItemRarityEnums.Relic, ImageEnums.TripleTongue, "Triple Tongue", true, ItemCategoryEnums.Offensive),
    PiercingBileBit(ItemRarityEnums.Relic, ImageEnums.PiercingBileBits, "Piercing Bile Bit", true, ItemCategoryEnums.Offensive),
    PoisonedNeedles(ItemRarityEnums.Relic, ImageEnums.PoisonedNeedles, "Poisoned Needles", true, ItemCategoryEnums.Offensive),

    //Mutalisk items
    //defensive/healing
    ThickHide(ItemRarityEnums.Common, ImageEnums.ThickHide, "Thick Hide", true, ItemCategoryEnums.Defensive),
    RestorativeTissue(ItemRarityEnums.Common, ImageEnums.RestorativeTissue, "Restorative Tissue", true, ItemCategoryEnums.Defensive),
    RavenousRegeneration(ItemRarityEnums.Rare, ImageEnums.RavenousRegeneration, "Ravenous Regeneration", true, ItemCategoryEnums.Defensive),

    //todo vilehardening has too much overlap with adaptivechitin
    VileHardening(ItemRarityEnums.Rare, ImageEnums.VileHardening, "Vile Hardening", false, ItemCategoryEnums.Defensive),

    //offensive/damage
    ToxicEruption(ItemRarityEnums.Legendary, ImageEnums.ToxicEruption, "Toxic Eruption", true, ItemCategoryEnums.Offensive),
    FragmentationSacs(ItemRarityEnums.Common, ImageEnums.FragmentationSacs, "Fragmentation Sacs", true, ItemCategoryEnums.Offensive),
    PoisonedBile(ItemRarityEnums.Rare, ImageEnums.PoisonedBile, "Poisoned Bile", true, ItemCategoryEnums.Offensive),
    DigestiveCoating(ItemRarityEnums.Rare, ImageEnums.DigestiveCoating, "Digestive Coating", true, ItemCategoryEnums.Offensive),
    ForcefulDetonation(ItemRarityEnums.Rare, ImageEnums.ForcefulDetonation, "Forceful Detonation", true, ItemCategoryEnums.Utility),
    VileInfestation(ItemRarityEnums.Legendary, ImageEnums.VileInfestation, "Vile Infestation", true, ItemCategoryEnums.Offensive),
    VileReverberation(ItemRarityEnums.Legendary, ImageEnums.VileReverberation, "Vile Reverberation", true, ItemCategoryEnums.Offensive),
    PredatoryMetabolism(ItemRarityEnums.Common, ImageEnums.PredatoryMetabolism, "Predatory Metabolism", true, ItemCategoryEnums.Offensive),
    SiphoningBile(ItemRarityEnums.Legendary, ImageEnums.SiphoningBile, "Siphoning Bile", true, ItemCategoryEnums.Utility),
    Carnivorism(ItemRarityEnums.Common, ImageEnums.Carnivorism, "Carnivorism", true, ItemCategoryEnums.Defensive),
    AdaptiveChitin(ItemRarityEnums.Common, ImageEnums.VileHardening, "Adaptive Chitin", true, ItemCategoryEnums.Defensive),
    ViolentRestitution(ItemRarityEnums.Legendary, ImageEnums.ViolentRestitution, "Violent Restitution", true, ItemCategoryEnums.Defensive),

    //other/utlity
    CentripetalExplosion(ItemRarityEnums.Legendary, ImageEnums.CentripetalExplosion, "Centripetal Explosion", true, ItemCategoryEnums.Utility),
    ForcefulSpit(ItemRarityEnums.Common, ImageEnums.ForcefulSpit, "Forceful Spit", true, ItemCategoryEnums.Utility),


    //-----------------------------
    LeechingLasers(ItemRarityEnums.Rare, ImageEnums.LeechingLasers, "Leeching Lasers", false, null),
    ElectroShredding(ItemRarityEnums.Legendary, ImageEnums.Electroshedding, "Electro Shredding", true, null),
    PlasmaCoatedBullets(ItemRarityEnums.Common, ImageEnums.Starcraft2_Blue_Flame, "Plasma Bullets", true, null),
    Recycler(ItemRarityEnums.Rare, ImageEnums.Recycler, "Recycler", true, null),
    PhotonPiercer(ItemRarityEnums.Common, ImageEnums.Starcraft2_Concussive_Shells, "Photon Piercer", true, null),
    CannisterOfGasoline(ItemRarityEnums.Rare, ImageEnums.CannisterOfGasoline, "Gasoline", true, null),
    RegenerativeSteel(ItemRarityEnums.Common, ImageEnums.Starcraft2_Heal, "Regenerative Steel", true, null),
    Battery(ItemRarityEnums.Rare, ImageEnums.Starcraft2_Battery, "Battery", true, null),
    FocusCrystal(ItemRarityEnums.Common, ImageEnums.Starcraft2Keystone, "Focus Crystal", true, null),
    AdvancedOptics(ItemRarityEnums.Common, ImageEnums.Starcraft2_Advanced_Optics, "Advanced Optics", true, null),
    PlatinumSponge(ItemRarityEnums.Rare, ImageEnums.Starcraft2_Platinum_Sponge, "Platinum Sponge", true, null),
    EmergencyRepairBot(ItemRarityEnums.Common, ImageEnums.Starcraft2_Vespene_Drone, "Repair Bot", true, null),
    Overclock(ItemRarityEnums.Rare, ImageEnums.Starcraft2_Overclock, "Overclock", true, null),
    PlasmaLauncher(ItemRarityEnums.Rare, ImageEnums.Starcraft2_Focused_Crystal, "Plasma Launcher", true, null),
    GuardianDrone(ItemRarityEnums.Common, ImageEnums.Starcraft2_Seeker_Missile, "Guardian Drone", true, null),
    UpgradeOverload(ItemRarityEnums.Rare, ImageEnums.Starcraft2_Auto_Tracking, "Upgrade: Overload", true, null),
    UpgradePrecision(ItemRarityEnums.Legendary, ImageEnums.UpgradePrecision, "Upgrade: Precision", true, null),
    UpgradeSpeed(ItemRarityEnums.Rare, ImageEnums.UpgradeSpeed, "Upgrade: Speed", true, null),
    PiercingMissiles(ItemRarityEnums.Legendary, ImageEnums.PiercingLaser, "Piercing Lasers", true, null),
    VIPTicket(ItemRarityEnums.Legendary, ImageEnums.VIPTicket, "VIP Ticket", true, null),
    ElectricSupercharger(ItemRarityEnums.Legendary, ImageEnums.Starcraft2_Psi_Storm2, "Electric Supercharger", true, null),
    Adrenaline(ItemRarityEnums.Legendary, ImageEnums.Adrenaline, "Adrenaline", true, null),
    ExplosiveLaserbeams(ItemRarityEnums.Legendary, ImageEnums.ExplosiveLaserbeams, "Explosive Laserbeams", true, null),
    ExplosiveGreed(ItemRarityEnums.Legendary, ImageEnums.ExplosiveGreed, "Explosive Greed", true, null),
    Contract(ItemRarityEnums.Common, ImageEnums.Contract, "Contract", true, null),
    StickyOil(ItemRarityEnums.Rare, ImageEnums.StickyOilIcon, "Sticky Oil", true, null),
    CorrosiveOil(ItemRarityEnums.Legendary, ImageEnums.CorrosiveOil, "Corrosive Oil", true, null),
    ScorchingFury(ItemRarityEnums.Common, ImageEnums.Starcraft2RepairBeam, "Scorching Fury", true, null),
    FlameDetonation(ItemRarityEnums.Legendary, ImageEnums.Starcraft2_MineExplosion, "Flame Detonation", true, null),
    EscalatingFlames(ItemRarityEnums.Common, ImageEnums.EscalatingFlames, "Escalating Flames", true, null),
    FuelCannister(ItemRarityEnums.Legendary, ImageEnums.FuelCannister, "Fuel Cannister", true, null),
    BargainBucket(ItemRarityEnums.Legendary, ImageEnums.BargainBucket, "Bargain Bucket", true, null),
    ProtossScout(ItemRarityEnums.Common, ImageEnums.ScoutItem, "Hangar Bay: Scout", true, null),
    ProtossArbiter(ItemRarityEnums.Rare, ImageEnums.ArbiterItem, "Hangar Bay: Arbiter", true, null),
    ProtossShuttle(ItemRarityEnums.Common, ImageEnums.ShuttleItem, "Hangar Bay: Shuttle", true, null),
    ProtossCorsair(ItemRarityEnums.Rare, ImageEnums.CorsairItemIcon, "Hangar Bay: Corsair", true, null),
    HangarBayUpgrade(ItemRarityEnums.Legendary, ImageEnums.HangarBayIcon, "Hangar Bay Upgrade", true, null),
    RallyTheFleet(ItemRarityEnums.Rare, ImageEnums.RallyTheFleetIcon, "Rally the Fleet", true, null),
    Martyrdom(ItemRarityEnums.Legendary, ImageEnums.FrenzyIcon, "Martyrdom", true, null),
    ArbiterMultiTargeting(ItemRarityEnums.Rare, ImageEnums.ArbiterMultiTargetIcon, "Arbiter Multi Targeting", true, null),
    ConstructionKit(ItemRarityEnums.Legendary, ImageEnums.ConstructionKitIcon, "Construction Kit", true, null),
    SynergeticLink(ItemRarityEnums.Legendary, ImageEnums.SynergeticLinkIcon, "Synergetic Link", false, null),
    EmergencyRepairs(ItemRarityEnums.Rare, ImageEnums.EmergencyRepairsIcon, "Emergency Repairs", true, null),
    StickyDynamite(ItemRarityEnums.Common, ImageEnums.StickyDynamite, "Sticky Dynamite", true, null),
    EternaFlame(ItemRarityEnums.Legendary, ImageEnums.Eternaflame, "EternaBurn", true, null),
    EphemeralBlaze(ItemRarityEnums.Rare, ImageEnums.EphemeralBlaze, "Ephemeral Blaze", true, null),
    AimAssist(ItemRarityEnums.Legendary, ImageEnums.AimAssist, "Aim Assist", true, null),
    HighVelocityLasers(ItemRarityEnums.Rare, ImageEnums.HighVelocityLasers, "High Velocity Lasers", false, null),
    InfernalPreIgniter(ItemRarityEnums.Legendary, ImageEnums.InfernalPreIgniter, "Infernal Pre-igniter", true, null),
    DistributedHeat(ItemRarityEnums.Relic, ImageEnums.DistributedHeatIcon, "Distributed Heat", true, null);

    private ItemRarityEnums itemRarity;
    private ImageEnums itemIcon;
    private String itemName;
    private boolean enabled;
    private ItemCategoryEnums itemCategory; //null while the item is not tagged yet; then the shop shows no category

    ItemEnums(ItemRarityEnums itemRarity, ImageEnums imageEnums, String itemName, boolean enabled, ItemCategoryEnums itemCategory) {
        this.itemRarity = itemRarity;
        this.itemIcon = imageEnums;
        this.itemName = itemName;
        this.enabled = enabled;
        this.itemCategory = itemCategory;
    }

    public ItemCategoryEnums getItemCategory() {
        return itemCategory;
    }

    public void setItemCategory(ItemCategoryEnums itemCategory) {
        this.itemCategory = itemCategory;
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
