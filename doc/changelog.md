# Changelog
## General
* added Stand blacklists via tags (see below)
* added Disc Cases (see below)
* added a shader for the Devil's Palm (which is currently only accessible via Single Biome world generation or changing biomes in your world)
* added trap blocks (see below)
* added a bunch of new NPCs (see below)
* updated AzureLib
* technical changes that are supposed to increase mod compatibility but might bring undiscovered bugs
### Stands & Specs
* Mandom now has a gauge visually indicating how much time is left for rewind
* Magician's Red
  * Ankhs are now stackable on furnaces (if you didn't know, MR can light furnaces)
  * Crossfire Hurricane and Flamethrower can smelt items in-world (campfire recipes only)
* Killer Queen's Detonate damage is now configurable via datapacks
* Mining Fatigue now also affects Stand block breaking
* Vampire Spec Users can now revive Piglins and Hoglins as their zombified versions
### NPCs
These can NOT be encountered in Survival, only via their Spawn Eggs in the Creative Menu or via `/summon`!
* added Jonathan Joestar
* added Speedwagon (from Part 1)
* added Zeppeli
* added Jack the Ripper
* added Tarkas
* added Bruford
* added Doobie
* added Wang Chen
* added Dio Brando (from Part 1 and as a Boss), gives Mining Fatigue like an Elder Guardian
### Blocks & Items
* improved the sleeping messages for coffins
* Disc Case
  * can contain any item tagged with `jcraft:discs`, which includes stand and spec discs
  * tiers are Flint, Copper, Iron, Gold, Emerald, Diamond
  * base tier starts with 2 slots and each tier upgrade adds 2 slots
  * the base tier can be crafted with 6 Wool and in the middle an empty Disc between 2 Flints
  * the advanced ones can be crafted with the respective ingots/gems in the anvil
* Fake Block
  * looks like bedrock in the Creative Menu
  * after being placed, right-click with another block to make the fake block become that block visibly
  * on redstone signal, Fake Block falls down like Gravel/Sand and becomes the blocks they faked
  * doesn't drop when mined, cannot be crafted, unobtainable in Survival
* Spike Block: 
  * spikes that slows down and does ouchie, except when a tag applies to the Entity (see below)
  * doesn't drop when mined, cannot be crafted, unobtainable in Survival
* Spike Trap Block:
  * emits spikes on redstone signal in empty or specially designated spaces around it
  * retracts those spikes when redstone signal is gone
  * broken spikes might re-emerge if you aren't careful
  * breaking the Spike Trap Block destroys its emitted spikes
  * need stone pickaxe or better to break and drop
  * cannot be crafted
* Peacemaker now has tooltips
* Dispenser can now fire Knife Bundle, Gas Can and Matchbox items
### Server Configs
* added server config `jcraft:start_with_spec`, which will give players a spec on first world join if they don't have one already, off by default
* added server config `jcraft:start_with_stand`, which will give players a stand on first world join if they don't have one already, off by default
* added server config `jcraft:cream_void_visible`, which when disabled will make Cream's void invisible like in the series, on by default
### Tags
* new tag `jcraft:mob_stand_blacklist` contains stands that non-players can never have (won't change already assigned stands), empty by default
* new tag `jcraft:stand_blacklist` contains stands that players cannot obtain (won't change already obtained stands), empty be default
* new tag `jcraft:replaced_by_spikes_from_trap` contains blocks that can be replaced by spikes coming out of a Spike Trap, default only includes carpets, pressure plates and vines
* added `jcraft:spike_block` and `jcraft:spike_trap_block` to `jcraft:iron_blocks`, i.e. they can be used to harvest iron for Metallica
* new tag `jcraft:immune_to_spikes` contains entities that are not hurt by spikes, only contains stands by default
* new tag `jcraft:minibosses` contains entities that are not quite bosses, but not quite average mobs either, only contains the MC Giant and the new NPCs sans Dio by default
* added `jcraft:pb_dio` to `jcraft:bosses`
* new tag `jcraft:cannot_be_revived` contains entities that Vampire Spec Users can never revive, only contains bosses and minibosses by default
### Bug Fixes
* fixed Mock Items (from Mandom) not being stackable and sometimes not being correctly resolvable
* Peacemaker use no longer starts breaking blocks when the gun is loaded
* force-feeding bowl food now leaves behind a bowl, closes [#297](https://github.com/JCraft-EoE/jcraft-eoe/issues/297)
* Combo Breaker no longer pushes Creative and Spectator players back, closes [#315](https://github.com/JCraft-EoE/jcraft-eoe/issues/315)
* explosions from AU attracted items no longer affect Creative or Spectator players
* fixed the attitude of enslaved mobs (they can no longer attack their masters), this also closes [#64](https://github.com/JCraft-EoE/jcraft-eoe/issues/64)
* fixed Coffin Block dropping when destroyed in Creative, closes [#57](https://github.com/JCraft-EoE/jcraft-eoe/issues/57)
* fixed invisible Metallica users being exposed by effect particles, closes [#138](https://github.com/JCraft-EoE/jcraft-eoe/issues/138)

## Known Bugs
* see https://github.com/JCraft-EoE/jcraft-eoe/issues?q=is%3Aissue%20state%3Aopen%20type%3ABug




## TODO (SOME UPDATE) :D
* Spin
* MR barrage fire :)
* Timestop should stop stand anims
* CRAZY DIAMOND, Hermit Purple, Yellow Temperance
* Actually use effect keyframes in animations
