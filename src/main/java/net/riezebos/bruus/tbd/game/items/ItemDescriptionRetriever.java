package net.riezebos.bruus.tbd.game.items;

import net.riezebos.bruus.tbd.game.gameobjects.friendlies.PlaceholderDrone;
import net.riezebos.bruus.tbd.game.gameobjects.friendlies.drones.droneTypes.protoss.ProtossArbiter;
import net.riezebos.bruus.tbd.game.gameobjects.friendlies.drones.droneTypes.protoss.ProtossScout;
import net.riezebos.bruus.tbd.game.gameobjects.friendlies.drones.droneTypes.protoss.ProtossShuttle;
import net.riezebos.bruus.tbd.game.gameobjects.missiles.specialAttacks.SpecialAttack;
import net.riezebos.bruus.tbd.game.gameobjects.neutral.interactable.BioMassOrb;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerManager;
import net.riezebos.bruus.tbd.game.gameobjects.player.PlayerStats;
import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.gamestate.GameState;
import net.riezebos.bruus.tbd.game.items.effects.effectimplementations.DamageOverTime;
import net.riezebos.bruus.tbd.game.items.items.*;
import net.riezebos.bruus.tbd.game.items.items.captain.*;
import net.riezebos.bruus.tbd.game.items.items.carrier.*;
import net.riezebos.bruus.tbd.game.items.items.deprecated.ArmorPiercingRounds;
import net.riezebos.bruus.tbd.game.items.items.firefighter.*;
import net.riezebos.bruus.tbd.game.items.items.mutalisk.*;

public class ItemDescriptionRetriever {

    private ItemDescriptionRetriever() {

    }


    /*
            ITEM DISTRIBUTION AS OF 14-12-2026 (only enabled items, based on isAvailable())
                (universal + mechanical + shared + class specific = total amount)
                universal:      available to every class, Mutalisk included
                mechanical:     available to Captain, FireFighter and Carrier, not the Mutalisk
                shared:         available to exactly two classes
                Relics are offered in the relic selection, everything else can be rolled in the shop

            CAPTAIN:
                Relics:         7 + 1 + 0 + 9   = 17
                Legendaries:    2 + 2 + 2 + 4   = 10
                Rares:          0 + 2 + 2 + 4   = 8
                Commons:        1 + 4 + 2 + 3   = 10
                TOTAL:                          = 45 (28 can be rolled in the shop)

            FIREFIGHTER:
                Relics:         7 + 1 + 0 + 6   = 14
                Legendaries:    2 + 2 + 1 + 6   = 11
                Rares:          0 + 2 + 2 + 3   = 7
                Commons:        1 + 4 + 1 + 2   = 8
                TOTAL:                          = 40 (26 can be rolled in the shop)

            CARRIER:
                Relics:         7 + 1 + 0 + 3   = 11
                Legendaries:    2 + 2 + 1 + 4   = 9
                Rares:          0 + 2 + 0 + 5   = 7
                Commons:        1 + 4 + 1 + 2   = 8
                TOTAL:                          = 35 (24 can be rolled in the shop)

            MUTALISK:
                Relics:         7 + 0 + 0 + 6   = 13
                Legendaries:    2 + 0 + 0 + 6   = 8
                Rares:          0 + 0 + 0 + 5   = 5
                Commons:        1 + 0 + 0 + 7   = 8
                TOTAL:                          = 34 (21 can be rolled in the shop)

        Planned mutalisk items:
Bile Bits core (rare): "Volatile Spines" (working name)
- Largest challenge (Claude: skip this item, as it needs refinement before implementation): stacked bile bits will require visual indication if players are expected to play around it. This is a problem: there is currently no existing sprite animation and even worse: there is no logic in the engine that keeps the bile bits on the same spot as impact after the enemy rotates, this will require new logic in the logic of Effects with a list of spriteanimations and constant recalculations of the xoffset/yoffset, angledegrees and distance from impact to incorporate
- Main effect: Bile Bits that hit an enemy stick to it instead of vanishing. Your next Bile detonation ruptures every stuck bit for X% (+X%) damage.
- How it changes play: Detonation becomes a rhythm. You spit, detonate, the bits embed, then you spit and detonate again to rupture them. Each detonation is both an attack and a trigger, so the skill lies in timing and placement, not raw damage.
- What it ties together:
  - Fragmentation Sacs means more bits stick.
  - Velocity gets bits to targets further away.
  - The Bile debuff also boosts the rupture damage.
  - Piercing bits (relic) stick to several enemies in one pass. That's a bonus, not a requirement, so it doesn't break your relic rule.
- What stacks: rupture damage. Pure Bile Bits players will probably want a cap on stuck bits per enemy for balance.
- Note: 2 ways to go about this: Either the stacks should disappear after a short time, forcing the player to play around rupturing it intentionally. Or, let them stick indefinately, but then to make it interesting, make the damage be real low but increased with each bile bit stack to create exponential damage. Might be problematic with bosses.

Legendary: Violent Restitution
- Killing enemies with a Vile Eruption heals you for X hitpoints. If you are healed to maximum health this way, reduce the cooldown of the next Vile Eruption by 50%



     */


