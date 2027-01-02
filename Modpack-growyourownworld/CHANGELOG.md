# Changelog — Skyseed: Grow your own world

What players see on CurseForge. Each heading is a pack version; the pack follows Skyseed's version number.
Write only what changed in the pack itself. `modpack-tools/pack.py` puts Skyseed's own changes above it, and the list of
changed mods below it from the second version on.

## [0.235.1]

### Fixed
- **A world no longer freezes when somebody joins or explores.** Immersive Engineering added its mineral veins to land that was already there every time it
  loaded, and could then wait for ever. That is off now. New land still gets its veins, and the veins you have stay.
    - Is your world from before Skyseed 0.232.0? Then old land where you haven't been since gets no veins any more. Look for them in new land.
    - Do you run a server? Then set `retrogen_excavator_veins = false` in its `config/immersiveengineering-server.toml` too, and start it again.

## [0.235.0]

**Do you play on a server?** Then update the server and everybody on it at the same time.

### Added
- **Nature's Compass: a compass that finds a biome.** Choose a biome, and it points the way and says how far it is. A Bridge island then takes you there.
  You make it from a compass, four saplings and four logs.
    - Does the map show another biome there, such as the Deep Dark? The map looks at the very bottom of the world. Go up there, and look at the biome in F3.

### Changed
- **"Into the Deep" says how low to throw an Ancient Skyseed.** From the height where you start it has no redstone at all.
- **"Coke Oven" says what goes in which slot,** also for the bucket of creosote.

### Fixed
- **A Large or Huge island counts too.** A quest that asks you to grow a Rocky, Desert, Aquatic, Ancient, Ladder, Meteorite, Nether Rocky or
  Dungeon island only took the small one. Did you grow a larger one before? Then the step ticks by itself.

## [0.234.0]

The whole quest book is new: 171 quests, and all of them were compared with the real recipes.

### Added
- **One road through the quest book: The Climb.** Seven chapters at the top of the book, in the order that really works, each with one
  goal at the end.
    - *Land*: from your first seed to a Rocky island with everything the machines are made of.
    - *First Machines*: from andesite to your first machine on power. That works without the Nether and without brass.
    - *Into the Nether*: steel, a Nether Fortress and the blaze that you need for brass.
    - *Brass*: a windmill with 32 sails, and its power without a wire on every island and in the Nether.
    - *One Network*: Applied Energistics from the first crystal to a network that makes things for you. You grow your own certus from the start.
    - *The End*: eight buildings with their relics, the portal and the dragon, and then the End City and your jetpack.
    - *No Limits*: five great projects. Do any three of them, in any order.
- **Stuck? Look in the book.** 32 questions, such as "My mixer turns, but nothing happens", "I have no slime" and "I fell into the void. Are my
  things gone?". Press Ctrl+F in the quest book and type a word.
- **Eight workshops** for everything beside the road. Do them in any order, or not at all: Create, Immersive Engineering, Storage & Networks,
  Mystical Agriculture, The Kitchen, Magic & Exploration, Tools & Travel, and Building & Villages.
- **Quests explain it now.** What you need it for, how you do it, where you find it, and what to do when it doesn't work.
- **Steps that tick by themselves.** A quest sees that you grew an island, that your water wheel turns, or that your heater works.
- **Links in the texts.** Click one, and JEI shows the recipe or the islands where it grows, a film of the machine starts, the guide of
  Applied Energistics opens, or the next quest.
- **Twenty-four new quests:** A Garden on Gears, Fuel from the Field, Aim Your Throw, Mix It, Treated Wood, No More Coal, Magma and
  Nether Bricks, A Red Cap, Bastion, Electron Tubes, Thirty-Two Sails, Precision Mechanism, Rotation Anywhere, The Inscriber, Teach It a Recipe,
  Make It For Me, Two Temples, Outpost and Trial, Fortress and Bastion, Mansion and Monument, The Dragon, The End City, Star of the Nether, and
  No Limits.
- **A hint for who wants one.** Stuck on the presses in the meteorites, or on the Totem and the sponge? Tick "I'm stuck, give me a hint", and
  only then you see it.
- **The mod FTB XMod Compat,** which makes those links work.
- **The mod AE2 JEI Integration.** JEI now shows what the Inscriber, the Charger and the other machines of Applied Energistics make.

### Changed
- **Aircraft burn coal.** The mod that lets them fly on diesel had switched coal off, so a Biplane never left the ground. A Metal Barrel with fuel
  still works, and takes you further.
