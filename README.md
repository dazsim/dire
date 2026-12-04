# Dire

A green toxic gas for Minecraft. It hurts anything standing in it, sinks into low ground and goes up with a bang if it meets a flame.

Minecraft 1.20.1 (Fabric and Forge), 1.21.1, 26.1.x, 26.2 and 26.3 (Fabric and NeoForge). Fabric needs Fabric API.

## Gas

- Killing a zombie (or any zombie variant) leaves a small puff of gas and a corpse that keeps seeping more (see Corpses). A creeper gives twice as much. A creeper that explodes uses up its gas and leaves none.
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
- Meteoric Iron: ore (stone only for now), raw, ingot, nugget and block. Smelt or blast the ore or raw Meteoric Iron into ingots. No world generation; meteors are the only source. The block resists explosions like obsidian, meteors never break it, and a meteor that comes within 4 blocks of one shatters harmlessly into a few raw Meteoric Iron.
- Meteoric Iron reinforcement: at the smithing table, any armour piece (helmets and masks above leather included) plus a Meteoric Iron ingot, no template. Once per piece. A reinforced piece has 50% more durability, a tooltip line and bronze plates drawn over the armour (trims still show). Each reinforced piece worn cuts meteor, goat ram and ravager damage by 20%, so a full set cuts 80%.

## Meteors

- About every 30 days a meteor shower comes. Most showers (75%) are a few small meteors over a day or two. One in five builds up over a week to a medium meteor, and one in twenty is a full shower: a week of small meteors, one, then two, then several a day, a medium one a day or two before the peak, a large one on the day, then a few small ones tailing off. Meteors land near a random player.
- Small: about a block across, 4 hearts on a direct hit, only breaks leaves and logs, ends as one Meteoric Iron ore.
- Medium: a 5 block ball that ploughs a 10 to 15 block trench, 12 hearts on a direct hit, a blast on impact, gas along the trench, and comes to rest as a ball of stone and ore in a crater about 9 blocks across.
- Large: a 9 block ball, a direct hit kills, a blast like a charged creeper, a path of up to 50 blocks that can clip a hill and keep going, a crater about 15 blocks across and green vents in the rock that keep breathing out gas and give radiation to anyone close until they are mined.
- Meteors come in at 20 to 40 degrees and break blocks along the way (the blocks drop). They never break bedrock, obsidian or anything as hard, or Meteoric Iron blocks, and leave spawn protection and claims alone.
- The rock holds Meteoric Iron ore and a lookalike that also drops Workshop Core raw uranium. Vents drop raw Meteoric Iron and raw uranium.
- Strikes that fall while everyone sleeps are still worked out, so the craters are there in the morning. Sleeping is no protection.
- `/dire meteor <small|medium|large> <targets|pos> [delay seconds]` sends one (permission level 2). `/dire meteor shower <size>` plans a shower now, `/dire meteor status` shows the schedule and `/dire meteor clear` cancels pending strikes.

Gas mask recipe:

```
L L L
L   L
N F N
```

L = leather, N = iron nugget, F = charcoal or dried kelp.

## Radiation, tonic and lamps

- Carrying raw uranium or uranium ore (item tag `dire:radioactive`) anywhere in your inventory gives radiation I, a uranium block (`dire:highly_radioactive`) gives II. It wears off a few seconds after you put them away. Ingots, nuggets and the uranium filter are safe. Meteor vents give I to anyone close.
- Bicarb tonic cures radiation, milk does not. Throw Core salt and a calcite block into a full water cauldron, then fill 3 bottles from it.
- Safety lamp: copper ingot, iron nugget, copper ingot / iron bars, torch, iron bars / 3 copper ingots. Stands or hangs like a lantern and never lights gas. Its flame turns green and flickers near gas, faster and brighter the denser the gas, placed or held. Held, it only changes its look: vanilla has no moving block light.
- Uranium lamp: the same with a uranium nugget in place of the torch. Never goes out, never lights gas, pushes hostile mobs out to 20 blocks and stops them spawning there. Bosses and the Warden ignore it (`dire:ignores_uranium_lamp`). Players within 4 blocks get radiation I.

## Corpses

- Zombies, creepers, spiders and skeletons (entity tag `dire:leaves_corpse`) leave a corpse instead of dropping loot. Hit it a few times to break it down and get the loot. Unharvested corpses rot away after 10 minutes and drop the normal loot then. Kills with no player around leave corpses too, so mob farms still work.
- Zombies and creepers fall over and rot, seeping gas until you hit them. Creepers and zombies let some gas out the moment they die, the rest comes out of the corpse. Spiders flip onto their backs, twitch and curl up. Skeletons glow green, then collapse into a bone pile.
- Swords (`dire:corpse_cutting_tools`) on a corpse also roll the loot table `dire:corpse/<namespace>/<mob>` if a datapack adds one. None ship yet.
- At most 16 mob corpses within 16 blocks; past that the oldest rots away at once.
- Players leave a corpse holding everything they would have dropped. Right-click it to take it all back, into the same slots where they are free. Only the owner (and ops) by default. No corpse with keepInventory. Void deaths put the corpse where you last stood, lava deaths put it on top of the lava. The items are kept in world save data, not on the entity, so a lost or killed corpse still drops them; `/dire corpses` lists stored corpses and `/dire corpses give <id> <player>` hands one over.
- Gravestone mods: list their mod ids in `playerCorpsesOffWithMods` to turn player corpses off when one is installed. Dire never does this on its own.

## Config

`config/dire.properties` is written on first start, with a comment for every setting. It covers the gas amounts, damage, update rates, range and caps (per chunk, per tick, blasts per tick), decay, explosions, block breaking, torch ignition (`torchesIgnite`, `placedTorchesIgnite`, `heldTorchIgnites`), gas mask wear, mask and filter protection and filter life, the reinforcement durability bonus and impact cut, and meteors (block damage `all`, `leaves_logs` or `off`, protection checks, blocks per tick, shield radius, hit damage, shower timing and odds, strike distance, sleep catch-up, ore mix, vent gas and radiation, screen shake), carried uranium radiation, tonic nausea and the uranium lamp (reach, check rate, spawn blocking, radiation).

The block tag `dire:ignites_gas` lists the flames that set gas off, the item tag `dire:held_ignites_gas` lists the items that set it off when held, and the entity tags `dire:releases_small_gas` and `dire:releases_large_gas` list the mobs that leave gas behind. The entity tag `dire:ramming_mobs` (goats and ravagers) and the damage type tag `dire:reinforcement_resists` (`dire:meteor`) pick the damage that reinforcement cuts; the item tag `dire:reinforceable` picks what can be reinforced.

## Workshop Core

Dire bundles Workshop Core (jar-in-jar, 1.0.0-alpha.15 or newer 1.x) and asks it for the uranium and salt features. Radiation uses the profile `dire:harsh`, defined in `DireRadiation` with all values in one place: -2 max health per level, nausea 30% per level (10 s per level, every 8 s), 1 damage per level every 20 s, regeneration multiplied by 0.35 at level I, never below half a heart.

## Building

Stonecutter multi-version build. `./gradlew build` builds every version; `./gradlew :1.21.1-fabric:build` builds one. Jars end up in `versions/<version>-<loader>/build/libs`. Versions and loader dependencies live in `stonecutter.properties.toml`; resource files whose format changed between versions live in `src/eras`.
