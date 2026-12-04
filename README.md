# Dire

A green toxic gas for Minecraft. It hurts anything standing in it, sinks into low ground and goes up with a bang if it meets a flame.

Minecraft 1.20.1 (Fabric and Forge), 1.21.1, 26.1.x, 26.2 and 26.3 (Fabric and NeoForge). Fabric needs Fabric API.

## Gas

- Killing a zombie (or any zombie variant) leaves a small puff of gas. Killing a creeper leaves a bigger one. A creeper that explodes uses up its gas and leaves none.
- Gas has 8 strength levels. It sinks first, then spreads sideways into weaker gas and looks a few blocks around for a drop to pour into, so it collects in pits and caves.
- It fades slowly, faster under open sky. Water removes it.
- You can see it as a sickly green haze, denser where the gas is stronger, with drifting green wisps. It glows faintly so you can spot it at night, but it gives off no real light.
- Standing in gas hurts, more at higher strength. It can kill. All undead are immune. Creative and spectator players are safe.
- Gas only moves and fades when a player is within 48 blocks.

## Fire

Torches, wall torches, copper torches (where the game has them), campfires, fire, lava, lit furnaces, smokers and blast furnaces, lit candles and lit candle cakes, flint and steel, fire charges, burning arrows and anything on fire set gas off. So does a player or mob holding a torch or copper torch in either hand while standing in gas. Lanterns, soul torches, soul lanterns and soul campfires are safe, placed or held.

A flame in gas hisses like a creeper for about 1.5 seconds, then the gas burns. The burn spreads block to block through the whole cloud as a wave of small creeper-like blasts, so a big pool covers more ground and does more damage than a small one. Blasts break blocks unless the mobGriefing gamerule is off or block breaking is turned off in the config. TNT and other explosions that break blocks also set gas off.

## Items

- Bottle of Gas: use an empty glass bottle on gas (strength 4 or more along your line of sight).
- Gas Mask (leather): worn in the helmet slot, stops 30% of gas damage and wears down while you are in gas. Repair with leather. Takes no filter.
- Copper, Iron, Golden, Diamond and Netherite Gas Masks: each is that tier's helmet (same armour, toughness and enchantments) with more durability than the helmet. Made at the smithing table from the helmet and a leather gas mask, no template; the helmet's enchantments and wear carry over. A Netherite Gas Mask can also be made from a Diamond Gas Mask with a netherite upgrade template and a netherite ingot. On 1.20.1 and 1.21.1, which have no copper armour, the Copper Gas Mask is crafted from 5 copper ingots around a leather gas mask.
- Filters go in masks above leather. Without a working filter those masks protect like the leather mask. Put one in by crafting the mask with the filter, by right-clicking the mask with the filter in an inventory, or by using the mask with the filter in the other hand. The old filter comes back if it still has life; a spent filter is thrown away. Crafting a mask on its own, or right-clicking it with an empty cursor, takes the filter out.
  - Charcoal Filter (paper, charcoal, string): stops 50% of gas, lasts 10 minutes in gas.
  - Copper Mesh Filter (4 copper ingots, charcoal): stops 80%, lasts 30 minutes.
  - Uranium Filter (4 Meteoric Iron ingots, a Workshop Core uranium ingot): stops all gas, lasts 2 hours.
- Meteoric Iron: ore (stone only for now), raw, ingot, nugget and block. Smelt or blast the ore or raw Meteoric Iron into ingots. No world generation; meteors will be the only source. The block resists explosions like obsidian.
- Meteoric Iron reinforcement: at the smithing table, any armour piece (helmets and masks above leather included) plus a Meteoric Iron ingot, no template. Once per piece. A reinforced piece has 50% more durability, a tooltip line and bronze plates drawn over the armour (trims still show). Each reinforced piece worn cuts meteor, goat ram and ravager damage by 20%, so a full set cuts 80%.

Gas mask recipe:

```
L L L
L   L
N F N
```

L = leather, N = iron nugget, F = charcoal or dried kelp.

## Config

`config/dire.properties` is written on first start, with a comment for every setting. It covers the gas amounts, damage, update rates, range and caps (per chunk, per tick, blasts per tick), decay, explosions, block breaking, torch ignition (`torchesIgnite`, `placedTorchesIgnite`, `heldTorchIgnites`), gas mask wear, mask and filter protection and filter life, and the reinforcement durability bonus and impact cut.

The block tag `dire:ignites_gas` lists the flames that set gas off, the item tag `dire:held_ignites_gas` lists the items that set it off when held, and the entity tags `dire:releases_small_gas` and `dire:releases_large_gas` list the mobs that leave gas behind. The entity tag `dire:ramming_mobs` (goats and ravagers) and the damage type tag `dire:reinforcement_resists` (`dire:meteor`) pick the damage that reinforcement cuts; the item tag `dire:reinforceable` picks what can be reinforced.

## Workshop Core

Dire bundles Workshop Core (jar-in-jar, 1.0.0-alpha.14 or newer 1.x) and asks it for the uranium and salt features. Radiation uses the profile `dire:harsh`, defined in `DireRadiation` with all values in one place: -2 max health per level, nausea 30% per level (10 s per level, every 8 s), 1 damage per level every 20 s, regeneration down 35% per level, never below half a heart.

## Building

Stonecutter multi-version build. `./gradlew build` builds every version; `./gradlew :1.21.1-fabric:build` builds one. Jars end up in `versions/<version>-<loader>/build/libs`. Versions and loader dependencies live in `stonecutter.properties.toml`; resource files whose format changed between versions live in `src/eras`.