- **Better rewards.** You get what the next step asks for, instead of bottles of experience.
- **No more boxes to tick yourself.** Nearly every step is something the game can see: a sapling in a pot, two waystones, a relic that you found.
- **The chapters Skyseed and Power are gone.** Their quests are in The Climb and in the workshops now.
- **Burn for Power and Heavy Generation are one quest,** and so are Set Your Home and On the Map. They asked for the same thing.
- **The Rare Catch is a hint now,** and you no longer need it to go on.
- **One Grid, Every Machine is gone.** It asked for the same thing as Power the Network.
- **Do you already play in a world?** What you finished stays finished. New steps about islands tick by themselves for every seed you
  threw before, and the new quests are open.

### Fixed
- **You can make a Soul Jar.** Nobody could, because its stone grew nowhere. It is in the Nether Soul islands now. Reggarfonite, for the stronger
  motors, is in the Ancient islands.
- **About thirty quests said something that isn't so.** For example: the Mechanical Insolator doesn't grow essence seeds, oil runs out, and a
  Growth Accelerator does nothing under a Botany Pot.
- **The Cooking Pot says what heats it.** A furnace under it does nothing; a campfire, a stove or a magma block does.
- **The quests about the End tell the truth.** An Evoker is on one Forest island in seventy, not one in twenty. The End City Seed does nothing
  in the middle of the End. And the quest about MEGA Storage now says that its Singularity takes 256,000 items.

## [0.233.0]

### Fixed
- **The quest book tells you what you need, before you need it.** All quests were compared with the real recipes, and
  about forty are corrected. What you have finished stays finished, but it can look grey until you do the new quest before it.
    - Brass needs a caught blaze, and no quest said so. "Catch a Blaze" now comes before it, and says where to find one.
    - Crushing Wheels, the Alternator and the Electric Motor come after "Mechanical Crafters", because that is how you make them.
    - First Watts asks for a windmill with a dynamo. You can build that without the Nether.
    - Buffer It asks for the Accumulator. The Capacitor it used to ask for is only a part, and stores nothing.
    - All Aboard is done when you have a train that runs, not when you have a whistle.
    - Many texts now say where to find things: slime, amethyst, magma blocks, nether wart blocks, nickel, silver, prismarine, shulker
      shells, the elytra and the inscriber presses.
    - Take Flight comes after "Hands-Free", because the jetpack needs parts that you make with Deployers.
    - Some advice was simply wrong. A Millstone doesn't double your ore, you don't need a hammer to connect wires, the jetpack
      flies on compressed air, and fluix needs only charged certus, redstone and nether quartz. The Distillation Tower doesn't make
      clean diesel: you need the High-Pressure Refinery Unit after it.
    - The four aircraft quests have a text.
- **The ore heights in JEI are gone.** They were those of an ordinary Minecraft world, and wrong on your islands.

### Changed
- **Press I to open the quest book.** It had no key. Do you already have the pack, and does I do nothing? Set "Open Quests" under
  Controls.
- **"Tools of the Trade" tells how to look up on which island something grows.** JEI can do that now. Its tab comes right after
  crafting, not at the end of the row. Had you sorted JEI's tabs yourself? Then you have to do that once more.

## [0.232.0]

### Fixed
- **Excavators find mineral veins in worlds you already have.** The empty overworld and Nether had no veins at all. New land has
  them now, and land that was already there gets them the first time you come near it. No need to travel: check the ground at
  home again with a Core Sample Drill.
- **Casting a spell no longer switches how you throw seeds.** Both were on V, so a spell also switched between Precise and
  Classic. V now only casts; the throw mode is on J. Still on V after the update? Change "Toggle Throw Mode" under Controls.

## [0.231.0]

### Fixed
- **Quests that could not be finished.** Seven quests asked for a finished multiblock, such as the Coke Oven or the
  Crusher, as an item. They now complete when you build it. That also opens the quests behind them, including most of the
  Applied Energistics chapter.
- **Flux Networks works before the End.** Flux dust needed bedrock, which only the End has. You can now press it: 8 redstone
  and 1 obsidian in a basin under a mechanical press.
- **Vein mining works without the enchantment**, as the quest book says: hold a tool and mine, up to 100 blocks.
- **Excavators find mineral veins in more places.** The pack meant to set this, but the setting was not used.

### Removed
- The two Kinetic Acceptor quests, because that mod is no longer in the pack.

### Mods
- Added Better Advanced Tooltips, and the libraries Advanced Core Info and MezzConfig.
- Updated 86 other mods and packs, including Applied Energistics 2, Artifacts, Farmer's Delight, Iron's Spells 'n
  Spellbooks, Mystical Agriculture, Oh The Biomes We've Gone, Quark, Relics, Sophisticated Storage, Waystones and the
  Complementary Reimagined shader.
- Create Better Motors changed its power numbers, so that turning power into rotation and back no longer makes free energy.
- Relics no longer has upgrade points: a relic's abilities now grow with its level by themselves. Levels, ranks and
  experience carry over. **Before you update,** take relics of the same kind out of your ME cells, because an Applied
  Energistics bug can make copies disappear that only differed in their old upgrades. Copy your world to be safe.
