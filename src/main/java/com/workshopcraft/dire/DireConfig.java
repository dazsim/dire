package com.workshopcraft.dire;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public final class DireConfig {
    public static boolean gasEnabled = true;
    public static int zombieGasAmount = 12;
    public static int creeperGasAmount = 24;
    public static double damageScale = 1.0;
    public static boolean undeadImmune = true;
    public static int tickIntervalMin = 10;
    public static int tickIntervalMax = 20;
    public static int activeRange = 48;
    public static int maxGasPerChunk = 256;
    public static int maxChangesPerTick = 200;
    public static double decayChance = 0.008;
    public static double openSkyDecayMultiplier = 3.0;
    public static boolean explosionsEnabled = true;
    public static boolean explosionsBreakBlocks = true;
    public static double maxExplosionPower = 2.5;
    public static int maxBlastsPerTick = 4;
    public static boolean chainIgnition = true;
    public static boolean torchesIgnite = true;
    public static boolean placedTorchesIgnite = true;
    public static boolean heldTorchIgnites = true;
    public static int fuseTicks = 30;
    public static int gasMaskWearPerSecond = 1;
    public static double leatherMaskGasCut = 0.3;
    public static double charcoalFilterCut = 0.5;
    public static double copperFilterCut = 0.8;
    public static double uraniumFilterCut = 1.0;
    public static int charcoalFilterSeconds = 600;
    public static int copperFilterSeconds = 1800;
    public static int uraniumFilterSeconds = 7200;
    public static double reinforcedDurabilityBonus = 0.5;
    public static double reinforcedImpactCutPerPiece = 0.2;
    public static boolean meteorsEnabled = true;
    public static String meteorBlockDamage = "all";
    public static boolean meteorRespectSpawnProtection = true;
    public static boolean meteorRespectClaims = true;
    public static int meteorBlocksPerTick = 300;
    public static int meteoricIronShieldRadius = 4;
    public static double meteorSmallDamage = 8.0;
    public static double meteorMediumDamage = 24.0;
    public static double meteorLargeDamage = 200.0;
    public static int meteorShowerIntervalDays = 30;
    public static int meteorShowerJitterDays = 3;
    public static int meteorFirstShowerDays = 30;
    public static double meteorSmallShowerChance = 0.75;
    public static double meteorMediumShowerChance = 0.20;
    public static double meteorLargeShowerChance = 0.05;
    public static int meteorStrikeRadiusMin = 8;
    public static int meteorStrikeRadiusMax = 96;
    public static int meteorApproachBlocks = 160;
    public static boolean meteorCatchUpWhileSleeping = true;
    public static double meteorUraniumOreChance = 0.15;
    public static int meteorVentIntervalTicks = 40;
    public static int meteorVentGasAmount = 4;
    public static int meteorVentRadiationRadius = 6;
    public static int meteorVentRadiationSeconds = 8;
    public static int meteorVentRadiationLevel = 1;
    public static boolean meteorScreenShake = true;
    public static boolean carryRadiation = true;
    public static int carryRadiationCheckTicks = 40;
    public static int carryRadiationSeconds = 6;
    public static int carryRadiationLevel = 1;
    public static int carryBlockRadiationLevel = 2;
    public static int tonicNauseaSeconds = 3;
    public static int uraniumLampRadius = 20;
    public static int uraniumLampTickInterval = 10;
    public static boolean uraniumLampBlocksSpawns = true;
    public static boolean uraniumLampRadiation = true;
    public static int uraniumLampRadiationRadius = 4;
    public static int uraniumLampRadiationLevel = 1;
    public static int uraniumLampRadiationSeconds = 6;
    public static boolean corpses = true;
    public static boolean mobCorpses = true;
    public static boolean corpsesFromUnattendedKills = true;
    public static int corpseDespawnSeconds = 600;
    public static boolean corpseDespawnDropsLoot = true;
    public static int corpseCapRadius = 16;
    public static int corpseCapCount = 16;
    public static int corpseHarvestHits = 3;
    public static double corpseGasOnDeath = 0.25;
    public static int corpseGasPulseTicks = 100;
    public static int corpseGasPerPulse = 2;
    public static boolean playerCorpses = true;
    public static String playerCorpseLooting = "owner";
    public static boolean playerCorpseOpsCanLoot = true;
    public static int playerCorpseDespawnMinutes = 0;
    public static String playerCorpseDespawnItems = "drop";
    public static String playerCorpseVoid = "last_ground";
    public static boolean playerCorpseGas = true;
    public static int playerCorpseGasAmount = 12;
    public static String playerCorpsesOffWithMods = "";

    private record Entry(String key, String comment) {}

    private static final List<Entry> ENTRIES = new ArrayList<>();

    static {
        e("gasEnabled", "Master switch. When false no new gas is released and existing gas fades away.");
        e("zombieGasAmount", "Total gas strength released when a zombie or zombie variant is killed.");
        e("creeperGasAmount", "Total gas strength released when a creeper is killed. Exploding creepers release none.");
        e("damageScale", "Multiplier for gas damage.");
        e("undeadImmune", "Undead mobs take no gas damage.");
        e("tickIntervalMin", "Minimum ticks between gas updates for one block.");
        e("tickIntervalMax", "Maximum ticks between gas updates for one block.");
        e("activeRange", "Gas only moves and fades when a player is within this many blocks.");
        e("maxGasPerChunk", "Gas never spreads into new blocks past this many gas blocks in one chunk.");
        e("maxChangesPerTick", "Global cap on gas block changes per server tick, per dimension.");
        e("decayChance", "Chance per update that a gas block loses one strength.");
        e("openSkyDecayMultiplier", "Decay chance multiplier for gas that can see the sky.");
        e("explosionsEnabled", "Gas ignites and explodes when it meets a flame.");
        e("explosionsBreakBlocks", "Gas blasts break blocks. Also needs the mobGriefing gamerule.");
        e("maxExplosionPower", "Power of the strongest single gas blast. A creeper is 3.");
        e("maxBlastsPerTick", "Cap on gas blasts per server tick, per dimension. The rest wait for later ticks.");
        e("chainIgnition", "Burning gas sets off the gas next to it, so a whole cloud goes up. When false only the gas touching the flame burns.");
        e("torchesIgnite", "Placing a torch or other open flame in or next to gas ignites it.");
        e("placedTorchesIgnite", "Gas that reaches an already placed torch or other open flame ignites.");
        e("heldTorchIgnites", "A player or mob holding a torch (item tag dire:held_ignites_gas) in either hand ignites gas it is standing in.");
        e("fuseTicks", "Ticks of creeper hiss before gas touched by a flame ignites.");
        e("gasMaskWearPerSecond", "Durability a gas mask loses per second spent in gas.");
        e("leatherMaskGasCut", "Share of gas damage the leather mask stops (0 to 1). Masks above leather without a working filter protect the same.");
        e("charcoalFilterCut", "Share of gas damage a mask with a charcoal filter stops.");
        e("copperFilterCut", "Share of gas damage a mask with a copper mesh filter stops.");
        e("uraniumFilterCut", "Share of gas damage a mask with a uranium filter stops.");
        e("charcoalFilterSeconds", "Seconds in gas a charcoal filter lasts.");
        e("copperFilterSeconds", "Seconds in gas a copper mesh filter lasts.");
        e("uraniumFilterSeconds", "Seconds in gas a uranium filter lasts.");
        e("reinforcedDurabilityBonus", "Extra durability from Meteoric Iron reinforcement, as a share of the normal durability.");
        e("reinforcedImpactCutPerPiece", "Share of meteor, goat ram and ravager damage each reinforced armour piece stops. Four pieces stop four times this, up to 0.9.");
        e("meteorsEnabled", "Meteor showers happen. The /dire meteor command works either way.");
        e("meteorBlockDamage", "What meteors may break: all, leaves_logs or off. Small meteors only ever break leaves and logs. Bedrock, obsidian and anything as hard are never broken.");
        e("meteorRespectSpawnProtection", "Meteors leave blocks inside spawn protection alone.");
        e("meteorRespectClaims", "Meteors leave blocks alone where a claim or protection mod would stop a player breaking them.");
        e("meteorBlocksPerTick", "Cap on blocks meteors break or place per server tick, per dimension. The rest wait for later ticks.");
        e("meteoricIronShieldRadius", "A Block of Meteoric Iron shatters any meteor that comes within this many blocks of it. 0 only protects the block itself.");
        e("meteorSmallDamage", "Damage of a direct hit from a small meteor. 2 is one heart.");
        e("meteorMediumDamage", "Damage of a direct hit from a medium meteor.");
        e("meteorLargeDamage", "Damage of a direct hit from a large meteor.");
        e("meteorShowerIntervalDays", "Days between meteor showers.");
        e("meteorShowerJitterDays", "Each gap between showers is moved up to this many days either way.");
        e("meteorFirstShowerDays", "Days from the first time Dire runs in a world to its first shower.");
        e("meteorSmallShowerChance", "Weight of a shower of small meteors only.");
        e("meteorMediumShowerChance", "Weight of a shower that builds up to a medium meteor.");
        e("meteorLargeShowerChance", "Weight of a full shower that builds up to a large meteor.");
        e("meteorStrikeRadiusMin", "Shower meteors land at least this many blocks from the player they are aimed near.");
        e("meteorStrikeRadiusMax", "Shower meteors land at most this many blocks from the player they are aimed near.");
        e("meteorApproachBlocks", "How far away along its path a meteor appears.");
        e("meteorCatchUpWhileSleeping", "Strikes skipped by sleeping still land, worked out instantly when the night is skipped.");
        e("meteorUraniumOreChance", "Share of the ore in a medium or large meteor that is the uranium bearing kind.");
        e("meteorVentIntervalTicks", "Ticks between puffs of gas from a meteor vent.");
        e("meteorVentGasAmount", "Gas strength each vent puff releases.");
        e("meteorVentRadiationRadius", "Players and mobs this close to a vent get radiation.");
        e("meteorVentRadiationSeconds", "Seconds of radiation each vent puff gives.");
        e("meteorVentRadiationLevel", "Radiation level a vent gives.");
        e("meteorScreenShake", "The screen shakes when a medium or large meteor lands nearby. Client setting.");
        e("carryRadiation", "Players carrying raw uranium or uranium ore (item tag dire:radioactive) or a uranium block (dire:highly_radioactive) anywhere in their inventory get radiation.");
        e("carryRadiationCheckTicks", "Ticks between inventory checks for radioactive items.");
        e("carryRadiationSeconds", "Seconds of radiation each check gives, so it wears off this long after the items are put away.");
        e("carryRadiationLevel", "Radiation level from carrying items in dire:radioactive.");
        e("carryBlockRadiationLevel", "Radiation level from carrying items in dire:highly_radioactive.");
        e("tonicNauseaSeconds", "Seconds of nausea after drinking bicarb tonic. 0 for none.");
        e("uraniumLampRadius", "Hostile mobs are pushed out to this many blocks from a uranium lamp.");
        e("uraniumLampTickInterval", "Ticks between uranium lamp checks for mobs and players.");
        e("uraniumLampBlocksSpawns", "Hostile mobs do not spawn naturally within reach of a uranium lamp.");
        e("uraniumLampRadiation", "Uranium lamps give radiation to players close by.");
        e("uraniumLampRadiationRadius", "Players this close to a uranium lamp get radiation.");
        e("uraniumLampRadiationLevel", "Radiation level a uranium lamp gives.");
        e("uraniumLampRadiationSeconds", "Seconds of radiation each uranium lamp check gives.");
        e("corpses", "Master switch for all corpses, mob and player. When false mobs drop loot and release gas the old way.");
        e("mobCorpses", "Mobs in the entity tag dire:leaves_corpse (zombies, creepers, spiders, skeletons) leave a corpse that holds their loot.");
        e("corpsesFromUnattendedKills", "Mobs killed without a player (farms, lava, other mobs) leave corpses too.");
        e("corpseDespawnSeconds", "Seconds a mob corpse lasts before it rots away.");
        e("corpseDespawnDropsLoot", "A mob corpse that rots away unharvested drops the mob's normal loot.");
        e("corpseCapRadius", "Radius for the mob corpse cap.");
        e("corpseCapCount", "Most mob corpses within corpseCapRadius. Past this the oldest rots away at once (dropping its loot). 0 for no cap.");
        e("corpseHarvestHits", "Hits it takes to break a mob corpse down and get its loot.");
        e("corpseGasOnDeath", "Share of a zombie's or creeper's gas released the moment it dies. The rest seeps out of the corpse until it is hit.");
        e("corpseGasPulseTicks", "Ticks between gas puffs from a rotting corpse.");
        e("corpseGasPerPulse", "Gas strength in each puff from a rotting corpse.");
        e("playerCorpses", "Players who die leave a corpse holding their dropped inventory. Right-click it to take the items back.");
        e("playerCorpseLooting", "Who can take items from a player corpse: owner, team or anyone.");
        e("playerCorpseOpsCanLoot", "Operators can take items from any player corpse.");
        e("playerCorpseDespawnMinutes", "Minutes (of loaded time) before a player corpse goes away. 0 for never.");
        e("playerCorpseDespawnItems", "What happens to the items when a player corpse goes away: drop (on the ground) or delete.");
        e("playerCorpseVoid", "Void deaths: last_ground puts the corpse where the player last stood, vanilla drops the items into the void.");
        e("playerCorpseGas", "Player corpses rot and give off gas.");
        e("playerCorpseGasAmount", "Total gas strength a player corpse gives off.");
        e("playerCorpsesOffWithMods", "Comma separated mod ids. If any is installed (a gravestone mod, say), Dire makes no player corpses. Empty by default.");
    }

    private static void e(String key, String comment) {
        ENTRIES.add(new Entry(key, comment));
    }

    private DireConfig() {}

    public static void load(Path dir) {
        Path file = dir.resolve(Dire.MOD_ID + ".properties");
        Properties p = new Properties();
        if (Files.exists(file)) {
            try (Reader r = Files.newBufferedReader(file)) {
                p.load(r);
            } catch (IOException ex) {
                Dire.LOG.warn("Could not read {}, using defaults", file, ex);
            }
        }
        for (Entry en : ENTRIES) {
            String v = p.getProperty(en.key);
            if (v != null) set(en.key, v.trim());
        }
        if (tickIntervalMin < 1) tickIntervalMin = 1;
        if (tickIntervalMax < tickIntervalMin) tickIntervalMax = tickIntervalMin;
        if (fuseTicks < 1) fuseTicks = 1;
        if (maxBlastsPerTick < 1) maxBlastsPerTick = 1;
        if (maxChangesPerTick < 1) maxChangesPerTick = 1;
        if (meteorBlocksPerTick < 1) meteorBlocksPerTick = 1;
        if (meteorShowerIntervalDays < 11) meteorShowerIntervalDays = 11;
        if (meteorStrikeRadiusMax < meteorStrikeRadiusMin) meteorStrikeRadiusMax = meteorStrikeRadiusMin;
        if (meteorVentIntervalTicks < 5) meteorVentIntervalTicks = 5;
        if (carryRadiationCheckTicks < 5) carryRadiationCheckTicks = 5;
        if (uraniumLampTickInterval < 2) uraniumLampTickInterval = 2;
        if (meteorApproachBlocks < 32) meteorApproachBlocks = 32;
        meteorBlockDamage = meteorBlockDamage.toLowerCase(java.util.Locale.ROOT);
        save(file);
    }

    private static void set(String key, String v) {
        try {
            var f = DireConfig.class.getField(key);
            Class<?> t = f.getType();
            if (t == boolean.class) f.setBoolean(null, Boolean.parseBoolean(v));
            else if (t == int.class) f.setInt(null, Integer.parseInt(v));
            else if (t == double.class) f.setDouble(null, Double.parseDouble(v));
            else if (t == String.class) f.set(null, v);
        } catch (ReflectiveOperationException | NumberFormatException ex) {
            Dire.LOG.warn("Bad config value {}={}", key, v);
        }
    }

    private static void save(Path file) {
        try {
            Files.createDirectories(file.getParent());
            try (Writer w = Files.newBufferedWriter(file)) {
                w.write("# Dire settings. Restart the game or server after editing.\n");
                for (Entry en : ENTRIES) {
                    w.write("\n# " + en.comment + "\n" + en.key + "=" + DireConfig.class.getField(en.key).get(null) + "\n");
                }
            }
        } catch (IOException | ReflectiveOperationException ex) {
            Dire.LOG.warn("Could not write {}", file, ex);
        }
    }
}