    public static String getDescriptionOfItem(ItemEnums itemEnums) {
        switch (itemEnums) {
            //--------------------------------------generic items--------------------------------------
            //7
            case GlassCannon -> {
                return "Deal " + Math.round(GlassCannon.damagePerOffensiveItem * 100) + "% increased damage for each unique Offensive item you have. All Defensive item effects are halved in strength.";
            } //relic
            case HelpRequested -> {
                return "Contracts become FREE and will always reward LEGENDARY items. Contracts now require you to kill " + HelpRequested.miniBossesRequired + " mini bosses during a SINGLE LEVEL to be completed.";
            } //relic
            case ElectricDestabilizer -> {
                return "Electroshred now stuns non-boss enemies for " + Math.round(ElectricDestabilizer.duration) + " seconds. Preventing them from moving and attacking. Enemies that die whilst frozen create a Frost Explosion dealing " + Math.round(ElectricDestabilizer.explosionDamageMultiplier * 100) + "% damage that freezes enemies for " + Math.round(ElectricDestabilizer.duration) + " seconds.";
            } //relic
            case ShieldStabilizer -> {
                return "Shield regeneration is no longer interrupted by taking damage.";
            } //relic
            case BonusKaart -> {
                return "Gain an additional copy of every first item you purchase in the shop.";
            } //relic
            case CashInfusion -> {
                return "Cash carriers no longer spawn. Critical Strikes have a " + Math.round(CashInfusion.spawnChance * 100) + "% chance to drop a coin worth " + CashInfusion.mineralsPerPickup + " minerals.";
            } //relic
            case Placeholder -> {
                SpaceShip spaceShip = PlayerManager.getInstance().getSpaceship();
                double value = PlaceholderDrone.getStationDamage(spaceShip) / PlaceholderDrone.getStationAttackInterval(spaceShip);
                value = 4f; //todo currently this translates to 400% dmg/sec but this item needs a rework so only a description update for now
                return "Killing an enemy spawns a temporary stationary drone dealing " + String.format("%.1f", value) + " damage per second. Drone upgrades are twice as effective on Placeholder drones. Maximum of " + Placeholder.maxStations + " drones can be spawned at once.";
            } //relic
            case WisdomBall -> {
                return "Refreshes in the shop have a chance to be wondrous.";
            }
            case Stuivie -> {
                return "Gain 1 free revival per round. Upon reviving unleash an explosion dealing " + Math.round(StuiversBestFriend.explosionDamageAmount * 100) + "% damage.";
            } //relic / disabled in multiplayer


            //4
            case VIPTicket -> {
                return "Grants 1 (+1) FREE shop refresh whenever you enter the shop.";
            } //legendary
            case Guillotine -> {
                return "Enemies that are damaged below " + Math.round(Guillotine.hitpointsThreshold * 100) + " % (+" + Math.round(Guillotine.hitpointsThreshold * 100) + "%) of their health are instantly killed.";
            } //legendary
            case ExplosiveGreed -> {
                return "Coins now explode on pickup for " + Math.round(ExplosiveGreed.baseDamageModifier * 100) + "% damage. Damage is increased by " + Math.round(ExplosiveGreed.damageModifierPerCoinPickup * 100) + "% (+" + Math.round(ExplosiveGreed.damageModifierPerCoinPickup * 100) + "%) for every coin you have picked up since acquiring this item.";
            } //legendary
            case BlizzardBarrier -> {
                double value = BlizzardBarrier.damageModifier
                        * (1.0 / SpecialAttack.defaultInternalTickCooldown)
                        * 100.0;
                return "Whilst your shields are above "
                        + Math.round(BlizzardBarrier.hitPointRequirement * 100)
                        + "% health, they generate a storm of ice dealing up to "
                        + Math.round(value) + "% (+" + Math.round(value)
                        + "%) damage per second based on the current hitpoints of your shield.";
            } //legendary

            //4
            case CannisterOfGasoline -> {
                return "Enemies explode on death, creating an explosion that applies Ignite to enemies dealing " +
                        Math.round(Math.round(PlayerStats.igniteDamageMultiplier * 100) * (PlayerStats.igniteDuration / DamageOverTime.damageInterval)) + "% (+" + Math.round(CannisterOfGasoline.igniteDamageBonus * 100) + "%) damage over " +
                        PlayerStats.igniteDuration + " seconds.";
            } //rare
            case DistributedHeat -> {
                return "Your flamethrower now fires in ALL directions but at reduced intensity. Flamethrower deals " + Math.round(Math.abs(1 - DistributedHeat.damageRatio) * 100) + "% reduced damage.";
            }
            case Battery -> {
                return "Your special attack gains 1 (+1) additional charge.";
            } //rare
            case PlatinumSponge -> {
                return "Reduces all damage taken by " + Math.round(PlatinumSponge.damageReduction) + ". Damage taken cannot be reduced below 1";
            } //rare
            case UpgradeOverload -> {
                return "When a drone strikes a target, it has a " + Math.round(UpgradeOverload.procChance * 100) + "% chance to fire a Plasma Shot at the target. Increases all Plasma damage by " + Math.round(UpgradeOverload.plasmaDamageIncrease * 100) + "% (+" + Math.round(UpgradeOverload.plasmaDamageIncrease * 100) + "%).";
            } //rare
            case UpgradeSpeed -> {
                return "Drones gain " + Math.round(UpgradeSpeed.attackSpeedModifier * 100) + "% increased attack speed.";
            } //rare
            case UpgradePrecision -> {
                return "Drones gain " + Math.round(UpgradePrecision.critChance * 100) + "% chance to critically strike, dealing double damage.";
            }
            case Recycler -> {
                return "Enemies damaged by your Laserbeam or Electroshred gain a " + String.format("%.1f", Recycler.spawnChance * 100) + "% (+" + String.format("%.1f", Recycler.spawnChance * 100) + "%) chance to spawn a Recycle Part on death. Picking up a Recycle Part instantly restores a charge for your secondary attack.";
            }
            //6
            case EmergencyRepairBot -> {
                return "When dropping below " + Math.round(EmergencyRepairBot.healthActivationRatio * 100) + "% health, instantly heals you for " +
                        Math.round(EmergencyRepairBot.healingFactor * 100) + "% max hitpoints. Consumed on use.";
            } //rare
            case Overclock -> {
                return "Increases attack speed by " + Math.round(Overclock.attackSpeedBonus) + "%";
            } //common
            case AdvancedOptics -> {
                return "Your attacks gain " + Math.round(AdvancedOptics.critChance * 100) + "% additional critical strike chance. Critical strikes deal double damage.";
            } //common
            case RegenerativeSteel -> {
                double value = RegenerativeSteel.repairAmount * (1000f / 15f);
                return "Regenerate " + String.format("%.1f", value) +
                        " additional hitpoints per second.";
            } //commmon
            case GuardianDrone -> {
                return "Gain 1 invincible drone. It attacks automatically dealing 100% damage. Drones do not apply item effects unless otherwise stated.";
            } //common
            case Contract -> {
                return "After killing " + Contract.killCountRequired + " enemies, transform into a random rare or legendary item upon entering the shop.";
            } //common
            //--------------------------------------captain items--------------------------------------
            //6
            case BouncingLasers -> {
                return "Piercing missiles bounce towards enemies instead. Missiles deal +" +
                        Math.round(BouncingLasers.bonusDamagePercentage * 100) +
                        "% additional damage after each bounce. Missiles pierce 1 additional time.";
            } //relic
            case ModuleElectrify -> {
                return "Whenever you fire Electroshred, your drones fire a copy of it. Can occur once every " +
                        String.format("%.1f", ModuleElectrify.cooldown) +
                        " seconds. Electroshred fired from drones destroys enemy projectiles.";
            } //relic
            case ModuleSynergize -> {
                return "Your drones now fire when you fire. Maximum drone capacity is increased to " + ModuleCommand.maxDronesCapacity + ".";
            } //relic
            case RocketLauncher -> {
                return "Drone attacks have a " + Math.round(RocketLauncher.rocketChance * 100) + "% chance to fire an exploding rocket instead, dealing " + Math.round(RocketLauncher.damagePerStack * 100) + "% drone damage per stack.";
            } //rare
            case AnionInverter -> {
                return "Electroshred cooldown decreased by " + Math.abs(Math.round(AnionInverter.cooldownModifier * 100)) + "%. Electroshred damage increased by " + Math.round(AnionInverter.damageModifier * 100) + "%. Electroshred size increased by " + Math.round(AnionInverter.scaleBonus * 100) + "%. Electroshred NO LONGER destroys projectiles.";
            } //relic
            case UpgradeFocusFire -> {
                return "After your laserbeam hits a target, all drones immediately fire 1 shot towards the target.";
            } //relic
            case OneShotOneKill -> {
                return "Your missiles that strike enemies with " + Math.round(OneShotOneKill.hpRequirement * 100) + "% hp will always critically strike and have their damage increased by " + Math.round(OneShotOneKill.damageAmplificationModifier * 100) + "%.";
            } //relic
            case SideCannons -> {
                return "Fire " + SideCannons.additionalMissiles + " additional missiles whenever you fire a laserbeam.";
            }

            //3
            case ElectricSupercharger -> {
                return "Your Electro Shred area of effect is improved and deals +" +
                        Math.round(ElectricSupercharger.buffAmount * 100) +
                        "% damage. Your Electro Shred gains " + Math.round(ElectricSupercharger.bonusSizeMultiplier * 100) + "% size.";
            } //legendary
            case ExplosiveLaserbeams -> {
                return "Your missiles cause an explosion when striking enemies dealing " + Math.round(ExplosiveLaserbeams.damageModifier * 100) + "% additional damage.";
            } //legendary
            case ElectroShredding -> {
                return "Electroshred damage is increased by up to " + Math.round(ElectroShredding.bonusDamage * 100) + "% (+" + Math.round(ElectroShredding.bonusDamage * 100) + "%) based on the percentage of your current shield hitpoints. Also applies to the Electroshred of your drones.";
            } //legendary

            //2
            case HighVelocityLasers -> {
                return "Your missiles gain " + (Math.round(HighVelocityLasers.moveSpeedModifier * 100) + "% movement speed.");
            } //rare
            case PlasmaLauncher -> {
                return "Your attacks gain a " + Math.round(PlasmaLauncher.procChance * 100) + "% chance on hitting an enemy to fire a piercing Plasma Shot for " + Math.round(PlasmaLauncher.damageMultiplier * 100) + "% damage. Increases all Plasma damage by " + Math.round(PlasmaLauncher.plasmaDamageIncrease * 100) + "% (+" + Math.round(PlasmaLauncher.plasmaDamageIncrease * 100) + "%).";
            } //rare

            //3
            case PhotonPiercer -> {
                return "Your missiles that hit enemies with " + Math.round(PhotonPiercer.hpRequirement * 100) + "% or more health deal " +
                        Math.round(PhotonPiercer.damageAmplificationModifier * 100) + "% (+" + Math.round(PhotonPiercer.damageAmplificationModifier * 100) +
                        "%) additional damage.";
            } //common
            case FocusCrystal -> {
                return "Your missiles deal " + Math.round(FocusCrystal.damageAmplificationModifier * 100) +
                        "% additional damage to nearby enemies.";
            } //common
            case StickyDynamite -> {
                return "Your missiles have " + Math.round(StickyDynamite.chanceToProc * 100) + "% chance to cause an explosion for " +
                        Math.round(StickyDynamite.explosionDamage * 100) + "% (+" + Math.round(StickyDynamite.explosionDamage * 100) + "%) additional damage";
            } //common
            //--------------------------------------firefighter items--------------------------------------
            //2
            case BeckoningFlames -> {
                return "Automatically fire a missile dealing " + Math.round(BeckoningFlames.damageBonus * 100) + "% damage to Ignited targets every 0.75 seconds.";
            } //relic
            case ModuleScorch -> {
                return "Drones are transformed into fireballs that damage enemies and apply Ignite.";
            } //relic
            case RingOfFire -> {
                return "Your Fire Shield now also fires missiles in all directions dealing " + Math.round(RingOfFire.projectileDamage * 100) + "% damage that apply ignite.";
            } //relic
            case FieryImplosion -> {
                return "When ignite reaches maximum stacks it instantly explodes dealing the full ignite damage in a large explosion and consuming all ignite stacks.";
            } //relic
            case FireWithoutGasIsAss -> {
                return "Enemies taking damage from your Flamethrower take " + Math.round(FireWithoutGasIsAss.increase * 100) + "% increased damage from Ignite.";
            } //relic

            //6
            case CorrosiveOil -> {
                return "Ignite reduces armor by " + CorrosiveOil.amountPerStack + " per stack of Ignite. Causing the enemy to permanently take increased damage from all sources.";
            } //legendary        (ignite build)
            case FlameDetonation -> {
                return "Ignite causes enemies to explode leaving behind a flame for " + Math.round(FlameDetonation.duration) + " (+" + Math.round(FlameDetonation.duration) + ") seconds that applies Ignite.";
            } //legendary (make it a relic?)
            case BargainBucket -> {
                return "Gain 1 Scorching Fury, 1 Sticky Oil and 1 Escalating Flames.";
            } //legendary       (flamethrower build)
            case InfernalPreIgniter -> {
                double ticksPerSecond = 1000f / GameState.getInstance().getDELAY();
                double perSecondMultiplier = Math.pow(1 + InfernalPreIgniter.scalingFactor, ticksPerSecond);
                double percentageIncrease = (perSecondMultiplier - 1) * 100;
                return "While your Flamethrower is active, it's damage exponentially increases by " +
                        String.format("%.1f", percentageIncrease) + "% per second.";
            }
            case EternaFlame -> {
                return "Your ignite deals " + Math.round(EternaBurn.igniteDamageReduction * 100) + "% reduced damage. Flamethrower requires " + Math.round(EternaBurn.fuelUsagereduction * 100) + "% less fuel.";
            } //legendary,  (flamethrower build) make it a common -> Remove ignite damage reduction and keep flamethrower fuel consumption reduction?

            //3
            case FuelCannister -> {
                return "Increases maximum fuel capacity and fuel regeneration by " + Math.round(FuelCannister.bonusFuelMultiplier * 100) + "%.";
            } //Rare (flamethrower build)
            case StickyOil -> {
                return "Ignite duration increased by " +
                        Math.round(StickyOil.bonusDurationMultiplier * 100) +
                        "%. ";
            } //rare           (ignite build)
            case EphemeralBlaze -> {
                return "Your flamethrower deals " + Math.round(EphemeralBlaze.primaryDamagePerIgniteStack * 100) + "% increased damage per stack of ignite on the target. ";
            } //rare      (flamethrower build)

            //2
            case ScorchingFury -> {
                return "Ignite deals " + Math.round(ScorchingFury.bonusDamageMultiplier * 100) + "% more damage.";
            } //common     (ignite build)
            case EscalatingFlames -> {
                return "Ignite can stack 1 additional time.";
            } //common    (ignite build)
            //--------------------------------------carrier items--------------------------------------
            //3
            case PulsingBeacon -> {
                return "Your beacon now casts a damaging pulse every " + Math.round(PulsingBeacon.cooldown) + " second dealing " + Math.round(PulsingBeacon.damageModifier * 100) + "% damage. Every pulse increases the damage of subsequent pulses by " + Math.round(PulsingBeacon.damageBonusPerCast * 100) + "%";
            } //relic
            case ArbiterDamage -> {
                return "Protoss Arbiters no longer heal allies. Protoss Arbiters gain " + Math.round(ArbiterDamage.damageIncreaseMultiplier * 100) + "% increased effectiveness and damage random enemies instead.";
            } //relic
            case InverseRetrieval -> {
                return "Instead of recalling beacons, teleport on top of them. After teleporting release a shockwave dealing " +
                        Math.round(InverseRetrieval.explosionDamageRatio * 100) + "% damage that stuns enemies for " +
                        InverseRetrieval.disableDuration + " seconds.";
            } //Relic

            //4
            case HangarBayUpgrade -> {
                return "Maximum amount of available Hangar Bay slots increased by " + HangarBayUpgrade.additionalShipsPerItem;
            } //legendary
            case Martyrdom -> {
                return "When a Protoss Ship dies, remaining Protoss Ships become frenzied for " + Martyrdom.duration + " seconds. Gaining " +
                        Math.round(Martyrdom.attackSpeedIncrease * 100) + "% " + "(+" + Math.round(Martyrdom.attackSpeedIncrease * 100) + "%) attack speed.";
            } //legendary
            case AimAssist -> {
                return "Protoss ships gain " + Math.round(AimAssist.protossAttackRangeBonus * 100) + "% attack range.";
            }  //legendary
            case ConstructionKit -> {
                return "Increases Protoss Ship construction speed by " + Math.round(ConstructionKit.additionalConstructionSpeed * 100) + "%.";
            } //legendary

            //6
            case ProtossArbiter -> {
                return "Adds a Protoss Arbiter to your fleet. Arbiters heal damaged allies for " + Math.round(ProtossArbiter.healingRate * 66f) +
                        " (+" + Math.round(ProtossArbiterItem.healingBonusMultiplier * 100) + "%) hitpoints per second. " +
                        "Takes up 1 Hangar Bay slot";
            } //rare
            case ArbiterMultiTargeting -> {
                return "Arbiters can heal 1 additional target simultaneously.";
            } //rare
            case RallyTheFleet -> {
                return "2 seconds after placement, beacons boost nearby Protoss Ships with " +
                        Math.round(RallyTheFleet.attackSpeedModifier * 100) + " (+" + Math.round(RallyTheFleet.attackSpeedModifier * 100) + " %) attack speed and " +
                        Math.round(RallyTheFleet.armorBonus) + " (+" + Math.round(RallyTheFleet.armorBonus) + " ) armor for 3 seconds.";
            } //rare
            case EmergencyRepairs -> {
                return "Increases Protoss Ship construction speed by " + Math.round(EmergencyRepairs.constructionSpeedBonusMultiplier * 100) + "% for " + Math.round(EmergencyRepairs.duration) + " seconds after a Protoss Ship dies.";
            } //rare
            case VengeanceProtocol -> {
                return "Protoss Ships explode upon death, dealing " + Math.round(VengeanceProtocol.explosionDamageMultiplier * 100) + "% damage";
            } //rare
            case ProtossCorsair -> {
                return "Gain 1 Protoss Corsair. Corsairs are suicide bombers that deal " + Math.round(ProtossCorsairItem.hitpointsDamage * 100) + "% of the targets maximum hitpoints as damage. Corsairs deal a maximum of " + Math.round(ProtossCorsairItem.maxDamageBase) + " (+" + Math.round(ProtossCorsairItem.maxDamageIncrease) + ") damage. Takes up 1 Hangar Bay slot.";
            } //rare

            //2
            case ProtossScout -> {
                return "Gain 1 Protoss Scout dealing " + Math.round(ProtossScout.scoutDamageFactor * 100) + "% damage. Takes up 1 Hangar Bay slot.";
            } //common
            case ProtossShuttle -> {
                return "Gain 1 Protoss Shuttle dealing " + Math.round(ProtossShuttle.shuttleDamageRatio * 100)
                        + "% damage. Takes up 1 Hangar Bay slot.";
            } //common
            //--------------------------------------shared between some classes--------------------------------------
            case ModuleAccuracy -> {
                return "Drones now aim towards the enemy closest to you.";
            } //relic -> captain/firefighter

            case PiercingMissiles -> {
                return "Your missiles pierce 1 additional time";
            } //legendary -> carrier/captain
            case Adrenaline -> {
                double value = Adrenaline.hpRegen * (1000f / 15f);
                return "Taking damage increases your attack speed by " + Math.round(Adrenaline.attackSpeedIncrease * 100) + "% and health regeneration by " + String.format("%.1f", value) + " hitpoints per second for " + Math.round(Adrenaline.duration) + " seconds. Taking damage again refreshes the duration of the effect.";
            } //legendary -> captain/firefighter

            case PlasmaCoatedBullets -> {
                return "Your attacks apply a burn, dealing " + Math.round(PlasmaCoatedBullets.burnDamage * 100) + "% Plasma damage over " +
                        PlasmaCoatedBullets.duration + " seconds. Increases all Plasma damage by " + Math.round(PlasmaCoatedBullets.plasmaDamageIncrease * 100) +
                        "% (+" + Math.round(PlasmaCoatedBullets.plasmaDamageIncrease * 100) + "%).";
            } //common -> carrier/captain


            //--------------------------------------Mutalisk items--------------------------------------
            //---------Relics
            case Consume -> {
                return "Whenever you kill an enemy, permanently increase your maximum health by " + String.format("%.2f", Consume.hitsPointsGrantedPerKill) + ".";
            }
            case InstantVileEruption -> {
                return "Vile Eruption no longer charges. Instead it releases instantly and consumes up to " + Math.round(InstantVileEruption.hitpointsPerUse * 100) + " % of your maximum health and converts this into bonnus damage.";
            }
            case PiercingBileBit -> {
                return "Your Bile Bits now pierces through ALL enemies.";
            }
            case TripleTongue -> {
                return "You spit 2 additional Biles.";
            }
            case PoisonedNeedles -> {
                return "Your Bile Bits now also apply Poisoned Bile's poison.";
            }
            case ExplosiveBile -> {
                return "Bile now creates Bile Bits whilst traveling.";
            }
            //---------Legendary
            case CentripetalExplosion -> {
                return "Vile Eruption now pulls enemies towards you. Additional stacks increase the strength and range of the pull by " + Math.round(VileEruptionPull.pullRangeModifierBonus * 100) + "%";
            }
            case ToxicEruption -> {
                return "Vile Eruption now unleashes up to " + VileEruptionBileBits.maxBileBits + " (+" + VileEruptionBileBits.maxBileBits + ") bile bits based on the time spent charging Vile Eruption.";
            }
            case VileInfestation -> {
                return "Enemies killed by Vile Eruption now create " + VileEruptionCreatesBileBitsOnKill.bileBitsCreatedOnKill + " (+" + VileEruptionCreatesBileBitsOnKill.bileBitsCreatedOnKill + ") bile bits.";
            }
            case VileReverberation -> {
                return "Vile Eruption explodes " + VileEruptionAdditionalExplosion.additionalExplosionPerStack + " (+" + VileEruptionAdditionalExplosion.additionalExplosionPerStack + ") additional time(s), additional Vile Eruptions deal " + Math.round(VileEruptionAdditionalExplosion.damageModifier * 100) + "% damage.";
            }
            case SiphoningBile -> {
                return "Bile passes through up to " + SiphoningBile.piercesPerStack + " (+" + SiphoningBile.piercesPerStack + ") enemies, healing you for each enemy it passes through. Afterwards it still detonates into Bile Bits.";
            }
            case ViolentRestitution -> {
                return "Killing an enemy with Vile Eruption heals you for " + Math.round(ViolentRestitution.healPerKill) + " (+" + Math.round(ViolentRestitution.healPerKill) + ") hitpoints. If this heals you to full health, the cooldown of your next Vile Eruption is reduced by " + Math.round(ViolentRestitution.cooldownReduction * 100) + "%.";
            }
            //---------Rare
            case PoisonedBile -> {
                double damagePerSecond = (PoisonedBile.hpDamageRatio / DamageOverTime.damageInterval) * 100;
                return "Your Bile applies a permanent poison that deals damage over time. Enemies take " +
                        Math.round(damagePerSecond) +
                        "% (+" + Math.round(damagePerSecond) + "%) of their maximum hitpoints per second. Reduced effectiveness against Bosses. Your Bile heals you for the damage it deals.";
            }
            case RavenousRegeneration -> {
                return "After Bile damages an enemy, increase your passive health regeneration by " + Math.round(RavenousRegeneration.healingModifier * 100) + "% (+ " + Math.round(RavenousRegeneration.healingModifier * 100) + "%) for " + RavenousRegeneration.duration + " seconds.";
            }
            case VileHardening -> {
                return "Reduces all damage taken whilst charging Vile Eruption by " + Math.round(VileEruptionDamageReduction.damageReductionPercentage * 100) + "%, additional stacks of this item have slightly diminished returns.";
            }
            case DigestiveCoating -> {
                return "Damaging enemies with Bile increases their damage taken from Bile Bits by " + Math.round(BileIncreasesBileBitDamagePlaceholder.damageModifier * 100) + "% (+ " + Math.round(BileIncreasesBileBitDamagePlaceholder.damageModifier * 100) + "%) for " + BileIncreasesBileBitDamagePlaceholder.duration + " seconds.";
            }
            case ForcefulDetonation -> {
                return "Increases the speed of Bile Bits by " + Math.round(BileBitVelocity.speedModifier * 100) + "% (+ " + Math.round(BileBitVelocity.speedModifier * 100) + "%) and increases their travel range by " + Math.round(BileBitVelocity.rangeModifier * 100) + "% (+ " + Math.round(BileBitVelocity.rangeModifier * 100) + "%)";
            }
            //---------Common
            case ThickHide -> {
                return "Increases maximum health by " + Math.round(ThickHide.maxHitpointsModifier * 100) + "%";
            }
            case RestorativeTissue -> {
                return "Increases ALL healing by " + Math.round(RestorativeTissue.healingBonus * 100) + "%";
            }
            case FragmentationSacs -> {
                return "Increases the amount of Bile Bits created from Bile by " + FragmentationSacs.bonusBileBits + ".";
            }
            case PredatoryMetabolism -> {
                return "Whilst at full health, Bile deals " + Math.round(BileDamageAtFullHealth.bonusDamagePerStack * 100) + "% (+" + Math.round(BileDamageAtFullHealth.bonusDamagePerStack * 100) + "%) bonus damage";
            }
            case ForcefulSpit -> {
                return "Increases the maximum travel distance of Bile by " + Math.round(MutaliskBileTravelDistance.travelDistanceModifier * 100) + "%";
            }
            case Carnivorism -> {
                return "Killing an enemy has a " + Math.round(BioMass.spawnChancePerStack * 100) + "% (+" + Math.round(BioMass.spawnChancePerStack * 100) + "%) chance to drop a Biomass orb that heals you for " + Math.round(BioMass.healAmount) + " hitpoints. Up to " + BioMass.maxOrbsOnField + " orbs can exist at once, they dissipate after " + Math.round(BioMassOrb.lifetimeSeconds) + " seconds.";
            }
            case AdaptiveChitin -> {
                return "Whilst charging Vile Eruption, reduces damage taken by " + Math.round(AdaptiveChitin.damageReductionPercentage * 100) + "% (+" + Math.round(AdaptiveChitin.damageReductionPercentage * 100) + "%) whilst standing still, or increases movement speed by " + Math.round(AdaptiveChitin.movementSpeedBonus * 100) + "% (+" + Math.round(AdaptiveChitin.movementSpeedBonus * 100) + "%) whilst moving. Damage reduction has diminishing returns.";
            }

            //---------Deprecated/marked for removal
            //--------------------------------------Uncounted--------------------------------------
            case ArmorPiercingRounds -> {
                return "Increases damage dealt to Mini Bosses by " + Math.round(ArmorPiercingRounds.damageModifier * 100) + "%";
            }

            //--------------------------------------Disabled or deprecated items--------------------------------------
            case PyrrhicProtocol -> {
                return "Beacons explode upon dying dealing " + Math.round(PyrrhicProtocol.explosionDamageRatio * 100) + "% " +
                        "+(" + Math.round(PyrrhicProtocol.explosionDamageRatio * 100) + "%) damage.";
            } //legendary, marked for possible removal as this just doesn't fit any playstyle/archetype?
            case RepulsionArmorPlate -> {
                return "Gain 10 armor. Armor increases damage reduction.";  //disabled
            }
            case EnergySiphon -> {
                return "Gain " + Math.round(EnergySyphon.barrierAmount) + " (+" + Math.round(EnergySyphon.barrierAmount) + ") shields when killing an enemy.";
            }
            case MoneyPrinter -> {
                return "Killing an enemy has a 10% chance to grant 2 (+2) additional minerals";  //disabled
            }
            case BarrierBooster -> {
                return "Increases maximum shield by " + Math.round(BarrierBooster.modifierBonus * 100) + "%";
            }
            case PuncturingPierce -> { //different formula of *10 factor intead of 100, mathmatically no difference but this math perspective suits the user better
                return "Your missiles now deal an additional " + Math.round(PuncturingPierce.damageIncreasePerMoveSpeedIncreaseModifier * 10) + "% additional damage for every 10% increased move speed.";
            }
            case BarrierBackfire -> {
                return "Missiles that strike your shield have a " + Math.round(BarrierBackfire.procChance * 100) + "% (+" + Math.round(BarrierBackfire.procChanceIncrease * 100) + "%) chance to instead reflect back to their owner. Reflected missiles deal " + Math.round(BarrierBackfire.buffAmount * 100) + "% increased damage.";
            }
            case BombasticBarrier -> {
                return "Your shield explodes upon breaking creating an explosion dealing " + Math.round(BombasticBarrier.modifierBonus * 100) + "% (+" + Math.round(BombasticBarrier.modifierBonus * 100) + "%) damage and stuns non-boss enemies for " + Math.round(BombasticBarrier.stunSeconds) + " seconds.";
            }
            case Thornweaver -> {
                return "Colliding with enemies now applies 100% Thorns damage to them. You take " + Math.round(Thornweaver.collisionDamageReduction * 100) +
                        "% reduced damage from colliding with enemies.";
            }
            case BarbedAegis -> {
                return "Attacks that are Reflected have a " + Math.round(BarbedAegis.procChance * 100) + " % +(" + Math.round(BarbedAegis.procChanceIncrease) + "%) chance to deal " + Math.round(BarbedAegis.damageReduction * 100) + "% reduced damage."; //disabled
            }
            case BarbedMissiles -> {
                return "Your missiles have a " + Math.round(BarbedMissiles.procChance * 100) + "% (+" + Math.round(BarbedMissiles.procChance * 100) + "%) chance to deal an additional 100% Thorns damage.";
            }
            case LeechingLasers -> {
                return "Missiles that critically strike heal for " + LeechingLasers.healAmount + " (+" + LeechingLasers.healAmount + ") damage.";
            }
            case KineticDynamo -> {
                return "While moving in fast mode, you build up a charge. When switching to slow mode, release the charge in an explosion dealing up to " + Math.round(KineticDynamo.damageRatio * 100) + "% (+" + Math.round(KineticDynamo.damageRatio * 100) + "%) damage.";
            } //disabled due to multiplayer
            case ProtossThorns -> {
                return "Your Protoss Ships return 100% Thorns damage upon being hit. Thorns damage dealt by Protoss Ships is increased by " + Math.round(ProtossThorns.thornsBonusDamageRatio * 100) + "% (+ " + Math.round(ProtossThorns.thornsBonusDamageRatio * 100) + "%).";
            }
            case SynergeticLink -> {
                return "Your Protoss Scouts gain " + Math.round(100 * SynergeticLink.scoutBonusDamagePerShip) + "% (+" + Math.round(100 * SynergeticLink.scoutBonusDamagePerShip) + "%) damage per Protoss Shuttle that is alive." +
                        "Your Protoss Shuttles gain " + Math.round(100 * SynergeticLink.shuttleMissileSpeedPerStack) + "% (+" + Math.round(100 * SynergeticLink.shuttleMissileSpeedPerStack) + "%) missile speed per Protoss Scout that is alive."; //This is WILDLY oversimplified, as it changes the base attack speed
            } //disabled because it needs a refactor, implementation doesn't live up to intended fantasy
            case BigIron -> {
                return "You now charge your laserbeam over " + Math.round(BigIron.maxChargeSeconds) + " seconds. Fully charged laserbeams deal " + Math.round((BigIron.damagePerInterval * BigIron.amountOfIntervals) * 100) + "% bonus damage and are " + Math.round((BigIron.scaleGrowthPerInterval * BigIron.amountOfIntervals) * 100) + "% larger. Bonus attack speed now increases the damage dealt.";
            } //relic / disabled due to it feeling bad and being buggy
            default -> {
                return "This item has no description yet";
            }
        }
    }
}
