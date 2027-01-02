# Changelog — Minecraft 1.21.1 build

Notable changes to the **1.21.1** Skyseed build. Skyseed is one codebase built for multiple Minecraft versions (see
[docs/developing.md](docs/developing.md)); the **26.1.2** build has its own [CHANGELOG_26.1.md](CHANGELOG_26.1.md). Both builds share the
version-number sequence, so a version can appear in one changelog and not the other — the 1.21.1 build often won't
change when only the 26.1 build does. Format loosely based on [Keep a Changelog](https://keepachangelog.com/); SemVer.

## [Unreleased]

### Added
- **Six buildings have a second design.** You get one or the other, with the same loot and the same dangers:
  - the ruined chapel can be a bell tower, with graves in front of it;
  - the trail ruins can be a gate over an old street, where somebody has begun to dig;
  - the cairn can be a ring of standing stones;
  - the overgrown well can be a fountain that still runs;
  - the Witch Hut can be a house in a giant mushroom;
  - the Desert Temple can be a step pyramid with one corner gone.
- **A Wild Skyseed knows the caves.** Climb down and throw it in a cave biome, and the island looks like it. It has the same ores as other islands at that height.
  - Deep Dark: a rocky island with sculk.
  - Dripstone Caves: a rocky island with dripstone.
  - Lush Caves: a forest island with azalea trees, big dripleaves and glow berries.
- **More biomes have a look of their own.** In all three sizes:
  - Rocky Skyseed: gravel and tide pools at a Stony Shore, bands of white calcite in Stony Peaks, and lots of gravel in Windswept Gravelly Hills.
  - Aquatic Skyseed: a sandy island with turtles at a beach, a lake between rocks at a Stony Shore, and snow and ice floes in a cold or frozen ocean.
  - Meadow Skyseed: a dry meadow with acacias in a savanna.
  - With Biomes We've Gone: a wood around a pond in the Bayou and the White Mangrove Marshes, a pond in the Cypress swamps and the Pale Bog, and autumn trees in the
    Crimson Tundra.

### Changed
- **The biome decides the look.** A Meadow Skyseed has cherry trees in a Cherry Grove and sunflowers in Sunflower Plains. A Badlands Skyseed has trees in Wooded Badlands, and is worn
  down in Eroded Badlands. A Frozen Skyseed has ice spikes in Ice Spikes. Everywhere else it is still a surprise.
- **Coral grows over warm oceans only:** Warm, Lukewarm and Deep Lukewarm Ocean. Over other oceans the lake of an Aquatic island has kelp, seagrass, cod and salmon.
- **A Wild Skyseed at a Stony Shore grows a rocky island.** It was a forest island.
- **A Wild Skyseed over a swamp grows a forest island with a pond.** It has swamp oaks, or mangroves over a mangrove swamp. It was a Lush island, and then you could skip the
  Ancient island. An Explore Skyseed does the same. Islands you already have stay as they are.
- **Moss blocks come from the Ancient island.** The ground of a Large Aquatic island over a swamp had some, and so did that of a Witch Hut island. Now it has mud and moss
  carpet instead.
- **A building on a huge island always pays off.** Four out of five buildings on a huge island are big ones, also when you throw many huge seeds. And is it a small one? Then two or three
  different ones stand there together, each in a place of its own.
- **More buildings on huge islands.** They now also get small ones that only came on smaller islands, such as the collapsed cabin, the jungle temple and the fishing camp.
- **A bridge goes to an island that is close by.** With less than 8 blocks of room you got the seed back. Now the bridge runs to that island, however near it is.
- **You can walk off a bridge onto the island at its end.** The path climbs or goes down a few blocks if that island lies higher or lower. Is it much higher, and close
  by? Then you still have to build the last bit.

### Fixed
- **Oil and lava no longer run out of an island.** A pocket could lie at the outside of the rock, and then it ran down into the void. Now there is rock all around
  every pocket, also where a cave or a crater comes close. A pool of lava no longer runs over the edge either. Islands you already have stay as they are.
- **A pond no longer runs out beside a building.** The ground around a building was made level, and that could take away the bank of a pond. Then the water ran out
  over the land. Now the bank stays.
- **A watermill on a huge Aquatic island has a lake beside it.** There was no lake at all.
- **A waterfall runs down the side of its island.** It could also start farther in. Then the water went straight through the ground and came out at the bottom.

## [0.235.0] - 2027-01-02

### In short
- **A new island that runs away from you: the Bridge.** Look where you want to go, throw, and walk there. There is a Small and a Large one.
- **The guide says how you get every recipe.**
- **More of what you find counts:** every kind of ladder, every flower, terracotta of any colour.
- **Less danger on normal islands.** Hoglins, ghasts and the strongest enemies of Iron's Spells only live on larger ones now.
- **Buildings fit their island.** The ground under them follows their shape, with a gentle way up to the entrance.
- **Five new things to find on Rocky islands,** among them a goat on a ledge and a mine cart.
- **More surprise in every throw.** Neighbouring islands differ more, a small find is special again, and over water you get dry land half of the time.

### Added
- **A Bridge island, in two sizes.** Look where you want to go and throw: a narrow strip of land runs away from you, 50 blocks long for the Small one and 100 for the
  Large one. Every part is made of the biome it lies over, with a lantern every so often. Throw it at your own island and it starts at the edge. It stops when it meets
  another island. You make the Small one from dirt and any wooden fences.

- **Five new small things to find on Rocky islands.** A mine cart on ten blocks of rail, a boulder with an old drawing, a stone that balances on another, a goat on a
  ledge that only comes down for wheat, and a rack of worn pickaxes that you can take. Each comes in three versions.

### Changed
- **Something small to find on about one island in three.** Every island that had room got one, so one without felt like bad luck. Now a find is something special.
- **Water over an ocean or a river comes in about half of the throws.** That goes for the lakes, rivers and waterfalls of the Forest Skyseeds, and for the Aquatic island
  that every Wild and Explore Skyseed became there. The other half is dry: a Meadow, or a Frozen island over the frozen kinds. So you can throw there for other things than
  water too. An Aquatic Skyseed always brings its water.
- **Every place grows another island than before.** Islands close to each other often came out as the same kind, above all in a neat row 64 blocks apart. The chances
  themselves are as they were, and islands you already have stay as they are.
- **The ground under a building follows its shape.** It was a perfect circle with rings around it, which you saw best on Rocky islands. Now the slope is steep in one
  place and gentle in another, and most gentle in front of the entrance. Islands you already have stay as they are.
- **A broken bridge, now and then.** Where the entrance of a building looks out over the edge of its island, you sometimes find what is left of a bridge.
- **The guide says how you get a recipe.** It appears when you have one of each material in your inventory at the same time, and now every page tells
  you so.
- **A Witch guards the wizard's hut,** with Iron's Spells. It was a Cultist, far too strong for a Meadow or Forest island that you grow early.
  Huts you already have stay as they are.
- **Normal islands are less dangerous,** with Iron's Spells. No Archevoker lives in the Wizard's Tower, the Magitech Workshop or the Evoker Cell of a
  normal island any more. The Evoker with the Totem is still there, and on Large and Huge islands nothing changed.
- **Tiny and normal Nether islands are less dangerous.** Hoglins and ghasts don't come with them any more, and only turn up by themselves where there is as much
  ground as on a Large island. The tiny islands that Overworld seeds make in the Nether bring fewer skeletons and magma cubes, and wild packs of those stay away from
  them. A ghast can still fly over from a larger island.
- **The guide says how low to throw an Ancient Skyseed.** At 20 or lower four in five have redstone and three in ten have diamonds. At 96 or higher there
  is no redstone at all.

### Fixed
- **Every kind of ladder makes a Ladder Skyseed,** also the birch ones and the other woods of Quark. Only the ordinary ladder counted.
- **Every flower makes a Meadow Skyseed,** also the tall ones such as rose bushes, lilacs, peonies and sunflowers. Only the small ones counted.
- **Terracotta of any colour makes a Badlands Skyseed,** in every size. Only the plain kind counted.
- **The guide names everything you need.** Eleven Large pages left out the small Skyseed, so their recipe never came. The pages of the Large
  Nether Wild, Large Wild, Large Mushroom, Trade Post and End City missed something too.

## [0.234.0] - 2027-01-01

### In short
- **Much more from other mods.** Oh The Biomes We've Gone brings more than seventy new plants and kinds of sand, ice and ground. The ores
  of Silent Gear, all nine colours of Quark's corundum and the Soulstone of Mystical Agriculture grow on islands now too.
- **Watch your island grow.** Small ones also take about two seconds now, with petals, snow or embers flying around them.
- **Pictures of the islands in the guide.** You see each one once you have thrown that Skyseed.
- **A guard room with Wither Skeletons** in one Nether Fortress in four.
- **New icons for nearly every item,** in the colours you know.
- **Less searching:** the Bastion Relic takes two or three Bastions instead of about eighteen, and every second Chorus Forest has a
  shulker.
- **The game no longer stands still for seconds** when an island gets a large building.
- **The Nether has its sea of lava back,** in every part that is new to you.

Islands you already have stay as they are. All details are below.

### Added
- **Skyseed has its own picture in the list of mods.** It shows the Forest Skyseed with a seedling growing out of it.
- **Pictures of the islands in the guide.** Every island has one, on a page of its own. It stays hidden until you have thrown that
  Skyseed, or were nearby when somebody else's island grew. In a world you already play in, the islands you threw before count too.
- **Something flies around an island while it grows,** and every kind has its own: petals for a meadow, snow for a frozen island,
  embers for lava. It goes on until the building is there, so you can see that more is coming. How much of it you see follows
  the game's own setting for particles.
- **The core of a meteorite has a look of its own.** It is dark rock with glowing cracks, and the higher its tier, the more cracks.
- **A quest book can see that you grew an island.** For people who make a modpack: the advancement `skyseed:first_island` is there after
  the first island, whichever it is, `skyseed:first_huge_island` after the first huge one, and `skyseed:grown_<island>` after one of
  that kind.
- **A guard room in the Nether Fortress.** One fortress in four has a great skull of bone at the end of a bridge, with a spawner for Wither
  Skeletons and a chest behind it. They don't fit through the gate, so fight them from the doorstep, but mind the Blazes behind you. Until
  now a fortress had one or two of them and no more came, so the three skulls for the Wither took about 170 islands. Fortresses that you
  already have stay as they are.
- **Soulstone in the Nether Soul islands,** with Mystical Agriculture. The Soul Jar is made of it, and without a jar nobody could make a seed that
  grows what a mob drops. It grew nowhere, because the mod only puts it in an ordinary Nether. A small island has enough for three jars on
  average.
- **Reggarfonite in the Ancient islands,** with Create: Better Motors. Its ore grew nowhere, so one motor took some 270 tuff through the
  Crushing Wheels.
- **More than seventy new plants and kinds of sand, ice and ground,** with Oh The Biomes We've Gone. Nearly all of them grew nowhere, because the mod
  only puts them in an ordinary world. Meadow, Forest, Lush, Aquatic, Desert, Badlands and Frozen seeds now answer to sixteen more of its biomes,
  and the islands that you could already grow there have more flowers. Three more woods came along (palisade, fir
  and frosted fir), and the slim Tuscany cypress, the yucca and the palo verde.
- **Corundum in all nine colours,** with Quark. Which colour you get depends on how high your Rocky or Ancient island grows. It was only ever blue.
  Permafrost is in the Frozen islands, and chorus weeds are on some Chorus Forests.
- **The ores of Silent Gear.** Bort is in Rocky and Ancient islands, Crimson Iron in Nether Rocky islands, and Azure Silver in a Rocky or Ancient
  seed thrown in the End. Wild flax and wild fluffy plants stand on some Meadow islands. Without them nobody could make its best tools.
- **Inferium and Prosperity in the Nether and the End,** with Mystical Agradditions, and wild golden basil on a few Lush islands, with Artifact Delight.
- **Pages in the guide about what other mods bring:** the flowers, the crystals and the ores, and where to throw which seed.
- **A page in the guide about falling into the void.** With Quark's Totem of Holding your things have never been gone: they hang in a small
  shrine with four lanterns where you fell, as high as your islands. The guide never said so.

### Changed
- **You can see every island grow.** Its ground takes about two seconds, where small islands used to be there at once. Huge ones
  take up to five, as before. The setting `growingSpeed` still makes that faster or slower.
- **New icons for nearly every item,** all in one style: the Skyseeds in every size, the relics, and the edges of the End Portal. The
  colours stayed, so you still find them in your chests.
- **The Bastion Relic is no longer nearly impossible to find.** Every chest in a Bastion can have it now, one time in four. Before, it only
  lay in the treasure room, and most Bastions have none. That took about eighteen Bastions, and now two or three.
- **Every second Chorus Forest has a shulker,** instead of one in five. You need two shells for your first End City.

### Fixed
- **The Nether has its sea of lava back.** In 0.233.0 the void started to clear away the rock of Biomes We've Gone, and it took the lava along,
  also without that mod. Parts of the Nether that you saw for the first time with 0.233.0 stay empty. New parts have lava again, up to
  height 31.
- **Islands with a large building don't stand still for seconds any more.** After the ground was there, the game went through every
  block once more to look for plants, and for a Trial Chamber that took almost five seconds in which nothing happened.
- **The guide is right about crying obsidian and sky stone.** It said that you only find them on the islands of the Ruined Portal and
  the Meteorite, but a few other islands have some too.
- **The guide is right about the Evoker and the Wither Arena.** It said that about 1 in 20 Forest islands in a dark forest has an Evoker. It is
  more like 1 in 67, but 1 in 5 with an Explore Skyseed. And it said that the Wither can't break its arena. It can, when you hit it.
- **The guide warns you about the Desert Temple.** It told you to come in from above. But the hole in the roof is right above a pressure plate
  with TNT under it.
- **Your things stay with you when you die on a deep island.** With Quark, everybody who died below height 50 was taken for somebody who fell
  into the void. So the Totem of Holding went up to the height of your first island, some ninety blocks above the island you died on. Now it
  only comes up when you really fell.
- **No branch grows through the head of an armour stand any more,** when a tree stands right beside it.

## [0.233.0] - 2026-12-30

### In short
- **Something to find on every new island in the Overworld.** There are thirty-five small finds, such as a camp, a lost cart, a dog that
  waits for you, or a hut in a tree.
- **Islands come in seven shapes:** with terraces, a bay or a hole in the middle, broken in two, and more.
- **Six large buildings on huge islands.** One is a chapel with a crypt. The other five have machines that run, such as a lift, a
  windmill and a harvester, and need Create, Immersive Engineering or other mods.
- **No two are the same any more:** the Trial Chamber, the Nether Fortress, the End City and the Bastion are put together from many
  new rooms, towers, bridges and ships.
- **"Where do I find it?" in JEI.** Press R on any item to see which Skyseed grows it, how high to throw it and in which biomes.
- **Settings in the game, and six more languages:** Dutch, German, French, Spanish, Brazilian Portuguese and Simplified Chinese.
- **Rare buildings surprise you more often.** The same one never comes twice in a row, and huge islands get big ones much more often.

Islands you already have stay as they are. All details are below.

### Added
- **Something small to find on every island in the Overworld.** The first six: a cart that lost its load, a camp somebody
  left, a small well, a lantern on a post, a chest hanging on a chain under the island, and a balloon that came down. They
  take the wood and stone of their surroundings, and most come in a few versions. The world remembers what it has had: the
  longer ago something came, the likelier it is, but you can never be sure. What you find is food or decoration, never a
  shortcut. With Sophisticated Backpacks the camp has a real sleeping bag and its backpack. A setting (`finds`) turns them
  off. More will follow.
- **Five more finds, with somebody at home.** A cat on a barrel, and a dog with its name on the kennel: both sit and wait until
  you tame them. A travelling trader who rests at a stall with a llama, and moves on after two days. A stand with one to three
  hives full of bees. And a niche with an armour stand that wears one odd piece, which you can take.
- **Five more finds, of what somebody was doing for fun.** A picnic with most of the cake still there. A telescope, with the
  stars laid out in candles or a chart on the table. A board game you can finish: candles against flower pots, with the
  spare pieces in the barrel. A music corner that plays a tune when you walk past it, with a record for its jukebox. And a
  workbench with half a cart, half a boat or half a kennel on it.
- **Five more finds, as if somebody lives nearby.** Firewood with an axe left in the block. A signpost beside a bit of path,
  which you read in your own language and which is no help at all. A row of decorated pots, one of them with something to eat in
  it. The grave of a dog, a cat or a horse, with its name and what it loved best. And a kite in a pole, with a ladder that
  misses its lowest rungs.
- **Four more finds, where nobody is any more.** A fallen column, of white or grey stone or of the sandstone around it, with
  something under the moss. Half a wall with the scaffolding still there, and the missing stones in the barrel: finish it if you
  like. A seesaw with a friend of straw, of snow or a mushroom on the other end. And at the edge of an island a rope ladder down to
  a quiet seat, to somebody's place to fish in the clouds, or to a hanging garden.
- **Five finds that only a forest has.** A swing under a branch of its own tree, a hanging bench, or a swing with a broken chain. A
  tree stump with the axe still in it: cut away the wood and the axe falls out. A hut in a tree that you can climb into, with a
  barrel upstairs. A den of branches, and one of them says "Keep out". And a fox on its hollow log, a white one in the snow. It
  stays there until you come close without sneaking, and from then on it is a wild fox like any other.
- **Five finds that only a meadow has.** Hay under a little roof with room for a nap, or in a stack, or round a pole. A scarecrow in a
  small field of wheat, carrots, potatoes or beetroots; one of them scares nobody, and has a chicken on its head. A row of beehives,
  each with a cloth of its own colour and flowers to match, a cart that brings the hives to the flowers, or nests in hollow logs. A
  shepherd's bench or cart with one sheep that isn't white. And a maze of sunflowers with a barrel in the middle.
- **A large Ruined Chapel on huge islands**, beside the small one: a nave with a loft and a gallery to walk, a bell tower, a choir
  with a round window, and a crypt under the floor. No two need be the same. The tower, the east arm, one room of the crypt and
  the churchyard each come in three versions. Three chests, or four if you find the right crypt, and a few more undead than in the
  small one. Meadow, Rocky, Lush and Mushroom.
- **Three more large buildings on huge islands, with machines that run.** Four parts of each come in three versions, and three
  chests hold the same loot as in the small one. They come on two kinds of islands: where the small one is, and one more.
    - **The Magitech Workshop** (Rocky and Ancient, with Create and Iron's Spells). Two water wheels on an old aqueduct drive a press that
      makes paper of sugar cane, a millstone, and the top of the wizard's tower, which slowly turns. There is a library upstairs,
      and a vault under the tower.
    - **The Essence Farm** (Meadow and Forest, with Create and Mystical Agriculture). A windmill grinds wheat into flour. Under the round field is an
      engine room with a water wheel. Pull the lever there, and a harvester starts to go round over the inferium.
    - **The Sky-Freight Depot** (Rocky and Badlands, with Create and Immersive Engineering). A train at the platform, a crane over it, and a lift
      that a water wheel moves between the cellar, the platform and the loft. Every floor has a lever for it, beside the
      gate, so you can also pull it while you stand on the lift.
- **Two more large buildings on huge islands, fed by wind and water.** That makes six. They too come on two kinds of islands,
  with four parts in three versions each, and three chests with the same loot as in the small one.
    - **The Substation** (Rocky and Frozen, with Immersive Engineering and Applied Energistics 2). A round power hall under a glass dome, with a
      gallery, a control room on legs, and a cellar where crystals grow. A windmill on a mast feeds the crystals and the lamps; throw
      the switch in the control room for the light there. The other mast fell through the wall, and you can walk up over it.
    - **The Distillery** (Badlands and Desert, with Immersive Engineering and Iron's Spells). The building is the still itself. Follow the steam:
      from the fire into the copper pot, up into its neck, over the roof to the cooling tower, and down round the falling water to
      the casks in the cellar. The water turns a wheel outside, which lights two lamps by the path.
- **Worn signs in the five large buildings with machines.** Nine of them, each beside what it explains: what goes into the press and the
  millstones, what a lever does, when a crystal is ready, and which way the steam goes. A few letters have worn off. You read them
  in your own language.
- **"Where do I find it?" in JEI.** Point at any item and press R: a tab beside the recipes says from which Skyseed it grows,
  how high to throw it, in which biomes, how many islands have it, and how much there is of it. The island that gives the most
  on average comes first. It counts what ores and plants give and what mobs drop, and a spawn egg shows on which islands that
  mob lives. Point at a Skyseed and press U to see what grows from it. All of it is read from the islands' own files, with
  those of other mods and datapacks, so it is always right for your world. Only players who have JEI get it; it is not needed
  on the server. The guide then has an entry about it, "Where Do I Find It?".
- **One debug seed with a menu.** Left-click the Debug Skyseed (in the Debug tab) and choose an island, a size, a biome, a
  rare building or none, something to find, and for some islands a height. Then throw it like any other seed: it grows exactly
  that, again and again. You can search for an island, a biome, a building or a biome with a building, such as "taiga
  graveyard". What the normal game never grows together can be chosen too, and says so.
- **Settings in the game.** Mods, Skyseed, Config. There are five new ones: how often rare buildings come, how fast islands
  grow, whether islands have something small to find, whether new players get the guide, and whether a new world starts out as
  Skyblock. The throw mode and wild meteors are there too (wild meteors only if you have Applied Energistics 2). Nothing
  changes unless you change it.
- **Skyseed in six more languages:** Dutch, German, French, Spanish, Brazilian Portuguese and Simplified Chinese. The seeds, the
  messages, the settings and the small written guide are translated; the illustrated guide is still in English. The Dutch
  texts have been checked. No native speaker has read the others yet, so corrections are very welcome.

### Changed
- **The Trial Chamber has a great hall and real rooms.** It used to be a warren of small chambers and long corridors. Now you come
  out on the gallery of one great hall, with the breeze on the floor far below. There are three halls: one with a bridge, one
  with a wide double stair, and a round one with waterfalls. Around it are three large rooms out of eight, and most have their
  own way of fighting: a crypt, a shooting range, a spider nest, a wind room over a drop, a twin hall, an altar, a treasury and
  a fallen room. No chamber has the same room twice. Corners link them, so you can walk all the way round. You go in by the stair of a gatehouse or down a cave-in,
  no longer by a ladder. On average there are as many spawners and vaults as before.
- **On Huge Badlands the Trial Chamber stays in the mesa.** Its outer rooms stuck out of the slope. It is a little smaller there
  than on its own island, and where the slope is too low, the mesa grows round it.
- **No two Nether Fortresses look the same.** There used to be one main building, four kinds of bridge and one end. Now it is one
  of four main buildings: the castle there was, a great tower, a long hall with a burning window, or a high bridge right across
  the island. Out of it come ten kinds of bridge, with a gate tower, a covered way, a round square, a bend in a turret and one that
  is half broken off. At the end of every bridge is something else, never the same twice: a watchtower, a chapel, a
  glasshouse, a well that lets lava run into the depth, or just a bridge that snapped. One blaze spawner per fortress, as
  before. A fortress reaches a bit further out than it did, so throw its seed where there is room.
- **The Blaze Room on the Large Nether islands comes in four kinds:** the one there was, a stair to a throne, half a tower, and a
  round kiln with a chimney.
- **Bridges of the Nether Fortress no longer stand on dirt.** Their pillars are broken off over the void, and where there is ground
  below they stand on it. One fortress in five was only a main building with a stub, and nearly half had a bridge that
  ended in the open or the wrong way round. That is over too.
- **No two End Cities look the same.** There used to be one main building with the same ship on the same side, two kinds of floor and
  one roof, and you couldn't get into any floor above the ground. Now one of four main buildings stands on the island: the one
  there was, a hall with a coloured window, a gate with a room over its arch, or a round one between four needles. On it come one to
  three floors out of five (a library, a hothouse, an open loggia, a sail loft, a kitchen), never the same one twice, and one of five
  roofs. You can walk up to the top. Bridges lead over the void to a house, a lighthouse, a garden, a balloon or a globe of the stars.
  Every city has a harbour with one of four ships: the one there was, a galleon, one with the wings of a dragon, or
  one that is still being built. The chest with the elytra, the dragon head and the brewing stand are always on it, as
  before. There is a little more treasure: 2.6 chests on average, it was 2.2. A city reaches further out than it did and its island
  is a bit larger, so throw its seed where there is room.
- **Hardly any two Bastions look the same.** It used to be one of three small ruins, sometimes with the same little yard beside it. Now one of
  seven main buildings stands on the island. The three ruins are still there, and four are new and much larger: a treasury round a pit
  of lava, a foundry with a tall chimney, dwellings on three terraces, and a great gate between two towers. The rest hangs off
  it over the void: yards with a hoglin stable, a crimson garden or a well of lava, walks along the wall tops, halls such as a
  barracks, an armoury or a shrine with a golden idol, and four kinds of tower. Never the same one twice, and no door leads into
  nothing. The chest with the best loot, the lodestone and the magma cubes are only in the two buildings with a treasure, as before.
  There is a bit more to find: 1.9 chests on average, it was 1.25. A bastion reaches further out than it did and its island is a bit
  larger, so throw its seed where there is room.
- **The small bastion ruin on the Large Nether islands comes in four kinds:** the one there was, a piglin's head sunk in the
  ground, the foot of a tower, and a smithy.
- **Buildings no longer always stand in the middle of their island.** They can be anywhere with enough dry and level ground: all
  over a large or huge island, and a few steps from the middle on a small one if there is room. Villages, portals and the big
  buildings that need the whole island stay where they were, and on a steep hill a building stays near the top.
- **Rare buildings come more often on seeds that have many of them.** It was 5% for every seed. Now it is 1.5% for every
  different building that can come there, at least 5% and at most 20%. For most seeds that hardly matters without other mods:
  Meadow and Rocky go to 6%, a Huge Rocky to 10.5%.
- **A building on a huge island is much more often a big one.** On a Huge Desert and a Huge Meadow it was one in four, and now it is
  four in five. If you keep throwing at the same place it is about half, because the big ones you just had don't come back at once.
  That also goes for the Huge Explore Skyseed, which always brings a building.
- **Islands come in seven shapes.** Four in ten look as they always did. The others have terraces, a bay like a crescent moon, a hole
  in the middle, or a crack with a fallen trunk across it, hang full of long points of rock, or wind up like a snail's shell. Small,
  large and huge ones, in all three dimensions. A shape gives as much ground and ore as an ordinary island of that size. An island
  with a building keeps the ordinary shape, and beside a pond only the hanging points come. The debug seed's menu has a button for it.
- **The same rare building never comes twice in a row,** whatever islands you throw, as long as something else can come. It slowly
  gets its chance back while other buildings come. The large and the small version of a building count as the same one. The world
  keeps count for everybody in it, and Explore Skyseeds follow it too. How often a building comes stays the same.

The last six buildings of the overhaul, batch 18 of [BUILDINGLOOKPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/v0.233.0/BUILDINGLOOKPLAN.md). Their islands, loot and mobs are the
same.

- **The Ruined Chapel looks like a chapel.** A tall front with a round window, a portal and a bell in its cote, buttresses,
  pointed windows and pointed arches that once carried the roof. Part of a wall has fallen outward, and there are two graves in
  the grass. It used to be a low wall with three straight beams over it.
- **The Magitech Workshop has a steep roof and a forge.** One side has come down, rafters and all. A cogwheel hangs over the door,
  and crystals grow on the chimney. With Create, you can turn the crank outside to work the press inside. (Create and Iron's
  Spells.)
- **The FE→ME Substation mixes its two mods** in every wall, has half a roof, a scorched core with bent antennas, and two masts
  with insulators at the door. The socket of the ME Controller is still empty. (Immersive Engineering and AE2.)
- **The Alchemist's Distillery has a real still:** a copper kettle on a firebox, a pipe to its cooling barrel, and a tall copper
  chimney, beside a small house with a green copper roof. (Immersive Engineering and Iron's Spells.)
- **The Sky-Freight Depot has a train and a crane.** A small engine and a flat wagon stand on Create's own track, beside a
  platform with a red roof. The crane still holds a barrel. (Create and Immersive Engineering.)
- **The Essence Farm's water runs.** It falls from a tub on posts and flows down a ditch between the beds. Light fences and slats
  replace the heavy logs, and two harvesters hang over the crops. (Create and Mystical Agriculture.)

### Removed
- **The 562 old debug seeds,** one for every biome and building. The new one can do everything they could. Any you still have in a
  world turn into the new one, with nothing chosen yet.
- **Our own tests are no longer in the download.** That makes it about a tenth smaller. Nothing changes in the game.

### Fixed
- **The log is no longer full of blocks you don't have.** Our islands know the ores, mobs and trees of many mods, and for each one
  that wasn't there every new island wrote a warning. Now it is said once, and only in `debug.log`. It is still a warning if the
  mod is there and the name is wrong.
- **The void is empty, also with Biomes We've Gone.** Under its Crag Gardens, Palisade Groves and Basalt Barreras there was rock at the
  bottom of the world, up to 35 blocks high. The mod builds that itself, in every world, and now the void clears it away. Parts of
  a world that you have already seen keep it.
- **The game remembers your throw mode.** If you changed it with the key, it was back to the old one after a restart.
- **Hoglins and magma cubes don't start stuck in a wall any more.** On an island with a large building one could appear in a strip
  that was too narrow for it, and suffocate.
- **The small written guide names the right key** for the throw mode. It always said V, also if you had chosen another key.
- **The guide lists its pages in a fixed order.** Nether Wild now comes before Nether Rocky, as in the Overworld, and the
  Explore and Meteorite seeds come after the huge seeds instead of in between. Forest, one of the two seeds to start with, comes
  right after Wild instead of last.
- **Nothing lies about in the caves under a building any more.** Glow berries, roots and dripstone hung from rock that a cellar then
  took away, and fell down as items. They go with the rock now.
- **Leaves beside a building don't wither away any more.** Where a building cut a branch, the leaves on it vanished one by one while
  you watched. They go with the branch now.

### Internal
- New gametest `no_mod_builds_in_the_empty_world`: puts hills in a chunk of `skyseed:void`, as such a mod does, and looks whether the
  generator takes them away.
- A theme's `jigsaw` can have `encase`: at least so many blocks of rock round every piece of a building in the ground. Where the
  island is too thin for that, it grows (`RockCasing`). Off by default.
- Five new gametests about the Trial Chamber: `trial_chambers_are_whole_and_varied`, `trial_chambers_lie_in_the_rock`,
  `you_can_walk_through_a_trial_chamber`, `you_can_walk_through_a_trial_chamber_in_the_mesa` and
  `the_water_in_a_trial_chamber_stays_put`. They replace seven about its old pieces. `rebuiltBuildingsHoldTogether` covers all 22
  new pieces.
- `rareBuildings` is saved with an island that is still growing, so it comes out the same after a crash even if the setting has
  changed. A building with a chance of 1 isn't luck and doesn't follow the setting.
- Three new gametests for the large buildings, written once for both versions: `large_buildings_come_in_every_look`,
  `large_buildings_hold_together` (nothing loose, every floor can be reached and left, chests open, spawners in the dark) and
  `large_buildings_stand_on_their_island`.
- `the_signs_in_the_large_buildings_can_be_read` looks at every worn sign in every look and direction: its own texts, which fit in every
  language, waxed, and a place to stand and read it.
- Two more about the large buildings: `the_lift_of_the_large_depot_has_its_levers_in_reach`, and
  `no_tree_grows_where_a_large_building_turns`, which puts a wide tree beside every sail and wheel. `large_buildings_hold_together`
  now also finds half a block of air, a chain that hangs from nothing, a lantern where somebody walks, and a step with something on it.
- `the_pieces_of_a_trial_chamber_hold_together`, and the same for the Nether Fortress, the End City and the Bastion: reads the file of
  every piece and finds chains that hang from nothing, and blocks that float half a block above a slab.
- `the_large_distillery_stands_on_the_sand_of_its_island` is new too, and `a_building_leaves_no_loose_plants` now also looks in the
  caves of islands with a large chapel.
- Six new gametests: `every_language_has_every_text`, `every_setting_has_a_name_and_an_explanation`,
  `the_small_guide_speaks_every_language`, `rare_buildings_follow_the_setting`, `islands_grow_at_the_speed_of_the_setting` and
  `new_players_only_get_the_guide_if_the_setting_says_so`.
- The gametest `the_essence_farm_keeps_its_water` lets the farm's one spring run and fails if any water moves or gets out.
  `workshopPressWorksWhenCranked` (with Create) turns the workshop's crank until the press has made an iron sheet.
  `rebuiltBuildingsHoldTogether`, `rebuiltBuildingsCanBeWalkedInto` and `mobsNeverStartInsideABlock` now cover these six buildings.
- Six new gametests about the pages in JEI: `where_it_grows_is_what_really_grows` (compares the list with islands as they are
  planned), `where_it_grows_has_the_numbers_of_the_files`, `where_it_grows_knows_what_things_drop`,
  `where_it_grows_has_a_page_for_every_seed`, `where_it_grows_arrives_as_it_was_sent` and `where_it_grows_fits_in_jei`.
- The game of the gametests gets at most 4 GB of memory. Without a limit it took up to 8 GB and was no faster.
- A building piece that is deleted now also goes from the build of each version. The tests kept finding old ones.

## [0.232.0] - 2026-12-29

### In short
- **More than fifty buildings look better,** from the Witch Hut and the village shops to the Citadel and the End ship. What
  lives there and what you find is nearly the same.
- **New islands leave your builds alone.** Villages and portal islands also make room for everything they will build. If there is
  no room, you get the seed back with a message. Seeds respect spawn protection, the world border and claimed land.
- **An error in one island no longer crashes the server.** The part that fails is skipped, and the island grows on.
- **Villages work better.** Every villager has a bed, and the Biomes We've Gone villages have all their shops.
- **Things stay where they belong.** No water runs off the Ocean Monument's island, and plants, snow and dripstone no longer come
  loose.
- **With other mods:** Create's zinc and Mystical Agriculture's ores now grow at every height, and an Immersive Engineering
  Excavator finds mineral veins in the void.

Islands you already have stay as they are. All details are below.

### Changed
The buildings are batches 2 to 17 of [BUILDINGLOOKPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/v0.232.0/BUILDINGLOOKPLAN.md).

- **The Witch Hut stands on stilts.** It is a crooked swamp hut with a steep patched roof, a porch you climb to by ladder,
  a mossy chimney and vines, where it used to be a small plank box on the ground. The witch and her cat spawn on the
  raised floor. Its seed's smallest island is one block wider (radius 6–7, was 5–7).
- **The Wither Arena looks like a fortress.** Corner towers with soul lanterns, buttresses, battlements, crying-obsidian
  veins and a gate with skulls now dress the outside. The room you fight in, the shelter and the loot are unchanged. Its
  island is a little larger to carry them (radius 11–12, was 9–11).
- **Village shops no longer look alike.** All twelve trades, in all ten village styles, get a timber-framed house with a
  porch, a roof in another material than the walls and goods that fit the trade, inside and out. Three roof shapes
  alternate along the street: a gable, a gable turned sideways and a hipped roof. They replace the flat lids and the
  stepped pyramids of planks. Each shop still has the same footprint, bed and work block.
- **The Poultry Coop is a hen house in a run.** A little house on legs with a ramp, shutters and nest boxes stands at the
  back of a fenced yard, instead of a plank box. The fence is higher where a bird could hop over it. The levelled ground
  is one block wider (pad 5, was 4).
- **The Bandit Camp and the Prospector's Camp have tents.** Striped wool A-frames you can walk into replace the bedrolls
  in the open. The bandits also get a fire with a spit, a proper flag, stacked spoils and a skull on a pole; the
  prospector a spoil heap, a track to the ore tub and an awning over the stores. Same loot and mobs, pad 6 (was 5).
- **The Desert Temple shows above the ground.** Two pylon stumps, broken walls and a paved way in stand round the hole
  that used to be the only sign of it, and the chamber has a painted band. Loot and trap are unchanged. The hole is now
  the exact middle of the island (it was one block off), and the pad is 6 (was 4).
- **The End City's base, wing and ship tower match the tiers above them.** They get the same pillars, end-stone-brick
  bands and tall windows, a hood over the front door, and a cornice and corner lights inside. Their treasure chests stand
  on a stepped plinth; they used to float one block above the floor.
- **The End ship looks like a ship.** It has a keel, sloped sides, a bow that narrows to the dragon head, a cabin and a
  mast with a full sail. The brewing stand and the elytra chest are in the cabin. Same loot.
- **The Dungeon has a cellar mouth.** An arch and a low mound of old masonry mark the way down, and the stair runs between
  walls, where it used to be a hole with loose cobbles round it.
- **Dungeon rooms show who lives there.** They are built of mixed old masonry, with a vault on corner piers and a paved
  floor under the spawner: bones for skeletons, webs for spiders, a slab bed and a cauldron for zombies. The room buried
  under the ancient, lush and rocky islands now has a sunken patch and an old marker above it, as a hint. Spawners and loot
  are unchanged.
- **The Nether Fortress keep and the Blaze Room are fortified.** They get battlements, corner turrets, buttresses, a red
  brick band and arched windows, and the spawner stands on a stepped plinth. The roof at the end of a bridge has posts; it
  used to float. Same spawners and loot. The levelled ground is wider (pad 7, was 5 and 4).
- **The Aquarium is a proper tank.** A prismarine frame with lit corners, steps up to a landing on the rim, and a rock arch,
  a coral reef, kelp and seagrass inside, where it used to be bare glass. Same animals, pad 7 (was 6).
- **The Graveyard has a crypt you can walk into.** Rows of graves, one of them dug open, a broken fence with a gate and a
  proper dead tree stand round it. Same loot and zombies, pad 6 (was 5).
- **Six Trial Chamber rooms get a look of their own:** graves for the zombies, a shooting range for the skeletons, a nest
  for the spiders, grates and louvres for the breeze, a treasury for the two vaults, and an altar in the end room.
  Spawners, vaults and the size of the rooms are unchanged.
- **The Overgrown Well is overgrown.** Half of its roof has come down over a taller curb, and azalea, vines and moss have
  taken the rest. Same loot and drowned.
- **The Cairn is a shrine in a ring of stones.** One stack of old stone draws in towards a lantern on top, with an offering
  at its foot, where it used to be a small platform with posts. Same loot.
- **The Cobblestone Dungeon has better masonry.** Every doorway gets a brick surround with a keystone, brick paths run
  through the floors, and the rooms get a cornice. Each room shows what it is: cages in the hub, bones, webs and torn-up
  floor in the three spawner rooms, a prisoner in the cells, dripstone in the flooded room, a barred strongroom for the
  vault. The stairs are stairs now, so you no longer jump down them. Same sizes, spawners and loot.
- **The Mineshaft looks worn.** Log frames with braces hold up the hub and the big room, floor boards have rotted away or
  are trodden under, rubble lies about and the last tunnel has caved in. The crossing is one block higher. The mesa version
  is the same in dark oak, with its gold.
- **The Collapsed Cabin is a log cabin.** Log walls on a stone foot, a dark roof with snow on it, a chimney on the outside,
  and a corner that has really come down. Same loot.
- **The Tool Shed has a proper roof.** Steep spruce that runs on over the woodpile, a stone foot, leaves on the roof and a
  chopping stump. Same loot; the levelled ground is one block wider (pad 5, was 4).
- **The Mine Head leads into a mine.** A rocky mound with a braced log frame and a real tunnel, four blocks deep to where the
  roof came down, where it used to be two posts and a slit. Same chest-minecart.
- **The Farmstead is a farm.** The fence runs all the way round, with a few gaps and an open gate. Wheat of all ages grows
  along a ditch with water, the scarecrow has a body, and a lean-to shelters the chest. Same loot.
- **The Hunter's Blind hides in the leaves.** A little hide with a steep roof on four thin legs, with branches over it and a
  slit to look out of, where it used to be a platform on thick logs. A cold camp lies below. Same loot.
- **The Igloo is rounder and has a way in.** Snow layers smooth its steps, you enter through a low tunnel, and inside are a
  bed, a rug and two ice windows. Same loot; the levelled ground is one block wider (pad 5, was 4).
- **The Pasture and the Wool Farm are farmyards.** Log posts and a lit gate for both. The pasture gets a shelter with hay and a
  trough, the wool farm a shearing shed with a loom, dyed cloth on a line and dye barrels. Same animals. The wool farm's
  second gate is on the east side now; the shed stands where it was.
- **The Impaled Boat is a ship.** A hull with sloped sides, a mast with a torn sail, and an ice spike that comes up through its
  side and leans over it. Same loot.
- **The Fishing Camp is at the water.** A little inlet with a jetty and a lamp, a drying rack with a net and a rowing boat with
  proper sides, where it used to be a plank boat on dry sand. Same loot.
- **The Cursed Obelisk is cursed.** Bands of crying obsidian, an altar with a skull and candles, and dead ground round it. The
  tip has snapped off and lies in pieces behind it. Same loot.
- **The Wizard's Hut wears a wizard's hat.** A wide brim, a purple band with a lit buckle and a bent tip with a lantern, over
  white walls in a timber frame with windows that glow. Same loot.
- **The Jungle Temple has a face.** A stone mask two tiers high, with the door in its mouth. The tiers slope, a small shrine
  stands on top, and leaves and vines are taking it back. Same loot.
- **The Woodland Mansion looks like a mansion.** Light panels between dark beams, a porch with a balcony, a chimney with a hearth
  on both floors and dormers in the roof. Upstairs has a bedroom and a study. The library, the prison and the storeroom each
  have a look of their own. The long hall used to have room for only two of its four wings; now all four fit. Same loot in
  every room.
- **The Citadel is a castle.** Towers on the corners of its rampart, a gatehouse with a raised portcullis, battlements and
  turrets on the keep, and a steep slate spire. Long tables in the hall, and a throne on a dais upstairs. Same loot and keeper.
- **The Ruined Portal leaks.** Scorched ground, a broken paved floor and what is left of a stone arch with a chain, on the
  Nether side in blackstone. The frame has not changed, so you can still repair it. Same loot.
- **The Piglin Trading Post is a market.** A crimson roof with a lit lantern storey stands on basalt posts against an old
  bastion wall, with counters full of goods from the Nether round the gold pillar, where it used to be a low open hall. Same
  loot and piglins.
- **The Bastion is a ruin of something large.** Broken walls up to eight blocks high with basalt corners and buttresses. The
  treasure ruin has what is left of a gallery with chains, the bridge a ramp, an arch over the lava and a gate tower, and the
  housing half an upper floor with a stair up to it. The remnant's corners weep, and the courtyard has a brazier. Same loot,
  spawners and gold.
- **Every village has a real forge.** An open smithy at the street, with a fire, a furnace and an anvil under a lean-to roof,
  and the smith's house with a tall chimney behind it, in all ten village styles. It is as wide as the shops now (7 by 9
  blocks, was 5 by 7).
- **The Great Hall is a hall.** A timber frame with tall windows, a porch with banners in the village's colour, a steep roof
  you can see into from the floor, and a lit lantern tower on the ridge. Inside are tables, benches and the bell. It is 7
  blocks wide (was 5).
- **The homes in the Biomes We've Gone villages have a shape of their own.** The cottage and the long house get a chimney with
  a hearth, the porch house a deep porch with a bench and a lamp, and the tower a pitched cap, shutters and a room upstairs
  under a bell. All six villages give them the roof of their shops. They stand in the middle of their lot now, in line with
  the street, where they used to stand in its corner. They have as many beds as before. The tower is 14 blocks high (was 10),
  so these six villages ask for 14 blocks of free height when you throw the seed.
- **Salem's bands are white.** Calcite replaces the yellow oak planks round its shops, forge, homes and shrine hall.
- **Villages have a real square.** Mixed paving, a lamp post with four lanterns on a step, benches in the corners and
  flowers, in all ten village styles. The gardens have a hedge, an arch and a bench, a street ends in a seat under a lamp,
  and the hamlet's green is three blocks longer, with a trough. The anvil of the Village Center stands beside the lamp post.
- **The Fossil Dig is a dig.** A skull with dark eyes and pairs of ribs stand up out of a pit two blocks deep, with the finds
  to brush in its floor and the chest under an awning on the edge. It is in red sand on badlands islands. The skeleton has
  85 bone blocks (was 15). Same loot and husk. It has more level ground round it (pad 6, was 5).
- **The Broken Windmill is a tower mill.** A tapering stone tower under a wooden cap, with four arms that carry Create's own
  sails: one arm lies in the grass and a corner of the tower has fallen in. A ladder leads to the millstone and the chest
  upstairs. It has 8 sails and 3 sail frames where it had 6 wool. Same loot and zombie, and more level ground round it (pad 5,
  was 4).
- **The Derelict Watermill is a mill house with a wheel that turns.** Stone walls, timber gables and a steep roof with a fallen
  corner, and Create's large water wheel at the front. The race has one spring at the sluice, so the water runs under the
  wheel and turns it, and the wheel drives the press inside. It used to be a slab of planks with a small wheel in still
  water. The chest stands free now. Same loot and drowned.
- **The Ancient City is a ruined square.** Broken walls on the corners, a house with a piece of its roof, an arch and lantern
  posts stand round a stepped dais, with a tall broken frame behind the soul fire. Sculk creeps in from two sides and the rim has
  crumbled. Same three chests and catalyst. Two shriekers can still wake the Warden.
- **The Frozen Warren is lived in.** Bent ice fangs close over the way in like jaws. In the cave are snow banks, icicles, nests,
  bones and prey wrapped in silk, and the chest stands between two tusks of ice. The ladder reaches the surface.
- **The Return Portal has spires.** Four obsidian spires of different height, one of them fallen, stand on a platform with steps on
  all four sides, and the portal's ring has crying-obsidian corners.
- **The Dragon Monument is an eight-sided dais.** Three rings of steps, a purpur inlay, a flared pedestal and purple banners on
  the four obelisks. The egg's seat is still empty.
- **The Gutted AE2 Lab is a round lab under a glass dome.** Dark ribs, certus pillars and an antenna, with one corner caved in.
  In the back stands an empty cradle where the controller was, and quartz grows on the rubble. It still holds no controller,
  press or sky stone. It has 5 fluix blocks (was 3) and more certus quartz. Same loot and zombie.
- **The Trail Ruins show above the ground.** One corner of a painted house and its gate still stand, and a trench lies open down
  to the gravel, with a step out. Same six common finds and the rare one, some of them under a heap.
- **The Ocean Monument is a stepped temple.** Arches and gables stand round the basin, the roofs step up to a crown with a great
  lamp, four falls of water drop into the basin, and one corner has fallen. The gold lies behind a gate under water with
  a chest on each side, and steps lead down from the rim. The grand one on the Huge Aquatic island is the same with one tier
  more. Same basin, gold, sponges, chests and guardians, and more prismarine. The small one has 42 sea lanterns (was 38), the
  grand one 78 (was 84).
- **The Dilapidated IE Factory has a sawtooth roof and a chimney.** Brick between concrete pillars, copper roofs with green
  glass, and a mast behind the hall. The conveyor belt inside still runs under a press to the crates. It has three HV
  connectors (was 1), a blast furnace, a radiator and an engineering block. Same loot and zombies.
- **The Abandoned Train Shed is an engine shed.** Brick piers and oak posts carry a slate roof that has come down over the
  engine. The half-built engine has wheels, a copper boiler, a firebox and a cab you can climb into, and the track runs on to
  a buffer stop. Same loot, scrap and spider.
- **You can work the Rusted Drill Rig.** Turn the hand crank and the drill cuts out the coal ore under it. The derrick is now a
  tall timber one on stone feet, with scaffolding and a board to climb to and a burst tank that leaked its oil. Same loot and
  husk.
- **The Fallen Powerline stands on concrete feet.** Lattice legs under a taller mast with two pairs of arms, the insulators
  hanging under them with the loose ends of the lines, and razor wire against climbers. One arm lies in the grass. Same loot
  and creeper.
- **The Catacombs have bones, candles and soul fire.** Skulls look out of niches along the upper halls, the Dead King has a
  throne of bone between two soul fires, and above ground bone ribs arch over a ruin that the moss is taking back. The rooms,
  the way down, the loot and the mobs are the same, and the two spawners still stand in the dark. His throne no longer faces
  the wall, and the lanterns and candles no longer float.
- **The Evoker Cell looks like the Woodland Mansion's little sister.** Birch panels in a dark oak frame, a steep roof, a porch
  with the illagers' banners and a smoking chimney. Inside is a study up to the rafters with a barred corner. It has eight
  bookshelves (was 2) and a cartography table. Same chest and evoker.
- **The Pillager Outpost has a proper lookout and camp.** A gallery with a railing runs round the top, the gap under the roof
  is closed, and the illagers' banner hangs on every side. In the camp are two tents you can walk into, a signal fire and a
  shooting range. Same golem, spawner and loot; the upstairs chest now stands in a corner, clear of the spawner.
- **The Overgrown Cook's Homestead has a brook.** It springs up under the rice, runs round the corner and goes under the
  doorstep, past vegetable beds and a scarecrow. The cottage has a dark, mossy roof with one corner fallen in, a chimney with a
  skillet on its hearth, and a door with a path to it. The rice used to be a loose spring in the middle of the vegetables.
  Same loot.
- **Horses and spiders no longer start with their head in a wall.** A mob wider than a block now gets a spot where its head is
  free, if there is one within two blocks. Horses in the Stable used to start stuck in the wall and lose health until they got
  out. So did the spider of the Tool Shed; the shed is too narrow for it, so it now waits on the ridge.
- **Gametest `mobsNeverStartInsideABlock`, on both nodes:** puts the mobs of every rebuilt building where the game would, and
  fails if one starts with its head in a block.

### Added
- **Gametest `rebuiltBuildingsHoldTogether` covers more:** each building above, and all 120 village shops and ten forges with one
  bed and exactly one villager work block each, the 24 village homes with their beds and no work block, and every village's
  square, green, garden and street end with neither.
- **Gametests `chickensStayInTheCoop`, `aquariumKeepsItsAnimals` and `buildingsLeaveRoomForTheirMobs`, on both nodes.** The
  first walks the coop the way a chicken can and fails if one could get over the fence; the second keeps the aquarium's rim
  out of a turtle's reach; the third keeps the spawn cells of the coop, both camps, the aquarium and the graveyard clear.
- **Gametest `animalsStayInTheirPens`, on both nodes:** walks the Pasture and the Wool Farm as their smallest animal can, and
  fails if it could climb over the fence.
- **Gametests `rebuiltBuildingsCanBeWalkedInto` and `endCityAlwaysHasItsShip`, on both nodes.** The first walks into the
  Dungeon's lair, the End City and its ship, the fortress keep, the blaze room, the aquarium, the graveyard, and the rooms
  of the Cobblestone Dungeon and the Mineshaft up to their chests, the cabin, the shed, the mine, the
  farmstead, the igloo, the impaled boat, the fishing camp, the wizard's hut, the jungle temple, the
  ruined portal, the citadel, the mansion, the trading post, the bastion, the forge, the
  great hall, the village homes, the square, the garden, the fossil dig, both mills, the ancient city, the frozen
  warren, the return portal, the dragon monument, the AE2 lab, the IE factory, the trail ruins, both ocean monuments, the train
  shed, the drill rig, the powerline, the catacombs down to the king, the evoker cell, the outpost with its tents and the
  cook's homestead. The
  second grows twelve End Cities and wants exactly one ship each.
  `netherFortressAssemblesABoundedBridge` now checks twelve layouts and wants a bridge in each.
- **Gametests `monumentWaterStaysInTheBasin`, `guardiansStartInOpenWater` and `trailRuinsKeepTheirFinds`, on both nodes.** The
  first lets the water of both ocean monuments flow and fails if it leaves its place; the second puts the guardians where the
  game would and wants room for them there; the third counts the seven finds. `factoryBeltRuns` (1.21.1, with Immersive
  Engineering) wants the belt to carry something into the crate.
- **Gametest `structureFilesMatchTheirCode` (1.21.1).** Makes all structure files again in a temporary folder and compares them
  with the committed ones. It found one that differed: the code of the Poultry Coop would have drawn its fence in the wrong
  place at the next rewrite. The file, and so the building, was right.
- **Gametests `namesOfOtherModsInDataExist` and `blocksOfOtherModsInStructuresExist` (1.21.1, with other mods).** A block, item
  or tag of another mod that our data or buildings name must exist in the version of that mod in the modpack.
- **Gametests `cryptSpawnersStayInTheDark` and `cryptSkullsLookIntoTheRoom`, on both nodes.** The first measures the light
  wherever the Catacombs' two spawners may put a zombie and wants none; the second fails if a skull looks at a wall.
  `drillRigDrillsWhenCranked` (1.21.1, with Create) turns the rig's crank until the coal under the drill is gone.
- **Gametests `outpostSpawnerHasADarkRoom` and `illagerBannersShowTheirPatterns`, on both nodes.** The first wants light 8 or
  less wherever the outpost's spawner may put a pillager; the second wants eight patterns and the name on every illager banner.
  `homesteadBrookRunsFromTheRice` (1.21.1, with Farmer's Delight) lets the brook flow and fails if it leaves its bed.
- **Gametest `dungeonStairsNeedNoJump`, on both nodes:** walks up the Cobblestone Dungeon's stairs in half-block steps and
  fails if you would bump your head. `sprawlingDungeonAssembles` and `abandonedMineshaftAssembles` now count only what lies
  beyond the hub.
- **Optional `height` on a mob entry** (theme `animals` and a rare structure's `mobs`), default 0: spawns the mob that many
  blocks above the pad, for a building whose floor is raised. Gametest `witchSpawnsOnTheHutFloor` keeps the hut and the
  five themes that grow it in step.

### Fixed
- **New pages of the illustrated guide open right away with Modonomicon.** They waited until you rejoined the world or earned one of
  Minecraft's own advancements. NeoForge only tells other mods about advancements that have a display, and our unlocks have none.
  Skyseed now passes them on itself. New gametest: `every_guide_page_loads_and_unlocks`.
- **The guide names the right ingredients.** "Where to Begin" said that dirt and planks make a Forest seed: they make a Wild seed, and
  a Forest seed takes dirt and logs. The Large Nether seeds are made from the normal Nether seed, not from a Large Overworld seed,
  and the Large Meteorite seed takes smooth sky stone.
- **The guide tells how to get to the End City's biomes.** The End City Skyseed has a new page: the gateway opens each time the dragon
  dies, it hangs over the void about 96 blocks from the middle, and you go in with an ender pearl. In about 4 of 10 worlds the first
  gateway leads to the barrens or the small islands, where the seed won't grow, so the page also says what to do then.
- **One broken island no longer crashes the server.** An error while an island grew, such as another mod's block or feature
  throwing, stopped the server, and again at every restart, because the unfinished island is saved. The part that fails is
  now skipped and logged, and the rest of the island grows. The same goes for a seed that runs into an error while it picks
  its spot: it is given back. Three new gametests, `anErrorWhileGrowingStaysWithItsIsland`,
  `aBrokenStructureLeavesTheRestOfTheIsland` and `aSeedThatCannotPlanIsGivenBack`, cover this.
- **Growing an island no longer cancels a `/forceload`.** An island keeps its chunks loaded while it grows and released all of
  them afterwards, also the ones an admin had force-loaded. It now releases only its own. Gametest
  `growingLeavesOtherForcedChunksAlone` covers this.
- **Villages no longer overwrite what stands beside them.** A seed only looked for room for its island, not for the shops and
  lanes around it, which reach up to 64 blocks from its centre. It now makes room for everything it will build, moves up to 80 blocks
  aside for a village (was 48), and comes back with a message if there is no room. The passes that finish a village stay
  within its own lots and lanes, so they no longer put villagers at your beds, dirt under your floors or snow on your roofs.
  A second seed can't take the place of an island that is still growing either.
- **An island grows around what it touches.** Up to eight blocks of its ground may overlap something, so that islands can sit
  side by side, but it replaced those eight. They stay now. An island without room for a single tree no longer cuts a shaft of
  24 blocks high through whatever hangs over it either.
- **A portal's twin no longer grows through a build in the other dimension.** It goes higher or lower on the same column, where
  the game still links the two. If the whole column is taken no twin grows, the thrower is told, and the game makes its own
  portal there when you go through.
- **Seeds respect land you may not build on:** spawn protection, the world border, and any claim mod that cancels NeoForge's
  event for placing a block. The land of a portal's twin is only checked for spawn protection and the border. Players in
  adventure mode and spectators can't throw seeds.
- **Snow stays on stair roofs.** Each new layer of snow made the one beside it check whether it may lie there, and on most
  stairs it may not. Low slabs, such as the deck of a bridge, get none any more: it hung half a block above them.
- **Suspicious gravel in the Trial Chamber holds something.** Its loot table, `minecraft:archaeology/trial_chambers`, didn't
  exist. It does now, so gravel on islands you already have works too: a pottery sherd, an emerald, a wind charge, copper,
  honeycomb or a trial key.
- **Turning raids or patrols back on lasts.** They are switched off when a world is made, and were again at every server start.
- **Mushrooms no longer pop off new Forest, Aquatic and Witch Hut islands.** In daylight they only stay on podzol or mycelium, so
  that is what they get under them.
- **Every villager has a bed.** A villager on a new island now owns the bed it appears at, instead of having to find one.
- **Tall mobs get a spot where they fit.** The boss of the Pyromancer Tower (Iron's Spells) is 2.1 blocks tall and appeared under
  a ceiling of two, walked into the wall from there and broke its way out. A mob taller than two blocks now needs that extra
  height, and goes up to six blocks aside for it.
- **The chest in the Mineshaft's big room opens.** A log lay on top of it. It stands against the wall now.
- **Biomes We've Gone villages get their shops.** The lots along their straight streets drew from an empty
  list, so a village never had a shop or a trader there. All six village styles have them now.
  Gametest `straightStreetsHaveLots` covers this.
- **Island trees no longer grow through buildings.** A tree planned where a building comes, or right against it, now stands
  on the nearest free ground of the same kind. Leaves that reach in from a tree next door are cut away under the roof, and
  grass no longer pops off a building's floor as an item. Gametest `treesKeepClearOfBuildings` covers this.
- **You can walk up to a building on a domed island.** The levelled ground under a building ended in a ledge, three to five
  blocks high under the Citadel. The ground now slopes down from it, one block down for every block out. Gametest
  `theGroundSlopesDownFromABuilding` covers this.
- **The Nether Fortress keep can be entered from its island.** Its only gates opened onto bridges high above the ground, and
  some of those end in the void. It has a second gate now, with steps up from the ground.
- **The Graveyard's gate and the Mine Head's mouth no longer open onto the island's rim** (pad 7; was 6 and 5).
- **No monsters in closed lofts.** The closed lofts of the village shops and the Witch Hut and the closed top of the
  Citadel's spire were dark, so monsters could spawn there; each has a lantern now. The hollow in the Jungle Temple's
  second tier is filled in. Gametest `closedRoomsAreLit` checks every rebuilt building.
- **The Jungle Temple's trap guards the chests.** You could open both chests from in front of the string, or walk round its ends. The
  string now lies right behind the door, and the chests stand behind a wall with one low gate. Gametest
  `the_jungle_temple_guards_its_chests` covers this.
- **You can walk up the Woodland Mansion's stairs.** The step onto the upper floor was a whole block high, in all three layouts.
  Gametest `the_mansion_stairs_need_no_jump` covers this.
- **The way to the Pillager Outpost's ladder is free.** The chest on the ground floor stood in it, and is now to the right of the door.
  Gametest `the_way_to_the_outpost_ladder_is_free` covers this.
- **You can get past the Mineshaft's spider spawner.** It stood in the middle of the tunnel, between posts that left only the middle
  open, so it closed off everything behind it. It now stands beside the track, still in its nest of cobwebs, in both Mineshafts.
- **No hides that float.** The one on the Fishing Camp's drying rack touched nothing, and neither did the one under the Hunter's
  Blind. Both racks have a plank on top now, and the hides hang from it.
- **The Woodland Mansion stands on stone.** A strip of pale birch floor showed round the foot of its walls.
- **Sugar cane no longer pops off a new island's shore.** The banks are planted together with the pond, and later steps
  could take a cane's soil or water away: the crater of a wild meteor, the levelled ground of a structure, the roots of a
  mangrove. A crater now takes the plants that stood on it, and cane that lost its footing is left out of the island.
  Nothing else about an island changes, and the golden master is unchanged. Three new gametests cover the three cases; the
  meteor also made `bankSugarCaneStandsInWater` fail in about 1 run in 100.
- **Create's zinc grows at every height.** Rocky islands above height 70 or in a snowy biome never had any, and Ancient islands
  only between 20 and 96. Mystical Agriculture's inferium and prosperity had the same gap on Ancient islands. A height or
  biome band replaces a theme's whole ore list, so an override has to repeat its ores in each. Gametest
  `oresOfOtherModsGrowAtEveryHeight` now checks this for every mod.
- **An Immersive Engineering Excavator finds something to dig.** Its mineral veins are noted down in the step of world
  generation that our empty world skips, so there were none in the overworld and the Nether. That one step runs now: features
  in the tag `skyseed:data_only` still run, and may place no blocks. Only new chunks get veins, unless Immersive
  Engineering's setting `retrogen_excavator_veins` is on. Gametest `theVoidHasVeinsForAnExcavator` covers this.
- **No water runs off the Ocean Monument's island any more.** It planted seagrass on dry sand, and seagrass always holds water.
- **Plants only go where they can stay.** A cactus against a building's raised ground, or roots on the sand beside a lava pool,
  popped off right away and lay there as an item. They are left out now. The same goes for a plant that loses its place to a
  building. A cactus gets red sand under it on bare terracotta, soul fire gets soul soil, and the twisting vines of a warped tree
  stand on the ground instead of floating under its cap. Gametests `plants_can_stay_where_they_grow` and
  `a_building_leaves_no_loose_plants` cover this, on both nodes.
- **Dripstone no longer comes loose in the caves of huge islands.** Some of it hung from other dripstone, from glow lichen, or
  from rock that a sinkhole or ravine had taken away, and some was drawn through the floor.

The world fixes above (villages up to tall mobs) come with eleven gametests in `gametest_common/WorldRules.java`, written once and
run on both Minecraft versions. _To understand them, start by reading `worldgen/Footprint.java` (where an island builds),
`worldgen/IslandClearance.java` (whether it may) and `entity/IslandSeedEntity.findClearSpot`._ Two things to know when changing
a village: a filler may not be larger than the shops it replaces, because room is checked before that swap, and a finishing pass
must stay within the `Footprint` it is given.

## [0.231.0] - 2026-12-28

Code-review + documentation pass. Four worldgen/structure correctness fixes (surfaced by an adversarial review of the
whole codebase, then re-verified), a set of behaviour-neutral cleanups, and a documentation sweep. The meteor / pond /
Dragon-Monument / War-Barrow / Cairn fixes **change generated output**; the committed `.nbt` of those three structures
have been regenerated to match. The golden master covers only the `gametest/*` themes, so it is unaffected. The
`theme_override` debug-index fix, the code cleanups, and all the documentation changes leave generation byte-identical.

A follow-up pass then checked which way the **stairs, dragon heads, furnaces, chests and chiseled bookshelves** of the
shipped structures face (see *Fixed*). Three buildings are rebuilt as well, the first batch of
[BUILDINGLOOKPLAN.md](BUILDINGLOOKPLAN.md) (see *Changed*). Only newly grown islands change.

### Fixed
- **Meteor crater no longer leaves an uncarved mound without AE2.** `MeteorPlacer` preserved the sky-stone-globe region
  while carving the bowl, on the assumption step 2 would backfill it with sky stone — but the globe is only placed when
  AE2 is installed. Without AE2 those cells were neither carved nor filled, so the crater kept a pillar/mound of
  original terrain at its centre (contradicting the "plain vanilla impact crater" the class promises, and reachable by
  default via `wildMeteorChance`). The carve is now gated on a `placesGlobe` flag. **With AE2 present the output is
  byte-identical** to before — only the AE2-absent crater changes.
- **Two-tall pond plants no longer place a lone half in a shallow column.** In a sloped pond's depth-1 rim column
  (`floorY == waterY`) `PondCarver` placed only the LOWER half of `tall_seagrass` — an invalid `DoublePlantBlock` state
  that pops on the next block update, leaving nothing. Both halves are now placed only where there is room; otherwise
  the column falls back to short `seagrass`. (`wild_rice` is surface-anchored and was already safe.)
- **The Dragon Monument's four dragon heads face the egg.** `DragonTrophyTemplates` had wrong `ROTATION_16` corner
  values, so the released heads looked sideways past the central egg pedestal. (A head's rotation runs clockwise from
  north — half a turn off a standing sign's.) The End City ship's **dragon-head bowsprit** had the same mix-up and looked
  back at its own mast; it now looks out off the bow.
- **Three roofs were built with every stair backwards.** The Evoker Cell, the Wizard's Hut and the Wizard's Tower faced
  their hip-roof stairs at the rim, so each course read as a raised lip instead of a slope. The first two now climb
  toward the centre with proper corner stairs, through one shared `StructureParts.hipRoofStair`; the tower has a whole
  new roof (see *Changed*).
- **The Trade Post great hall's benches face the aisle**, not the wall (all four biome styles).
- **Furnaces show their front to the room.** The village forge (all ten styles), the Trade Post armourer's shop (all four
  styles) and the igloo had theirs turned to the wall.
- **Eleven loot chests show their front too**, instead of pressing it into a wall, pillar or barrel: the bastion bridge
  and treasure room, the cursed obelisk, the dungeon's treasure vault (three), the farmstead plot, the fishing camp, the
  fossil dig, the impaled boat and the overgrown well.
- **The trial chambers' ceiling trim sits against the wall.** In nine rooms every trim stair was back to front, leaving a
  gap behind it; the corners now join up as well.
- **The Citadel library's chiseled bookshelves face the room.** All of them faced north, so most showed a blank side.
- **A second `theme_override` adding `rare_structures` gets the right debug seed.** `ThemeScanner` offset an override's
  forced-rare index by only the base theme's rare count, so a second override on the same theme mis-targeted an earlier
  override's structure. It now threads a per-theme running offset. Creative debug-tab only; no shipped data triggered
  it, so generation is unchanged.

### Added
- **Gametests for the above, on both nodes.** `roofStairsClimbTowardTheRidge` checks the roof stairs of every shipped
  template and `blockFrontsFaceOpenSpace` its furnaces, chests and chiseled bookshelves;
  `trialChamberTrimBacksOntoTheWall` covers the ceiling trim, `skyseedRecipesSyncToClients` sends every Skyseed recipe
  through the network codec, and the Dragon Monument test now requires each head to face the pedestal.
- **Gametest `rebuiltBuildingsHoldTogether`, on both nodes.** It places every rebuilt piece in a world and requires each
  block to be able to stay where it is, and each chest to have its front and the block above it clear.

### Changed
- **The Stable is a timber-framed barn** instead of a flat-roofed plank box: overhanging spruce gable, cobblestone foot,
  two double-gated bays, and a hay loft you can climb to. Its loot chest now faces the room instead of the wall.
- **The Abandoned Cottage looks abandoned.** Its gable roof has fallen in over one corner, with the bare ridge pole, the
  rubble, a dead hearth and a broken chimney still there, where it used to be a plank cube with holes in a flat lid.
- **The Wizard's Tower wears a witch's hat:** a tall, bent dark-oak roof on a stone cornice, with buttresses, a hood over
  the door and a balcony that is attached to the wall.
- **Code-review cleanups (behaviour-neutral).** `GenerationJob` resolves the jigsaw filler pool only in the branch that
  uses it and no longer filters the centerpiece `Optional` twice; `WoodlandMansionTemplates.window()` drops an unused
  parameter. Two cosmetic structure-template coordinate nudges: a `WarBarrow` gravestone that sat inside a tent's
  footprint (leaving an orphan dirt mound) is moved one cell clear, and a `Cairn` cobweb that overwrote a broken
  column's top is moved into the gap between the pillars.
- **Documentation pass.** Corrected stale/incorrect javadoc and comments where they no longer matched the code
  (`GuideRecipe`'s guide backend, `IslandGrowth`'s crash-resume rationale, and doc slips in
  `GenerationJob`/`TotemShrineEvents`/`IslandGenerator` and several structure-template banner ranges); completed the
  README theme-codec reference with fields present in the codecs but previously undocumented (`meteor`,
  `rare_structure_chance`, `Palette.snow`, `Variant` overrides + `snow`, `GroundEntry.grow`, five `Pond` fields, three
  `BiomeOverride` fields, two `Shape` fields); and repointed the ~30 dangling `see <retired-plan>.md` references at the
  surviving index [PLANOFPLANS.md](PLANOFPLANS.md) (the retired-plan *provenance* tags — `(SKYNETHERPLAN)`,
  `(METEORPLAN, AE2PLAN #18e)`, … — are left as historical citations). Comment/doc only.

## [0.230.0] - 2026-07-07

Pre-modpack-release polish from the throw-test pass ([SIGNOFFPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/SIGNOFFPLAN.md)): the crude-oil and Quark-shale
tunes, and removal of the portal-twin diagnostic probes. First-party compat data only — inert without the mods, so the
golden master is unchanged and both nodes stay green.

### Changed
- **Crude oil is findable at any mining depth (→ SIGNOFFPLAN T1).** Immersive Petroleum's `crudeoil_fluid_block` was a
  single 0.15-chance vein confined to the `max_y:8` deepslate band, so it read as "not found" — ~4× rarer than the
  rarest metal and only near bedrock. It now sits in **every** band of the IE Rocky islands as a `deep_core` pocket at
  chance 0.40 (count 1-2, vein 3-5), and **richest** in the deepslate band at 0.55 — still lore-appropriate "near
  bedrock" but no longer a low-throw-only lottery. `immersiveengineering_rocky[_large]/immersiveengineering_huge_rocky.json`.
- **Quark shale reads in the deepslate core (→ SIGNOFFPLAN B2b).** Shale generated but is near-black inside `ancient`'s
  dark deepslate body, so it was easy to miss. Bumped to chance 0.80 + vein_size 6-10 (was 0.70 + 4-8) — chunkier, more
  reliable veins — across all three ancient tiers. Vein **count** stays at base density (OrePlanner scales it to the core
  volume at runtime, so pre-inflating would over-fill the large/huge cores). `quark_ancient[_large]/quark_huge_ancient.json`.

### Removed
- **The two B4 portal-twin diagnostic probes** (the `TwinPlacer`/`Jigsaw` `LOGGER.info` lines). The residual sub-block
  portal-twin drift is a vanilla portal-linking limitation — the frames still link within vanilla's search radius even
  when the 8:1 opening is block-exact — and is **accepted as-is** (→ SIGNOFFPLAN B4); the probes have served their purpose.

## [0.229.0] - 2026-07-06

First in-game throw-test pass against the sign-off queue (tracked in [SIGNOFFPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/SIGNOFFPLAN.md)) turned up a cluster
of worldgen bugs — several long-latent, one a regression. Fixes below; both nodes green (1.21.1 **219** gametests, 26.1.2
**221**), golden master byte-identical.

### Added
- **`grow` ground-cover field** — a `ground` plant entry may now carry `grow: {min,max}`; a placed `BonemealableBlock`
  is bonemealed a rolled number of steps by `GenerationJob.growCrops` once the island has landed, so a crop appears at a
  VARIED growth stage rather than an age-0 stub. First user: the Nether powdery cane
  (see Fixed). Inert for any non-bonemealable / absent block.

### Changed
- **`theme_override` band merge is now superset-tolerant (`canAbsorb`, was `sameSelectorAs`).** A patch band merges into a
  base band when their `min_y`/`max_y`/`dimension` match **and the base band's biomes are a superset of the patch's** — no
  longer only on exact equality. So any override (ours or a third party's) can list the ordinary vanilla biomes for a band
  and still merge, even though our base band folds in a mod-specific biome (e.g. `biomeswevegone:howling_peaks` in the
  snowy Rocky band). Backward-compatible; new guard gametest `rockySnowyBandsMergeModOresAndDeepslateWins` in both suites.
- **Throw a seed deep, get a deepslate island — regardless of surface biome (→ SIGNOFFPLAN Part 2).** The `max_y:8`
  deepslate band now precedes the snowy biome band in `rocky` / `rocky_large` / `huge_rocky`, so a low germination (y≤8)
  grows a deepslate island even over a frozen biome (previously the biome band won at all heights).

### Fixed
- **Snowy/frozen Rocky islands generated with ONLY the mod ores — no iron/coal/redstone/… — and never went deepslate
  (→ SIGNOFFPLAN B3).** The Quark/IE/AE2 snowy-band overrides listed only the vanilla snowy biomes, but the base snowy
  band also carries `biomeswevegone:howling_peaks`; under the old exact-match merge those overrides prepended a shadow
  band whose ore list *replaced* the base ores — so every snowy/frozen Rocky/large/huge island grew with only the mod
  ores (nothing, without the mods) and lost its snow cap. The superset merge (above) fixes it: the overrides merge, so
  the band keeps its base ores AND gains the mod ores.
- **Nether islands showed bare overworld dirt/grass pads, and the powdery cane never appeared (→ SIGNOFFPLAN B1a/B1b).**
  Two bugs: (1) `forceOneTree`'s last-resort planting pad stamped hardcoded overworld dirt+grass onto *any* island —
  wrong on Nether/End, and a modded plant that needs its native soil could never grow on it; it now paves with the
  island's own surface block. (2) My Nether's Delight's `patch_powdery_cane` configured feature won't place through
  Skyseed's direct call (a regression from switching it off the raw block, never grow-tested) — it's now planted as its
  `BonemealableBlock` via a `ground` crop with a `grow` boost, so canes come up at varied heights on soul sand / crimson
  nylium.
- **Ruined-Portal twins linked several blocks off-target (→ SIGNOFFPLAN B4).** When the cross-dimension linked
  coordinate was occupied, `TwinPlacer` nudged the twin island *horizontally* to a clear spot — desyncing the pair (a
  +6 X nudge → traversal emerged 6 blocks off the frame). Twins now nudge **vertically only**, so the portal opening
  always lands on the exact 8:1 XZ column; vanilla's portal search spans the Y column, so a small Y lift still links.

## [0.228.0] - 2026-07-05

### Added
- **Prairie House — BWG's prairie farmhouse, resurrected as a hamlet variant (→ [STRUCTURELONGTAILPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/d97b70c16b22c1d8ae8e3b160f9a4e2369ecf28f/STRUCTURELONGTAILPLAN.md) Phase D, #49).**
  Throw the **Hamlet seed over a BWG `prairie`** biome and it grows one of BWG's own prairie farmhouses — the intact
  **prairie house** or its **abandoned** ruin variant, 50/50 — in place of a hamlet. A shape override enlarges the small
  hamlet island to host the 15×16 building. Delivered as a second biome-keyed `theme_override` on the hamlet seed
  (alongside the shipped BWG-village bands), so it's **inert without BWG** (the `prairie` biome can't exist → the vanilla
  hamlet grows byte-identical). A golden-master gametest asserts the band resolves, both nodes green (1.21.1 218, 26.1.2 220).
  *(The rugged-fossil BWG structure is deliberately left recorded, not built: it uses terrain-matching placement that
  doesn't fit a flat island pad, it's minor scenery, and Skyseed already ships an authored `fossil_dig` island for that
  niche — see the plan.)*

## [0.227.0] - 2026-07-05

### Added
- **Three new Trial Chamber pieces — the warren winds wider (→ [STRUCTURELONGTAILPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/d97b70c16b22c1d8ae8e3b160f9a4e2369ecf28f/STRUCTURELONGTAILPLAN.md) Phase C, #33).**
  The corridor-warren jigsaw gains: a **4-way crossing** (passages now *cross*, so the warren can loop into a grid
  instead of only branching into a tree — with a chiseled-copper cross inlaid in its floor); an **alcove corridor** (a
  straight passage that also drops a trial chamber off a framed side alcove, so rooms can open off a hall, not only off
  a junction — its L-shaped bump-out breaks the straight-box silhouette); and a grand **multi-cell vaulted chamber**
  (a 9×9 climactic room — four corner spawner/vault cells around a raised central ominous-vault sanctum, capped by a
  stepped groin vault rising from a y6 eave to a y8 apex, so the ceiling reads as a vault, not a flat lid). All three
  reuse the shipped framed-panel mosaic texturer + corner posts + copper-bulb lighting, and are woven into the halls /
  rooms pools by weight. New assembly gametests stamp each piece + assert its jigsaw wiring and mosaic, both nodes green
  (1.21.1 217, 26.1.2 219). In-game feel/fit folds into the standing #61 trial tune.

## [0.226.0] - 2026-07-05

### Added
- **Aspen Manor + Bog Trial — BWG's two special structures, resurrected as biome variants of existing seeds (→ [STRUCTURELONGTAILPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/d97b70c16b22c1d8ae8e3b160f9a4e2369ecf28f/STRUCTURELONGTAILPLAN.md), #26/#27).**
  Throw the **Woodland-Mansion seed over a BWG `aspen_boreal`** biome and it grows BWG's own **Aspen Manor** (both of the
  mod's two manor designs, 50/50) in place of the vanilla dark-oak mansion — keeping the mansion seed's evoker → Totem-of-
  Undying garrison and swapping the decoration to BWG aspen trees. Throw the **Trial-Chamber seed over a BWG `pale_bog`**
  and it grows BWG's own **Bog Trial** (seated one block lower after an in-game tune) in place of the Skyseed deep warren.
  Both ship as a biome-keyed `theme_override` (the same mechanism as the BWG villages), so they're **inert without BWG** —
  the host biome can't exist, the override never matches, and the vanilla mansion/trial grows byte-identical. The vehicle
  was picked by a throw-test spike first (three temporary `debug_*` seeds that assembled BWG's own pools on a huge island);
  the spike confirmed the mod's own buildings fit as-is, so no bespoke set was authored. New golden-master gametests assert
  both override bands resolve onto their base seed (both nodes green). *(Wrapping both manor designs costs only a cosmetic
  berry-bush processor; the bog trial keeps its full aging processor.)*

### Fixed
- **IE HV connectors were rendering upside-down on their posts** (Structure Variety — the Dilapidated Factory's wire-post,
  the Fallen Powerline's insulators, and the FE→ME Substation's mast). Immersive Engineering's `connector_hv` `facing` is the
  *mount* direction (the block face it attaches to), not the dish direction — so a connector sitting on top of a post needs
  `facing=down` (mounted on the block below, dish up); the previous `facing=up` applied an x:180 flip, hanging it upside-down.
  Corrected all five connector placements (`IeRuinsTemplates`, `MultiModRuinsTemplates`) and regenerated `factory.nbt`,
  `pylon.nbt`, `substation.nbt`. Both nodes green.

## [0.225.0] - 2026-07-05

### Fixed
- **Ruined-Portal twins now line up across the divide (→ [PORTALTWINPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/d97b70c16b22c1d8ae8e3b160f9a4e2369ecf28f/Modpack-growyourownworld/PORTALTWINPLAN.md), option B).**
  A Ruined-Portal island grows a linked twin at the vanilla 8:1 coordinate in the paired dimension, but the two frames got
  **independent, position-seeded rotations** — so repairing + lighting one side dropped you *beside* the twin facing the
  wrong way. The frame is now stamped at a **fixed rotation** on both sides (both plans carry the theme's `twin` flag, so
  both adopt it), so the two frames share an axis and mutually link. The opening already sits on the island centre — the
  jigsaw seats its `minecraft:bottom` start anchor there for any rotation — so the existing centre-based 8:1 maths is
  block-exact in XZ; only the axis needed pinning (no re-sequencing, no `PortalForcer`, no template rebuild). A new
  `Jigsaw.placeSinglePiece` stamps the single fixed frame at an explicit rotation (vanilla's jigsaw only rolls a random
  one); gametests place it at all four rotations and assert the opening seats on centre and stays a repairable ruin. The
  cross-dimension traversal itself remains a manual in-game check. *Side effect: every ruined portal now faces the same
  direction rather than a random one.*

### Changed
- **NeoForge dependency range is now a forward bracket, not open-ended.** `neoforge.mods.toml` declares
  `versionRange="[<tested build>,<next feature version>)"` (per-node `neorange_*` in `gradle.properties`): the floor is the
  exact NeoForge build the jar was compiled against, the ceiling stops before the next feature version. Later bugfix
  builds load without a rebuild; older builds (whose NeoForge API differs — see the `codecStart` P1→P2 note) are refused.

## [0.224.0] - 2026-07-05

### Added
- **Per-biome Nether seed adaptation + a Nether Wild seed (→ [SKYNETHERENDBIOMEPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/SKYNETHERENDBIOMEPLAN.md)).**
  The five dedicated Nether seed families (`nether_forest`/`soul`/`basalt`/`lava`/`rocky`, base + `_large`) now take on
  the **local Nether biome's flavor** — model A: the seed keeps its own body / ores / lava (identity), and the biome it
  germinates in adds a surface dusting, ground + underside growth, a stem tree and mobs. Thrown in a `crimson_forest` a
  Nether Rocky mining rock stays netherrack but is dressed in crimson nylium + a huge crimson fungus; `soul_sand_valley`
  dusts it in soul soil with bone clusters + soul fire; `basalt_deltas` in basalt/blackstone with pillars; `warped_forest`
  goes teal; `nether_wastes` gets a light quartz/glowstone dusting. Each family carries kits for the biomes it isn't
  native to (nether_forest keeps its bespoke crimson/warped forms + gains soul/basalt/wastes). Same-dimension overrides,
  so the seed's fill/core/ores/lava fall through unchanged. Kits sit on the dedicated `nether_*` seeds only — the
  overworld seeds' tiny inline Nether easter-egg patches are left as they were.
- **Hand-built crimson/warped stem-tree feature** (`skyseed:crimson_tree` / `skyseed:warped_tree`, in `CustomTrees`) — a
  stem topped by a wart-block cap flecked with shroomlight and trailing weeping/twisting vines, stamped straight into the
  block plan (vanilla's huge-fungus feature won't place dry on a small floating pad).
- **Nether Wild Skyseed** (normal + `_large`) — the adaptive Nether starter. Like the overworld Wild it grows the island
  the local biome's own seed would, but over the **Nether** biome map (`ExploreThemes.resolveNether`; crimson/warped →
  nether_forest, soul → nether_soul, deltas → nether_basalt, wastes/unmapped → nether_rocky). No huge tier; no forced
  build (only the `_large` isles carry the ordinary ~5% rare roll). Full onboarding: recipe (Wild seed + netherrack +
  nether wart, then a netherrack/wart frame for the Large), reveal/gathered/craft advancements, two guide entries, lang,
  hand-drawn 16×16 icons (the Wild quartered-pod / island-slab motif re-skinned to the four Nether materials with a
  crimson-fungus sprout), `skyseeds` tag. Golden-master gametests on both nodes (resolver mapping + kit selection/identity).

## [0.223.0] - 2026-07-05

### Added
- **Biome coverage pass — every overworld biome now grows a fitting island (→ [BIOMECOVERAGEPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/d97b70c16b22c1d8ae8e3b160f9a4e2369ecf28f/Modpack-growyourownworld/BIOMECOVERAGEPLAN.md)).**
  An audit of every overworld biome (vanilla + Oh The Biomes We've Gone + Quark) against Skyseed's two-layer biome→look
  resolution — the `ExploreThemes` biome→theme map (what the adaptive Explore/Wild seed grows) plus each theme's
  `biome_overrides` bands — found a systemic gap: the snowy/desert bands key off explicit vanilla ids (there is no vanilla
  `#is_snowy`/`#is_desert` tag), so modded snowy/desert biomes slipped through to a green **Forest** island. Eight fixes,
  all **inert without the mod** (unknown `biomeswevegone:` / `quark:` ids/tags never match, so generation is byte-identical
  on the vanilla pack):
  - **F1 — BWG deserts → Desert.** `#biomeswevegone:desert` (atacama_outback / mojave_desert / windswept_desert, temp 2.0)
    now resolves to the Desert theme instead of the Forest fallback.
  - **F2 — BWG frozen → Frozen.** `#biomeswevegone:snowy` + `#biomeswevegone:icy` (eroded_borealis / shattered_glacier,
    temp −0.5) now resolve to Frozen; `howling_peaks` stays Rocky (it is a peak) and is snow-capped there (F6).
    `frosted_taiga` / `frosted_coniferous_forest` stay on the Forest family but gained a snow-cap + spruce/podzol band.
  - **F3 — `sparse_jungle`.** A dedicated open sparse-jungle band (scattered jungle + oak over grass/fern + the odd melon)
    before the dense `#is_jungle` catch-all, across all three forest tiers. Pure-vanilla.
  - **F4 — BWG plains → Meadow.** `#biomeswevegone:plains` now resolves to Meadow, which also activates the seven
    already-authored BWG flower-field bands the adaptive seed had been bypassing to Forest; plus a new `pumpkin_valley`
    pumpkin-patch band.
  - **F5 — `cypress_wetlands`** folded into the cypress bands (forest + aquatic tiers).
  - **F6 — `howling_peaks`** added to the Rocky snowy band for a snow-capped peak.
  - **F7 — Quark `glimmering_weald` → Lush.**
  - **F8 — `orchard`** (surfaced by the adversarial review): a temperate BWG fruit-tree biome that resolves to Forest but
    had no forest band, so the adaptive seed grew generic oak/birch — now grows its `orchard_trees` + blossom flora.
  - The **adversarial review** also caught a self-inflicted bug: `crimson_tundra` had been routed to Frozen on the
    strength of its name, but it is a temperate red grassland (temp 0.75) — corrected to fall to F4 (plains→Meadow).
  - Every new band auto-generates a creative-tab debug seed via `ThemeScanner` (auto debug seeds → 517). Both nodes green
    (1.21.1: 209, 26.1.2: 211); all theme JSON valid; no biome-resolution or debug-seed-scan regression.

## [0.222.0] - 2026-07-05

### Changed
- **Structure Variety Phase 4 — the weight-tuning pass (→ [VARIETYSTRUCTUREPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/Modpack-growyourownworld/VARIETYSTRUCTUREPLAN.md)
  §8), the last item on PLANOFPLANS #68.** An analytical pass over every overworld theme's weighted rare table (the
  headless dev env can't playtest "to feel", but the distribution math can be verified):
  - **Flagship dilution confirmed — the whole plan's goal.** Every flagship germinates well under 2% per fitting seed:
    **citadel 0.48%**, **woodland mansion 0.93%**, **ocean monument ~1.9%**, **ancient city 1.5%** — genuine standouts
    now, not the near-guaranteed builds they used to be.
  - **Rebalanced the rare-heavy `huge_` tiers by mirroring the base-tier small commons up** (the user OK'd small structures
    on large islands). The huge tiers had been left without the Band-1 vanilla commons their base/large siblings carry, so
    they skewed rare/epic-heavy (huge_rocky was **0% common**). Mirrored the fitting commons onto **huge_meadow** (Farmstead,
    Tool Shed), **huge_badlands** (Bandit Camp, Fossil Dig), **huge_desert** (Prospector's Camp, Fossil Dig), **huge_forest**
    (Hunter's Blind, Graveyard) and **huge_rocky** (Mine Head, Cairn). Result: huge_meadow 26→51% common, huge_badlands
    24→51%, huge_desert 38→64%, huge_forest 33→62%, huge_rocky 0→28% (it stays intentionally premium-dense — citadel +
    dungeons + all the mod builds — but now grows ordinary vanilla variety too). Adding commons also diluted the flagships
    further (mansion 1.67→0.93%, citadel 0.67→0.48%), which is exactly the point.
  - **The base + `_large` tiers were already well-balanced** (~50/35/15 common/rare/epic, D2) and were left unchanged.
  - **Final review** (per request — in case tuning closed a walking path): the pass is **theme-JSON weight/entry changes
    only** — every added building is a pre-existing, already-reviewed common structure, so no `.nbt`/template geometry was
    touched and no interior/path could change. Both nodes green (1.21.1: 209, 26.1.2: 211); all theme JSON valid, no
    `debugForcedRareGerminates` regression. **This closes PLANOFPLANS #68 bar subjective in-game feel-tuning.**

## [0.221.0] - 2026-07-05

### Added
- **Structure Variety Band 3 COMPLETE — the Sky-Freight Depot (→ [VARIETYSTRUCTUREPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/Modpack-growyourownworld/VARIETYSTRUCTUREPLAN.md)
  §3 B30), the last build in the B1–B30 catalog.** A `requires:["create","immersiveengineering"]` epic (w1, Rocky) that
  only germinates where **both** Create and Immersive Engineering are installed:
  - **Sky-Freight Depot** (Rocky, two zombies) — a freight yard where a Create train sits stalled at an IE loading dock.
    *Not a box*: an open depot on a gravel-and-cobble pad — a vanilla rail siding carrying a stalled train (Create
    `small_bogey` bogeys under brass/copper/railway-casing car bodies + a loco cab), an IE loading platform alongside (a
    conveyor-belt line, stacked crates, a fuel barrel), and a vanilla cobblestone signal mast topped with a lantern.
  - **Authoring / the floating-block lesson applied.** Create + IE machinery via the `modNames` side-map (verified `create`
    6.0.10 + IE 12.4.2 ids). The build follows the rule the earlier review established — **no vanilla block ever rests on a
    modded one** — so the all-Create train and the all-IE platform vanish cleanly together when a mod is absent, leaving the
    vanilla pad + rail + signal mast + chest (the assertable gametest shell) with nothing floating.
  - **D4 — compounding gate.** Create: bogey/casing husks on a plain vanilla rail (no working contraption); loot is
    `andesite_alloy`. IE: conveyor/crate/barrel husks (no working multiblock); loot is an iron plate. Chest binds
    `skyseed:chests/freight_scrap` + two inert `add_drop` GLMs. Wired **w1** across all three tiers of Rocky. A new gametest
    per suite mirror; adversarial review clean. Both nodes green (1.21.1: 209, 26.1.2: 211).
  - **Band 3 is now complete (B25–B30):** the vanilla Ruined Chapel + five multi-mod epics (Create+Iron's, Create+Mystical,
    IE+AE2, IE+Iron's, Create+IE). **The whole B1–B30 Structure Variety catalog has shipped** — only the in-game
    weight-tuning pass is left on PLANOFPLANS #68.

## [0.220.0] - 2026-07-05

### Added
- **Structure Variety Band 3 — the Alchemist's Distillery (→ [VARIETYSTRUCTUREPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/Modpack-growyourownworld/VARIETYSTRUCTUREPLAN.md)
  §3 B29).** A `requires:["immersiveengineering","irons_spellbooks"]` epic (w1, Badlands) that only germinates where **both**
  Immersive Engineering and Iron's Spells are installed:
  - **Alchemist's Distillery** (Badlands, a necromancer "dark alchemist") — an IE refinery repurposed as an arcane still,
    gone cold. *Not a box*: a roofless rusty-sheetmetal shed (breached walls, broken corners) around a still — a
    lava-cauldron fire, a weathered-copper still-head + brewing stand, a weathered-copper **condenser column** topped by a
    lightning-rod vent, a water-cauldron receiver, and IE fluid tanks (metal barrels) + a capacitor; plus an amethyst focus,
    a bookshelf study with a lectern, and the essence-scrap chest.
  - **Authoring.** The IE machinery uses the `modNames` side-map (verified IE 12.4.2 ids); Iron's Spells is a mob/item mod so
    the still + arcane fittings are **all vanilla** (and the assertable gametest shell — the still stands on vanilla copper,
    so it doesn't float even without IE). The "Iron's" flavour is the mage + the loot.
  - **D4 — compounding gate.** IE: only metal-barrel / capacitor husks (no working multiblock); loot is an iron plate. Iron's
    Spells: loot is `arcane_essence` (the common crafting mat) — never a spellbook, named scroll or Upgrade Orb. Chest binds
    `skyseed:chests/distillery_scrap` (vanilla brewing scrap) + two inert `add_drop` GLMs.
  - Wired **w1** across all three tiers of Badlands. A new assembly gametest per suite mirror. Both nodes green (1.21.1: 208,
    26.1.2: 210).
  - **Adversarial physical review (afterwards).** The first pass had the still row spanning the whole interior at z1 —
    barring the doorway from the back of the room (loot behind a wall that included a lava cauldron). Reworked so the central
    doorway axis (x3) is a clear walkway, with the still on the left and the arcane fittings + chest on the right, both
    reachable straight off it. Re-verified: no floating blocks (the still stands on vanilla copper), the chest is openable
    (air above), the doorway is 2 tall.

## [0.219.0] - 2026-07-05

### Added
- **Structure Variety Band 3 — the FE→ME Substation (→ [VARIETYSTRUCTUREPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/Modpack-growyourownworld/VARIETYSTRUCTUREPLAN.md)
  §3 B28), and the sharpest D4 case in the whole plan.** A `requires:["immersiveengineering","ae2"]` epic (w1, Rocky) that
  only germinates where **both** Immersive Engineering and AE2 are installed:
  - **FE→ME Substation** (Rocky, a creeper) — a derelict power-conversion station where IE high-voltage power once fed an
    AE2 ME network. *Not a box*: a gutted, roofless hall with an IE concrete-and-sheetmetal west end (a wire-mast rising
    past the wall, a post-transformer husk + a capacitor), a certus-quartz/fluix AE2 east end, and between them a scorched
    **conversion column** (deepslate topped by a broken conduit antenna). The centrepiece is the **empty controller pit** —
    a scorched deepslate mount where the ME Controller was torn out, a couple of fluix remnants beside it.
  - **D4 — the AE2 gate is the sharpest** (AE2PLAN / [[skyseed-ae2-curated-set]]): there is **NO** `sky_stone_*` (harvestable
    ⇒ a Controller), **NO** `ae2:controller`, and **NO** inscriber press/processor anywhere — the pit is deliberately
    empty. Built only from certus/fluix cubes (mid-game, renewable) + IE concrete/sheetmetal husks; loot is fluix + a copper
    wire coil, never sky stone / a press / a processor / a working multiblock. Chest binds `skyseed:chests/substation_scrap`
    + two inert `add_drop` GLMs.
  - Both mods' machinery via the `modNames` side-map (verified IE 12.4.2 + AE2 19.2.17 ids); the vanilla deepslate
    column/pit + a vanilla end-rod antenna + the chest + a lantern are the assertable gametest shell. Wired **w1** across all
    three tiers of Rocky. A new gametest per suite mirror. Both nodes green (1.21.1: 207, 26.1.2: 209).

### Fixed
- **FE→ME Substation stale-mod-id placement (caught by the new gametest + the adversarial review).** The scrap chest and
  the lantern were initially placed on the back-wall line, where the wall loop had already stamped a mod id — so the plain
  overwrite left the stale id and the chest emitted as `ae2:quartz_block` instead of a chest. Moved both to clear interior
  cells (a wall cell always carries a mod id; only interior floor cells are safe for a plain vanilla overwrite).

## [0.218.0] - 2026-07-05

### Added
- **Structure Variety Band 3 — the Automated Essence Farm (→ [VARIETYSTRUCTUREPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/Modpack-growyourownworld/VARIETYSTRUCTUREPLAN.md)
  §3 B27).** A `requires:["create","mysticalagriculture"]` epic (w1, Meadow) — a mechanised inferium field seized up
  mid-harvest, only germinating where **both** Create and Mystical Agriculture are installed:
  - **Automated Essence Farm** (Meadow, 1–2 zombies) — *not a box*: a derelict essence plot (rows of inferium farmland,
    some trampled to coarse dirt, crops at mixed growth) straddled by a stalled harvester **gantry** — a vanilla oak frame
    (six posts carry two side-rails, a cross-bridge rides the rails) from which a **Create** `mechanical_drill` husk hangs
    over the rows with its `andesite_casing` body and a cogwheel drive, all frozen. A hanging lantern lights the gantry; a
    west control station (an `andesite_casing` panel + the scrap chest) faces the field, and a derelict tier-1 inferium
    `growth_accelerator` + a coolant cauldron sit at the east, behind a broken oak-fence rail.
  - **Authoring.** Create machinery + MA farmland/crops via the `modNames` side-map (verified `create` 6.0.10 + MA 8.0.27
    ids); the harvester **gantry frame is deliberately vanilla oak** (so it's the assertable gametest shell and a strong
    silhouette when the mods are absent).
  - **D4 — compounding gate.** Create: casing / cogwheel + a `mechanical_drill` husk (no working contraption); loot tops out
    at `andesite_alloy`. Mystical Agriculture: **tier-1 inferium only** (farmland/crops + a broken tier-1 accelerator);
    loot is a little `inferium_essence` — never a seed, higher-tier essence, prosperity block or infusion component. Chest
    binds `skyseed:chests/essence_farm_scrap` + two inert `add_drop` GLMs.
  - Wired **w1** across all three tiers of Meadow. A new assembly gametest per suite mirror. Both nodes green
    (1.21.1: 206, 26.1.2: 208).
  - **Adversarial physical review (clean).** Applied the previous review's lesson — the whole gantry is fully carried
    (posts → rails → bridge; the drill/casing hang from the bridge, the lantern from a rail): no floating blocks, the
    control chest is openable (air above), and the field stays 2-blocks walkable under the y3 rails.

## [0.217.0] - 2026-07-05

### Fixed
- **Structure Variety — physical-playability review of the recent surprise buildings (floating blocks).** An adversarial
  pass over the builds authored this wave caught a repeated mistake: a soul-lantern/lantern hung from a roof beam that was
  itself unsupported (a single block mid-air over the open floor), so both the beam and the lantern floated. Fixed in
  three builds by carrying the beam properly:
  - **Ruined Chapel** (B25) — the floating eave-rafter stubs + the mid-air soul-lantern beam are replaced by two surviving
    cross-beams that rest wall-to-wall (each end on an unbroken side-wall top at z2 / z5); the soul lantern hangs from the
    front beam.
  - **Magitech Workshop** (B26) — the mid-air lantern beam now spans wall-to-wall (both ends on the side-wall tops).
  - **Overgrown Cook's Homestead** (B24) — the hanging kitchen lantern is raised one course so it actually hangs from the
    roof-ridge slab above it, instead of from air.
  - Reviewed the rest for the same class of bug: the Iron's Spells hut/tower spire lanterns (on fence poles) and the
    obelisk beacon (on the solid spire tip) are properly supported; all chests remain openable (air above); all doorways
    are 2 tall. Both nodes green (1.21.1: 205, 26.1.2: 207).

## [0.216.0] - 2026-07-05

### Added
- **Structure Variety Band 3 — the Magitech Workshop (→ [VARIETYSTRUCTUREPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/Modpack-growyourownworld/VARIETYSTRUCTUREPLAN.md)
  §3 B26), the first multi-mod epic.** A `requires:["create","irons_spellbooks"]` epic (w1) that only germinates where
  **both** Create and Iron's Spells are installed:
  - **Magitech Workshop** (Rocky, two mages) — an arcane-forge workshop where a mage once married cogwork to spellcraft,
    now abandoned. *Not a box*: an andesite-and-stone workshop with a caved roof (open sky, fallen rubble), a breached east
    wall, and a broken brick forge-flue jutting above the ridge. Inside, a **Create** machine husk (an `andesite_casing`
    gearbox driving a cogwheel + shaft into a `mechanical_press` over its bed) stands beside the **arcane** half — an
    enchanting table ringed with amethyst and candles, a bookshelf study with a lectern, and a brewing nook.
  - **Authoring.** The Create machinery uses the `modNames` side-map (verified `create` 6.0.10 ids, `STONE`/stripped-log/
    `CARVED_PUMPKIN` analogs); Iron's Spells is a mob/item mod so the arcane fittings are all vanilla (and the assertable
    gametest shell — Create blocks resolve to air without the mod). The "Iron's" flavour is the two mages (`archevoker` +
    `magehunter_vindicator`) of the theme `mobs` pack and the loot.
  - **D4 — the compounding gate.** Create side: only casings / cogwheel / shaft and a `mechanical_press` husk (no working
    contraption); loot tops out at `andesite_alloy` (never brass / precision mechanisms). Iron's side: loot is
    `arcane_essence` + a `blank_rune` (an uninscribed base rune, inert without a gated Upgrade Orb) — never a spellbook,
    named scroll or Upgrade Orb. Chest binds `skyseed:chests/magitech_scrap` (vanilla scrap) + three inert `add_drop` GLMs.
  - Wired **w1** across all three tiers of Rocky. A new assembly gametest per suite mirror; adversarial-reviewed before the
    regen. Both nodes green (1.21.1: 205, 26.1.2: 207).

## [0.215.0] - 2026-07-05

### Added
- **Structure Variety Band 3 begins — the Ruined Chapel (→ [VARIETYSTRUCTUREPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/Modpack-growyourownworld/VARIETYSTRUCTUREPLAN.md)
  §3 B25), plus the last theme migration.**
  - **Ruined Chapel** (a vanilla **epic**, w1) — an all-vanilla showpiece so a mod-light pack still occasionally gets a
    "wow" build, authored in `RareStructureTemplates`. A small stone-brick chapel fallen to ruin, *not a box*: a long nave
    whose roof has caved in almost entirely (a couple of surviving eave rafters, the rest open sky, fallen blocks strewn
    across the floor), arched side windows with shattered glass, a tall **front bell-cote gable** holding a hanging **bell**
    over a broken doorway, and — at the raised chancel — a chiseled altar lit by a soul lantern behind a broken stained-glass
    rose window, with the **reliquary chest** (a real epic reward: emeralds, an enchanted book, the odd diamond / golden
    apple, a rare enchanted golden apple). The 2–3 undead of the theme's `mobs` pack haunt the open nave.
  - Wired **w1** across all three tiers of **Meadow** and **Rocky** (the catalog targets) and — as the shared reward-bearing
    `explorable` **Explore-floor** — all three tiers of the thin **Lush** and **Mushroom** themes (VARIETYSTRUCTUREPLAN §8 #3).
  - **Finished the weighted-gate theme migration (D5):** `huge_lush` and `huge_mushroom` were the last two overworld themes
    still on the legacy per-entry model — migrated to `rare_structure_chance: 0.05` + weighted entries (their buried
    mineshaft/dungeon filler converted `chance → weight`). Every overworld theme now runs the flat-5% weighted gate; only
    the Explore seed and the Nether/End themes stay legacy by design.
  - A new assembly gametest per suite mirror. Both nodes green (1.21.1: 204, 26.1.2: 206).

## [0.214.0] - 2026-07-05

### Added
- **Item-icon audit + full redraw pass (→ [ICONAUDITPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/d97b70c16b22c1d8ae8e3b160f9a4e2369ecf28f/ICONAUDITPLAN.md)).** Reviewed all 93 item textures and
  rebuilt the outliers so every icon reads at 16×16 and stays inside the family's visual language (silhouette = size
  tier, colour = theme). New dedicated **Large Forest** art (`island_seed_forest_large`, its model repointed off the
  shared generic disc). 30 textures redrawn/tweaked + 1 new + 1 model repoint.
- **Crash-safe island grows — persist/resume + force-load reconciliation (→ [CRASHRESUMEPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/d97b70c16b22c1d8ae8e3b160f9a4e2369ecf28f/CRASHRESUMEPLAN.md)).**
  In-progress island grows now survive a hard crash: a new `PendingIsland` descriptor (re-plan inputs + progress) is
  written at germination (`IslandSeedEntity`) and for twins (`TwinPlacer`), persisted every tick by `GenerationJob`, and
  re-enqueued at its saved progress on server start by the new `CrashRecovery` handler (`GenerationJob.resume`).
  Force-loaded chunks are recorded in `SkyseedWorldData` at the ref-count transitions and any leftovers are un-forced on
  start, so a crash mid-grow no longer leaks a permanent `/forceload`. Both persistence paths (1.21.1 NBT + 26.1.2 Codec)
  carry the new optional collections, guarded by a `crashResumeStateRoundTrips` gametest in both suites. *(In-game
  hard-crash sign-off still pending.)*

### Changed
- **Icon consistency pass.** Farm seeds (stable/pasture/poultry/wool_farm) given distinct signatures; `nether_lava_large`
  regains its lava glow; `nether_forest`/`nether_rocky` pulled apart (teal-fleck crimson vs brick + quartz); structure
  seeds (hamlet, woodland_mansion, bastion, ocean_monument) unified onto the "island + structure silhouette" convention;
  Explore & Wild now encode tier by shape (ball → disc → cone) instead of a colour ring; lush/meadow separated; ancient
  contrast lifted; the four End-Portal Edges restyled as portal-frame blocks with a green ender-eye + per-variant gem.
- **Temple traps are opt-in.** Jigsaw structures only place trap blocks when the theme entry sets `"traps": true`
  (`JigsawConfig`); enabled on the desert-temple, jungle-temple and badlands chambers so traps stop leaking into reused
  pools that shouldn't have them.
- **Questline starter-seed icons reverted Wild → Forest** in the introduction and skyseed chapters.

### Fixed
- **Crash-robustness review — 7 findings + observability (#67).** Both `MobPlanner` inert-safety fixes, the `traps`
  opt-in gate, per-candidate `findClearSpot` re-validation, a seed-derived `StartIsland` oak, the double dimension-reset
  backup guard, and a concurrent force-load ref-count (two islands sharing a chunk column no longer un-force each
  other's chunks). Adds a shutdown drain-cap warning and force-load acquire/release logging. Both nodes green
  (1.21.1: 202/202).

## [0.213.0] - 2026-07-05

### Added
- **Structure Variety Band 2 COMPLETE — the Farmer's Delight batch (→ [VARIETYSTRUCTUREPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/Modpack-growyourownworld/VARIETYSTRUCTUREPLAN.md)
  §3 B24).** The last single-mod Band 2 build — a `requires`-gated rare surprise building that germinates on an ordinary
  island only when **Farmer's Delight** is installed:
  - **Overgrown Cook's Homestead** (Forest / Meadow, no mobs) — a kitchen cottage abandoned to the weeds: a 5×5 log-and-cobble
    cabin with a caved-in roof, a breached east wall where a cold campfire hearth vents up an external cobblestone chimney
    jutting broken above the ridge, a doorway and a shattered window; inside, the Farmer's Delight kitchen (a cold stove with
    its cooking pot, a skillet, a cutting board, wall cabinets, the scrap chest, cobwebs and a hanging lantern); out front, a
    weed-choked garden of FD crops (cabbages / tomatoes / onions / rice) at mixed growth on vanilla farmland, a rotting stack
    of produce crates and a water butt.
  - **Vanilla shell, modded fittings.** Only the appliances/cabinets/crates/crops are modded, authored through the `modNames`
    side-map — a `SMOKER` analog carries the `facing` for every appliance/cabinet (FD ignores the extra `lit`, defaults its
    own `support`/`open`), a `STONE` analog for the propertyless crates, a `WHEAT` analog for the crops (ages kept ≤3 for
    tomatoes/rice so the swapped state parses). They resolve to air without the mod, so the assertable gametest anchor is the
    deliberate **vanilla shell** (the log posts, the cobblestone chimney, the campfire hearth, the chest).
  - **Loot (D4/§5).** Farmer's Delight has no progression gate, so there is nothing to leak — the chest binds
    `skyseed:chests/cook_homestead` (vanilla larder scrap) + two inert `add_drop` GLMs layering a little raw FD produce
    (onion) and rope, never a rich cooked meal.
  - Wired **w3** across all three tiers of Forest + Meadow. A new assembly gametest per suite mirror. An adversarial review
    before the regen caught + fixed two placement bugs (a garden weed and a mushroom each overwriting the bottom of a corner
    log post). All FD ids verified against the 1.3.2 jar. Both nodes green (1.21.1: 200, 26.1.2: 202).
  - **Band 2 is now complete (B13–B24):** Create (4), Immersive Engineering (2), Applied Energistics 2 (1), Iron's Spells (3),
    Mystical Agriculture (1) and Farmer's Delight (1) — eleven mod-gated rare surprise buildings, each inert without its mod.

## [0.212.0] - 2026-07-05

### Added
- **Structure Variety Band 2 — the Mystical Agriculture batch (→ [VARIETYSTRUCTUREPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/Modpack-growyourownworld/VARIETYSTRUCTUREPLAN.md)
  §3 B23).** One more `requires`-gated rare surprise building that germinates on an ordinary island only when **Mystical
  Agriculture** is installed:
  - **Abandoned Inferium Plot** (Meadow / Hamlet, a wandering zombie) — an essence farm gone to seed: an irregular tilled
    bed of inferium farmland (rows trampled back to coarse dirt, several harvested bare) around a water-cauldron trough, a
    scatter of tier-1 essence crops at mixed growth, a lop-sided scarecrow (one arm snapped off, a carved-pumpkin head), a
    caved tool lean-to sheltering the scrap chest, a toppled inferium growth accelerator, spilled hay straw and a broken
    oak-fence perimeter with a swung-open gate.
  - **Mostly-vanilla farmstead.** The only modded blocks are the essence farmland, the growing crops and the one broken
    accelerator, authored through the `modNames` side-map (a vanilla `FARMLAND`/`WHEAT`/`STONE` analog carries the property
    schema; the emitted `.nbt` palette `Name` is swapped to the real `mysticalagriculture:` id — no mod on the classpath).
    Those resolve to air without the mod, so the assertable gametest anchor is the deliberate **vanilla shell** (the
    scarecrow, the trough, the fence, the chest).
  - **Gate-safe loot (D4/§5).** Mystical Agriculture's whole progression is the tier climb (inferium → … → supremium), so
    the plot uses only **tier-1 inferium**, shown derelict, and the chest binds `skyseed:chests/inferium_plot` (vanilla
    farm scrap) + two inert `add_drop` GLMs layering a little **Inferium Essence** / **Prosperity Shard** (the two
    mineable base materials) — never a seed, a higher-tier essence, a prosperity block/ore or an infusion component.
  - Wired **w3** across all three tiers of Meadow + the Hamlet theme. A new assembly gametest per suite mirror. An
    adversarial review before the regen caught + fixed a jigsaw anchor sitting under a crop cell, a fence gate whose
    `FACING` wouldn't connect to its E/W fence run, and a silently-overwritten grass tuft. All Mystical ids verified
    against the 8.0.27 jar. Both nodes green (1.21.1: 199, 26.1.2: 201).

## [0.211.0] - 2026-07-05

### Added
- **Structure Variety Band 2 — the Iron's Spells & Spellbooks batch (→ [VARIETYSTRUCTUREPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/Modpack-growyourownworld/VARIETYSTRUCTUREPLAN.md)
  §3 B20–B22).** Three more `requires`-gated rare surprise buildings that germinate on an ordinary island only when
  **Iron's Spells** is installed:
  - **Small Wizard's Hut** (Forest / Meadow, an apprentice mage) — a cobble-and-oak hut under a tall pointed witch-hat
    spruce roof capped by a lantern beacon, with a bookshelf wall, a brewing stand over a water cauldron, a lectern, an
    amethyst focus and candles.
  - **Wizard's Tower** (Rocky / Ancient, two mages) — a 5×5 stone-brick tower, two storeys joined by a ladder, arrow-slit
    windows, a jutting balcony and a pointed spruce-stair spire; a bookshelf study below and the alchemy floor above.
  - **Cursed Obelisk** (Ancient / Badlands, a necromancer) — a tapering blackstone/deepslate/basalt spire over a
    soul-lantern-lit altar strung with black candles, bones and a wither rose (a carved base alcove holds the necromancer).
  - **All-vanilla architecture.** Iron's Spells is a mob-and-item mod, so unlike the Create/IE/AE2 batches there is no
    `modNames` side-map — the "Iron's" flavour is the `requires: ["irons_spellbooks"]` gate, the theme `mobs` pack (mages,
    resolve-then-skipped without the mod), and the loot.
  - **Gate-safe loot (D4/§5).** The chest binds `skyseed:chests/irons_wizard` (vanilla arcane scrap) + two inert `add_drop`
    GLMs layering a token **Arcane Essence** / **Common Ink** (low-tier crafting mats) — never an Upgrade Orb, a top-tier
    ink, or a named scroll (those stay the reward of the mod's own deadly explore structures).
  - Wired **w3** across all three tiers of Forest + Meadow (Hut), Rocky + Ancient (Tower), Ancient + Badlands (Obelisk).
    Three new assembly gametests per suite mirror. An adversarial review before the regen caught + fixed a chest walled
    inside the obelisk's solid core, a mob-spawn cell buried in the spire (a base alcove was carved), and a slab-in-wall
    balcony (made a proper doorway) — and the wiring keeps `huge_ancient`'s pinned index-0 intact. Both nodes green
    (1.21.1: 198, 26.1.2: 200).

## [0.210.0] - 2026-07-05

### Added
- **Structure Variety Band 2 — the Applied Energistics 2 batch (→ [VARIETYSTRUCTUREPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/Modpack-growyourownworld/VARIETYSTRUCTUREPLAN.md)
  §3 B19).** One more `requires`-gated rare surprise building that germinates only when **Applied Energistics 2** is
  installed: the **Gutted AE2 Lab** (Rocky / Ancient, 1 zombie) — a certus-quartz/fluix networking room stripped for
  parts, walls breached and ceiling caved, conduit/cable stubs still strung under the ceiling and a snapped conduit
  antenna jutting off the roof, and — the centrepiece — an **empty controller pit** (a scorched-deepslate mount where the
  ME Controller was ripped out).
  - **D4 gate-safety — the sharpest in the catalog.** AE2's storage endgame is gated on **sky stone** (→ the ME Controller)
    and the four **inscriber presses** (→ processors), both meteorite-island-only. So the build places **no** `sky_stone_*`
    (harvestable ⇒ a Controller), **no** `ae2:controller`, and its loot carries **no** press / processor / sky-stone — it is
    built only from certus-quartz / fluix cubes (mid-game, renewable, not gating) and *shows the valuable core missing*.
  - **Inert without AE2 + testable.** All `ae2:` blocks are the `modNames` side-map (ids verified against the 19.2.17 jar);
    `requires: ["ae2"]` filters before any RNG. Because AE2 blocks are air without AE2, a deliberate **vanilla ruin shell**
    (cobblestone rubble, a lantern, cobwebs, the deepslate controller mount, the chest) also anchors the assembly gametest.
  - **Gate-safe loot (D4).** The chest binds `skyseed:chests/ae2_scrap` (vanilla quartz/tech scrap) + two inert `add_drop`
    GLMs layering a token Certus / Fluix crystal — never a press, processor, Controller, or sky stone.
  - Wired **w3** across all three tiers of Rocky + Ancient. One new assembly gametest per suite mirror. An adversarial
    review before the regen caught + fixed an off-centre mob-blocking conduit, added the anti-box roof antenna, and a
    prepend that had displaced `huge_ancient`'s index-0 (breaking the debug-force gametest). Both nodes green (1.21.1: 195,
    26.1.2: 197).

## [0.209.0] - 2026-07-05

### Added
- **Structure Variety Band 2 — the Immersive Engineering batch (→ [VARIETYSTRUCTUREPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/Modpack-growyourownworld/VARIETYSTRUCTUREPLAN.md)
  §3 B17–B18).** Two more `requires`-gated rare surprise buildings that germinate only when **Immersive Engineering** is
  installed:
  - **Dilapidated IE Factory** (Rocky / Badlands, 2 zombies) — a concrete-slab hall on uneven part-collapsed concrete
    pillars, treated-wood + sheetmetal walls breached in several places, a caved sheetmetal roof, a crusher/kiln **husk**
    (reinforced concrete + a capacitor + a barrel), spilled crates, and an external HV wire-post jutting past the roofline.
  - **Fallen Powerline** (Meadow / Desert, 1 creeper) — a lattice alu-scaffolding mast with alu-fence cross-arms hung with
    HV connectors + razor wire and a transformer husk, with a whole span **snapped off and lying across the ground**.
  - **Inert without IE + testable.** All `immersiveengineering:` machinery is the `modNames` side-map (analogs verified
    against the 12.4.2 jar); `requires: ["immersiveengineering"]` filters before any RNG. Because IE builds are mostly mod
    blocks (air without IE), each carries a deliberate **vanilla ruin shell** (cobblestone rubble, a lantern, cobwebs, the
    chest) that also anchors the assembly gametests.
  - **Gate-safe loot (D4).** Chests bind `skyseed:chests/ie_scrap` (vanilla industrial scrap) + two inert `add_drop` GLMs
    layering a token iron plate / copper wire — never a working multiblock, a high-tier blueprint, or bulk metals.
  - Wired **w3** across all three tiers of Rocky/Badlands (factory) and Meadow/Desert (powerline). Two new assembly
    gametests per suite mirror. Both nodes green (1.21.1: 194, 26.1.2: 196).

## [0.208.0] - 2026-07-04

### Added
- **Structure Variety Band 2 — the Create batch (→ [VARIETYSTRUCTUREPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/Modpack-growyourownworld/VARIETYSTRUCTUREPLAN.md)
  §3 B13–B16).** Four single-mod "rare" surprise buildings that germinate on an ordinary overworld island **only when
  Create is installed** — the first `requires`-gated builds in the catalog:
  - **Broken Windmill** (Meadow / Hamlet), **Derelict Watermill** (Aquatic — brings its own walled water channel, so its
    theme entry sets `suppress_pond`), **Abandoned Train Shed** (Rocky), **Rusted Drill Rig** (Badlands / Desert). Each is
    an authored **no-box** ruin ([[skyseed-no-boxes]]): a caved mill house with a broken four-armed sail, a ruined mill
    housing with a water wheel + press husk, an open-sided timber shed over a half-built casing train, a scaffold derrick
    over a drilled shaft.
  - **Inert without Create.** The Create machinery (`andesite_casing`/`brass_casing`/`copper_casing`/`millstone`/
    `water_wheel`/`mechanical_press`/`mechanical_drill`/`shaft`/`cogwheel`) is authored with the `modNames` side-map — a
    vanilla analog carries the shape while the emitted `.nbt` palette name is the real `create:` id (all verified against
    the Create 6.0.10 jar). A theme entry gates each on `requires: ["create"]` (filtered **before any RNG** — determinism
    parity), so the build never germinates and its `.nbt` never parses without the mod.
  - **Reward-bearing but gate-safe (D3/D4).** Chests bind a curated vanilla-scrap loot table (`skyseed:chests/create_scrap`)
    plus two inert-safe `add_drop` GLMs layering a token Andesite Alloy / Cogwheel on top — a real reward that never leaks
    bulk brass, precision mechanisms, or a working contraption.
  - Wired at **weight 3** across all three tiers (base / `_large` / `huge_`) of Meadow, Aquatic, Rocky, Badlands and
    Desert, plus the Hamlet windmill — mirrored per [[skyseed-mirror-island-tiers]]. Five new gametests on both suite
    mirrors (four on-pad assembly tests asserting the vanilla shell + a `requires`-gate inert-safety test). Both nodes
    green (1.21.1: 192, 26.1.2: 194).

## [0.207.0] - 2026-07-04

### Added
- **Iron's Spells 'n Spellbooks exploration pillar (→ [IRONSPELLSPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/Modpack-growyourownworld/IRONSPELLSPLAN.md),
  [IRONSTRUCTUREREBUILDPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/Modpack-growyourownworld/IRONSTRUCTUREREBUILDPLAN.md),
  [IRONSCONTENTGAPPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/d97b70c16b22c1d8ae8e3b160f9a4e2369ecf28f/Modpack-growyourownworld/IRONSCONTENTGAPPLAN.md)).** Iron's Spells + Artifacts + Relics land
  as a magic/exploration pillar — everything inert-safe (tag/condition-gated), so nothing errors without the mods.
  - **"Explore" seed tiers (`explore` / `explore_large` / `huge_explore`).** New island-seed line with jar recipes,
    item models + textures, reveal/craft/gathered advancements, guide-book entries, an `explore` theme, and a
    `structure_seeds` item tag.
  - **Five home-curated structure rebuilds.** Iron's own jigsaws sprawl too wide/deep for a floating island, so each is
    rebuilt as one bounded, non-boxy, inert-safe piece that brings its own masonry shell and centres on the island:
    **Frozen Warren** (Ice Spider Den), **War Barrow** (Ancient Battleground), **Citadel / Mage's Sanctum**, **Impaled
    Boat** (a curated frozen-sea wreck for the cold aquatic/frozen large tiers; the full Impaled Icebreaker rides the
    huge cold-aquatic tier), and the new grand **Catacombs** — a descending deepslate crypt with a winding stair, two
    distinct corner side-crypts, and a ruined mausoleum wing.
  - **Content-gap closure.** Audited every mob/boss/worldgen block a normal overworld would expose, then homed the
    missing ones: **mithril ore** (`mithril_ore` on the Rocky family, `deepslate_mithril_ore` on the Ancient family, at
    `deep_core` — the mod's only overworld ore, and the mid-tier spellbook/armor gate), and the missing casters/bosses
    onto structure mob-packs / baked entities — `fire_boss` (pyromancer tower), `apothecarist` (mangrove hut), `priest`
    + `cursed_armor_stand` + Artifacts `mimic` (citadel), and the restored **Dead King** (`dead_king_corpse`, dormant)
    + `catacombs_zombie` in the Catacombs.
- **Iron's arcane-essence + upgrade-orb global loot modifiers** — inject the mod's scroll/essence/upgrade-orb loot into
  the re-homed structures' vanilla chests (inert without Iron's Spells).

### Changed
- **Badlands `wooded` variant now reads badlands-first.** Its surface is a coarse-dirt cap with a few sparse dark oaks
  instead of a full grass forest, and it's rarer (mesa weight raised), across all three badlands tiers.
- Debug seeds re-sorted — grouped per base theme with biome overrides before structure overrides.

> Modpack (`Modpack-growyourownworld/`): the curated Iron's Spells / Artifacts / Relics / Curios / Lootr jar set +
> configs; a new **Magic & Exploration** FTB quest chapter (11 quests) in its own sidebar group; restored the missing
> Immersive Engineering quest descriptions; and gave the **Power** chapter sensible cross-chapter prerequisites.

Both nodes green (175 / 177).

## [0.206.0] - 2026-07-04

### Added
- **Applied Energistics 2 integration — the storage endgame (CONTENTPLAN #18 → [AE2PLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/d97b70c16b22c1d8ae8e3b160f9a4e2369ecf28f/Modpack-growyourownworld/AE2PLAN.md)).**
  AE2 lands as a deliberately rare, expensive endgame reward (it trivializes inventory management), gated behind a
  one-time bootstrap of **certus quartz** and **sky stone** — both normally meteorite-only, inert in the void.
  - **Meteorite island family (`meteorite` / `meteorite_large` / `huge_meteorite`, a Skyseed↔AE2 compat feature).** A
    normal overworld island that a meteor crashed onto: an obsidian-and-scorched-glass **crater** cradling a
    **sky-stone globe** (the only source of sky stone in the void) with a **Meteorite Core** at its centre. The seed,
    its jar recipe (sky stone + certus, `neoforge:mod_loaded ae2`-conditioned), items, advancements, and guide entries
    are **all absent without AE2** — no hard dependency, everything tag/condition-gated so nothing errors.
  - **Meteorite Core — tiered inscriber-press source (skyseed's first custom block).** Replaces AE2's Mysterious Cube
    so the drop scales with the meteor tier: **small → 1 random press, large → 2 distinct** (uniform over all six
    pairs), **huge → all four**. Iron-tier harvest (matches the sky-stone globe, so a harvest-tier tooltip reads and
    presses can't be lost to a wrong tool). Loot is tag-based → inert without AE2.
  - **Finite certus deposit** on the Rocky/Ancient island families (the gate ingredient), and a **1 % wild meteor**
    (config `wildMeteorChance`, sky stone only, no core) on natural overworld islands as a standalone bootstrap — off
    in the modpack. Position-derived RNG, so islands without one stay byte-identical.
- **`skyseed-common.toml` config** — `wildMeteorChance` (default 0.01).

> Modpack (`Modpack-growyourownworld/`, not the mod jar): the full AE2 wave — the curated AE2 jar set (AE2 19.2.17 +
> GuideME + Wireless Terminals / AE2 Things / MEGA Cells + Create AE Generator / Stock Bridge / Applied Create /
> Create Energistics + **Immersive Energistics** + Rechiseled: AE2), a **16-quest AE2 chapter** in the Storage book and
> a new **Power** chapter, chapter groups (Progression / Industry / Farming), the IE+certus seed recipe override, the
> Meteorite Core press loot, and removal of the Mystical Agriculture essence-press gate bypasses. See `AE2PLAN.md`.
> The **#39 FE power-chain** (Create → Alternator → Flux → Energy Acceptor → ME Controller) is proven type-compatible;
> its one-time in-game sign-off is the last open AE2 item.

## [0.205.0] - 2026-07-03

### Added
- **Immersive Engineering first-party compat (`theme_override`).** Six inert-without-IE overrides put IE's metals on
  the mining islands: bauxite/aluminium, lead and nickel on the **Rocky** family (rocky / large / huge), and the deeper
  bauxite/aluminium, silver and uranium (deepslate) on the **Ancient** family. Each vein is merged into *every* base
  Y-band (the post-#71 pattern, selectors matched to the base themes) so metals never vanish on low/high throws.
- **Crude oil as an on-island resource for Immersive Petroleum.** The Rocky (`max_y:8`) and Ancient (`max_y:20`) deep
  bands also carry an uncommon walled `deep_core` pocket of `immersivepetroleum:crudeoil_fluid_block` — pump it with the
  IE Fluid Pump. IP's oil *reservoir* is a worldgen feature that never runs under `SkyseedVoidChunkGenerator` (biome
  decoration is skipped in the void overworld/Nether), so an in-island pocket is the void's oil source; it matches IP's
  own lore ("a slick black substance found while mining near bedrock"). All of the above is inert without IE / IP —
  unknown ore ids are skipped before any RNG, so generation stays byte-identical. Gametests green (154).

> Modpack (`Modpack-growyourownworld/`, not the mod jar): the IE / IP / Immersive Aircraft + crossovers wave —
> the FTB **Immersive Engineering** quest chapter, a **flight** line in Tools & Travel (basic flight is oil-free; an
> optional "Aviation Fuel" quest bridges to the crude-oil line), the excavator `defaultconfigs` pin, and KubeJS data
> fixes for 5 broken bridge recipes (Engineers Delight ×3, Create-Complete-Immersive-Aircraft ×2). See `IEPLAN.md`.

## [0.204.0] - 2026-07-03

### Added
- **Farmer's Delight integration — the cosy cooking layer (CONTENTPLAN #16 → [FARMERSDELIGHTPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/d97b70c16b22c1d8ae8e3b160f9a4e2369ecf28f/Modpack-growyourownworld/FARMERSDELIGHTPLAN.md)).**
  Curated an 8-mod FD set into the "Grow your own world" pack (base **Farmer's Delight** + the three dimension delights
  **End's / My Nether's / Ocean's** + the zero-worldgen QoL/compat **Autochef's / Chef's / Chopper's / FD Extended**) and
  wired its wild content onto seed-grown islands so the farming/cooking loop bootstraps in the void — ~50 ecosystem
  addons deliberately skipped. **20 first-party `theme_override` files**, all inert without the mods (every id resolves
  through the tolerant `Lookup`, so generation is byte-identical when the mod is absent):
  - **Dry wild crops** on the biome islands — onions/potatoes/carrots/cabbages on **Forest** (10 biome bands: the
    `#is_forest` catch-all + birch/flower/dark/taiga/jungle + plains/beach/savanna/desert), onions/carrots/cabbages on
    **Meadow**, tomatoes/beetroots on **Desert**. Each is a lightly-treed "wild clearing" variant that keeps the biome's
    look, tuned to ~40–50% per island so a couple of throws reliably turns some up; harvesting drops replantable seeds.
  - **Wild rice** in the ponds of **Lush** (every island) and **Aquatic** (freshwater + river + swamp bands), stood at
    the water surface by a new `PondCarver` `wild_rice` case (a two-tall waterlogged plant, generic via the `HALF`/`WATERLOGGED` properties).
  - **End's Delight** chorus succulents on the **Chorus Forest** island; **My Nether's Delight** powdery cane on the
    **Nether Soul / Nether Forest** seeds — placed via its configured feature so it grows a harvestable cane (the raw
    block is an age-0 stub that only drops a stick) that drops **Powder Cannon**.
- **Farmer's Delight quest chapter** — FTB Quests chapter `A008`, 8 quests (`B801–B808`): Wild Harvest → Cooking Pot →
  Skillet / Cutting Board (Chopper's any-wood) → Hearty Meal, with a Rice branch and Nether/End delight branches gated
  off the Skyseed spine (`B103`/`B110`/`B113`). All `item` tasks on jar-verified ids (no smart-filter tag tasks).

### Changed
- **`GenerationJob` now places tree/plant features defensively** (`placeFeatureSafely`, both call sites). Vanilla
  features return `false` for a blocked spot, but a third-party feature can *throw* — and these run inside the tick loop,
  so an uncaught exception would abort an in-progress island. It now catch-and-skips (logged), hardening every modded
  feature a theme references (used first by the Nether powdery-cane compat). Behaviour-neutral for well-behaved features.

### Notes
- Version shared with the 26.1.2 node; the FD content is a 1.21.1-pack feature and the shared engine changes
  (feature-placement guard + the `wild_rice` pond case) are inert on 26.1.2 (FD absent → ids skipped), so generation
  there stays byte-identical. 1.21.1 gametest suite green (7 new FD `theme_override` guards); 26.1.2 verified by CI.
  In-game sign-offs pending: the powdery-cane grow-test and the quest-book load.

## [0.203.0] - 2026-07-03

### Changed
- **Trial chamber phase-2 rollout — the whole warren now shares the atrium's look (#61).** Applied the framed-panel
  **MOSAIC** wall texturer + the **laid-floor** tiler (from the atrium) to *every* remaining piece — the rooms, the
  small cell, corridor, corner, junction, descent, and the end room. They all now carry the same tuff-brick-framed
  copper panels (warm **and** oxidized copper, with chiseled-copper / chiseled-tuff / grate motifs), **cut-copper corner
  posts**, and studded laid floors + ceilings — replacing the old per-block `mix()` speckle that read as noise. The
  small cell also gains the aged-copper **cornice** + greebling the big chambers already had; the descent's stepped
  treads are now laid floor over a plain substructure with the mosaic on its walls. So you walk one coherent decorated
  temple end to end, not "the atrium, then a set of plain rooms." Regenerated all 11 non-hub trial `.nbt`; a gametest
  now asserts the end room carries the mosaic. Both nodes green (154 / 163). *(Remaining: phase-3 in-game tuning —
  module size, motif frequency, patina mix.)*

## [0.202.0] - 2026-07-03

### Changed
- **Ore now scales to island size at runtime — uniformly across every size, Y-band, and theme.** `OrePlanner` multiplies
  each ore's vein count by the island's actual **core volume** vs a normal-island baseline (sub-linear, so the biggest
  islands sit ~0.7× a normal island's density; never below the authored baseline). Because a Y-band changes the island's
  shape (and thus its core volume), **the bands scale automatically too** — no more per-band tuning. Every island (any
  tier, any Y-band, any current *or future* theme) now carries volume-appropriate ore for free. The scaled **extra veins
  draw from a separate, deterministic RNG**, so a normal-size island stays byte-identical and every island's downstream
  rolls (lava / ponds / decoration / mobs) are unaffected by how much ore it gets. Collapsed all the per-tier
  hand-scaled ore counts — rocky/ancient large+huge **and** the Create/MA/Quark compat overrides — back to a single
  **base-density baseline** so they don't double-scale (this ends the earlier whack-a-mole where the top-level, staples,
  compat, and bands were each scaled separately and incompletely). Data + one `OrePlanner` change; both nodes green.

## [0.201.0] - 2026-07-03

### Fixed
- **Trial chamber — more atrium/descent fixes from the in-game read (TRIALCHAMBERPLAN #61).**
  - **Atrium dais back to a 2-block raise** (a 2-step staircase) so the elevated back exit sits *under* the mid-wall
    ridge instead of being blocked by it — keeps the height difference without the ridge clipping the doorway.
  - **Cornice + ridge corners** are now a clean top slab instead of clashing stairs (stairs can't hook cleanly at an
    inner corner).
  - **Descent staircase de-cramped** (taller headroom) and its exit now **draws the rooms pool**, so a staircase down
    always lands you in a trial/treasure room instead of a dead end.
  Hub + descent `.nbt` regenerated, both nodes green.

## [0.200.0] - 2026-07-02

### Fixed
- **Mining islands now reliably carry their staple ores.** `OrePlanner` rolls each ore's `chance` once per island — a
  fail meant that ore was *entirely absent*. The rocky/ancient staples were gated (iron 0.9, copper 0.9, coal 0.7,
  ancient-coal 0.5), so ~30 % of stone islands had **no coal at all**, ~10 % no iron — unlike vanilla, where
  iron/coal/copper are effectively in every chunk. Raised iron/copper/coal to **always present** (chance 1.0, coal 0.9
  on ancient) and gold to **0.55** (still `deep_core`, so it sits near the island bottom ~like vanilla's deep gold) —
  across all rocky + ancient tiers (base/large/huge). This is why a Y60 huge stone island could show lots of zinc/Quark
  stone but little iron/coal: the staples had simply rolled off. Data-only; both nodes green.
  *(Still open: the deep/high/snowy Y-band overrides keep their own smaller counts — a huge island thrown at Y≥70 or
  Y≤8 still gets less ore than one in the Y8–70 range; scaling those bands is a follow-up.)*

## [0.199.0] - 2026-07-02

### Fixed
- **Trial atrium geometry fixes from the in-game read (TRIALCHAMBERPLAN #61).** (1) The dais step is now a proper
  **3-step staircase** (was a single step) rising the right way (stairs face **south**, ascending toward the dais).
  (2) The **ladder moved off the corner** onto the −X wall so it climbs cleanly instead of awkwardly through the
  wall/ceiling junction. (3) The **cornice + mid-wall ridge stairs face outward** now (were backwards). Hub `.nbt`
  regenerated, both nodes green.

## [0.198.0] - 2026-07-02

### Changed
- **Trial atrium reshaped — rectangular, two floor levels, warmer copper, broken-up walls (TRIALCHAMBERPLAN #61).**
  Following the in-game read, the atrium went from a flat 9×9 box to a **rectangular 11×13** with a **raised back dais**
  (a platform reached by a **stair step**), so the room reads on **two floor levels** — the breeze spawner on the lower
  arena, the ominous vault up on the dais. One of the four passage exits is now **elevated** off the dais (the jigsaw
  seats that corridor a level up), a warmer **non-weathered copper** set (plain/exposed/cut copper) joins the oxidized
  greens in the wall mosaic so it reads as banded aged metal, and a **mid-wall ridge** (a cut-copper belt at half
  height) breaks up the tall blank walls alongside the crown cornice. Hub `.nbt` regenerated, both nodes green.
  *(In-game verification is yours — especially the stair-step orientation + dais walkability + the elevated exit.)*

## [0.197.0] - 2026-07-02

### Changed
- **The compat ore overrides now scale with island size too** — clears the caveat from v0.195.0. Create zinc, Mystical
  Agriculture inferium/prosperity, and the Quark stones (limestone/jasper/shale + corundum) on the large/huge **rocky**,
  **ancient** and **lush** tiers were scaled by the same per-tier factors as the vanilla ores (large ≈ count ×1.5–2.5 +
  vein ×1.5; huge ≈ count ×3.5–5 + vein ×2.5, ~0.7× normal density), so a huge island's *modded* ore density ~matches a
  normal one instead of being ~10–18× dilute. E.g. huge-rocky zinc `8–12`×`4–8` → `40–60`×`10–20`; huge-lush prosperity
  scaled likewise. MA **nether-soul** left as-is (Nether islands are deliberately tiny). Data-only; both nodes green.

## [0.196.0] - 2026-07-02

### Changed
- **Trial atrium walls are now a decorated framed-panel MOSAIC, not random speckle (TRIALCHAMBERPLAN #61, phase 1).**
  The old `mix()` filled walls with a per-block hash — 8 blocks coin-flipped independently, which read as *noise*. Added
  a position-aware **wall/floor texturer**: tuff-brick **frames** grid each wall into panels, every panel is a patch of
  **one** copper patina (oxidized/weathered/cut) with a **chiseled-copper / chiseled-tuff / grate motif** at its centre,
  cut-copper **corner posts**, and a laid **floor tile** (checker + chiseled studs) — the vanilla "decorated temple"
  read. Applied to the **atrium** first (the showcase); rolls out to the rest of the warren next once the look is
  confirmed. Hub `.nbt` regenerated, both nodes green. *(In-game look is yours — see TRIALCHAMBERPLAN.md.)*

## [0.195.0] - 2026-07-02

### Changed
- **Ore now scales with island size on the mining islands, so a huge island has ~the same stone-to-ore ratio as a
  normal one.** Ore `count` is a fixed number per theme (`OrePlanner` never scales it to island size), but the base
  volume grows ~72× from normal to huge rocky while the ore counts had only grown ~4× — so a **huge rocky island was
  ~18× more ore-dilute than a normal one** (~0.43 % vs ~7.9 % ore-by-volume), and large ~2.4× dilute. Same on ancient.
  Rescaled the ore tables of `rocky_large`/`huge_rocky`/`ancient_large`/`huge_ancient` to their core volume via
  **bigger + more veins** (large ≈ full normal density; **huge ≈ 0.7× normal**, deliberately a touch leaner for the
  biggest tier): e.g. huge-rocky iron `8–12`×`4–8` → `40–60`×`10–20`. After: large ≈ 7.6 %/10.4 %, huge ≈ 5.5 %/7.1 %.
  Data-only; both nodes green. *(The compat ore overrides — Create zinc, MA ores, Quark stones — ride these same tiers
  and still under-scale on huge; a follow-up.)*

## [0.194.0] - 2026-07-02

### Changed
- **Trial chamber is now a corridor WARREN, not chambers bolted onto the atrium (plannednotes #61).** Reworked the
  jigsaw flow so it reads like a real (smaller) vanilla trial dungeon: the atrium's four edges now open onto
  **passages** (a new `halls` pool), passages **wind** through straight `corridor`s + 90° `corner`s and **branch** at
  T-`junction`s, and the spawner/treasure **chambers hang off junction spurs** (the `rooms` pool) — so you walk
  corridors between rooms instead of finding them stuck to the atrium. Added a small 5×5 spawner **cell** for
  chamber-size variety, and the `descent` staircase is now a passage that drops the warren a storey (multi-level).
  New pieces `corridor`/`corner`/`junction`/`room_small`; `gallery` retired; jigsaw `depth` 3→5 (sprawl capped to keep
  it inside the existing island). Gametest `trialWarrenWiring` verifies the atrium→halls→junction→chamber connector
  flow; both nodes green. *(In-world feel/fit is yours to confirm.)*

## [0.193.0] - 2026-07-02

### Changed
- **More Quark stone on the mining islands (QUARKISLANDPLAN #71).** Limestone is now abundant (it's just a building
  stone) — Rocky `chance` 0.55→0.95 with far bigger/more veins (base count 2–3→4–7, vein 4–8→8–14; large 12–18, huge
  16–24) — and jasper/shale got a matching bump on Rocky/Ancient across all three tiers (base/large/huge). The
  blue-corundum geode stays rare. All six `quark_{rocky,ancient}{,_large,_huge}.json` overrides updated together (the
  base→large→huge mirror rule); `quarkStonesReachYBands` now asserts every tier carries the veins.

## [0.192.0] - 2026-07-02

### Fixed
- **Quark island stones now appear at every throw depth (QUARKISLANDPLAN #71).** The Quark stone veins (limestone/jasper
  on Rocky, jasper/shale on Ancient, + a deep blue-corundum geode) were only reaching the *top-level* ore list, which a
  matched Y-band `biome_override` **replaces** — so they only generated in the un-banded gap (Rocky Y 8–70, Ancient
  Y 20–96) and were invisible on low (deepslate) or high throws. Added same-selector band patches to all six
  `quark_{rocky,ancient}{,_large,_huge}.json` overrides so the veins **merge** into every overworld Y-band (deepslate
  `max_y:8`, high `min_y:70`/`min_y:130`, snowy for Rocky; `max_y:20`/`min_y:96` for Ancient) — the same trick
  `create_rocky.json` uses for deepslate zinc. Block ids were verified correct against `Quark-4.1-481.jar`; the stones
  are still buried core veins (mine into the island body). New gametest `quarkStonesReachYBands` guards it on both nodes.

## [0.191.0] - 2026-07-02

### Added
- **Trial chamber greebling — the vanilla atmosphere layer (plannednotes #25, phase 3 of the redesign).** The atrium
  and chambers now carry deterministic set-dressing: **cobwebs** tucked under ceiling corners, **lit candles** and
  **decorated pots** on the floor, a brushable **suspicious gravel** dig (the vanilla `archaeology/trial_chambers` loot),
  and a **moss** patch. Placement is guarded so greebling can never bury a spawner, vault, copper-bulb lamp, chain,
  ladder, connector or cornice. `TrialChamberTemplates.greeble()` runs in `hub`/`room`/`end` (corridors stay bare, as in
  vanilla); the hub gametest now also asserts a decorated pot is present. Both nodes green.

## [0.190.0] - 2026-07-02

### Added
- **Trial chamber is now multi-story, leaning downward (plannednotes #24, phase 2).** Two new jigsaw pieces make the
  chamber descend into the deepened island instead of sprawling flat:
  - **`descent`** — a staircase corridor whose entrance (`room_door`) is at the top floor and whose exit
    (`chamber_edge`, redrawing the rooms pool) is a full storey (5 blocks) LOWER at the far end, so the jigsaw seats the
    next piece a level down. Its exit box sits beyond the parent's footprint, so it never overlaps the parent (the
    vertical-jigsaw hazard, STRUCTUREPLAN #28). Copper-bulb lit, aged-copper palette.
  - **`end`** — a climactic 7×7 chamber capped with an **ominous vault** + a breeze spawner, terminal, that ends a branch
    on a big reward (vanilla puts ominous vaults in both the atrium and the end).
  Both added to the `trial_chamber/rooms` pool (`descent` weight 2, `end` weight 1). Gametests
  `trialDescentDropsALevel` (entrance sits above the exit + the exit redraws the pool) and `trialEndRoomHasOminousVault`
  guard them on both nodes. The trial island was already deepened in v0.189.0 to hold the extra levels.
  *(Phase 3 — greebling — to follow; the in-world multi-level / vanilla-compare read is yours.)*

## [0.189.0] - 2026-07-02

### Changed
- **Trial chamber — vanilla aged-copper look, bigger & on a deeper island (plannednotes #24, phase 1 of the redesign).**
  Reworked the pieces toward the real trial-chamber feel and set up for a multi-story downward layout:
  - **Aged-copper palette:** `TrialChamberTemplates.mix()` is now tuff-brick dominant with the **waxed weathered/oxidized
    copper** family woven in (copper + cut copper + chiseled + copper grate) — the signature green-teal patina, waxed so
    it never changes — replacing the old bright cut-copper mix.
  - **Copper-bulb lighting:** the plain hanging lanterns are replaced by lit **waxed copper bulbs on chains**
    (`ceilingLamp`), and a **cut-copper stair crown cornice** (`crownCornice`) trims the wall-tops.
  - **Bigger & taller:** the hub is now a 9×9 two-storey **atrium** (was 7×7); rooms are 7×7 chambers (was 5×5); the
    corridor is 5×7 (was 5×5). Doorways are 3 tall.
  - **Deeper/wider island:** the purpose-built trial island grew to radius 24–30 with an uncapped teardrop underside
    (~25–31 deep at the centre) and `sink` 7→10 / `pad` 10→14, so the taller chamber (and the coming downward levels)
    fit entirely under the surface.
  Regenerated the 7 trial-chamber `.nbt`; gametests updated (atrium boss/vault + copper-bulb lighting), both nodes green.
  *(Phase 2 — descent staircases + a lower level of chambers + end room — and phase 3 — greebling — to follow. The
  in-world vanilla-compare is yours.)*

## [0.188.0] - 2026-07-02

### Added
- **Cypress swampland villages grow as a stilted overwater bayou (BWGSWAMPVILLAGEPLAN #73).** The three cypress village
  bands (`biomeswevegone_{hamlet,trade_post,village_center}.json`, biomes `cypress_swamplands`/`cypress_wetlands`) now
  carve a broad **island-filling** shallow swamp (the #64 `pond` lever, `radius 24` / `extent 0.9` so the water covers
  almost the whole island, leaving only a thin walkable rim), sit on a `mud` surface, and stand the village on stilts +
  plank boardwalks over the open water — a stilted build **skips the levelled pad entirely**, so there is no dry
  "footing" disc displacing the water under the centre. The pond is **`contained`** (a new `Pond` flag): like a river it
  walls its un-backed rim into a lip instead of sheeting off, so a near-island-filling lake stays hemmed in bar a few
  deliberate waterfalls. The village-center cypress band gets its **own single-island `shape`** (radius 15–17, no
  `cluster_offsets`) so it stops inheriting the base 3-island cluster.
  New engine, data-driven via a `stilt_height` on `JigsawConfig`:
  - **`PathSurfacer.supportStilts`** hangs wooden legs from a lot floor down *through the water* to the bed (unlike the
    dirt/trestle passes, which stop at the water surface); **`resolveStilted`/`boardwalk`** render the street-marker lanes
    as plank decks on sparse pier posts, **railed only along their open-water edges** — never on a lane tile (kept
    walkable) and never on a solid block (a house floor/plaza the walkway meets), so a rail can neither overwrite a house
    nor fence a road shut. Legs/decks/rails use BWG willow (oak fallback when BWG is absent, so CI stays BWG-free). A
    lifted stilted build also clears the island's surface decoration so a tree can't root below and grow up into a house.
  - **`stilt_height`** (jigsaw config) seats the build that many blocks above the pad so its floors clear the water and
    triggers the stilt/boardwalk passes; the three cypress bands set it to 2. It is the in-game tuning knob for floor
    clearance (alongside the pond `extent`).
  Also from the in-game passes: **`PathSurfacer` strips a tree trunk/canopy left over any resolved path tile**
  (`clearCanopyAbove`) — trees are placed before structures, so a road laid across a tree column otherwise left the
  trunk floating on the road (fixes trees-on-roads in **all** villages, not just the swamp; trees in the gaps stay). The
  **cypress village-center island is now huge-sized** (its `shape` uses the huge-tier radius 24–30 / `top_dome` 2–3 /
  `max_under_depth` 18, pond `radius` 40 so `extent` governs), so far more of the village sits on-island. And **stilts no
  longer dangle into the void** — `stiltDown` places no leg where no bed is found within its 8-block search, so a stilt
  only rests on its own island (never a stub into nothing or a reach down to another island).
  Gametests `pathSurfacerStiltsDescendThroughWater` + `pathSurfacerBoardwalksOverWater` (+ the path/resolve test) guard
  the mechanism on both nodes. The other five village styles are untouched (bar the shared tree-on-road fix). Inert
  without BWG (cypress biomes never match). *(The over-water look + the exact `stilt_height`/`extent` are an in-world
  tuning pass — throw a cypress village seed to sign off.)*

## [0.187.0] - 2026-07-02

### Fixed
- **Village front doors sit flush with the outside wall now, not recessed inward (BWGVILLAGEPLAN #72).** The Phase-5
  in-game sign-off flagged that BWG-village front doors "face inward" — a closed door with `FACING=NORTH` on a `z=0`
  front wall renders on the cell's interior (`+Z`) edge, leaving a recess on the street side. Flipped the front-door
  `FACING` `NORTH → SOUTH` (the closed panel now sits on the exterior `−Z` edge, flush with the wall) everywhere the
  shared pattern occurs: `BwgVillageTemplates` (`door()` helper + porch cottage — all six BWG styles), `TradePostTemplates`
  (the shop shell, great hall and blacksmith — all four biome variants), `VillageCenterTemplates` (the four plaza halls)
  and `RareStructureTemplates` (the evoker cell). `HamletTemplates` already oriented its doors correctly (it picks
  `SOUTH`/`NORTH` by which wall the door is on) and was left untouched. Regenerated the 163 affected door-bearing
  `.nbt` on the 1.21.1 node; gametests still green on both nodes (149 on 1.21.1, 158 on 26.1.2). *(In-world visual
  sign-off still yours.)*

## [0.186.0] - 2026-07-02

### Changed
- **Wet-wood islands: the water feature is now a broad shallow swamp/marsh, not a deep round pond (BWGPLAN #64).** The
  four AQUATIC wet-wood bands (cypress, bayou/willow, white-mangrove, palm) on all three tiers
  (`biomeswevegone_aquatic{,_large}.json` + `biomeswevegone_huge_aquatic.json`) now carve a shallow (`depth: 2`),
  `slope`d marsh with a raised `extent` (0.6 / 0.62 / 0.68 base/large/huge) so the water sheets across the island —
  answering the in-game read that the Huge tier especially "didn't have enough water" and that a deep round pond was the
  wrong idiom for swamp/marsh woods. Extent stays under 0.7 so a wooded dry rim survives for the trees.
- **Wet/semi forest biomes read as real forests now (BWGPLAN #22).** The density pass that lifted the pure-forest bands
  to "real forest" tree counts (v0.170.0) had held the wet/semi biomes back pending an in-game read; that read confirmed
  the level is good, so their primary tree `tries` are lifted to the canonical forest density per tier — **7 / 40 / 120**
  (base / large / huge) — for `flower_forest`, `cherry_grove`, `grove`, `mangrove_swamp`, `swamp`, river banks
  (`#is_river`), `mushroom_fields` and `bamboo_jungle` in `forest{,_large}.json` + `huge_forest.json`. Secondary trees,
  giant mushrooms, spacing, ponds and ground flora are unchanged, so each biome keeps its character (the change is most
  visible on the Huge tier, where e.g. mangrove went 40 → 120). Genuinely open biomes (plains/savanna/beach/desert) keep
  their scattered counts.

### Fixed
- **Wet-wood zero-tree floor: an island that asked for trees can no longer come up bare (BWGPLAN #65).** The
  `forceOneTree` last-resort guarantee now grades a real planting clearing (a 5×5 dirt pad under a tall air column)
  before placing, instead of clearing a single block — enough room for the big multi-block NBT trees BWG uses (willow,
  cypress), which silently failed to fit against the packed rim and left small/huge wet-wood islands with zero trees.
  Runs only when every normal site already failed, so a healthy island is untouched. Base-tier tree `tries` on the
  wet-wood bands also lifted 4 → 6. Gametest `biomeswevegoneWetWoodPondsAreShallowMarshes` (both nodes) guards the
  shallow-marsh config; the tree-count floor still wants an in-game re-throw to confirm (esp. Huge Bayou willows).

### Modpack (Grow-your-own-world)
- **Quest B602 "Prosperity Found" refreshed for the Lush ore source (MYSTICALPLAN #69).** Its text no longer says the
  Mystical Agriculture ores "come from one place" / directs only to an Ancient island — it now leads with the accessible
  **Lush** stone ores (added v0.172.0) and frames Ancient as the richer deepslate option.
- **BWG config coherence pass + bundled-jar refresh (BWGPLAN #23).** Audited the tracked
  `config/biomeswevegone/{misc,mob_spawn,trades,world_generation}.json`: biome injection stays ON, and all 35 BWG biomes
  that a Skyseed band targets are enabled — the only disabled biome, `eroded_borealis`, is targeted by no band and holly
  (its supposed alternate host) is reachable via the enabled `dacite_ridges`, so its `false` is intentional/coherent.
  `mods.txt` bumped from the stale `skyseed-1.21.1_0.179.0.jar` to `skyseed-1.21.1_0.186.0.jar`.

## [0.185.0] - 2026-07-02

### Added
- **Quark island integration Phases 2 & 3 + the myalite End remnant (QUARKISLANDPLAN #71) — completes the Quark island work.**
  - **Blossom trees on the Forest islands (Phase 2):** a Forest seed over a snowy / swamp / savanna / plains / badlands
    biome now has a chance of a **blossom-grove** variant that mixes in Quark's blue / lavender / orange / yellow / red
    blossom trees and drops their **saplings** — Quark's own biome map, across all three forest tiers
    (`quark_forest{,_large,_huge}.json`). Bands selector-MERGE into the base bands (append a variant) so the normal tree
    still appears.
  - **Ancient Tomes in structure-island loot (Phase 3):** Quark's tome loot tables now include the **Trial Chamber**
    reward chests (`trial_chambers/reward` + `_ominous`) and re-enable **Nether fortress** chests, so tomes drop in the
    matching structure islands (`quark-common.toml`).
  - **Myalite on the End form (Phase 1 remnant):** the End form of the rocky & ancient islands now veins **myalite**
    (Quark's End-flavoured stone).
  - All extras only (no seeds); inert without Quark. Gametests `quarkBlossomBandsMergeOntoForestTiers` /
    `quarkMyaliteReachesEndForm` (both nodes).

## [0.184.0] - 2026-07-02

### Added
- **Quark materials now enrich the Rocky & Ancient mining islands (QUARKISLANDPLAN #71, Phase 1).** New first-party
  `theme_override`s add Quark stone types as mineable veins — **limestone + jasper** on Rocky, **jasper + shale** on the
  deepslate-bodied Ancient (both across base/large/huge tiers) — plus a rare **blue-corundum geode** deep in the core.
  Extras only (no dedicated seed); inert without Quark (unknown ores are skipped before any RNG, so generation is
  byte-identical). Gametests `quarkStonesCompatTargetsRocky` / `quarkStonesCompatTargetsAncient` (both nodes).

### Fixed
- **Exotic Woods guide entry: the stale "Eleven wood families" line is corrected** — the Forest seed now grows **twenty**
  wood families, and the entry's list is updated to match (`exotic_biomes.json`).

## [0.183.0] - 2026-07-02

### Fixed
- **The void-death Totem shrine now only ADDS blocks — it never overwrites an island.** If you fell straight down
  through an island, the shrine at the island band could replace that island's blocks. The shrine now fills only air
  cells, and the totem rises to the first clear cell (its own space + the block above), so it's never relocated into
  solid blocks. No effect on the common case (a totem spawned in open void).

## [0.182.0] - 2026-07-02

### Added
- **Quark's Totem of Holding now works in the void (QUARKPLAN).** On a normal death the totem spawns where you die, but
  a void plunge dropped it at the bottom of the world — floating in empty space, unreachable without flight. When a
  freshly-spawned `quark:totem` lands below y50 (a void death), Skyseed keeps its x/z (so it stays where you fell and
  Xaero's death waypoint still points at it), raises it to the island band, and builds a small **lit shrine** under it:
  a 3×3 stone-brick platform with a glowing centre and four soul-lantern posts — a solid, spawn-proof pad you can bridge
  across to, and a beacon visible against the void. Decoupled from Quark (matched by entity id, no-ops if Quark Oddities
  is absent) and only fires on Skyseed worlds.

## [0.181.0] - 2026-07-01

### Added
- **Every villager profession is now obtainable in village islands (vanilla and BWG).** The shop roster was missing
  four professions; added **armorer** (blast furnace), **cleric** (brewing stand), **weaponsmith** (grindstone) and
  **leatherworker** (cauldron). With these + the forge (toolsmith), all 13 vanilla professions can appear. Applies to
  the vanilla trade post/village-center AND all six BWG styles (one shared shop builder). The animal-pen trough became
  a flush **water basin** (freeing the cauldron for the leatherworker so it isn't miscounted). New gametest
  `village_offers_every_profession` (both nodes).

### Fixed
- **The multi-storey tower house's loft ladder no longer breaks on a glass pane.** The ladder mounted against the
  back-wall centre column, which held a window; that column is now solid (windows moved to the side walls) and the mid
  floor gets a proper shaft hole so the loft is reachable. **The same glass-mounted-ladder bug in the vanilla Hamlet
  cottage** was fixed too (back window offset off the ladder column).
- **The smithy/forge is less cramped — the smithing table no longer blocks the bed.** Moved it one column over (out of
  the bed's column) in both the BWG forge and the vanilla blacksmith.
- The weaponsmith's grindstone is placed **floor-attached** (the default state is wall-attached and would pop free).

## [0.180.0] - 2026-07-01

### Fixed
- **BWG village shrine hall (the "temple") no longer has a freestanding door in its aisle.** The shrine hall is an
  open pillared colonnade (no walls), so the door at its front entrance stood alone in the open — "a door where you
  don't expect a door." Removed it; the open colonnade front is the temple entrance. Applies to all six styles
  (one shared builder). Regenerated the six `shrine_hall.nbt`.

## [0.179.0] - 2026-07-01

### Added
- **BWG villages — a variety pass across all six styles (BWGVILLAGEPLAN Phase 4).** More houses and decorations, so a
  grown BWG village reads less repetitive: **two new house shapes** (a porch cottage with a covered awning + a 7×5
  longhouse), a **HIP roof** on some shops (fisherman/butcher) alongside the gable/flat/stepped ones, and **three new
  decoration plots** — an **animal pen** (fenced paddock + hay + trough), a **market stall** (striped awning +
  produce), and a **grove** (a dense bed of the style's signature flora: pumpkins / mushrooms / aloe / anemones /
  lily-of-the-valley …). All are palette-driven, so every style gets them in its own blocks; they join the surplus-lot
  `fillers` pool. Gametest `bwg_village_decor_variety` (both nodes) asserts the signature flora + the new hay
  decorations actually place.

## [0.178.0] - 2026-07-01

### Added
- **BWG villages — the Hamlet and Village-Center tiers, all six styles (BWGVILLAGEPLAN Phase 3).** A **Hamlet** seed
  over a BWG village biome now grows that style's little green hub with 1–2 of its shops; a **Village Center** seed
  grows the big dense cluster village (4–6 shops, an iron golem, the anvil centerpiece) — both in that biome's BWG
  blocks, reusing the same per-style piece sets as the trade post (no new templates). Wired via
  `theme_override/biomeswevegone_hamlet.json` + `biomeswevegone_village_center.json` (6 bands each) + a per-style
  `hamlet_start` pool pointing at the existing `hamlet_hub`. Inert without BWG. All three village tiers now cover all
  six styles. Gametests `bwg_hamlet_and_center_bands_wired` + `bwg_hamlet_and_center_assemble` (both nodes).

## [0.177.0] - 2026-07-01

### Added
- **BWG villages — all six styles at the Trade Post tier (BWGVILLAGEPLAN Phase 2).** The remaining five styles join
  the Skyris pilot: **Forgotten** (overgrown mossy-stone-brick ruin + florus wood, over `forgotten_forest`),
  **Pumpkin Patch** (dark-oak & dacite, pumpkins, over `cika_woods`/`pumpkin_valley`), **Red Rock** (red-rock-brick
  adobe + baobab + cattail-thatch roofs, over `red_rock_valley`), **Salem** (colonial witch-hazel + stone + gray glass,
  over `weeping_witch_forest`), and **Swamp** (stilted willow/cypress + thatch + mushrooms, over
  `cypress_swamplands`/`cypress_wetlands`). Each is a full per-style piece set (8 pools + 27 templates) in that biome's
  real BWG 2.6.0 blocks, dressed outdoors with that biome's BWG trees + flora. Several styles are largely vanilla
  (forgotten = vanilla mossy-stone-brick + florus accents; pumpkin_patch = vanilla dark-oak + BWG dacite) — the
  hermetic engine mixes vanilla and BWG blocks per cell. Inert without BWG.
- `Style` gained per-style `bookshelf` (the librarian's) and signature `flora` (garden/plot decoration — pumpkins,
  aloe, anemones, mushrooms, …) slots. Gametests `bwg_all_village_bands_wired_on_trade_post` (all 6 bands wired to
  their pools) + `bwg_village_styles_assemble` (each style's pool assembles buildings on a flat pad), both nodes.

## [0.176.0] - 2026-07-01

### Added
- **BWG villages, pilot: the Skyris style (BWGVILLAGEPLAN).** Throw a **Trade Post** seed over
  `biomeswevegone:skyris_vale` and grow a Skyris-styled village — Skyseed's own jigsaw village (the same square →
  streets → capped shops → bed→villager mechanics as the vanilla-biome trade posts) rebuilt in BWG's Skyris block
  palette: skyris wood over white-dacite brick on polished andesite, dark-prismarine trim and light-blue glass, with a
  shrine hall, a smithy, tower + cottage homes, a well, gardens and fields. The block palette + biome mapping were
  harvested from BWG 2.6.0's own village `.nbt`. Inert without BWG (the biome never matches; the BWG-block templates
  are only ever loaded when a village assembles over the biome). The other five styles (forgotten / pumpkin_patch /
  red_rock / salem / swamp) and the Hamlet + Village-Center tiers follow.
- **Hermetic BWG-block structure templates.** `StructureWriter` gained a `modNames` overload: a template can now
  carry `biomeswevegone:` block ids by serialising a vanilla-**analog** block state and swapping in the BWG `Name`,
  so BWG-styled `.nbt` are authored in code with **no BWG on the classpath** (matching the wood/flower bands). New
  `BwgVillageTemplates` (`Mat`-based) authors the Skyris piece set.
- Gametests (both nodes): `bwg_skyris_village_band_on_trade_post` (the theme_override band is prepended + wired to
  `village_skyris/start`) and `bwg_skyris_village_assembles` (the pool assembles on a flat pad with the cap, beds and
  the Skyris-signature vanilla markers — no plains oak). Connector `final_state`s use the vanilla analog so a no-BWG
  assembly logs no jigsaw-replacement errors.

## [0.175.0] - 2026-07-01

### Added
- **A "sprinkle" of BWG flowers on the exotic-wood Forest islands — colour/flavour, not a flower field.** The
  Forest-family BWG bands (`biomeswevegone_forest.json` + `_large` + `huge_`) previously came up all grass and
  fern; each now carries a light ground-cover sprinkle (a few % per column, so trees stay the focus) of that
  biome's *own* signature BWG flora, picked from each biome's real BWG feature list:
  - aspen_boreal → orange daisy; cika_woods → iris; jacaranda_jungle → guzmania; maple_taiga → rose;
    ebony_woods → pink/white anemone; zelkova_forest → kovan flower; weeping_witch_forest → white anemone;
    sakura_grove → japanese orchid; ironwood_gour → california poppy; skyris_vale → fairy slipper + foxglove;
    pale_bog (spirit) → white sage; dacite_ridges (holly) → iris; black_forest (pine) → black rose;
    tropical_rainforest (mahogany) → delphinium; fragment_jungle (rainbow eucalyptus) → protea + delphinium.
  - The two vanilla placeholder flowers became the biome's authentic BWG blooms: enchanted_tangle
    `minecraft:allium` → fairy slipper + cyan rose; forgotten_forest (florus) `minecraft:poppy` → pink daffodil +
    angelica.
  - `baobab_savanna` / `redwood_thicket` keep a bare floor (BWG grows no ground flower there) and
    `cypress_swamplands` is left as-is (its BWG leather-flowers are climbing, not ground, plants).
  - Every flower verified as a real BWG 2.6.0 block; unknown ids resolve to nothing (`Lookup.hasBlock`), so this
    stays inert (byte-identical generation) without BWG installed. Ground flora is per-column, so the 3 tier files
    share identical bands.

## [0.174.0] - 2026-07-01

### Added
- **Millable BWG flowers now grow on islands — the create-otbwg compat finally has inputs (backlog #9, BWGPLAN Step 3).**
  The 94-recipe `create-otbwg-compat` milling datapack did nothing because no BWG flowers spawned anywhere. Two new
  first-party `theme_override` families place them as island ground cover (inert without BWG):
  - **Meadow family** (`biomeswevegone_meadow.json` + `_large` + `huge_`) — 8 BWG floral **grasslands** become
    flower-field islands: `allium_shrubland` (alliums), `amaranth_grassland` (amaranths), `rose_fields` (roses),
    `coconino_meadow` (bellflower/daffodil/anemones/tulips), `orchard` (lollipop/white-allium/yellow-daffodil),
    `prairie` (california poppy), `temperate_grove` (anemones/sages), `firecracker_chaparral` (firecracker bush/poppy/sage).
  - **Lush family** (`biomeswevegone_lush.json` + `_large` + `huge_`) — 3 BWG **jungle** biomes become flora-first
    tropical-bloom islands: `crag_gardens`, `tropical_rainforest`, `fragment_jungle` (begonia/bistort/guzmania/incan
    lily/lazarus bellflower/richea + delphinium/protea/silver-vase/orchid). This is the deliberate Q2 multi-seed
    overlap — `tropical_rainforest`/`fragment_jungle` also grow **trees-first** (mahogany/rainbow_eucalyptus) on the
    **Forest** family; on Lush they are flora-first.
  Every flower is a real BWG 2.6.0 block **and** a `create-otbwg-compat-1.0` milling input — verified against both jars.
  Ground flora is per-column (no tree `tries`), so the base/large/huge tier files share identical bands (a bigger island
  just grows proportionally more flowers). New `biomeswevegone_compat_places_meadow_flowers` +
  `biomeswevegone_compat_places_lush_flowers` gametests (both nodes) assert each band exists and actually places a
  `biomeswevegone:` flower as ground cover.

## [0.173.0] - 2026-07-01

### Added
- **Every BWG plank is now obtainable — the last 5 growable woods shipped (closes the plank-coverage gap, backlog #63).**
  A jar audit found only 19 of BWG 2.6.0's 25 planks were reachable via the island loop. The 5 remaining **growable**
  woods now get their own bands on the **Forest** family (`biomeswevegone_forest.json` + `_large` + `_huge`), each
  keyed to the wood's **dedicated** configured feature (not a biome-mixed `*_trees` selector) so a single clean plank
  drops: **florus** (`forgotten_forest` → `florus_trees`), **holly** (`dacite_ridges` → `holly_trees`), **pine**
  (`black_forest` → `pine_tree1` + `pine_tree2` — there is **no** `pine_trees` aggregate in 2.6.0), **mahogany**
  (`tropical_rainforest` → `mahogany_trees`), **rainbow_eucalyptus** (`fragment_jungle` → `rainbow_eucalyptus_trees`).
  All ids verified against `Oh-The-Biomes-Weve-Gone-NeoForge-2.6.0.jar`. The `#skyseed:exotic_woods` reveal tag (for the
  BWG-gated guide entry) gains the 5 new planks. Still inert without BWG (unknown ids never match → byte-identical
  generation). Extended the `biomeswevegone_compat_prepends_forest_bands` gametest (both nodes) to lock the 5 new
  biome→feature keys.

### Notes
- **fir is intentionally non-growable.** BWG 2.6.0 ships `fir_planks` + `fir_sapling` but **no configured fir tree
  feature** and no biome tree-selector references fir, so there is nothing worldgen can grow — it is deliberately left
  out of the bands and the reveal tag (a gametest guards that no band references a `fir_*` feature). 24 of 25 planks are
  now island-obtainable; fir is the documented exception.
- **Spirit-band in-game failure (#66) diagnosed — no code/data change needed.** The reported "`pale_bog` seed → oak &
  birch, no spirit" is logically impossible from a *matched* `pale_bog` band: a matched biome override **replaces** the
  island's variants (verified in `IslandGenerator.eff`), so the band emits **only** `spirit_trees` and can never yield
  oak/birch. `biomeswevegone:pale_bog` (biome) and `spirit_trees` (feature) both exist in the jar, the band is
  prepended + gametest-asserted, and spirit uses the **same** `ohthetreesyoullgrow:tree_from_nbt_v1` feature type as its
  working siblings (enchanted/skyris). The oak/birch result therefore means the seed **wasn't over `pale_bog`** (the
  test report self-contradicts with "pale_bog → white mangrove") — a re-test/biome-reachability item, not a defect.

## [0.172.0] - 2026-07-01

### Added
- **Mystical Agriculture ore on the Lush island (the accessible bootstrap source).** New first-party `theme_override`
  (`mysticalagriculture_lush.json` + `_large`/`_huge`, inert without MA) puts the **stone** `mysticalagriculture:inferium_ore`
  + `prosperity_ore` on the Lush island's stone core — the "natural home" MYSTICALPLAN always intended. The **Ancient**
  island keeps the richer **deepslate** variants, so the two form a deliberate pair: Lush = accessible mid-game stone tier,
  Ancient = deep richer tier. Closes the plan-vs-repo gap where only the deepslate-on-Ancient half had shipped. (These
  top-level ores stay off the Lush End/Nether forms — those are off the theme's overworld home dimension, so they fall to
  the neutral empty-ore default and the End "clean platform" island stays empty.) New `mystical_agriculture_compat_targets_lush`
  gametest (both nodes) asserts the stone ores are added and the deepslate variants are *not* (guarding the split).

## [0.171.0] - 2026-07-01

### Added
- **BWG wet-woods + fantasy-woods islands finalized (ids verified against BWG 2.6.0).** The wet-woods bands on the
  **Aquatic** family (water-first: cypress, willow, white-mangrove, palm — big pond, trees secondary) and the
  fantasy-woods bands on the **Forest** family (trees-first: enchanted, skyris, spirit, plus a cypress multi-seed demo)
  ship for real — every `biomeswevegone:` biome / configured-feature id was confirmed against
  `Oh-The-Biomes-Weve-Gone-NeoForge-2.6.0.jar`. Throw an Aquatic seed over `cypress_swamplands` for a water-first cypress
  pond; throw a Forest seed over the same biome for a dense cypress grove — the deliberate per-seed-priority demo. Still
  inert without BWG (unknown ids never match → byte-identical generation).

### Fixed
- **Corrected several guessed BWG ids in the wet/fantasy wood bands** (they had been drafted before a jar was available):
  willow now grows via the **`bayou`** biome's **`bayou_trees`** feature (there is no `biomeswevegone:willow_trees`);
  white-mangrove is keyed to the dedicated **`white_mangrove_marshes`** biome (not `pale_bog`); and **spirit** wood
  *is* seed-growable after all — it grows in **`pale_bog`** (there is no `spirit_woods` biome). Palm keeps the sandy
  **`rainbow_beach`** biome (BWG injects `palm_trees` into vanilla beach via a biome-modifier, so a BWG biome hosts it here).
- **`#skyseed:exotic_woods` reveal tag plank ids corrected.** Dropped the non-existent `#biomeswevegone:planks` reference
  (BWG feeds the vanilla `#minecraft:planks` tag; referencing that would wrongly fire the guide reveal on vanilla planks),
  fixed `white_sakura_planks` → `sakura_planks`, and split `enchanted_planks` into the real `blue_enchanted_planks` +
  `green_enchanted_planks`. All 19 exotic-wood planks are now listed explicitly so the BWG-gated "Exotic Woods" guide
  entry reveals correctly.

### Tests
- New gametest `biomeswevegone_compat_prepends_aquatic_bands` (mirrors the forest one for the wet-woods tier) and an
  extended forest test that locks in the corrected ids (spirit → `pale_bog`/`spirit_trees`, willow → `bayou_trees`,
  white-mangrove → `white_mangrove_marshes`) and guards against the old nonexistent-biome guesses regressing.

## [0.170.0] - 2026-06-30

### Added
- **First-party Oh The Biomes We've Gone compat (ships with Skyseed, inert without BWG).** A `theme_override` adapts the
  **Forest** island (+ large/huge) to **11 BWG wood biomes** — aspen, baobab, cika, jacaranda, maple, ebony, redwood,
  zelkova, witch-hazel, sakura and ironwood: throw a Forest seed over one (they sit in the void's biome layout via the
  multi-noise overworld preset) and the island grows that biome's BWG trees instead of vanilla oak. Like the Create/MA
  compat, every `biomeswevegone:` id is unknown without BWG, so the bands never match and generation stays byte-identical.
  Wet woods (cypress/willow/mangrove/palm) and the fantasy woods (enchanted/skyris/spirit) are held for the
  concentrate-vs-distribute and dedicated-seed decisions in `BWGPLAN.md`.
- **Optional / random water features (`pond.chance` + `pond.river`).** A pond can now be carved only part of the time
  (`chance`) and, when it is, be a 50/50 pick between the pool and a `river` alternative. The **Huge Forest** uses it for
  a **25% lake / 25% river / 50% dry** roll (a dry island just fills with more trees). A plain pond (chance 1, no river)
  is unchanged and consumes no extra RNG, so every other theme stays byte-identical.
- **Rivers are walled in and never sheer.** Implements the long-planned river-to-rim follow-up: a river's banks always
  soften (a river never rolls the steep variant a pond can), and where it runs to the island edge it is walled into a
  contained channel — leaving only ~1-in-4 coarse rim stretches open as deliberate waterfalls, rather than sheeting off
  all along its banks. Applies to every river (forest / aquatic / huge forest); pond carving is unchanged and RNG-identical.

### Changed
- **`theme_override` biome bands now take precedence over the base theme's bands (prepend, not append).** A patch band
  whose selector matches no base band is prepended ahead of the base bands so it wins the first-match. A modded biome is
  typically transitively under one of a base theme's vanilla `#is_*` catch-alls (BWG's biomes are in `#is_forest` via
  `#biomeswevegone:forest`), so the previous append left such a band silently shadowed — prepending is what lets a
  third-party / modpack `theme_override` actually adapt an island to its own biome without editing Skyseed's base themes.
- **Auto debug seeds now cover `theme_override` biome bands.** `ThemeScanner` scans `theme_override/` too, attributing
  each added band's debug seed to the override's `target` theme — so the BWG wood biomes get their debug seeds (force a
  Forest island to that biome) without the bands living in the base theme. (Previously only base-theme bands produced
  debug seeds, so the BWG ones were missing.)
- **Denser forests on the large/huge tiers.** Forest-character biomes — vanilla `#is_forest`/dark/birch/taiga/jungle and
  the BWG wood biomes — get much higher tree `tries` on the large and huge Forest islands so they read as real forests
  rather than grassland-with-trees; genuinely open biomes (plains, savanna, beach, desert) keep their scattered counts,
  and the BWG bands (previously flat across tiers) now scale per tier.
- **Rounded banks on the deep lakes.** The deep (depth ≥ 4) water pools — the Huge Forest central lake, the Large
  Aquatic ponds, and the Large Lush pond — get `pond.slope: true` (a basin that shallows to the shore) instead of a
  sheer drop. Shallow base ponds (depth ≤ 3) and the contained lava lagoons keep their steep edge.

## [0.169.0] - 2026-06-30

### Added
- **First-party Mystical Agriculture compat (ships with Skyseed, inert without MA).** Theme-overrides put MA's ores on
  the islands that otherwise can't generate them in the void: **deepslate inferium + prosperity** on the **Ancient**
  island (+ large/huge) — the mid-game bootstrap, since prosperity ore has no mob-drop and must be mineable somewhere —
  and **soulium** on the **Nether Soul** island (+ large) for the Soulium-Dagger mob-essence path. Like the Create-zinc
  compat, the unknown ores are skipped before any RNG, so generation stays byte-identical without MA installed. New
  gametests assert the ores land on the resolved `ancient` and `nether_soul` themes.

## [0.168.0] - 2026-06-30

### Fixed
- **Guide: Large Forest craft-advancement name.** The overworld Large Forest's craft advancement was misnamed
  `craft_large_forest` (reversed) while every other reference uses the `<biome>_large` convention, so the guide's
  `skyseed:craft_forest_large` page reference dangled and never resolved. Renamed the file to `craft_forest_large.json`
  to match the convention, the recipe (`forest_large_skyseed`), and the `reveal_forest_large` / `gathered_forest_large`
  siblings. No logic change — the advancement still triggers on crafting the seed.

## [0.167.0] - 2026-06-29

### Fixed
- **Guide: Huge island gating description.** The Huge Forest guide entry claimed Huge islands require *"both the Nether
  and the End"* — inaccurate: the recipe needs only a Large seed ringed with an Ender Pearl and Blaze Powder, all
  obtainable with **Nether** access (no End trip). Reworded to match the other `huge_*` entries and note the ingredients
  come from the Nether. The `reveal_huge_*` unlock check was already correct (it only requires the matching Large seed),
  so no logic changed. (Patchouli guide, which is the 1.21.1 backend; Modonomicon content is not yet authored.)

### Added
- **Theme overrides — a datapack merge layer so the modpack or other mods can extend Skyseed islands without editing
  the base themes.** New `skyseed:theme_override` datapack registry: drop a `data/<ns>/skyseed/theme_override/*.json`
  naming a `target` theme plus any theme fields, and they're merged in at resolution time — **list** fields (ores,
  mobs, variants, animals, rare_structures, dimensions) **append**, and **biome_overrides merge by selector** (a patch
  band keyed to an existing band's biomes / Y-range / dimension injects its ores into that band; otherwise it's added as
  a new band); **optional scalars** (shape, palette, pond, jigsaw, lava, twin, ladder_shaft, fizzle, caves) **replace**.
  E.g. a Create-compat patch adds `create:zinc_ore` to the rocky island, including its deep band. With no patch
  targeting a theme the base is returned unchanged, so generation (and the golden master) stays byte-identical. New
  gametests cover the append, the no-op, and the band-merge.
- **First-party Create compat (ships with Skyseed, inert without Create):** zinc on the mining islands — `create:zinc_ore`
  on the **rocky** family (rocky / rocky_large / huge_rocky, mirroring their copper — *plus* `create:deepslate_zinc_ore`
  band-merged into each one's deep `max_y:8` table so growing low still yields zinc) and `create:deepslate_zinc_ore` on
  the deepslate-bodied **ancient** family (ancient / ancient_large / huge_ancient). Unknown ores are skipped before any
  RNG ([OrePlanner](src/main/java/dev/gemberkoekje/skyseed/worldgen/OrePlanner.java)), so a no-Create world generates
  byte-identically; with Create installed, zinc appears alongside copper at every depth. Surface biomes and the
  trial-chamber (its copper is structural) are intentionally left out.

## [0.165.0] - 2026-06-29

### Added
- **`skyseed:void` chunk generator** — a noise generator (terrain stays pure void via the noise settings) that
  **skips biome-feature decoration** in the overworld/Nether and **suppresses natural structures in every dimension**.
  Fixes TerraBlender biome mods (BYG/BWG/Terralith…) leaking their features at the void floor (~y=-64): those mods
  inject biomes into the vanilla `multi_noise` source Skyseed reads for island theming, and the biomes' features were
  decorating over the void. Also makes the world-creation "Generate Structures" toggle moot — structures are grown from
  Skyseed seeds, never generated. All three dims use it (overworld/Nether `skip_decoration: true`; the End keeps
  decoration so its central island still forms). Affects only newly-created worlds. *(Works on both build nodes; the
  only node difference is 26.1.2's `createStructures` 6th param (`ResourceKey<Level>`), handled via a `//?` guard —
  `applyBiomeDecoration` is identical across nodes.)*

## [0.164.0] - 2026-06-28

### Changed
- **Pale Garden biome override extended to the large + huge forest seeds** (was forest-only), with the Creaking folded
  in, and the (26.1.2-only) dedicated Pale Garden seed removed. The pale content ships to both nodes but is INERT on
  1.21.1 (every pale id is unknown there → skipped), so no functional 1.21.1 change. See [CHANGELOG_26.1.md](CHANGELOG_26.1.md).

## [0.163.0] - 2026-06-28

### Fixed
- **Guide entries are gated by their reveal advancement again** (both nodes) — only relevant/unlocked seeds show. 0.158.0
  wrongly dropped the entry-level `modonomicon:advancement` condition; restored. See [CHANGELOG_26.1.md](CHANGELOG_26.1.md).

## [0.162.0] - 2026-06-28

### Changed
- **Trimmed the superfluous found-it explanation from "The Rare Catch" intro** (the "A green [x] turns up under each
  once you've gathered the makings" line) — players notice the checkmarks without being told. Shared Patchouli source,
  so both guide backends drop it.

## [0.161.0] - 2026-06-28

### Fixed
- **The Modonomicon guide really stops showing "found it!" now** (both nodes). The false "found it!" was the page-level
  `[x] … found it!` checklist in "The Rare Catch", whose pages are gated by a page-level `advancement` Modonomicon
  doesn't honour; `generateGuide` now drops those gated progress pages from the Modonomicon book (Patchouli keeps them).
  See [CHANGELOG_26.1.md](CHANGELOG_26.1.md). (0.158.0 dropped the wrong layer — the entry-level condition.)

## [0.160.0] - 2026-06-28

### Fixed
- **1.21.1 client no longer crashes at startup** with `IllegalArgumentException: Side-loaded models must use the
  'standalone' variant`. The 0.157.0 guide-icon fix registered the model via `ModelEvent.RegisterAdditional` with the
  `inventory` variant, which that event rejects (a hard startup crash). It now registers the `standalone` variant
  (`skyseed:item/guide`) and bridges it to the `inventory` key Modonomicon's book renderer looks up, in
  `onModifyBakingResult`. The guide book still shows the Skyfarer's Almanac.

## [0.159.0] - 2026-06-28

26.1.2-only fix (see [CHANGELOG_26.1.md](CHANGELOG_26.1.md)): the seed throw wind-up animation. **No 1.21.1 change** —
1.21.1's `UseAnim.SPEAR` is already the correct raise-to-throw animation.

## [0.158.0] - 2026-06-28

### Fixed
- **The Modonomicon guide no longer shows "found it!" on entries nothing has been found for.** The generated
  Modonomicon book (on both nodes) no longer translates Patchouli's per-entry `advancement` to a
  `modonomicon:advancement` condition — Modonomicon rendered it as an always-met completion flag. Entries are now
  always visible. (The Patchouli book keeps reveal-on-found.) See [CHANGELOG_26.1.md](CHANGELOG_26.1.md).

## [0.157.0] - 2026-06-28

### Fixed
- **The Modonomicon guide book shows the Skyfarer's Almanac icon** instead of a missing-texture placeholder. The book's
  `model: skyseed:guide` points at a model with no registered item behind it, so 1.21.1 doesn't bake it by default; a
  `ModelEvent.RegisterAdditional` handler now force-bakes `MRL(skyseed:guide, "inventory")` — exactly the model
  Modonomicon's 1.21.1 book renderer resolves (`getModel(new ModelResourceLocation(book.getModel(), "inventory"))`).
  (On 26.1.2 the generated `items/guide.json` definition already covers this, so the handler is 1.21.1-only.)

## [0.156.0] - 2026-06-28

26.1.2-only runClient fixes (see [CHANGELOG_26.1.md](CHANGELOG_26.1.md)) — the `test_instance` handshake hang, the
1.21.5+ item-model definitions, and the obsolete loot-modifier index. **No 1.21.1 change** (1.21.1 already loads item
models the old way and needs the GLM index). The 1.21.1 guide-book icon is fixed separately in 0.157.0.

## [0.155.0] - 2026-06-28

### Changed
- **Multi-version build scaffolding (Stage 2a).** The build is now per-node under Stonecutter: a second target node
  (`26.1.2`) joined the matrix, and MC / NeoForge / Java / Parchment / Patchouli are selected per node from
  version-keyed root `gradle.properties` (by `project.name`). **No gameplay change to the 1.21.1 build** —
  behaviour-preserving, 126 gametests pass, and the 26.1.2 node configures lazily so the 1.21.1 workflow is untouched.
  The changelog was split into this file + `CHANGELOG_26.1.md`. (The 26.1.2 compat-compile is in progress — see
  `REFACTORPLAN.md` "Stage 2 in detail".)

## [0.154.0] - 2026-06-27

### Changed
- **End City detailing pass (part 2) — the rest of the structure.** Carried the same vanilla End-City language onto
  the secondary masses: the fat tower and the bridge-reached wings now wear the purpur-pillar pilaster bays and tall
  2-high magenta windows of the main tower, and the bridges get end-rod lamps along their rails. Cosmetic only (same
  footprints and connectors). The End ship was already vanilla-styled (mast, dragon-head bowsprit, brewing stand), so
  it's left as is. 126 gametests pass.

## [0.153.0] - 2026-06-27

### Changed
- **End City detailing pass (part 1) — less blocky.** Broke up the flat purpur faces of the main mass: the stacked
  tiers and the base section now carry purpur-pillar pilasters at each wall's quarter points (splitting the 9-wide
  face into vertical bays), with taller 2-high magenta windows centred in the bays; the slender side spires get
  pillar grain on their corners. Cosmetic only — same footprints, connectors and overhang geometry, so the jigsaw is
  unchanged. (The fat tower, ship, bridges and wings are left for a follow-up pass.) 126 gametests pass.

## [0.152.0] - 2026-06-27

### Fixed
- **End City fat tower ladder no longer blocks the door or traps you.** The fat tower's climbing ladder ran up the
  west wall at z=2 — which is the doorway you enter through, so it sat in the entrance — and its deck exit faced the
  main stack, where a side spire can grow a block off it and seal you on the ladder. Moved the ladder to the east
  wall by the ship: you step in clear through the west doorway, and the exit pops up beside the ship, clear of the
  stack's spires.

## [0.151.0] - 2026-06-27

### Fixed
- **No bald disc on buried huge-rocky islands.** The Huge Rocky island's rare Sprawling Dungeon and Abandoned
  Mineshaft variants levelled a wide flat foundation pad on the mountaintop (`pad` 12 / 10) for structures that are
  in fact fully buried (`sink` 10, only a few blocks tall). Set their `pad` to 0, so the summit keeps its natural
  decorated dome and the structure stays encased underground where you mine down to it.

## [0.150.0] - 2026-06-27

### Fixed
- **Sand and gravel can no longer fall off islands.** A final generation pass guarantees every gravity-affected
  block (sand, red sand, gravel, the suspicious pair) has a solid block directly beneath it. Any that would hang
  over the void — at the island underside, a deep pond/cave/ladder-shaft floor, or an exposed gravel/clay vein —
  gets its natural base stamped under it (sandstone / red sandstone / stone). Placement is bottom-up, so the base
  lands before the block it holds and nothing drops mid-grow. +1 invariant test (desert / badlands / aquatic); the
  golden-master `water` island re-captured (gained 3 pond-bed supports).

## [0.149.0] - 2026-06-27

### Changed
- **Aquatic Large swampifies for the witch hut.** The witch-hut rare structure rolls on Aquatic Large in both
  `swamp` and `mangrove_swamp`, but the theme only had a `swamp` biome override — over a mangrove swamp it fell back
  to the base lake (grass, oak, blue orchid), so the hut sat on a clean lake. Added a `mangrove_swamp` override (mud
  surface, `skyseed:mangrove` trees, lily pads, frogs) so that island comes up as a proper bog, and enriched the
  existing `swamp` override with moss patches and brown mushrooms for more swamp character.

## [0.148.0] - 2026-06-27

### Changed
- **Ocean ruin sits flush.** The Aquatic island's rare ocean ruin now seats two blocks lower (`sink: 2` on its
  jigsaw config), so the flooded basin's water surface lines up with the island instead of perching a course or two
  above it. The broken top wall course and the snapped pillars still poke out, as intended.

## [0.147.0] - 2026-06-27

### Added
- **Stone-type Rocky islands.** The Rocky line (small / Large / Huge) now rolls a weighted stone-type look: normal
  stone stays the common case, with diorite, granite, andesite, and tuff variants that re-skin the *whole* body — so
  mining one actually yields that block, not a stone island wearing a diorite skin. The theme `Variant` codec gains
  `fill_override` / `core_override` (alongside the existing `surface_override`) to swap the whole body; the deepslate
  and snowy bands set their own `variants` so a stone-type roll can't override their palette/ores. These stone
  alternatives didn't generate anywhere in Skyseed before (they were only craftable, via Nether quartz). +1 test; 125 pass.

## [0.146.0] - 2026-06-27

### Changed
- **Bastion layout variety (SKYJIGSAWPLAN Phase 5).** The three walled bastion variants (treasure / housing / remnant)
  now carry an outward wall connector that may sprawl a chain of small ruined `courtyard` yards out over the void via
  the new `bastion/courtyard` pool (or roll empty), so a bastion varies its footprint instead of landing as one fixed
  unit. Jigsaw depth 1 → 2 (the dedicated bastion seed + the three bastion-biome Large-Nether rares). +1 test; 124 pass.

## [0.145.0] - 2026-06-27

### Changed
- **Trial Chamber layout variety (SKYJIGSAWPLAN Phase 5).** Added a connective `gallery` corridor to the chamber's
  rooms pool — it mates the hub like a room but re-draws the rooms pool from its far end, so trial rooms now chain
  through corridors instead of only spoking off the hub. Jigsaw depth 2 → 3 (dedicated seed + the huge-badlands rare).
  +1 test; 123 pass.

## [0.144.0] - 2026-06-27

### Changed
- **End City jigsaw — Phase 5: detailing pass; the conversion is complete (SKYENDCITYPLAN).** Every overhanging tier
  and the roof now bevel their lip underside with a **corbel** ring of upside-down purpur stairs (the iconic End City
  overhang look), and the tiers gain an **end-stone-brick foundation course** (floor_a had no brick before; floor_b
  bands extra). +1 test; 122 pass. The End City is now a full vanilla-style jigsaw end to end (Phases 1–5): a base +
  stacking corbelled tiers + a terraced roof, sprouting spire towers and bridges to floating wings, with a guaranteed
  elevated fat-tower ship bearing the elytra.

## [0.143.0] - 2026-06-27

### Changed
- **End City jigsaw — Phase 4: a fat tower bears the ship (SKYENDCITYPLAN).** The interim base-level ship is gone. The
  base now sends a low east arm out to a **guaranteed fat tower** — a wide 5×5 climbable shaft with an internal ladder,
  pushed clear east of the stacking tier lip — and the **End ship** (the guaranteed-elytra chest, dragon-head bow, mast
  + brewing stand) docks level with the fat tower's deck. So the elytra now rides an elevated flying ship you reach by
  climbing the tower, not a hull sitting at ground level. New guaranteed pools `end_city/fat_tower` + `end_city/ship`;
  the main End City test now checks the dragon-head bow rides elevated. 121 pass.

## [0.142.0] - 2026-06-27

### Changed
- **End City jigsaw — Phase 3: bridges to a second section (SKYENDCITYPLAN).** A tier's side branch now throws an
  end-stone-brick **bridge** (railed, with a stepped `bridge_stairs` variant for verticality) out over the void to a
  **`wing`** — a second 7×7 section with its own treasure that stacks its own tiers and may sprout more spires/spans.
  The branch yields a tower, a bridge, or nothing; new pools `end_city/branch` (replaces `tower`) + `end_city/bridge`.
  Spans and wings float over the void by design (the End City look). Spires made a touch taller. +1 test (and the tower
  test hardened to assemble the spire pieces in isolation, dodging the origin-varies flakiness). 121 pass.

## [0.141.0] - 2026-06-27

### Changed
- **End City jigsaw — Phase 2: thin side towers (SKYENDCITYPLAN).** The tiers now branch outward from their lip edges
  into slender 3×3 purpur **spire towers** that cantilever over the void and rise — `tower_base` → `tower_piece`
  (windowed + lit) → `tower_top` (end-rod-crowned cap) — via the new `end_city/tower` + `end_city/tower_piece` pools
  (~43% per side branch, so a city sprouts a few flanking spires). Theme jigsaw depth 5 → 6. +1 test; 120 pass.

## [0.140.0] - 2026-06-27

### Changed
- **The End City is now a full jigsaw, not one box (SKYENDCITYPLAN Phase 1).** Replaced the single purpur box with a
  vanilla-style `end_city` tileset: a base section + stacking **overhanging tiers** (`floor_a`/`floor_b` — an 11×11 lip
  cantilevered over 9×9 walls, the stepped End City silhouette) + a terraced **roof**, chained by vertical up/down
  jigsaw connectors, with magenta-glass windows, purpur-stair parapets and end-rod lighting. The `end_city_treasure`
  chest and the (interim) cantilevered elytra ship ride the base. Theme jigsaw depth 1 → 5. Phases 2–5 (thin towers,
  bridges, a fat-tower ship, detailing) extend the same pools. 119 pass.

## [0.139.0] - 2026-06-27

### Fixed
- **The grand Ocean Monument spawns its guardians again.** Sinking the monument (0.131.0) dropped its water to island
  level, but the aquatic-mob spawn still aimed a block above the pad — where a raised pond's water used to be, now air
  above the flush basin — so every guardian was skipped (the spawn refuses to beach a mob on dry land). The in-water
  spawn now walks down to the actual water column and spawns the mob submerged, which also covers any future sunk tank.
  +1 regression test (119 pass).

## [0.138.0] - 2026-06-27

### Changed
- **The Sprawling Dungeon + Abandoned Mineshaft sit deeper and fully buried.** Their start hubs lost the surface
  stairwell (each is now a 4-branch hub) and sink deeper (`sink` 6 → 10), so there's no visible entrance — you stumble
  on them by digging in (a fun surprise). The dedicated `dungeon_large` island deepened (`max_under_depth` 16 → 22) so
  the descents still fit.

### Fixed
- **The dungeon ladder shaft is climbable now** — a cobblestone block sat directly above the top rung, so you couldn't
  mount or dismount; added a head-clearance block above it.
- **The dungeon staircase is walkable now** — the 45° descent had only 2-tall headroom, so your head clipped the next
  step's ceiling as you walked down; widened to 3-tall headroom. 118 pass (the three start hubs + the staircase + the
  shaft `.nbt` regenerated).

## [0.137.0] - 2026-06-27

### Fixed
- **Dungeon stairs and ladder shafts now only go *down*, never up.** The descending pieces had two self-linking
  connectors, so the jigsaw could enter via the low one and make the stair climb. The descending exit now uses a
  one-way connector name (`skyseed:dungeon_down`) that no ordinary piece targets, so a parent can only ever enter from
  the top — the stair always descends. New `dungeonStairsOnlyDescend` gametest; 118 pass.

## [0.136.0] - 2026-06-27

### Added
- **The dark-oak Mesa Mineshaft — Huge Badlands' rare (SKYDUNGEONPLAN Phase 4; the dungeon plan is complete).** The
  mineshaft tileset is now generated in two palette variants from one geometry: the oak set (`mineshaft/`) and a
  **dark-oak mesa** set (`mineshaft_mesa/`, dark-oak wood + sprinkled gold blocks, à la the vanilla badlands mineshaft).
  The mesa variant is a rare on **Huge Badlands @ 2.5%** (alongside the Trial Chamber, dropped to 2.5% to share), with
  the same over-void wooden trestles + chest minecarts. (A processor couldn't be reused for the swap — the connector
  pool is baked into the `.nbt` — so the geometry is parameterized over a palette `Variant` instead.) New
  `mesaMineshaftIsDarkOakWithGold` gametest; 117 pass.

## [0.135.0] - 2026-06-27

### Added
- **Over-void mineshaft corridors now grow wooden trestle legs (SKYDUNGEONPLAN Phase 3).** A mineshaft that sprawls off
  the island edge used to leave its tunnels floating in the void. A new `PathSurfacer.supportTrestles` — the wood
  variant of the village's `supportFloatingFloors` — hangs **oak-fence legs** (a sparse grid, down to the ground or a
  short stub over pure void) under any over-void mineshaft floor, like a vanilla mine support. Gated by a new
  `trestles` flag on the jigsaw config (threaded through `JigsawSite`), so the village keeps its dirt foundation; the
  mineshaft rare now sets `reach: 24, trestles: true`. New `mineshaftTrestlesSupportOverVoid` gametest; 116 pass.

## [0.134.0] - 2026-06-27

### Added
- **The Sprawling Dungeon now goes *down*, not just out.** Two descending pieces join the `dungeon_complex/` tileset: a
  stepped **staircase** (`stairs_down`, drops 4 levels) and a **ladder shaft** ("ladder room", `shaft`, drops 6). Their
  two doorway connectors sit at different heights, so whatever attaches below lands lower — the complex gains
  verticality. Both flow into the Huge Rocky rare and the `dungeon_large` seed. New `dungeonComplexGoesVertical`
  gametest; the dungeon + mineshaft sprawl tests now sample several seeds and assert the best result (the jigsaw is
  seeded from the origin chunk, so a single placement is not representative). 115 pass.

## [0.133.0] - 2026-06-27

### Added
- **The Abandoned Mineshaft — Huge Rocky's 2nd rare jigsaw (SKYDUNGEONPLAN Phase 2).** A recursing `mineshaft/` jigsaw
  modeled on the vanilla mineshaft: 3-wide **carved tunnels** (oak-plank floor, a centre rail line, **fence-post + plank
  support arches**, scattered cobwebs) with a **cave-spider spawner nest** variant and a **chest-minecart** variant, a
  crossing, a big open room with log pillars, a start hub with a surface stair, and dead-ends. Pieces carve (they bake no
  side walls/ceiling), so a sunk run reads as a tunnel through the rock. Wired as huge_rocky's **2nd rare @ 2.5%**
  (alongside the Sprawling Dungeon) — so a Huge Rocky island rolls one or the other.
- **`StructureWriter` now bakes an entities list** (+ `Built.entities()`, `StructureParts.chestMinecart`), so a piece can
  ship live entities in its `.nbt` — used for the mineshaft's chest minecarts (loot table `chests/abandoned_mineshaft`).
  Verified end-to-end by `mineshaftMinecartEntitySpawns` (places the piece, asserts the minecart spawns).
- New `abandonedMineshaftAssembles` + `dungeonComplexRoomsCarryContent` gametests; the dungeon/mineshaft sprawl tests
  now assert only robust "sprawled past the hub" thresholds (the jigsaw is position-seeded), checking room/loot content
  by direct piece placement instead. 114 pass. (Over-void corridors still float — Phase 3 adds the wooden trestles.)

## [0.132.0] - 2026-06-27

### Added
- **The Sprawling Dungeon — a multi-room jigsaw dungeon (SKYDUNGEONPLAN Phase 1).** Replaces the old single-room
  dungeon with a recursing `dungeon_complex/` jigsaw modeled on the vanilla monster dungeon (cobble/mossy, mob spawners,
  `chests/simple_dungeon`) + stronghold connectivity: a hub, straight/corner/cross corridors, and varied terminal rooms
  — zombie/skeleton/spider spawner rooms, iron-bar cell blocks, a flooded drowned room, a lava hazard, and a treasure
  vault. Delivered two ways:
  - **Huge Rocky rare @ 2.5%** (was the single-room dungeon @ 6%), sunk into the mountain.
  - **NEW dedicated `dungeon_large` seed** — the sprawling dungeon as a whole island, crafted from a `dungeon` seed
    ringed between an **ender pearl** and **blaze powder**, packed in cobblestone (`CCC/EDP/CCC`) — the end-game "huge
    bits" gate. Full onboarding (recipe, painted icon, tag, guide, advancements).
  - New `sprawlingDungeonAssembles` gametest (verifies the doorway connectors align so it actually sprawls past the hub);
    111 pass. (The Abandoned Mineshaft — the 2nd Huge Rocky rare — is Phase 2.)

## [0.131.0] - 2026-06-27

### Fixed
- **The Ocean Monument now sinks into the island, its pool flush with the surface — no more raised "weird pool."** The
  monument's basin was placed on top of the island (`sink: 0`), so its walled water column rose above the surface.
  Sinking it by its own water height (`sink: 5` for the 13×13 monument, `6` for the grand) drops the pool so its surface
  lands flush with the island top, with only the dark-prismarine towers breaking the surface — a half-submerged
  monument. Applied to the dedicated Ocean Monument seed, the Aquatic Large rare roll, and the Huge Aquatic grand
  monument. New `oceanMonumentWaterSitsFlush` gametest (also guards against an off-by-one sink); 110 pass.

## [0.130.0] - 2026-06-27

### Changed
- **Forest & Lush seeds in the End now split by biome — steering bulk chorus to the dedicated Chorus Forest seed.**
  Thrown at the central `the_end` biome (the dragon-fight area), a Forest / Lush / large seed grows an **empty end-stone
  island of normal size** — a clean building platform, no chorus. Thrown in any *other* End biome (highlands / midlands
  / barrens / small islands), it grows a **small island with a little chorus fruit** (+ the rare shulker) — enough to
  bootstrap the End-City run, but a clear nudge to craft the Chorus Forest seed if you want real chorus/purpur volume.
  Previously every End Forest/Lush island was a full chorus island wherever it landed. Applies to `forest`,
  `forest_large`, `lush`, `lush_large` (`forestAndLushEndFormsSplitByBiome` gametest; 109 pass).

## [0.129.0] - 2026-06-27

### Changed
- **The debug scan now also covers the ladder island's waterfall rare roll** — the last hand-made debug theme that was
  really just a chance variant. `ladder_shaft.waterfall_chance` (5% on `ladder_small` / `ladder_large`) is a rare roll
  exactly like a `rare_structures` entry, so `ThemeScanner` emits a `debug_<theme>_waterfall` seed per ladder theme that
  forces the water-column variant. Forcing flags are bundled into a small `DebugForce` record (rare index + waterfall)
  threaded seed → entity → `planIsland` → `ShaftPlanner`, so the next chance-variant is one field, not another
  parameter. Removed the hand-made `debug_small_waterfall` + `debug_large_waterfall` themes (+ their models/lang);
  `DEBUG_SEED_THEMES` is now only `debug_streets` (the jigsaw spike — the one debug island that's genuinely neither a
  biome override, a rare structure, nor a ladder waterfall). 145 auto debug seeds; new
  `debugForcedWaterfallGerminatesWaterColumn` gametest; 109 pass.

## [0.128.0] - 2026-06-27

### Removed
- **The 8 dedicated debug *themes* that just duplicated rare structures are gone — the auto scan already covers them.**
  `debug_igloo`, `debug_abandoned_cottage`, `debug_ocean_ruin`, `debug_evoker_cell`, `debug_vault_cell`,
  `debug_trail_ruins`, `debug_blaze_spawner`, and `debug_bastion_remnant` each existed only because the structure
  appears by percentage chance — and since 0.127.0 `ThemeScanner` generates a debug seed for each from its host theme's
  `rare_structures` (e.g. `debug_frozen_igloo`, `debug_nether_rocky_large_nether_fortress`). So the hand-made
  `debug_<x>.json` themes + their item models + lang are removed (16 files). The 3 genuinely non-rare debug themes stay
  (`debug_streets` jigsaw spike + the two waterfall feature tests). The blaze-room + bastion-remnant gametests now force
  the structure via `forcedRare` on a host theme rather than the deleted debug seed; 108 pass.

## [0.127.0] - 2026-06-27

### Changed
- **Debug seeds are auto-generated from the themes now — no more hand-maintained lists or per-seed files.** A
  construction-time scan (`ThemeScanner`) reads every theme's `biome_overrides` and `rare_structures` and registers a
  debug seed for each: one that forces the island to a representative biome, and one that forces an otherwise
  chance-gated rare structure (a new `forcedRare` carried by the seed item → entity → generator, bypassing the dice
  roll). Names are composed at runtime ("Debug: forest [taiga]", "Debug: huge_ancient (ancient_city)") and the icons
  reuse the base theme's seed texture via a client model hook, so there are **no per-seed model, lang, or registration
  files** to maintain. Add a biome override or a rare structure to any theme and its debug seed appears next launch
  (143 today, up from a hand-listed ~35). Replaces the manual `BIOME_DEBUG_SEEDS` list and its ~36 model/lang files;
  the dedicated debug *themes* (`debug_igloo`, …) are unchanged. New `autoDebugSeedsCoverOverridesAndRares` +
  `debugForcedRareGerminatesItsStructure` gametests; 108 pass.

## [0.126.0] - 2026-06-27

### Added
- **Rare structures on the huge islands — SKYHUGEPLAN Phase 3 (the huge tier is now feature-complete).** Every
  structural huge biome carries a rare bonus build at its centre that replaces the normal jigsaw + wildlife when it rolls:
  - **Huge Ancient → the Ancient City** (NEW): a 15×15 deepslate plaza with soul-lantern pillars and brick gateposts, a
    dark-oak reliquary gazebo over blue soul fire with a sculk catalyst, **can-summon sculk shriekers flush in the
    floor** (walk it carelessly and you wake the Warden), and three `minecraft:chests/ancient_city` chests (echo shards,
    Swift Sneak, disc fragments). 6%.
  - Existing structures wired as rare bonuses: **Huge Forest → Woodland Mansion** (5%, with its illagers), **Huge
    Desert → Desert Pyramid** (6%), **Huge Frozen → Igloo** (6%), **Huge Meadow → Pillager Outpost** (6%), **Huge
    Rocky → spawner Dungeon** (6%), **Huge Badlands → Trial Chamber** (5%).
  - (Huge Aquatic's grand Ocean Monument shipped in 0.119.0; Mushroom + Lush keep their cave systems as the draw.)
    Chances are first-pass — tune in playtest. New `ancientCityPlaces` gametest; 106 pass.

## [0.125.0] - 2026-06-27

### Fixed
- **Huge Aquatic's ocean no longer spills off a sheer cliff edge.** The deep pond carved right up to the thin island
  rim, where the body ran out and water sheeted through the bottom. Ponds gained a `slope` option (default off): the
  floor is now a **basin** — full depth across a flat centre, shallowing to the shore — so the edge water is shallow,
  rests on the rim's body (no spill), and the shore eases in gently instead of dropping straight to deep water. The pond
  bed and water plants follow the per-column floor. Enabled on all Huge Aquatic ponds; other ponds are unchanged.

## [0.124.0] - 2026-06-27

### Added
- **The Huge island tier is complete — all 10 overworld biomes (SKYHUGEPLAN Phase 4).** Promoted the Rocky / Desert /
  Ancient drafts to real seeds and added **Mushroom, Frozen, Meadow, Badlands, Lush** — each a huge biome island scaled
  from its base theme (a towering Rocky mountain, a Badlands mesa, a deepslate Ancient cave-host, a Frozen glacier, …),
  carrying the regular seeds' biome adaptation where they have it and an internal cave system. Full onboarding for all
  eight (recipe via the `ender pearl / *_large seed / blaze powder` gate, a unique icon, the `skyseeds` tag, a guide
  entry, reveal/gathered/craft advancements) plus creative debug seeds for free testing. (Rare structures are Phase 3.)

## [0.123.0] - 2026-06-27

### Fixed
- **Huge Aquatic is now actually mostly ocean, not a sand bank with a tiny pond.** Its biome-form ponds (ocean reef,
  swamp, mangrove) had a scaled radius *smaller* than the `extent` cap, so the radius — not `extent` — limited them to a
  small central pond on a vast island. All Huge Aquatic ponds now use a radius past the cap (so `extent` does the
  limiting), `extent` is raised to 0.80, the rim is smoothed, and the water is a little deeper — a broad central ocean
  with only a thin shore. Guarded by a new `hugeAquaticIsMostlyWater` gametest.

## [0.122.0] - 2026-06-27

### Added
- **Cave systems for huge islands (SKYHUGEPLAN Phase 2).** Huge land islands (Forest + the Rocky / Desert / Ancient
  drafts) now carve an **internal cave system** — a ring of chambers linked by tunnels, hollowed out of the body while
  keeping a solid skin below the surface and above the underside, so the island never opens to the void. Caves are
  dressed from the variant's underside palette (stalactites, cave vines, glow lichen) with a dripstone + glow-lichen
  default, plus floor stalagmites; the theme's ores are exposed for mining. Each island rolls a **reachability** —
  **hidden** (mine in), a **sinkhole** shaft, or a **gash** ravine. New `caves` theme config + `CaveCarver` engine
  (existing islands are untouched — caves are opt-in).

## [0.121.0] - 2026-06-27

### Changed
- **Huge Forest and Huge Aquatic now adapt to their biome**, like the regular and Large seeds — they were plain (one
  look everywhere). A Huge Forest grows spruce in a taiga, dark oak in a dark forest, cherry in a cherry grove, plus
  jungle / swamp / snowy / savanna / birch / flower forms; Huge Aquatic takes its ocean-reef / swamp / mangrove forms.
  (Built by scaling the regular seeds' full biome-override sets up to huge size.)

### Added
- **Biome debug seeds for the huge tier** (creative-only): Debug Huge Forest in taiga / dark forest / cherry grove /
  jungle / swamp / snowy, and Debug Huge Aquatic in ocean / swamp, for testing the adaptation across biomes. The earlier
  Huge Rocky / Desert / Ancient debug themes stay as Phase-4 drafts.

## [0.120.0] - 2026-06-27

### Changed
- **Huge Aquatic reworked into a single big lake island.** The five-isle cluster read as boring separate islands with
  a tiny lagoon — ponds are capped at half the island radius and carve only at the centre, so a cluster can't hold a
  real lake. It's now a single large island that is **mostly a broad central lake/ocean** rimmed with grassy shore
  (kelp, fish, squid; the rare Ocean Monument still rises from it). New **`Pond.extent`** knob (default 0.5) lets a
  theme fill most of the island with water — Huge Aquatic uses 0.72. (Rivers radiating off the lake to the rim are a
  planned follow-up carve.)

### Added
- **Huge debug seeds for easy cross-biome testing** (creative-only, no recipe): **Debug Huge Forest / Aquatic** (the
  shipped seeds, free) plus debug-only **Huge Rocky** (a stone mountain), **Huge Desert** (a dune sea), and **Huge
  Ancient** (a deepslate slab) — the Phase-4 rollout biomes, previewed early.

## [0.119.0] - 2026-06-27

### Added
- **A bigger Ocean Monument as a rare bonus on the Huge Aquatic seed (5%).** A new **19×19** prismarine monument (vs the
  13×13 of the Ocean Monument seed) — twelve lantern-capped dark-prismarine towers, a big water pool, an eight-block
  gold cache plus two buried-treasure chests in a treasure wing, a sponge niche, and an **elder guardian + a
  six-guardian pack** — grows on the cluster's centre isle (lagoon suppressed) about one throw in twenty, via the
  existing `RareStructure` roll. (SKYHUGEPLAN also gained a per-seed menu of rare-bonus suggestions for the other huge
  islands.)

### Changed
- **Huge Aquatic's cluster isles enlarged** (radius 15–17, smoother rim) so the rare monument's pad fits the centre isle.

## [0.118.0] - 2026-06-27

### Added
- **Huge island tier — Phase 1 (`SKYHUGEPLAN.md`).** Two new overworld seeds well above `*_large`: **Huge Forest** —
  a single sprawling oak/birch landmass (radius ~24–30, a capped underside so it's a thick plateau, a central lake,
  scaled coal/iron/copper) — and **Huge Aquatic** — a five-isle **archipelago** (`cluster_offsets`) ringed around a
  central lagoon. Both gated by the new huge recipe: the middle row `ender pearl / <theme>_large seed / blaze powder`
  wrapped in the theme's bulk block, so a huge island demands you've farmed both the Nether and the End. Full
  onboarding (recipe, painted icon, `skyseeds` tag, gated guide entry, advancements) + recipe/sizing gametests. Cave
  systems, per-isle ponds for the cluster, and rare buried structures come in later phases.

## [0.117.0] - 2026-06-27

### Changed
- **Flavor pass: the End's chorus islands are now lush, lit gardens.** The **Chorus Forest** gained denser chorus, a
  second "purpur clearing" variant, **end-rod sprouts** (glowing + they light the island), and purpur boulders on top
  of the existing purpur veins; the **Forest/Lush End-forms** (the chorus bootstrap islands) got the same end-rod +
  purpur touch. The End's grown nature reads as the End now, not chorus on flat end stone. (The deliberately-bare
  end-stone footholds — the other eight biome seeds' End forms — are left as-is.)

## [0.116.0] - 2026-06-27

### Added
- **Dragon Trophy seed — the End chapter's capstone (Phase 6 set-piece).** Beat the dragon, then grow a **Dragon
  Monument** to show off the egg: a stepped end-stone-brick dais, a purpur-capped pedestal left **empty** (you set your
  one unique egg on it — the structure never hands out a second), and four obsidian obelisks crowned with inward-facing
  **dragon heads**, end-rod lit. A pure set-piece — it never touches the fixed dragon fight. Crafted from **dragon's
  breath** (bottled from the fight) ringed in obsidian and end stone; plant it anywhere in the End. Full onboarding
  (recipe, painted icon, skyseeds tag, gated guide entry under the End category, reveal/gathered/craft advancements)
  plus recipe and structure-assembly gametests.

## [0.115.0] - 2026-06-27

### Changed
- **The End City is now biome-gated (Phase 5).** It grows only in its native End biomes — `end_highlands` /
  `end_midlands`, where vanilla End Cities form — and fizzles non-destructively with a hint ("needs the End highlands
  or midlands") in the central `the_end` (the dragon's), the `end_barrens`, and the `small_end_islands`. Reach the
  outer End through the dragon's gateway. Done via a `fizzle` rule (the same machinery the Bastion uses for the basalt
  deltas). Per-biome re-skinning of the adapt seeds is deferred — low-value in the void End, where the outer biomes
  are rarely visited.

## [0.114.0] - 2026-06-27

### Changed
- **The End economy now bootstraps without natural End content (Phase 4 complete).** A fresh void End grows no outer
  islands (`final_density 0`) and no End Cities (structures off), so there was no natural chorus or shulker to start the
  Chorus Forest / End City chain. Fixed by making the **Forest and Lush** seeds' **End form** grow **chorus** (chorus
  fruit) and carry a **small shulker chance** (shells) — bring one from the overworld and throw it in the End to start.
  The **Chorus Forest** seed also gained a small shulker chance (a renewable shell trickle). Progression: overworld
  Forest/Lush seed → End chorus island → Chorus Forest → purpur + shells → End City. Recipes stay thematic; guide
  entries and the End-Portal arrival page now point the player at the bootstrap.

## [0.113.0] - 2026-06-27

### Added
- **End City seed — the End chapter's flagship structure (Phase 3 roster complete).** Plant it for a purpur **tower**
  (corner pillars, doorway, windows, an internal ladder, end-rod lighting and a ground-floor `end_city_treasure`
  chest) with a cantilevered **End ship** off the top — a tapering hull, a masted deck with a bow **dragon head**, and
  the reward chest holding a **guaranteed elytra** (the new `skyseed:chests/end_ship` loot table). **Shulkers** spawn on
  the island for shells → shulker boxes. Crafted from purpur framing shulker shells around end stone (bootstrapped off
  the outer islands' vanilla End Cities). Full onboarding plus a structure-assembly gametest.

## [0.112.0] - 2026-06-27

### Added
- **Chorus Forest seed — the first End-native content (Phase 3 begins).** A new End-only seed: plant it for an
  end-stone island studded with **chorus plants** (the vanilla chorus-plant feature) and veined with **purpur**, roamed
  by an **enderman** pack — the End-highlands look, and a renewable chorus / purpur / ender-pearl economy. Crafted from
  **chorus fruit** (bootstrapped off the End's outer islands) ringing **end stone**. Full onboarding: shaped recipe, a
  unique icon, the `skyseeds` tag, a gated guide entry, and reveal/gathered/craft advancements.
- **A "The End" guide category.** The End chapter now has its own Patchouli category; the End Portal, Return Portal, and
  Chorus Forest entries live there.

### Changed
- **The End Portal guide warns there's no respawn in the End** — no beds or anchors work, so dying drops you back at
  your overworld spawn; stage from home. (Closes the last Phase-2 item.)

## [0.111.0] - 2026-06-27

### Added
- **All 10 overworld biome seeds (and their large variants) now grow in the End** — as **same-size, pure end-stone
  islands**. Each theme gained a `the_end` biome override carrying its own shape, so the silhouettes still vary by theme
  (a forest dome reads differently from a rocky crag), just rendered in end stone with no ores, trees, or ground cover.
  The **Aquatic** seed's pond becomes an empty carved basin — an "empty lake" — for a touch of its character. (Same
  dimension-override mechanism the Nether adaptations use; end stone is the End's neutral default block, so each
  override only has to carry the shape.) Throw a forest / rocky / desert / … seed in the End to grow one.

## [0.110.0] - 2026-06-27

### Changed
- **First-join warning is now per-dimension, and flags an older End's one-time dragon fight.** A still-vanilla Nether
  points to `/emptynether`; a still-vanilla End points to `/emptyend` — each regenerates only that dimension on the next
  reload, and both will be **removed in Skyseed 1.0**, so run them before updating. Separately, a void End generated
  before v0.109.0 (no central island, so the dragon's exit fountain can't form) now gets a heads-up that its Ender
  Dragon can be fought **only once** — start a new world for repeatable dragon fights, since new Ends grow the central
  island and a refightable dragon. (An earlier attempt to regrow the island + reset the fight on existing saves via
  `/emptyend` was dropped: it could regrow the island but not reliably restore the dragon + fountain, and a one-time
  fight is the only thing those saves actually lose.)

## [0.109.0] - 2026-06-27

### Added
- **The void End grows its central island back** (playtest fix). A new worldgen feature
  (`skyseed:central_end_island`, added to the `the_end` biome at raw_generation) lays a domed end-stone disk (radius 42,
  surface y63) at the world origin. Skyseed's void End is `final_density: 0` — no terrain anywhere — so the dragon's
  central island never generated and only the bare bedrock egg-spike was placed over the void; that's why the exit
  fountain came out degenerate (no frame to seat respawn crystals on) and the fight happened over nothing. With the
  island restored, the vanilla dragon fight, its exit-portal fountain, the way-home portal, and the four-crystal
  respawn all have a floor again. **A new world gets this automatically; an existing End must be regenerated
  (`/emptyend force`, then exit to the title screen) to grow the island — which wipes the current End.**

## [0.108.1] - 2026-06-27

### Fixed
- **End Portal temple roof and cupola stairs faced the wrong way** (playtest catch) — outward instead of toward the
  ridge, so every eave's tall side pointed out and the thin step pointed in: an inverted, funnel-shaped roof. Flipped the
  `hipRing` runs and the spire-cap stairs to face inward (matching `gableRoof`), so the eaves now taper thin to the
  outside as a roof should. Verified the regenerated `.nbt`'s stair facings.

## [0.108.0] - 2026-06-27

### Changed
- **The End Portal temple's island is bigger** (radius 8–9 → 11–12, pad 7 → 9) so there's a walkway to stand on around
  the building — the corner spires had been sitting right at the cliff edge. (Playtest feedback.)
- **SKYENDPLAN Phase 6 rethought** after playtesting: the void End auto-spawns the (working) vanilla dragon fight at the
  world origin and it can't be relocated, so the "grow the dragon arena from a seed" idea is dropped — the plan now grows
  only decorative End set pieces and leaves the fight alone. The Return Portal Seed stands as the way home, not a stopgap.

## [0.107.0] - 2026-06-27

### Changed
- **The End Portal chamber is now a proper temple, not a box.** Rebuilt `PortalChamberTemplates` as an open peristyle:
  a stepped blackstone plinth, a polished-diorite floor with a gilded portal dais, quartz columns and four arched
  dark-oak-lintelled entrances, four blackstone corner spires (gilded bands, lancet windows, tapered end-rod tips), and
  four dark-oak canopy posts rising to a glowing quartz **cupola** — windowed drum, stepped open cap, gilded finial —
  that funnels light straight down onto the portal. Gilded-blackstone and dark-oak accents throughout; a stepped quartz
  hip roof ties it together and tucks around the spires. The island grew to fit (radius 8–9, pad 7). Portal mechanics
  unchanged — 12 inward-facing frames, gametest-verified.

## [0.106.0] - 2026-06-27

### Added
- **Return Portal Seed — the way home from the End.** A new End-only seed (`return_portal`) crafted from **end stone +
  ender pearls** (both End-obtainable — no trip back to the Nether). Plant it and a small end-stone shrine grows around
  an obsidian-framed **End exit portal** (a 3×3 of `end_portal` blocks, lit by end rods) — step through and it drops you
  back at your overworld spawn, the same block the dragon's exit fountain uses. Skyseed's void End grows no natural exit
  fountain (confirmed by playtesting: defeating the dragon dropped the egg but lit no portal home), so this is how you
  leave without dying. Full onboarding: shaped recipe, a unique icon, the `skyseeds` tag, a gated field-notes guide
  entry, and the reveal/gathered/craft advancements (reveal on holding end stone).

## [0.105.0] - 2026-06-26

### Changed
- **Ocean Monument and Pillager Outpost each carry a second loot chest now**, so their End-chapter relics drop at a
  fair rate. Both placed a single chest — one ~25% relic roll per structure — so the **monument** and **outpost relics**
  could miss 5–6 structures in a row (playtest feedback), where the multi-chest temples / fortress / bastion give 2–5
  rolls. A second buried-treasure / pillager-outpost chest (two separate chests, not a double) brings each to ~44% per
  structure, in line with the jungle temple. The loot tables were already correct; this is purely roll count. (The
  Woodland Mansion is also a single chest at ~25% — same situation, left as-is for now.)

## [0.104.0] - 2026-06-26

### Added
- **End Phase 1 complete: the End Portal Seed.** The craftable seed that plants the `end_portal` chamber — four portal
  edges set in a cross (Grand top, Camp/Temple at the sides, Nether below). Full survival onboarding: a shaped recipe, a
  unique little end-portal icon, the `skyseeds` tag, a field-notes guide entry (gated reveal → gathered → craft), and
  the reveal/gathered/craft advancements. Plant it, then fill the grown 12-frame ring with Eyes of Ender to open the
  portal to the End. That closes the loop: dungeon/structure drops → four edges → seed → portal → the End.

### Fixed
- **`tradePostBlacksmithPlaces` gametest no longer flakes.** It counted anvils/bells across an assembled village, but
  the jigsaw seeds its assembly RNG from the (per-run-varying) gametest origin's chunk, so the rare forge/great-hall
  landmark could miss the whole sample (it tipped over once the End additions shifted the test origins). Rewritten as a
  deterministic pool-weight check: the forge and great hall are the favoured (weight-3) pieces on the large lots.

## [0.103.0] - 2026-06-26

### Added
- **End Phase 1: the portal chamber grows.** A new `end_portal` theme (`PortalChamberTemplates`) builds the payoff — a
  small stone island carrying a stronghold-styled room with the vanilla **12-frame End portal ring** (frames empty,
  facing inward, over a 3×3 portal void), plus a doorway, corner torches, a bookshelf nook, and lurking silverfish
  bricks. Fill the twelve frames with Eyes of Ender to light the portal to the End. (The End Portal Seed that plants
  it — the `4 edges → seed` recipe — is the next increment.)

## [0.102.0] - 2026-06-26

### Added
- **End Phase 1: the portal components are now survival-obtainable.** A global loot modifier (`skyseed:add_drop`) seeds
  the **Portal Frame Shard** into dungeon loot (~40%) and each **structure relic** into its structure's loot table
  (~25%): Woodland Mansion, Ocean Monument (buried treasure), Desert / Jungle Temple, Pillager Outpost, Nether Fortress,
  Bastion, and the Trial Chamber vaults. Re-grow a structure island to re-roll — rare but farmable. Chances are
  playtest-tunable.

## [0.101.0] - 2026-06-26

### Added
- **The End chapter begins — Phase 1, the portal collect-a-thon (crafting layer).** Added the components that will
  assemble the End Portal Seed: the **Portal Frame Shard**, eight **structure relics** (one per major structure —
  Woodland Mansion, Ocean Monument, Desert/Jungle Temple, Trial Chamber, Pillager Outpost, Nether Fortress, Bastion),
  and four **portal edges**. Each edge is a shapeless craft of one shard + two relics, paired by domain (Grand / Temple
  / Camp / Nether). Not yet obtainable in survival — the loot-table drops, the End Portal Seed recipe, and the grown
  portal chamber follow in later increments (see SKYENDPLAN.md).

## [0.100.5] - 2026-06-26

### Changed
- **Nether Fortress: the keep now uses the wider, open-top blaze chamber.** It was still the old narrow, roofed 5×5;
  it's now the same 9×9 open-top nether-brick room as the standalone blaze-spawner seed (and the rare Large-Nether
  structure) — raised on the arch base, with the caged blaze spawner open to the sky and a doorway onto the bridge.

## [0.100.4] - 2026-06-26

### Fixed
- **Woodland Mansion: the upper-floor staircase no longer has a fall hazard.** The stairwell opening ran one block past
  the top step, so the spot you step onto was open air; it's now a solid landing, with a dark-oak-fence railing around
  the open shaft.

## [0.100.3] - 2026-06-26

### Fixed
- **Gametests are now deterministic.** `Jigsaw.placeCapped` seeded its cap filler selection and piece stamping from the
  shared world RNG (`level.getRandom()`), so a capped structure's output varied run-to-run (and with test execution
  order). It now seeds from `featureSeed ^ origin`: the same call always produces the same structure — reproducible in
  tests (explicit seed + fixed origin), still varied per island in-game (world seed + per-island origin), and a re-grown
  island now yields the same result.

## [0.100.2] - 2026-06-26

### Fixed
- **Woodland Mansion: closed the see-through gap and overhanging eave where a wing meets the core.** The wing's −Z side
  (facing the core) was left fully open, so its corner posts stopped one block short of the core wall — a see-through
  gap — and the roof hung over the open threshold as an eave. That −Z side is now a full wall with a doorway carved
  through it, so the wing butts flush onto the core.

## [0.100.1] - 2026-06-26

### Fixed
- **Woodland Mansion: removed the exposed birch ledge between the two storeys.** The upper floor's birch reached the
  outside wall, so the mid-floor line read as a birch band/awning with no wall behind it. The upper floor is now inset
  one block and the wall runs flush (plank field, log corners) across that line.

## [0.100.0] - 2026-06-26

### Changed
- **The village center now favours bigger buildings more than the trade post.** It assembles from a denser street
  skeleton (`start_dense`) whose lanes weight the large, big-building section higher (5 vs 3) than the trade post's, so
  a village center reads as having more forges and great halls. Both still draw the same building pieces — only the
  street mix differs. A gametest confirms the village center places strictly more big buildings over a fixed seed set.

## [0.99.0] - 2026-06-26

### Added
- **More village variety — four new shops and three new decorations.** Drawing on the vanilla village roster, the
  trade-post lots can now also roll a **butcher** (smoker), **shepherd** (loom + wool), **mason** (stonecutter), and
  **cartographer** (cartography table); the surplus-lot fillers can place a **village well** (water + a slab-roofed
  cobble box), a **fenced animal pen** (hay + a water trough), or a **market stall** (a striped wool awning over
  produce). The forge and great hall are weighted up in the large-lot pool so they stay reliable landmarks amid the
  added variety. All adapt to the four biome palettes.

## [0.98.0] - 2026-06-26

### Changed
- **The village houses now match the vanilla village block details.** Studied the real plains-village house templates
  and brought our trade-post shops, hamlet cottages, and village-center halls in line: **stripped-log corner posts**
  (were plain logs), **glass-pane windows** (were full glass blocks), a **cobblestone foundation course**, and — on the
  trade-post shops and village halls — a **white-terracotta plaster upper course** (the plains-cottage look). Desert
  keeps its sandstone frame. Materials stay per-biome via the trade-post `Palette` (now with an `accent` field).

## [0.97.0] - 2026-06-26

### Added
- **The Woodland Mansion now has real footprint variety.** The start pool offers **three core shapes** — a square hall
  (3 wings), and long and wide halls (4 wings each) — so the manor's silhouette differs each throw. The core builder is
  parameterised (`W × D` + a list of flush wing connectors) so all three share one vanilla-styled shell.

## [0.96.0] - 2026-06-26

### Changed
- **The Woodland Mansion is rebuilt in vanilla's style, with flush wings.** Restyled straight from the real vanilla
  mansion's block data: **birch-plank floors** with red/white carpet runners, **dark-oak-plank walls on a cobblestone
  base course** with a **cobblestone cornice**, dark-oak-log corner posts, and **glass-pane windows with dark-oak-fence
  bars**. The wings are now a **library / prison** (iron bars + cauldrons) **/ storeroom**.
- **Fixed the wing-overlap gap.** Previously a roof overhang sat between the core wall and an attached wing, leaving a
  stray block of floor. Now the walls sit at the template's bounding-box edges (no overhang on the wing sides) and each
  wing connector is a floor-level jigsaw on the wall with nothing behind it, while the wing's matching side is left
  open — so a wing butts flush onto one shared wall.

## [0.95.1] - 2026-06-26

### Changed
- **The Nether Fortress can now step down over the lava sea.** Added a `span_stair_down` piece — its deck descends a
  level over its length (a stair on the central walkway), so the spans after it hang a level deeper, giving the fortress
  vertical relief instead of staying on one plane. It's a capped `span_` piece like the rest. This completes the
  fortress's jigsaw vocabulary (keep + straight / crossing / balcony / stair spans + ends).

## [0.95.0] - 2026-06-26

### Changed
- **The Nether Fortress now branches and stays bounded (jigsaw Increment 2).** Added a 4-way **crossing** (so the bridge
  forks, like vanilla's BridgeCrossing) and a garden **balcony** span (soul-sand/wart braziers + a bridge-loot chest on
  the deck). The whole thing is bounded by the **`span_` cap** — at most ~8 span pieces, with surplus branches
  re-stamped as wart-garden ends — so a fortress is now a compact, *varied branching network* of arcaded bridges over
  the void rather than a single straight run. (Still to come: a `stair_down` that descends a level over the lava sea.)

## [0.94.0] - 2026-06-26

### Changed
- **The Nether Fortress is now a small jigsaw network, not a fixed monolith.** Modelled on vanilla's
  `NetherFortressPieces` but with a deliberately tight, *bounded* vocabulary: a **keep** with the caged blaze spawner is
  the start, self-connecting arcaded **bridge spans** (a 5-wide nether-brick deck on arches over a glowing magma
  channel) march out over the void in a random direction, and a **wart-garden end** with a loot chest caps each run.
  A low `depth` (5) plus the end terminator keep it compact and varied — no two fortresses share a layout — rather than
  vanilla's depth-30 sprawl to the horizon. (More piece types — crossings, side balconies — to follow; the standalone
  blaze room, the 5% rare roll, is unchanged.)

## [0.93.5] - 2026-06-26

### Changed
- **Internal cleanup (the last two review minors):**
  - `JigsawConfig` gains a `withPool(newPool)` wither, so `dimensionVariant` swaps in a dimension's `_nether` pool with
    one call instead of a 12-field positional copy (the copy that made adding `centerpiece` touch two call sites).
  - Extracted the ~80 lines of cross-dimension twin/portal placement out of the `IslandSeedEntity` projectile into a new
    `TwinPlacer`, so the thrown seed keeps a single responsibility. A pure move — no logic change.
  Backed by a new `withPool` round-trip test (proves it changes only the pool) and the existing 8:1 linked-coordinate
  math test, re-pointed at `TwinPlacer`. All 80 gametests pass, including the golden master.

## [0.93.4] - 2026-06-26

### Changed
- **Internal refactor (review Finding 1):** split the ~220-line `planIsland` god method into a named pipeline. It now
  reads as an ordered sequence of passes — `resolveConfig` → `buildTerrain` → ores → `rollRare` → `planWater` (lava lake
  + pond) → `planStructure` (jigsaw / cap / animals) → `planDecoration` (trees + ground + waterfalls) → `planMobs` →
  ladder → `sortedBlocks` / `beeNests` → assemble — each a focused method that returns a small record where it produces
  several values. `planIsland` drops from ~220 lines to ~60. Provably behaviour-preserving: the `islandOutputIsStable`
  golden master (exact block-level fingerprints for five themes) stayed byte-identical at every extraction step, and all
  79 gametests pass.

## [0.93.3] - 2026-06-26

### Changed
- **Internal refactor (review Finding 3):** bundled `ShapeBuilder.build`'s four output-accumulator collections — the
  block map plus the core/surface/bottom per-column lists — into a single `TerrainBuffers` parameter object. The method
  drops from 14 parameters to 11 and no longer takes four loose "collections passed in to be filled" (the output-
  parameter smell); a cluster passes one shared buffer set across its stamps. Behaviour-preserving — the full gametest
  suite is unchanged — and backed by a new invariant test (the surface block caps each column; core ore stays buried,
  so a core/surface list mix-up is caught).

## [0.93.2] - 2026-06-26

### Changed
- **Internal refactor (review Finding 2):** deduplicated `planIsland`'s per-field biome-override resolution. The ~11
  copy-pasted `override ? value : (base-when-home-dimension : neutral)` ternaries are now one generic `eff(...)` helper,
  so adding an overridable field is a single line and the "a foreign-dimension override is a complete spec and never
  inherits overworld content" rule lives in one place instead of being re-encoded per field. Behaviour-preserving — the
  full gametest suite (including the override-resolution tests) is unchanged.

### Tests
- Hardened `tradePostVillagePlacesShops`: it asserted an exact shop count off a single assembled village, but the
  village is seeded from the grid-allocated origin chunk, so the count shifted when the test set changed. Now samples a
  few deterministic villages per cap over the whole template and asserts the two robust halves of the cap guarantee
  (never exceeds the cap; the cap is reachable). Added `biomeOverrideReplacesBodyFields` (+ `gametest/override_wins`
  theme) pinning the override-wins branch the refactor touches.

## [0.93.1] - 2026-06-26

### Fixed
- The anvil capstone was stamped one block too high — at `origin.above()` rather than `origin`. The start square's
  centre tile (its lantern) lands exactly at the jigsaw origin, so the anvil ended up perched on top of the retained
  lantern at head height instead of replacing it on the floor. Now placed at `origin`. Added a gametest pinning that
  the square's centre tile lands at origin, and unified the "has a centerpiece" check the golem-offset uses so an
  unknown block id can't shove the golem aside without a capstone being placed.

## [0.93.0] - 2026-06-25

### Added
- **An anvil capstone at the Village Center's centre.** A new optional `centerpiece` block on a theme's jigsaw config is
  stamped at the dead centre of the assembled structure (the start square's lantern spot — supported by the foundation
  below, so a falling block like an anvil won't drop); any centre guard golem is posted a couple of blocks aside so it
  stands beside the capstone rather than on it. The Village Center sets it to an anvil.

### Changed
- The Village Center recipe now takes an **anvil** in its centre slot (replacing the cobblestone) — a real iron cost to
  match the capstone, and a nice echo of the anvil that lands at the village's heart. Advancements and the guide entry
  were updated to match (and the guide's stale "huge island" wording corrected to the cluster).

## [0.92.0] - 2026-06-25

### Changed
- **The Village Center is now the 3-small-islands cluster, and biome-styled like the trade post.** The big village
  adopts the cluster layout — 3 small islands ringed around a void centre, the central square on a pad over the hole —
  instead of one huge depth-capped island. It now also carries the trade post's biome overrides, so a Village Center in
  a desert / savanna / snowy / taiga biome swaps in that biome's piece set (and the cluster islands take its surface).
  Added per-biome Village Center debug seeds (plains / desert / savanna / snowy / taiga) to eyeball each.

### Removed
- The standalone `village_cluster` experiment theme and its debug seed — folded into `village_center`.

## [0.91.0] - 2026-06-25

### Changed
- **The village seeds are now a crafting progression.** The Trade Post recipe takes **2 Hamlet seeds** (plus dirt and
  timber — no extra emeralds), and the Village Center takes **2 Trade Post seeds** (plus dirt and timber). So the
  emeralds flow up the chain — hamlet → trade post → village center — rather than each tier piling on more, and the
  bigger villages cost the smaller ones. The reveal/gathered advancements and the two guide entries were updated to the
  new ingredients.

## [0.90.0] - 2026-06-25

### Changed
- **Village Cluster: a ring of 3 islands around a void centre.** Reworked the cluster so the three small islands sit in
  a tight triangle around the pop point, with the *centre left void* — the village's central square sits on a small pad
  over the void hole and spans the ring on its own bridges/piers (was one island at the centre plus two satellites).
  `planIsland` now stamps a cluster shape at the offsets only, never at the centre.

### Fixed
- The trade-post shop-count gametest was flaky — it drew its village from the random world seed, and the smaller
  villages from the road tuning sometimes placed fewer than `cap` lots (which the cap can only trim, not conjure). Made
  it deterministic, with an explicit `featureSeed` and a deeper network so it reliably has enough lots.

## [0.89.1] - 2026-06-25

### Fixed
- **Guide book: the village-seed entries were out of date.** Brought the Hamlet, Trade Post and Village Center entries
  in line with what they actually build now: the Hamlet is one or two profession cottages around a green (not "one
  unemployed villager"); the Trade Post is a *street village* with fields and large-section landmarks (not a "plaza");
  and the Village Center is the *big village* — a bigger Trade Post on a huge island, 4–6 shops + an iron golem — not
  the old four-hall, all-13-professions meeting place. The README and the jigsaw plan doc were updated to match. (The
  village seeds' advancements are crafting-based, so none broke.)

## [0.89.0] - 2026-06-25

### Changed
- **The Village Center seed is now the big village.** Folded the big-village idea into the existing `village_center`
  seed (rather than a separate one): a HUGE island, the trade-post village pieces run deeper (depth 6), a guaranteed
  4–6 shops, plus its iron golem. The island's teardrop underside is depth-capped (`max_under_depth` 16) so the huge
  island stays a wide plateau, not a bottomless cone. (Replaces the old village_center meeting-place build.)

### Added
- **Island clusters, and a Village Cluster to compare.** `Shape.cluster_offsets` stamps the same shape again at each
  (x,z) offset, turning one island into a little archipelago. The new `village_cluster` theme uses it for the *same*
  big village spread across 3 smaller — and therefore shallow — islands, the jigsaw spanning them on its bridges/piers.
  Two creative debug seeds, "Village Center (one huge island)" and "Village Cluster (3 small islands)", to feel out the
  difference.
- **`Shape.max_under_depth`** — a per-shape cap on how far the teardrop underside hangs (it normally scales with the
  radius, ~radius deep), so a very wide island reads as a plateau instead of a deep cone.

## [0.88.0] - 2026-06-25 [removed]
- Superseded by 0.89.0 (the big village became the village_center seed, not a separate one).

## [0.87.0] - 2026-06-25

### Added
- **Trade-post variety: potato & carrot fields, and trees on the island.** The filler fields now come in three crops
  (wheat / potato / carrot) instead of only wheat. And the trade-post island grows a few biome-relevant trees around
  the village — oak (plains), acacia (savanna), spruce (snowy/taiga) — for a less bare, more lived-in island.

## [0.86.0] - 2026-06-25

### Fixed
- **The starting island's tree now sheds leaves like any other.** Its curated oak was hand-built with *persistent*
  leaves (so they'd never decay), which meant fast-leaf-decay mods skipped it. It's now placed with the vanilla
  `minecraft:oak` tree feature — natural, distance-tracked leaves that decay normally. The hand-built version remains
  only as a defensive fallback, so the island can still never roll without wood.

## [0.85.0] - 2026-06-25

### Changed
- **Village houses get a stone foundation course.** A step toward the vanilla look: the profession shops and the great
  hall now have a cobble/stone foundation course under their plank walls (with the full-height log corner posts) — the
  frame every vanilla village house has — instead of being plain plank boxes. More building polish to follow.

## [0.84.0] - 2026-06-25

### Added
- **Over-the-void lots get piers, not floating farms.** A trade-post lot that sprawls out over the void used to get a
  grass platform with a wheat field or garden — odd, floating in the sky. The generator now checks whether a filler
  lot sits over the void (the terrain is already down when fillers are chosen) and swaps to a `_void` filler pool: a
  wooden plank pier matching the bridges — fence railing, a lamp, barrels and a mooring chain. On-island lots keep
  their fields. The void pool is found by naming convention (`<filler>_void`), so any theme can opt in.

## [0.83.0] - 2026-06-25

### Changed
- **More compact trade post — fewer roads.** The road network sprawled too wide (the longer 7-block street sections
  compounded it), so the road recursion depth dropped 5→4 and the street terminator weight rose (1→3) so roads end
  sooner. A tighter village footprint, still with its 2–4 shops and large-section landmarks.

## [0.82.0] - 2026-06-25

### Changed
- **One snow function for every snowy island.** All snow layers now go through the single whole-island snow post-pass
  (`snowCover`); the old patchy ground-scatter snow (`snowColumnTop`) is removed. The `snow` flag became a per-column
  *chance* (0–1) settable on a palette, biome override or variant — so the frozen island's icy variants keep their
  light dusting (glacier 0.30, deep_freeze 0.20, leaving the packed-/blue-ice showing) while a snowy village or forest
  caps every column (1.0). Snow always lands on the highest block — ground, roof or canopy — uniformly across village,
  forest, frozen and rocky islands.

## [0.81.0] - 2026-06-25

### Changed
- **Snowy forest islands now use the same snow pass as villages.** A forest island in a snowy or grove biome used the
  old patchy ground-scatter snow — the same "snow doesn't cap the highest block" problem the village had. Those
  overrides now opt into the whole-island `snow` post-pass instead, so snow caps the open ground and the spruce
  canopies uniformly rather than in scattered ground patches. (The frozen and rocky islands keep their snow_block
  surface with drifts — a deliberately icier look.)

## [0.80.0] - 2026-06-25

### Added
- **Great hall — a second big landmark for large sections.** Alongside the blacksmith forge, a large lot can now host
  a great hall: a tall, open meeting house (5 wide × 9 deep, ~9 high) with a steep gable, benches down a central aisle
  and a bell at the head. It joins the `large_lots` pool, so a village's large sections vary — a forge or a hall. This
  completes "wider lots for bigger buildings": 7×7 shops line the streets, and the large sections host the landmarks.

## [0.79.0] - 2026-06-25

### Changed
- **Bigger shops on wider streets (lot spacing toward vanilla's).** The profession shops grew from 5×5 to 7×7 —
  vanilla's smallest village house is ~7×7 — and the straight street sections are now 7 long, so lots sit ~7 apart,
  far enough for the wider shops to line a lane without overlapping. Corners became pure turns (a 7×7 shop won't fit a
  tight 3×3 corner, so it carries no lot). The roof and feature builders scale with the shell, so every profession and
  biome gets the larger building. First half of "wider lots for bigger buildings"; big feature buildings follow.

## [0.78.0] - 2026-06-25

### Added
- **Lamp-plaza terminators add variety to a village's filler lots.** Borrowing vanilla's idea of small "terminator"
  decorations on leftover plots: a tiny 3×3 lamp-post plot joins the filler pool (alongside wheat fields and gardens),
  so a village's non-shop lots aren't only fields — some are a little lamp plaza. (Vanilla uses terminators as the
  jigsaw *fallback* for a lot a house can't fit; Skyseed already fills lots via the shop cap's filler pool, so adding
  it there keeps the guaranteed 2–4 shops and the forge intact rather than competing with them for space.) All biomes.

### Fixed
- The blacksmith gametest could flake: the jigsaw seeds its assembly from the world seed + the origin (so a fixed
  origin always builds the same village) and the gametest's world seed varies per run. `placeCapped` gained an explicit
  `featureSeed` overload so the test samples 16 deterministic villages and the forge reliably appears.

## [0.77.0] - 2026-06-25

### Changed
- **Snow now caps the whole island — roofs included.** The snowy biome's snow used to be a ground-scatter decoration,
  so it only dusted the open ground and tree tops, never the buildings (their roofs sat bare). It's now a proper final
  generation step: once the island, town, decorations and ground fixes are all down, a snow layer is laid on the
  *highest* block of every column — ground, building roofs and tree canopies alike (full blocks, stairs, slabs and
  leaves take it; fences, lamps, crops and water don't). This is an island property (`snow`, resolved from the biome
  override or the base palette), applied across the island and any town that sprawls out from it, not tied to the
  jigsaw. The snowy trade post and hamlet opt in.

## [0.76.0] - 2026-06-25

### Added
- **Variable street sections — large lots for bigger buildings.** Streets now mix the usual small sections (5×5 lots)
  with a longer "large" section whose single, isolated lot has room for a bigger building. It draws from a new
  `large_lots` pool weighted toward the blacksmith forge but keeping the small shops too, so a large lot may hold the
  forge *or* a small building (the variety you suggested). The blacksmith is renamed `forge` — exempt from the 2–4
  `shop_` cap, so it's a feature building a large section hosts, on top of the capped small shops (rather than being
  the one the cap trims). This is the foundation for more big buildings: just add them to `large_lots`. All biomes.

## [0.75.0] - 2026-06-25

### Added
- **Bigger buildings (experiment): the blacksmith is now a 5×7 L-shaped forge.** It replaces the 5×5 toolsmith cabin
  with a larger L-shaped building — a stone-faced forge room with a furnace + chimney, and an open cobblestone patio
  in the notch with an anvil and a fence railing. It stays 5 wide (so it fits between lots ~6 apart on a street) but
  runs 7 deep into the open space beside the lane, proving the jigsaw can place larger footprints. A gametest confirms
  it attaches and places (its anvil appears). Being bigger it's more often overlap-rejected in tight spots, so it
  shows up less than the 5×5 shops — the "jeopardy" of bigger pieces; wider buildings would need lots spaced further
  apart (a follow-up). Applies across every biome palette.

## [0.74.1] - 2026-06-25

### Added
- **Snow layer on snowy villages.** The snowy trade post and hamlet now sit on snow-covered grass (a `minecraft:snow`
  ground decoration) instead of a solid snow-block surface, so the snow reads as a thin layer like a real snow biome.

### Fixed
- **Over-void foundations no longer pillar down into nothing.** The foundation pass dropped a fixed 6 blocks even over
  pure void; it now searches a short way down for ground and connects its foundation to it, or — finding none — drops
  just a 2-block stub.

## [0.74.0] - 2026-06-25

### Changed
- **The hamlet is now biome-aware and reuses the trade post's buildings.** It was a single generic cottage; now it
  starts from a small village green whose lot connectors pull the trade post's `lots` pool — so a hamlet places 1–2
  of the same diverse profession shops (forge / library / fletcher / farmer / fisherman), capped, in the biome's
  materials, reusing the over-void foundation pass and villager spawning. Biome overrides mirror the trade post
  (desert sand/sandstone, savanna acacia, taiga/snowy spruce). The only new piece is a tiny per-biome hub — no new
  building designs were authored. (The old cottages remain as gametest fixtures.)

## [0.73.0] - 2026-06-25

### Added
- **Per-profession trade-post buildings** (first slice). The five shops were identical 5×5 cabins differing only by
  their job-site block; now each has a distinct design — a roof shape (gable cottage / flat / stepped pyramid) plus a
  profession feature. The blacksmith stands well apart: a stone-fronted forge with a furnace and a chimney up through
  a flat roof. Farmer and fisherman keep gable cottages (composter / barrel), the librarian gets a stepped roof and
  bookshelves, the fletcher a flat roof and a hay store. Applies across every biome style (built from each palette).

## [0.72.1] - 2026-06-25

### Fixed
- **Over-void roads no longer grow a sizable dirt floor.** The foundation pass ran *after* the lanes were bridged and
  treated the bridge's plank edge-beams as floor to support, stilting dirt under lanes that are meant to float. It now
  runs *before* the bridges are laid (a lane is still a marker over an empty deck, so it's skipped) and is
  material-agnostic — so only buildings/fields/gardens over the void get a foundation (in any biome's materials), and
  the lanes stay floating bridges.

## [0.72.0] - 2026-06-25

### Added
- **All five vanilla village styles for the trade post.** Following the desert slice, added savanna (acacia) and a
  shared spruce set used by both taiga and snowy — which diverge by island surface for now (taiga on grass with
  ferns, snowy on snow) and can split into separate sets later for snow caps. So a trade post germinating in a
  desert/savanna/taiga/snowy biome builds from biome-matched materials on a biome-matched island; plains stays the
  oak default. Added debug seeds for savanna/taiga/snowy in the Skyseed Debug tab to spawn each on demand.

## [0.71.1] - 2026-06-25

### Added
- **Forced-biome debug seeds** (creative-only, in the "Skyseed Debug" tab). A seed can now carry an optional forced
  biome: the debug seed germinates an existing theme *as if* it were planted in that biome, so the real biome
  overrides fire — no duplicated theme files. Lets you inspect any biome-adaptive island on demand without flying to
  the biome. Added: trade post (plains / desert), forest (taiga / dark forest), desert (badlands), rocky (snowy),
  aquatic (ocean / swamp), frozen (ice spikes), ladder (desert). Like the other debug seeds: no recipe/tag/guide.

## [0.71.0] - 2026-06-25

### Added
- **Biome-styled trade posts — first slice: desert.** A trade post that germinates in a desert now builds from its
  own sand/sandstone piece set on a sand island, instead of always grass + oak buildings. The trade-post generator is
  now palette-driven, so each biome gets a *distinct* piece set rather than a recolour — the shapes are near-copies
  for now, but this is the structure that lets building details (flat roofs, snow caps, …) diverge per biome later.
  `BiomeOverride` gained an optional `jigsaw`, so a biome can swap the whole jigsaw build (here: the desert pool +
  a sand surface + dead-bush ground). Working toward vanilla's five styles (desert / plains / savanna / snowy / taiga).

## [0.70.2] - 2026-06-25

### Changed
- **A trade post now reliably lands its rolled 2–4 shops**, instead of sometimes ending up with 0–1. A cap can only
  trim a surplus — it can't conjure shops when the random assembly happens to roll few — so the lot pool is now made
  entirely of shops and the assembled piece list is normalised before stamping: the rolled number of shops nearest
  the centre are kept, and every surplus lot is re-stamped in place from a new `fillers` pool (wheat fields / gardens).
  So the planned house count is guaranteed whenever that many lots placed (a tiny island may still place fewer, which
  is acceptable), and the remaining lots become the fields. New `JigsawConfig.cap_filler` names the replacement pool.

## [0.70.1] - 2026-06-25

### Changed
- **A trade post now rolls a target of 2–4 shops up front**, instead of always landing exactly 4. The target is
  rolled from the island RNG when the plan is built — so it's reproducible per seed but varies between trade posts —
  and the shop cap then trims to it. Most trade posts land 2–4 shops (occasionally fewer if a lot can't attach).
  New `JigsawConfig.cap_min`: when set in `[1, cap_count)`, the generator rolls the cap in `[cap_min, cap_count]`;
  left unset it keeps the fixed `cap_count` behaviour.

## [0.70.0] - 2026-06-25

### Added
- **Per-element caps on jigsaw assembly** (`JigsawConfig.cap_prefix` / `cap_count`). Vanilla's jigsaw has no native
  limit on how many of an element it places, so a pool allowed to run long places as many shops as fit. The compat
  layer now mirrors `generateJigsaw` but, after assembling the full piece list, drops any piece whose element name
  contains `cap_prefix` beyond the `cap_count` nearest the centre — keeping the central ones — before stamping. The
  spare lots simply don't get their (capped) building.

### Changed
- **The Trade Post is now a proper 2–4 building trade post.** Its streets run long and branch (so plenty of lots,
  fields, and over-void piers form), but a `shop_` cap of 4 holds the shops to a tidy handful while the remaining
  lots fall to wheat fields and gardens. Rebalanced the lot pool toward fields (fields were too rare before — three
  villages in a row could have none).

### Fixed
- **Buildings and piers no longer float over the void.** A new post-assembly pass (`PathSurfacer.supportFloatingFloors`)
  drops a short dirt foundation under any building or bridge floor left hanging over an open drop, so a lot or pier
  that ran off the island edge reads as anchored rather than floating in mid-air (e.g. the garden-on-a-lantern that
  hung in the sky).

## [0.69.2] - 2026-06-25

### Fixed
- **Trade Post shops now appear reliably**, and dev-generated structure templates reach the run without a manual
  wipe.
  - The street runs terminated too early, so a village often grew only one or two building lots (frequently no
    shop). Lengthened the runs (far fewer empty terminators) so a village reliably grows several lots — most
    villages now show multiple shops alongside the fields/gardens.
  - **Build:** new `syncDevStructures` Gradle task refreshes this Stonecutter version node's copy of the
    code-generated `.nbt` from the repo-root src before `processResources`, so editing a `*Templates.java` (or
    pulling new structures) takes effect on the next `runClient` — no more deleting `versions/<v>/src` by hand.
    (This was the real cause of the earlier shop-less villages: a stale node copy shadowed the current template.)
  - The `tradePostVillagePlacesShops` gametest now assembles five villages and asserts shops appear in aggregate,
    so it can't flake on an unlucky single roll.

## [0.69.1] - 2026-06-25

### Fixed
- **Trade Post villages now reliably place shops.** The streets branched into a dense grid (a 4‑way *cross*
  piece), and a 5×5 building lot hung off a 3‑wide street collided with neighbouring streets/lots — the jigsaw
  overlap check then rejected it, so most lots (and often *every* shop) silently dropped, leaving a square with a
  couple of fields and no houses. Dropped the cross piece — streets are now straights + corners, so lots have
  open space along the sides and shops/fields/gardens place reliably. A new gametest assembles a village on a
  flat platform and asserts shops actually appear (guards the regression). The underlying jigsaw treats shops and
  fields identically; the fix is purely about giving lots room.

## [0.69.0] - 2026-06-25

### Changed
- **The Trade Post is now a real street village (SKYJIGSAWPLAN Phase 1).** Its fixed plaza‑plus‑four‑shops gave
  way to a jigsaw village: a cobblestone **square** radiates a `streets` pool (straight / corner / cross + an
  empty terminator) that branches and twists at **depth 6**, with buildings hung off side `lot` connectors from a
  `lots` pool — the five trade shops plus non‑shop scenery (a fenced, watered, grown **wheat field** and a flower
  **garden**) and a weighted empty terminator so the village breathes. The lanes are marker‑surfaced by
  `PathSurfacer`, so they read as terrain‑aware **dirt paths** on the island and **self‑railing wooden bridges**
  where a lane runs out over the void — little piers off the village edge, for free.
- The villager bed scan and the connection‑link pass now follow the structure's `reach` instead of a fixed
  16‑block box (SKYJIGSAWPLAN §5.1), so every shop across the sprawl still gets its villager and its fences
  linked — and both skip unloaded chunks so a wide reach never force‑loads the void.

## [0.68.2] - 2026-06-25

### Fixed
- Path tiles surface as a **uniform worn `dirt_path`** instead of a dirt/gravel mix. The old scatter formula
  degenerated — `x*7 + z*5 mod 5` reduces to depend only on `x` — so gravel came up in regular stripes ("weird
  lines"). Dropped the gravel; the on-island paths now read like a natural village trail.

## [0.68.1] - 2026-06-25

### Changed (dev)
- **The `debug_streets` spike now lays path markers instead of baked cobblestone**, driving the new
  `PathSurfacer` end to end in-world: the street pieces bake no floor — each lays a `purple_wool` marker above its
  deck and clears its connector tile — so the surfacing pass turns the run into a terrain-aware dirt path (with a
  little gravel) on the island and a self-railing wooden-slab bridge out over the void. The seed declares
  `reach: 96` so the pass covers the full sprawl, and `PathSurfacer` now skips unloaded chunks so a wide reach
  never force-loads terrain. Throw it to see the paths + bridges.

## [0.68.0] - 2026-06-25

### Added
- **Terrain-aware path / over-void bridge surfacing — SKYJIGSAWPLAN Phase 1 foundation.** A new `PathSurfacer`
  pass turns the markers a connective jigsaw piece leaves behind into a context-matched surface: a `dirt_path`
  (with a little gravel) where the deck sits on ground, and a self-railing wooden-slab **bridge** — edge beams +
  fence railings on every open-drop side, capped dead-ends, scaling with path width — where it runs out over the
  void. Two-phase (snapshot the markers, resolve decks + edges, clear the markers last) and decides
  void-vs-ground from the block *under* the deck, so it's robust to a connector clearing the deck tile.
  Unit-tested.

### Changed
- Jigsaw structures gained a `reach` config knob — the half-extent the post-assembly passes scan around the
  origin. The connection-link pass now scans `reach` (so railings link across a *sprawling* structure, not just
  a fixed 16-block box), and the path-surfacing pass runs only when `reach > 0`. Default `0` preserves every
  existing structure's behaviour. Wired into `GenerationJob`, dormant until the street-based structures start
  laying markers (next).

## [0.67.1] - 2026-06-25

### Added (dev)
- **Jigsaw diversity spike — SKYJIGSAWPLAN Phase 0.** A throwaway creative-only `debug_streets` seed that grows
  a self-connecting cobblestone **street network**: a plaza start piece + a `straight` / `corner` / `cross` /
  `end` pool with a weighted empty terminator, recursing at `depth: 6`. It exists to prove the jigsaw really
  sprawls — branching, twisting, and (on a real island) running straight out **over the void** from rigid
  pieces that need no ground support. Throw it to eyeball the effective sprawl reach (the
  `maxDistanceFromCenter` cap). Plain decks for now; the terrain-aware path / self-railing-bridge surfacing
  (SKYJIGSAWPLAN §3a) is Phase 1. To be deleted when the real village system lands.

## [0.67.0] - 2026-06-25

### Added
- **Bastion remnant rare structure.** A ruined bastion — crumbling cracked polished-blackstone-brick ramparts on a
  polished-blackstone floor, weeping crying-obsidian corner buttresses and a wept central shard, gilded/gold accents,
  a caged magma-cube spawner and a bastion loot chest, garrisoned by two piglins and a brute — now has a **5% chance**
  of germinating on the three bastion-*biome* Large Nether seeds: Large Nether Rocky (Nether wastes), Large Nether
  Forest (crimson/warped) and Large Nether Soul (soul sand valley). It deliberately does **not** roll on the Basalt or
  Lava larges, matching vanilla's rule that bastions shun the basalt deltas. It lives in its own
  `skyseed:bastion/remnant` pool, separate from the dedicated Bastion seed's treasure/bridge/housing variants, and a
  creative-only `debug_bastion_remnant` seed germinates it on demand.

## [0.66.5] - 2026-06-24

### Changed
- The Nether chapter is **visible again** (its seeds shown as locked "?"), not hidden entirely — only the early
  *unlocking* was the bug. The `changed_dimension` reveal gate from 0.66.4 stays, so Nether seeds still don't unlock
  until you've entered the Nether; the chapter just isn't `secret` anymore.

## [0.66.4] - 2026-06-24

### Fixed
- **The Nether chapter is now actually hidden until you enter the Nether.** Patchouli categories don't honour an
  `advancement` lock (the one on the chapter was a no‑op), so the Nether seeds were showing early. The chapter is now a
  `secret` category, and each Nether seed's reveal additionally requires having entered the Nether (a
  `changed_dimension` to `the_nether`) — so the whole chapter, and its seeds, stay out of the book until you step
  through a portal.

## [0.66.3] - 2026-06-24

### Added
- **A "Rare Catch" guide** in Getting Started — always readable, it spells out how to unlock the islands that hide
  behind a rare find: the Woodland Mansion's totem (from the 1‑in‑20 Evoker Cell), the Ocean Monument's sponge, the
  Aquarium's scute/prismarine, the deep‑thrown Trial Chamber, and the badlands/jungle biome seeds. A green
  "[x] … found it!" line appears under each once you've gathered its makings — as close to a live checklist as
  Patchouli allows.

## [0.66.2] - 2026-06-24

### Changed
- **Farm, animal and structure seeds now reveal on finding their signature item**, not on crafting a prerequisite —
  Poultry on an egg or feather, Woodland Mansion on a totem, Ocean Monument on a sponge, Aquarium on a scute or
  prismarine shard, Dungeon on rotten flesh, and so on (14 seeds). The biome islands, Larges and the village chain keep
  the craft‑the‑prior‑tier unfold, so the main path stays guided while the rare islands become finds. The intro now
  tells you the rarer seeds unlock when you find the item they call for.

## [0.66.1] - 2026-06-24

### Changed
- **A blocked seed now fizzles back to you instead of stacking the island high.** Placement still slides horizontally
  to find room and tries a small, contained up/down nudge, but the old extreme vertical lifts (up to +32) are gone —
  if the island can't fit within those margins, the seed fizzles and returns to the thrower.

## [0.66.0] - 2026-06-24

### Changed
- **The Almanac now unfolds as a tech tree.** Each seed's entry is hidden until you reach its tier: crafting its
  prerequisite reveals it (Forest → Rocky → Ancient, Desert → Badlands, …), with an override so holding all its
  ingredients at least once reveals it anyway — for a lucky rare‑roll find. **Forest** is the always‑visible root, and
  the **Nether** chapter stays hidden until you set foot in the Nether.
- **Large seed recipes now take the small seed in the centre.** Each Large is built from its small (Large Forest = a
  Forest seed + logs + dirt, etc.; the Nether larges take the small Nether seed rather than the overworld large) — so a
  Large is both gated behind and crafted from its small.

## [0.65.6] - 2026-06-24

### Changed
- **Snow now caps the highest block of each column** rather than the ground. In a snowy Forest the snow settles on the
  spruce canopies and on open ground, leaving bare ground *under* the trees — the look you'd expect, instead of snow
  pooled around the trunks.

## [0.65.5] - 2026-06-24

### Fixed
- **A Forest seed on snowy plains (and grove/snowy biomes) came up bare.** Ground cover (a 90% snow layer) was placed
  before the deferred tree features, and a snow layer fails the vanilla tree's valid‑position check — so the spruces
  never formed. Generation now follows the natural order: **terrain → trees → ground cover** (placed onto the bare
  surface, skipping wherever a tree stands). A Forest island is also guaranteed at least one tree — a last‑resort
  fallback plants one if every site somehow fails.

## [0.65.4] - 2026-06-24

### Changed
- Reverted the deep‑ocean sponge drop from 0.65.3. It duplicated what the **Large Aquatic** island already does (3%
  wet sponge on its ocean pool bed, plus a 5% Ocean Monument roll) and wasn't fixing a circular dependency — there
  wasn't one. Sponge stays a Large Aquatic reward; the Ocean Monument hint and the Large Aquatic field notes now
  point there.

## [0.65.3] - 2026-06-24

### Added
- **Sponge now comes from a deep‑ocean Aquatic island.** Thrown over a `#minecraft:is_deep_ocean` biome, an Aquatic
  seed's pool comes up dark and sandy with **wet sponge on the bed** (smelt it dry) — closing the bootstrap gap where
  the Ocean Monument seed needed sponge that, until now, only a monument could give. The Ocean Monument hint and the
  Aquatic field notes point there.

## [0.65.2] - 2026-06-24

### Fixed
- The Woodland Mansion hint now points at the right Totem of Undying source — the rare **Evoker Cell** that grows on a
  Forest island thrown into a **dark forest** — instead of a village raid.

## [0.65.1] - 2026-06-24

### Changed
- **Seed hints now point you toward the rarer materials.** Each seed's hint page gained a "Where to look" line for
  its non‑obvious ingredients — which island bears them, and any biome or height that matters: gold off a Badlands
  isle, diamonds from a deep throw, the Nether materials from the foothold the matching overworld seed leaves below.
  Obvious materials (wood, dirt, cobble) are left unsaid. 30 entries enriched.

## [0.65.0] - 2026-06-24

### Changed
- **The Skyfarer's Almanac is rebuilt around progressive disclosure.** The single ~47‑page "Recipes" list and the
  grid of locked "?" entries are gone. The book now has **five chapters** — Getting Started, Overworld Islands,
  Villages & Farms, Ruins & Landmarks, and The Nether (hidden until you first set foot in the Nether). Every seed has
  one always‑visible page that reveals in stages:
  - a **hint** naming the materials to gather (always shown);
  - the **crafting recipe**, once you're holding all the ingredients (a per‑seed `gathered_<seed>` advancement);
  - the full **field notes** on what it grows, unlocked when you craft it.
  A new **Where to Begin** progression guide rounds out Getting Started.

## [0.64.1] - 2026-06-24

### Added
- **Piglin Trading Post easter egg.** Thrown in the overworld, the Nether‑native trading post no longer fizzles — it
  grows a grass island carrying the **abandoned cottage** (the Hamlet's 10% rare structure), zombie villager and all.
  Built on a small reusable mechanism: a `rare_structures` entry can now name a `dimension` so it rolls only there (an
  overworld easter egg on a Nether seed), paired with an overworld `biome_override` so the seed takes root topside.

## [0.64.0] - 2026-06-24

### Added
- **Wither Arena Island** — the Nether chapter's capstone. A new Nether‑native seed (obsidian + nether bricks + soul
  sand) that grows a blackstone island carrying an enclosed, blast‑resistant **obsidian arena**: the Wither's skull
  explosions can't break it or blow you into the void. A soul‑sand summoning patch, glowstone lighting, nether‑brick
  trim, a narrow entrance the boss can't fit through, and a sheltered corner holding a **charged respawn anchor** (set
  spawn so a death drops you back here, not home) and a `bastion_treasure` reward chest behind an arrow slit. Bring
  your own boss — the survivable venue to win the Nether Star → Beacon. **The Nether chapter is complete.**

## [0.63.0] - 2026-06-24

### Added
- **Piglin Trading Post Island** — the Nether's "village". A new Nether‑native seed (gold ingot + blackstone +
  netherrack) that grows a blackstone island carrying a trading‑post hall: an open colonnade with rafter beams and
  hanging lanterns around a central gold trade pillar, gilded‑blackstone accents and two loot chests. Three to five
  neutral piglins keep it — wear gold and drop a gold ingot to barter (vanilla). The gold‑economy hub. Unlike the
  bastion it has no fizzle rule, so it grows anywhere in the Nether.

## [0.62.0] - 2026-06-24

### Added
- **The Bastion Remnant Island now grows all three variants.** Alongside the Treasure room, a throw can come up as a
  **Bridge** (a raised blackstone bridge over a lava channel, with a stable end and loot) or a **Housing** block (a
  walled, partitioned unit around a central loot chamber) — one weighted‑random per island. Hoglins now roam the
  bastion too.
- **A hard biome‑exclusion fizzle (`fizzle` theme rule).** A theme can list `biomes` it refuses to grow in even in a
  dimension it implements, with an optional message. The Bastion uses it to **fizzle in the basalt deltas** (the
  vanilla rule), showing the thrower its own action‑bar message.

## [0.61.1] - 2026-06-24

### Changed
- **Ladder Island shafts now face a random direction.** The shaft and its cobblestone backing pick one of the four
  directions per island, instead of every ladder facing the same way.

### Added
- **Debug seeds for the ladder waterfall** (creative-only, in the "Skyseed Debug" tab): *Debug: Small Waterfall* and
  *Debug: Large Waterfall* force the 5% waterfall variant of the small / large Ladder Island, for testing.

## [0.61.0] - 2026-06-24

### Added
- **Bastion Remnant Island — a new Nether seed.** A blackstone island carrying a bastion ruin: gold and gilded
  blackstone around a **lodestone treasure plinth**, a `bastion_treasure` and a `bastion_other` chest, and a caged
  **magma-cube spawner** — with piglins, a brute and magma cubes drifting across it. Nether-native (fizzles
  elsewhere). Crafted from blackstone, gold and crying obsidian. New item, recipe, advancement, guide entry and a
  dark-gold icon. Guarded by the `bastionIsNetherNativeWithBastionJigsaw` gametest. *(This is the first,
  treasure-flavoured variant; the Bridge / Housing variants and the "fizzles over Basalt Deltas" rule are next.)*

## [0.60.0] - 2026-06-24

### Changed
- **Version strings now carry the Minecraft version** — `<mc>_<mod>`, e.g. the jar is `skyseed-1.21.1_0.60.0.jar`
  and the in-game mod version matches. Once Skyseed targets more than one Minecraft version the builds are
  distinguishable at a glance, and it tracks the per-version Stonecutter node automatically.
- **The Ladder Island waterfall drains through a capped centre.** The landing's centre is left open so the water
  sinks in instead of flooding the landing — but with a cobblestone block one below it, so the water stays contained
  *and* a player riding the waterfall down lands on the cap rather than dropping through into the void.
- **The Desert Temple no longer blows the island's bottom out.** The TNT trap is cut from ten charges (a buried 3×3
  cache plus the trigger) down to the single trigger, over a hidden obsidian floor — so the blast still stings (lost
  loot, a crater) but leaves the island's underside intact for your dropped items to land on.

## [0.59.0] - 2026-06-24

### Added
- **Large Ladder Island.** A bigger sibling of the Ladder Island, punching its shaft a full **30 blocks** down (up
  from 20) to the cobblestone landing — for when mining level is a long way below. A slightly larger island, same
  biome/dimension-aware body and 5% waterfall easter egg. Crafted **3×3** (a row of dirt over a ladder ringed by
  cobblestone). Guarded by the `largeLadderIslandPunchesDeeper` gametest.

### Changed
- **The standalone blaze spawner room is roomier.** Widened from 7×7 to **9×9** and the pitched roof removed — it was
  cramped to fight a blaze in — leaving an open-top arena.
- **The Ladder Island guide entry and recipe note no longer mention the waterfall**, so the 5% surprise stays a
  surprise.

## [0.58.0] - 2026-06-24

### Added
- **Ladder Island — a home-grown way down to mining level.** A small, biome- and dimension-aware island whose centre
  is punched through with a **ladder shaft**: ladders backed by a cobblestone wall, hanging ~20 blocks below the
  island to a **5×5 cobblestone landing** — so you can get down to mining level without bridging out over the void.
  It takes the look of wherever it lands (grass / sand / snow) and grows in every dimension (a netherrack nub in the
  Nether, end stone in the End — the shaft comes too). **5% easter egg:** the ladders come up as a **waterfall**
  instead — a single water source on the surface that water physics carries straight down the open shaft. Crafted
  from dirt, cobblestone and a ladder. New theme field `ladder_shaft` driving a new `ShaftPlanner`; new item, recipe,
  advancement, guide entry and icon. Guarded by the `ladderIslandPunchesAShaftToALanding` gametest.

## [0.57.1] - 2026-06-24

### Fixed
- **A fizzling seed is returned to the thrower instead of dropped into the void.** When a seed can't germinate where
  it's thrown (an overworld seed in the Nether, say), it used to drop itself at the failure point — which, since
  you're almost always throwing over empty sky, meant watching the seed you just crafted tumble out of reach. It now
  goes back into the thrower's inventory (or at their feet if it's full), with the fizzle smoke and hiss still playing
  at the failure point. A seed thrown by a dispenser (no player) still drops where it fizzled.

## [0.57.0] - 2026-06-23

### Added
- **A surprise blaze spawner room on the Large Nether seeds.** Each of the 5 Large Nether seeds now has a **5% chance**
  to grow with a **caged blaze spawner room** tucked on it — a standalone non-boxy nether-brick room (pitched roof,
  fence-grate windows, a doorway, soul-sand/wart braziers, a bridge-loot chest) with a permanent **blaze spawner**: a
  renewable blaze-rod source if you get lucky. Plus a creative-only **Debug: Blaze Spawner** seed (in the "Skyseed
  Debug" tab) that germinates the room on demand. Guarded by the `blazeRoomRollsOnLargeNetherSeedsAndDebugSeed`
  gametest.

## [0.56.0] - 2026-06-23

### Added
- **Large Nether seeds — a Large variant of each of the 5 Tier-2 Nether-native seeds.** Same biome content as their
  Tier-2 counterparts, much bigger (radius 11-17, mirroring the overworld Large jump) with ore counts scaled to
  match: **Large Nether Rocky, Lava, Forest, Soul and Basalt.** Recipe: **3×3 with the matching Large overworld seed
  in the centre** + 6 bulk nether blocks + 2 signature items (e.g. a *Large Rocky Skyseed* ringed by netherrack and
  nether quartz). Overworld easter eggs scale up to match — except **Large Nether Lava**, which (like Nether Lava)
  grows a full-size **Large lava island** topside, the overworld's only one. New items, recipes, advancements, guide
  entries and nether-tinted icons. Guarded by the `largeNetherSeedsAreFullSizeNetherNative` gametest. *(The 5% Blaze
  Spawner Room roll planned for these is deferred — to be added next.)*

## [0.55.0] - 2026-06-23

### Added
- **Nether Fortress Island — a new seed.** A piece of nether fortress set adrift, and built with a *form*, not a box:
  an **arched nether-brick walkway** over a glowing **magma channel**, running straight out of a square **keep** with
  a pitched roof, fence-grate windows and a caged **blaze spawner** — a renewable blaze-rod source with no fortress to
  hunt for — ending in a **nether-wart garden** and a bridge-loot chest. Wither skeletons patrol it; blazes and magma
  cubes drift past. Nether-native (fizzles in the overworld). Crafted from nether bricks, nether brick fence and a
  nether wart block. New item, recipe, craft advancement, guide entry and a nether-brick-tinted icon. Guarded by the
  `netherFortressIsNetherNativeWithFortressJigsaw` gametest.

## [0.54.1] - 2026-06-23

### Added
- **Ruined Portals that surface on big islands now get a twin too.** The cross-dimension portal pairing (v0.54.0)
  previously only fired for the dedicated Ruined Portal seed; now the rare 1%-chance ruined portal that can roll on
  *any* large island also grows its linked twin in the other dimension. (Internally the `twin` flag now names the
  theme to pair, and lives on both the theme and the rare-structure config, routed through the island plan — so any
  rolled structure can opt into a twin.)

## [0.54.0] - 2026-06-23

### Added
- **Ruined Portals now come in pairs, linked across dimensions.** Thrown in the Nether, a Ruined Portal Skyseed now
  grows a small netherrack island carrying an unfinished frame (instead of fizzling). And whenever a Ruined Portal is
  thrown on *either* side, a matching one is grown at the vanilla **8:1 linked coordinate** in the other dimension
  (overworld ÷ 8, nether × 8), placed as close to the link as possible — so repairing and lighting **both** frames
  connects them into a real working portal pair, with no special linking code (vanilla's own portal search does it).
  The split is deliberate: the **overworld** portal always carries the goodies (the ruined-portal loot chest, gold
  blocks); the **nether** portal is just the bare, repairable frame. A twin never spawns a twin of its own.
- Internally, a general convention: a structure can ship a Nether variant by providing a `<pool>_nether` template
  pool, which is preferred automatically in the Nether (the Ruined Portal uses it for its no-goodies frame).

## [0.53.0] - 2026-06-23

### Added
- **Tier-2 Basalt — a full-size Basalt Deltas (tiny badlands topside), completing the Tier-2 Nether seeds.** The
  fifth and final Tier-2 Nether-native seed, and the most dangerous island in the mod: a full-size jumble of
  **basalt** over blackstone, bristling with jagged **basalt columns**, scarred with magma-block patches and shallow
  lava wells, with **Magma Cubes** between the spires and the odd **Ghast**. Its core is salted with **gilded
  blackstone** (gold when mined). Crafted (2×2) from a **Badlands Skyseed** + basalt + a lump of gilded blackstone.
  Thrown topside it makes a tiny badlands butte (red sand, terracotta, a glint of gold). With this, **all five
  sketched Tier-2 Nether seeds are done** (Rocky, Lava, Crimson/Warped, Soul, Basalt). Guarded by the
  `netherBasaltIsFullSizeWithTinyBadlandsOverworld` gametest.

## [0.52.1] - 2026-06-23

### Changed
- **Tier-2 Nether seed recipes are now compact 2×2 crafts built on their overworld Skyseed.** Instead of a full 3×3
  of Nether blocks, each Tier-2 Nether seed is now its matching overworld seed infused with a couple of Nether
  blocks and a signature ingredient — cheaper, and a clear "upgrade the overworld seed into its Nether form"
  progression (the parent seed is consumed):
  - **Nether Soul** = 2 soul sand + a **Desert Skyseed** + a bone block.
  - **Nether Rocky** = 2 netherrack + a **Rocky Skyseed** + nether quartz.
  - **Nether Lava** = 2 basalt + an **Aquatic Skyseed** + a bucket of lava (returned empty).
  - **Nether Forest** = crimson + warped stems + a **Forest Skyseed** + a shroomlight.

## [0.52.0] - 2026-06-23

### Added
- **Tier-2 Soul — a full-size Soul Sand Valley (tiny desert topside).** The fourth Tier-2 Nether-native seed: a
  full-size island of **soul sand** and soul soil, riddled with **bone fossils** and lit by ghostly **soul fire**,
  haunted by a pack of **Skeletons** (with Endermen and the odd Ghast). Crafted from a ring of soul sand around a
  single **bone block** — the fossil at its heart (soul sand from the Nether, a bone block from an overworld fossil
  or crafted from bones). Thrown in the overworld it makes a tiny desert island instead. New item, recipe, craft
  advancement, guide entry and a soul-sand-tinted icon. Guarded by the `netherSoulIsFullSizeWithTinyDesertOverworld`
  gametest.

## [0.51.1] - 2026-06-23

### Changed
- **The default seed icon is now an unmistakable placeholder.** The Forest Skyseed got its own dedicated icon (the
  green orb that used to be the generic fallback), and the generic `island_seed` texture is now a plain **white ball
  with a question mark**. So any future seed that ships without its own icon shows a clear "?" placeholder instead of
  masquerading as a Forest seed. (The creative-only debug seeds use this placeholder by design.)

## [0.51.0] - 2026-06-23

### Added
- **Tier-2 Crimson/Warped — a full-size fungal forest (and a tiny grass island topside).** The third Tier-2
  Nether-native seed: a full-size island thick with **huge fungi**. **Crimson** by default (crimson nylium, towering
  crimson fungi, weeping vines, shroomlight, a pack of Hoglins and Piglins); thrown in a **Warped Forest** biome the
  whole isle turns teal — warped nylium, huge warped fungi, nether sprouts, Endermen. Crafted from crimson + warped
  stems, shroomlight and a nether wart block. Thrown in the overworld it shrugs into a tiny grass island (a seed's a
  seed). New item, recipe, craft advancement, guide entry and a crimson-tinted icon. Guarded by the
  `netherForestIsCrimsonWarpedWithTinyOverworld` gametest.

## [0.50.0] - 2026-06-23

### Added
- **Tier-2 Lava — a full-size lava lagoon, and the overworld's first lava island.** The molten counterpart to the
  Aquatic isle: a full-size **basalt** island built around a contained **lava lake**, with magma-block shores, a
  wandering pack of **Striders** and a Magma Cube or two. Crafted from blackstone, magma blocks and a bucket of lava
  (you keep the bucket). Because the overworld has no lava island of its own, this is the one Tier-2 Nether seed that
  *also* grows full-size when thrown topside — a stone-bodied volcanic isle with the same lava lake (Striders and
  all), rather than the tiny easter egg Nether Rocky makes. New item, recipe, craft advancement, guide entry and a
  lava-tinted icon. Guarded by the `netherLavaIsFullSizeInBothDimensions` gametest.

## [0.49.0] - 2026-06-23

### Added
- **Easter egg: throw a Nether Rocky seed in the overworld and it makes a tiny rocky island.** The mirror of the
  Tier-1 adaptations — instead of fizzling, a Nether-native seed thrown topside grows a deliberately tiny (~7×7×4)
  plain **stone** island with sparse iron and gold. Throw it low enough (Y ≤ 8) and it comes out **deepslate**
  instead. A "yeah, I figured that'd happen" sort of thing; the real, full-size Nether Rocky island is still only
  down in the Nether.

## [0.48.0] - 2026-06-23

### Added
- **The first Tier-2 Nether-native Skyseed: Nether Rocky.** A **full-size** Nether mining island — the size of a
  normal overworld seed's island, *not* the tiny foothold an overworld seed makes in the Nether. A netherrack body
  over a **blackstone** core, packed with **nether quartz** and **nether gold**, with **gilded blackstone** and
  **ancient debris** for the patient; throw it low near the lava sea and the deepest isles run richest. Crafted from
  netherrack, blackstone and quartz — all Nether-mined — it's the payoff for committing to the Nether and the first
  proof of the Tier-2 design. New item, recipe, craft advancement, guide entry and a netherrack-tinted icon. Fizzles
  in the overworld. Guarded by the `netherRockyIsNetherNativeAndFullSize` gametest.

## [0.47.0] - 2026-06-23

### Added
- **Large terrain seeds adapt in the Nether too — same form, ~1.5× bigger.** All eight Large terrain Skyseeds
  (Rocky, Desert, Badlands, Aquatic, Ancient, Mushroom, Forest, Lush) now grow their normal seed's Nether island
  when thrown in the Nether — just about 1.5× the size of a normal seed's Nether island (shape radius 3–4 vs 2–3),
  with the same blocks, ores, mobs and decoration. Still a fraction of their lavish Overworld selves: yes, you *can*
  toss a Large overworld seed down here, but it remains emphatically *not* the efficient way to build in the Nether.
  Guarded by the `largeSeedsAdaptInTheNether` gametest.

## [0.46.0] - 2026-06-23

### Added
- **Lush adapts in the Nether — a vine grotto.** Throw a Lush Skyseed in the Nether and it grows the prettiest little
  island down there: **warped nylium** lit by **shroomlights**, **weeping vines** hanging beneath, warped roots and
  nether sprouts underfoot, and an Enderman or two — calm and dry, no pond. This **completes the Tier-1 Nether
  adaptations**: all eight viable terrain seeds (Rocky, Desert, Badlands, Aquatic, Ancient, Mushroom, Forest, Lush)
  now have a Nether form. (Meadow and Frozen fizzle by design.)

## [0.45.0] - 2026-06-23

### Changed
- **A Nether/End override never inherits Overworld content.** A dimension-keyed `biome_override` is now a complete
  spec for that dimension: any field it doesn't set defaults to neutral/empty (a netherrack/end-stone body, no ores,
  no decoration, no mobs, no pond, a small shape) instead of falling back to the theme's Overworld base. So overworld
  ore, plants, mobs or terracotta strata can't leak across the portal when an override omits a field. (Overworld
  generation is unchanged — the base config only applies where it's valid for the dimension.)

## [0.44.0] - 2026-06-23

### Added
- **Forest adapts in the Nether — a fungal forest.** Throw a Forest Skyseed in the Nether and it grows a little fungal
  patch instead of a grove: **crimson nylium** with crimson roots and fungi, **Hoglins** (the Nether's food animal)
  and Piglins by default, or **warped nylium** with warped roots, nether sprouts and twisting vines and **Endermen**
  when thrown into a warped forest. Shroomlights glow on the floor and weeping vines hang underneath. (The dense
  huge-fungi forest is reserved for the future Tier-2 Crimson/Warped seeds.)

## [0.43.0] - 2026-06-23

### Added
- **Mushroom adapts in the Nether — a mushroom island.** Throw a Mushroom Skyseed in the Nether and it grows a calm
  little mycelium island over netherrack, dotted with mushroom-cap patches and small mushrooms and grazed by
  **mooshrooms** — the Nether's scarce source of food and leather. A gentle change of pace among the harsh islands.
  (The overworld mushroom field's "nothing hostile spawns" is a biome property, so it doesn't carry into the Nether —
  the value here is the mooshrooms, not safety.)

## [0.42.0] - 2026-06-23

### Added
- **Ancient adapts in the Nether — a haunted deep.** Throw an Ancient Skyseed in the Nether and it grows a dark
  blackstone island shot through with **soul-sand veins**, buried **bone fossils** and the odd **Ancient Debris**,
  flecked with soul soil and lit by soul lanterns, with skeletons and the odd Enderman. The eerie debris-mining island.

### Changed
- A theme's `lava` veins/lakes are now home-dimension only (like rare structures), so an overworld lava field tuned
  for a big island doesn't swamp a tiny adapted Nether one — the Nether adaptation supplies its own lava (e.g.
  Aquatic's lava lagoon).

## [0.41.0] - 2026-06-23

### Added
- **Aquatic adapts in the Nether — a Lava Lagoon island.** Throw an Aquatic Skyseed in the Nether and its pond comes
  up as a contained pool of **lava** instead of water (the clever bit — water can't survive down here): a tiny basalt
  island with magma-block shores, a **Strider** riding the lava, and a magma cube or two, with a little Nether Gold.

### Changed
- Rare structures (igloo, ocean ruin, vault cell, …) are now gated to a theme's home dimension, so an adapted Nether
  island never rolls an out-of-place overworld ruin.

## [0.40.0] - 2026-06-23

### Added
- **Badlands adapts in the Nether — a Basalt Deltas island.** Throw a Badlands Skyseed in the Nether and it grows a
  tiny Basalt Deltas fragment instead of the mesa: blackstone over a basalt body, scattered with glowing **magma
  blocks** (the deltas' stand-here-and-burn hazard), a little **gilded blackstone** and Nether Gold, and magma cubes
  bouncing around. The overworld terracotta strata are dropped.

### Changed
- A `biome_override` can now replace or clear a theme's `fill_bands` (banded body), so an adaptation can drop strata
  that shouldn't carry across dimensions — Badlands' terracotta bands don't follow it into the Nether.

## [0.39.0] - 2026-06-23

### Changed
- **Nether islands grown from overworld seeds are now deliberately tiny (~7×7×4).** A reused overworld seed in the
  Nether gives you a *foothold* — some netherrack / soul sand and a little ore to bootstrap — but it's small on
  purpose. The substantial, richer Nether islands are meant to come from the (upcoming) **Nether-specific seeds**, so
  reusing an overworld seed is a convenience, not a shortcut. Rocky and Desert (the two adapted so far) are shrunk
  accordingly, with their ore scaled down to match the smaller volume. A deliberate shift of weight onto the Nether
  seeds — it should make crafting them the main event. (See `SKYNETHERPLAN.md`.)

## [0.38.1] - 2026-06-23

### Fixed
- **Structure fences, panes and walls now connect.** Jigsaw (structure) placement copies blockstates verbatim, so a
  fence or glass pane lands as an unconnected post. After pasting *any* structure, Skyseed now re-derives the
  connection state of every fence / pane / wall in its footprint with the game's own shape update — so the Evoker
  Cell's windows, and any structure's railings and bars, link up to their neighbours (and the surrounding terrain).
- **Evoker Cell front:** the dark-oak door is now framed by wood, with the red windows moved out to the edges next
  to the cobblestone pillars instead of crowding the door.

## [0.38.0] - 2026-06-23

### Added
- **Desert adapts in the Nether — a Soul Sand Valley island.** Throw a Desert Skyseed in the Nether and it grows a
  Soul Sand Valley instead of the sand island: soul sand over soul soil and a basalt deep, scattered with the eternal
  blue of **soul fire**, with **bone-block fossils** buried in the basalt and a little Nether Quartz and Gold.
  Skeletons (and the odd Enderman) wander it. Soul sand is the gate to the **Wither** and **Soul Speed**.

## [0.37.1] - 2026-06-23

### Changed
- **The Igloo looks like an igloo.** It was a sealed 5×5×5 snow cube; it's now a rounded snow dome (octagonal
  footprint, two wall courses, an inset shoulder and a cap) with a doorway you can actually walk through, furnished
  with a hearth, a workbench, the cleric's brewing stand + cauldron, an igloo-loot chest, a redstone-torch glow and
  carpet. (The shoulder arches over the doorway, so the interior still can't see the sky and the zombie villager
  inside doesn't burn.)
- **The Evoker Cell looks like a mini woodland mansion.** It was a sealed dark-oak box with no way in; it's now a
  mansion fragment — cobblestone corner pillars and a foundation course, dark-oak walls with white-framed glass
  windows (and the illagers' red windows flanking a **dark-oak front door**), and a pitched dark-oak stair roof.

## [0.37.0] - 2026-06-23

### Added
- **Seeds now fizzle in dimensions they don't implement.** This completes the adapt-or-fizzle model: a Skyseed only
  grows where it has an implementation — its declared base `dimensions` (now spelled out on every seed, all
  `["minecraft:overworld"]`) or a dimension-keyed `biome_override`. Thrown anywhere it doesn't implement — an
  overworld seed into the Nether or End — it puffs out and drops back instead of growing the wrong, foreign island.
  A future Nether-only or End-only seed therefore gets the overworld fizzle for free (it simply won't declare
  overworld). Rocky still adapts in the Nether (it declares overworld *and* carries Nether overrides).

### Changed
- Non-dimensioned `biome_overrides` are scoped to the theme's base dimension(s), so an overworld biome/height tweak
  can't leak onto a seed grown in another dimension.

## [0.36.0] - 2026-06-23

### Added
- **Rocky adapts in the Nether — the first Nether island.** Throw a Rocky Skyseed in the Nether and, instead of the
  overworld stone island, it grows a **Nether mining island**: a netherrack body over a blackstone core, seeded with
  Nether Quartz and Nether Gold, and — the lower you throw it, near the lava sea — **Ancient Debris** (the only route
  to Netherite). Zombified Piglins, a Magma Cube and the odd Piglin wander it. This rides a new general mechanism:
  `biome_overrides` now take an optional **`dimension`** key, so a seed's Nether (or any other-dimension) form is just
  a dimension-gated override — no new item, no parallel system. The other terrain seeds don't adapt yet (they still
  grow their overworld form in the Nether); they follow one at a time.

## [0.35.6] - 2026-06-23

### Fixed
- **The Ruined Portal frame was one row too short to ever be a portal.** It built a 4×4 frame (2×2 inner opening),
  which can't be lit even if fully repaired — a working Nether portal needs a 2×3 inner (4×5 frame). It's now a
  proper 4×5 ruined frame with a decayed top-right corner: it reads like a real ruined portal *and* can be repaired
  into a working one by filling the two missing top blocks. Regenerated `portal.nbt`; applies to the Ruined Portal
  seed and the 1%-on-big-islands version.

## [0.35.5] - 2026-06-23

### Changed
- **The legacy-world warning now presents the in-place conversion as a genuine, equal option.** Now that the reset
  is interruption-hardened, the login message offers `/emptynether` and `/emptyend` as a normal, safe way to fix an
  older world — on equal footing with starting fresh — instead of a scary caveat-laden last resort.

## [0.35.4] - 2026-06-23

### Changed
- **Hardened the `/emptynether` / `/emptyend` reset against interruption.** Three changes so an ill-timed crash or
  power loss can't corrupt or half-convert a save: the `level.dat` rewrite now happens *last* and *atomically* (it's
  written to a temp file and atomically moved into place, so the real file is never seen half-written); the old
  chunks are deleted *before* that flip, so any interruption leaves `level.dat` still pointing at the original
  generator — the dimension just regenerates consistently and the command can be re-run, instead of leaving a
  half-void/half-vanilla mix; and the original `level.dat` is copied to `level.dat_skyseed_backup` first as a
  recovery point. The blast radius stays tiny: only `level.dat` and the target dimension's `region`/`entities`/`poi`
  folders are ever touched — the overworld, player data and everything else are left alone.

## [0.35.3] - 2026-06-23

### Added
- **`/emptynether` and `/emptyend` — convert a legacy world in place.** A rescue path for the older-world warning:
  instead of starting fresh, an operator (or single-player with cheats) can wipe and regenerate just the Nether or
  End with the new void generation. `/emptynether` first explains it will *permanently destroy* that dimension and
  asks you to confirm with `/emptynether force`. Because a dimension's generator is baked into the save and can't be
  swapped live without risking corruption, the reset is applied safely at shutdown: it rewrites the single generator
  `settings` entry in `level.dat` and deletes that dimension's chunk folders, so the empty version regenerates the
  next time the world loads. Anyone standing in the doomed dimension is moved to spawn first, and the legacy-world
  login warning now points at these commands. (The End's entry-triggered dragon caveat from v0.35.1 still applies to
  a converted world.)

## [0.35.2] - 2026-06-23

### Added
- **Older-world warning for the Nether/End.** A world's dimensions are baked in when it's created, so a save
  started before v0.35.x keeps the vanilla Nether and End — there's no way to retrofit the empty Skyseed ones
  without a fresh world. The mod now checks the live Nether/End generators on load and, if they're still the
  vanilla terrain, shows the player a one-line heads-up at login recommending a new world (the overworld is
  unaffected). New worlds are also stamped with the Skyseed version they were created on, and the active mod
  version + the world's creation version are logged on every load. *Why now:* with the overworld, Nether and End
  all emptied as of v0.35.1, this is the last expected world-breaking change — so anyone starting fresh today
  shouldn't need to restart again for the dimension work.

## [0.35.1] - 2026-06-23

### Added
- **Pre-emptied the End** — the same treatment as the Nether, done early on purpose: so that whenever the End
  chapter actually gets built, players won't have to start a new save to see it. `the_end` in the `skyseed:skyblock`
  preset now uses a new `skyseed:void_end` void noise settings (no terrain), while keeping the standard
  `minecraft:the_end` biome source so all the End biomes stay available for later. Applies to newly created worlds.
  Two differences from the Nether worth knowing: you arrive on the game's hardcoded obsidian platform (no lava to
  fall into), and the ender dragon fight is triggered by *entering* the dimension rather than by terrain — so for
  now a dragon still spawns over the void on first entry. Deciding what happens to it is part of the (still
  unwritten) End chapter.

## [0.35.0] - 2026-06-23

### Added
- **Emptied the Nether** — the first step of the Nether chapter (and, as is tradition, the way the overworld
  started). The `skyseed:skyblock` world preset now generates `the_nether` as void (no natural terrain), the same
  trick that voids the overworld, but with a **lava sea** filling everything below Y 32 instead of empty air — a
  hellish floor and light source you'd fall into rather than open sky. The five Nether biomes still generate
  (multi-noise), so you explore the void to find them, and the dimension keeps its own feel (ultrawarm, red fog).
  New `skyseed:void_nether` noise settings; applies to newly created worlds. A portal-arrival platform, the
  Nether Skyseeds, and the structures follow.

## [0.34.9] - 2026-06-23

### Fixed
- **Guide book: missing seed recipes, and the Ocean Monument seed's icon.** The recipe almanac was missing the
  **Outpost, Ocean Monument, Trial Chamber and Woodland Mansion** crafting pages — added, so the book now lists
  every craftable seed. The **Ocean Monument Skyseed** also reused the generic seed texture; it now has its own
  prismarine icon, plus a field-notes entry and its craft advancement, so it's fully documented like every other
  seed.

## [0.34.8] - 2026-06-23

### Added
- **Varied, gentler river/pond banks.** A sheer carved channel can now slope down to the waterline instead of always
  dropping straight to it. Each island rolls a bank style — **steep** (sheer, as before), **sloped** (banks step
  down to a flush shore over 2–3 rings), or a coherent **mix** of the two — so islands differ from one another. The
  flush inner ring this creates is also where sugar cane grows, so gentle-banked rivers get their greenery back.

## [0.34.7] - 2026-06-23

### Fixed
- **Sugarcane on river/pond banks no longer instantly pops.** Bank placement only checked that an adjacent
  *column* held carved water (no Y), so on a steep bank the cane could land several blocks above the water surface —
  where no water sits beside its supporting block — and broke on the first tick. Sugarcane is now placed only where
  its supporting block is dirt/sand-type ground with water horizontally beside it at the same level (so it's always
  next to, and one up from, a water block). Other bank plants are unaffected.

## [0.34.6] - 2026-06-23

### Changed
- **Reworked the placement fix so new islands can sit right next to existing ones — and you can hop onto them.**
  v0.34.5's distance check was too strict: a precise throw a short way off the start island got shoved far *upward*
  instead of placing an island beside you. Reverted to a **block-level overlap** test (islands may sit flush —
  touching is fine, only real interpenetration is rejected), and on a collision the island now nudges
  **horizontally** off whatever it would grow into, out to a decent distance, falling back to up/down lifts only
  when there's genuinely no horizontal room. Engulfment and player-burial are still rejected, but islands are no
  longer held apart, so close placement (especially in precise mode) works.

## [0.34.5] - 2026-06-23

### Fixed
- **Islands could germinate inside an existing island.** The old check tolerated up to 5% of the *new* island's
  blocks overlapping solid, so a large island could swallow a small one (its blocks were under that 5%), and it kept
  no gap at all. Replaced it with a proper **distance check**: every island now records its footprint, and a new
  throw is rejected if it comes within a clearance of any recorded island. The keep-out is an oval — **wider than
  deep** (islands are far wider than tall) — and the required gap is the sum of both islands' radii plus a margin, so
  a big island reserves a bigger berth than a small one.
- **A throw can no longer bury you.** Germination is rejected (nudged up, then fizzled if nothing's clear) when it
  would grow over a player, so you can't end up immersed inside a freshly grown island.

## [0.34.4] - 2026-06-23

### Added
- **Glow lichen** now hangs under **Lush** and **Ancient** islands (added to their underside decoration). It's a
  multiface block, so it's placed with its UP face set, clinging to the island's bottom and glowing. Shears it off.
- **Coral fans + small coral plants** — the warm-ocean reefs on **Aquatic** and **Large Aquatic** now grow the full
  set: the three coral fans that were missing (brain / bubble / horn) and all five small coral plants, alongside the
  coral blocks already there. Every coral variant is now obtainable. Both close their `MISSINGBLOCKSPLAN.md` gaps.

## [0.34.3] - 2026-06-23

### Added
- **Bamboo.** A Forest / Large Forest seed thrown over a **bamboo jungle** now comes up as a **bamboo forest** —
  a dense bamboo grove with scattered jungle trees and podzol. Thrown over a regular **jungle** or **sparse
  jungle** (the other biomes where bamboo grows naturally) it gets a light sprinkle of bamboo among the jungle
  trees. (Bamboo plants in one block tall and grows up over time, like the real thing.) The new
  `bamboo_jungle` override sits before the general `#is_jungle` one so the tag doesn't swallow it. Closes the
  bamboo gap from `MISSINGBLOCKSPLAN.md` — every bamboo block is now craftable.

## [0.34.2] - 2026-06-23

### Added
- **Bonus chest.** The vanilla **"Generate Bonus Chest"** world-creation checkbox now does something on a
  Skyseed world: when it's ticked, a starter chest is placed on the grass right beside the spawn, holding a
  wooden tool set (sword / pickaxe / axe / shovel / hoe), 16 torches, apples + bread, a few oak logs, and some
  coal. Read from the world's `WorldOptions.generateBonusChest()` as the starter island is built; off unless you
  tick the box.

## [0.34.1] - 2026-06-23

### Added
- **Hidden debug seeds** for the rare structures that otherwise only appear by chance — **Igloo, Abandoned
  Cottage, Ocean Ruin, Evoker Cell, Vault Cell, Trail Ruins**. Each germinates that structure as a dedicated
  island (reusing the existing rare-structure jigsaw pools — no new templates), so it can be spawned on demand
  instead of throwing dozens of seeds to roll it. They live in a separate **"Skyseed Debug"** creative tab and
  are **creative-only**: no recipe, kept out of the `#skyseed:skyseeds` tag, and no guide entry. (Vault Cell and
  Trail Ruins germinate buried, exactly like the real rolls — fly or dig down to inspect.)

## [0.34.0] - 2026-06-23

### Added
- **Ocean Monument** — a new structure island, *and* a 5% rare roll on a Large Aquatic island thrown over an
  ocean biome (both share one `ocean_monument/monument` template + jigsaw pool). A 13×13 prismarine basin
  (prismarine / bricks / dark prismarine, lit by sea lanterns) holds a contained, open-top pool with
  dark-prismarine corner towers; an **elder guardian + four guardians** spawn submerged in it (guardians added
  to the aquatic-spawn set so they don't beach), guarding a gold-block cache and a `chests/buried_treasure`
  chest — a **Heart of the Sea** + nautilus shells for a **conduit**. A wet-sponge niche sits in the west wall.
  This closes the biggest overworld gap in `MISSINGBLOCKSPLAN.md`: mining the build yields prismarine, sea
  lanterns and sponges, and the guardians drop **prismarine shards** — which also un-blocks the **Aquarium** seed
  recipe (it required shards, previously unobtainable). New `ocean_monument` seed (gold blocks + sponge +
  diamond). Also fixed: the three newest structure seeds (Outpost, Trial Chamber, Woodland Mansion) were missing
  from the `#skyseed:skyseeds` tag — added.

## [0.33.0] - 2026-06-23

### Added
- **Lava.** A new optional `lava` theme field (orthogonal to the biome-override palette bands, so it doesn't
  duplicate them) adds two things: a lava **vein** — a 4–8 block lava cluster grown into the core like an ore,
  rolled at `vein_chance` — and Y-banded lava **lakes** — a contained lava pool carved like a pond, where the
  first matching throw-height band rolls and a hit suppresses the theme's water pond. Wired up:
  - **Rocky / Large Rocky** — a 5% lava vein, plus a lava lake whose odds rise with depth: 1% at normal height,
    5% low, 20% sub-zero (Y < 0).
  - **Ancient / Large Ancient** — a 5% lava vein, plus a 20% lava lake at any height.
  - **Aquatic / Large Aquatic** thrown sub-zero (Y < 0) — comes up as a stone/deepslate island with a guaranteed
    lava lake instead of its water one.
  - **Ruined Portal** (the dedicated seed and the rare-encounter, same template) — a few lava blocks at the foot
    of the frame, sunk flush into the levelled pad so the surrounding ground walls them in.

  Lava lakes reuse the pond carving + containment, so they sit still and don't sheet off the island. Guarded by
  a new `aquaticSubZeroHasLavaLake` gametest; the generation golden master is unchanged (no test theme uses lava).

## [0.32.9] - 2026-06-22

### Fixed
- **Pillager Outpost**: the watch-platform lantern no longer floats in mid-air — it hangs on a chain dropped
  from the roof ridge. The golem cage's fences already link (the v0.32.8 all-fence ring + `linkFences`); the
  `outpostHasSpawnerAndCage` gametest now also asserts a cage-edge fence is connected, to keep it that way.

### Docs
- `description.md`: fleshed out the **Large**-variant twist for all ten terrain islands (Forest, Mushroom,
  Meadow and Ancient were the four still missing one), and added a line making clear each Large variant is its
  own separate, pricier seed — so the ten terrain types are twenty islands in all.

## [0.32.8] - 2026-06-22

### Fixed
- **Pillager Outpost — golem suffocation**: the iron golem now spawns on the cage floor (it was spawned one
  block up, jamming its ~2.7-tall head into the floor above), and the cage is an all-fence ring instead of having
  corner logs (a full block there sat inside the ~1.4-wide golem's eye-box and suffocated it). Spawn point is
  also chosen by a clearance search now. Guarded by a new `outpostGolemFitsInCage` gametest.
- **Pillager Outpost — unlinked fences**: the watch-platform railing and the cage now connect up. Jigsaw
  placement copies stored blockstates verbatim with no neighbour update, so fences are pre-linked to their
  neighbours when the template is generated, via a new `StructureParts.linkFences`.
- **Woodland Mansion — wing gap**: the side wings now butt flush against the central hall instead of leaving an
  open slot beside each doorway. The box-edge connector plane is walled across the wing's footprint (a jamb), so
  the wing meets solid wall — without moving the connector and re-triggering the jigsaw overlap rejection.
- **Woodland Mansion — staircase**: removed the lantern that hung in the open stairwell; moved the stairs one
  column inward so the corner log pillar no longer blocks the climb's exit onto the upper floor; and stopped
  carving the stairwell's near row so the upper-hall carpet no longer floats over the opening.

## [0.32.7] - 2026-06-22

### Internal
- **Code-review cleanup** (B4, C1–C5, D1, P1): trimmed the dead NeoForge-MDK example comments from
  `build.gradle`; documented the nullable-sentinel returns (`@return … or {@code null}`); replaced
  fully-qualified names with imports (`ThrowableItemProjectile`, `ResourceLocation`); braced and reflowed
  `PondCarver`'s pond-bed/shore/column helpers; named the tunable magic numbers (depth-bulge exponent,
  deep-core fraction, vein face-grow chance, seed tries, pond extent / rim wobble, pad clear-height);
  re-sorted `GenerationJob`'s imports; rewrote the stale `IslandSeedEntity` class Javadoc (no more
  "milestone 4 placeholder"); and documented the un-budgeted single-tick jigsaw trade-off.
- Extracted the duplicated rim-harmonic routine into a shared `RimNoise` helper (used by both `ShapeBuilder`
  and `PondCarver`). Behaviour-preserving: the `islandOutputIsStable` golden master stays byte-identical and
  all 17 gametests pass; compiles warning-free under `-Xlint:all`.

## [0.32.6] - 2026-06-22

### Internal
- **Split the `IslandGenerator` god class** (codereview A1): 1096 lines → a ~290-line orchestrator plus six
  focused, package-private collaborators — `ShapeBuilder` (terrain pass), `OrePlanner`, `PondCarver`,
  `DecorationPlanner` (+ `CustomTrees` for the hand-built mangrove/azalea/ice-spike), `MobPlanner` — and a
  shared `Scatter` record. `planIsland` now reads as the generation pipeline, threading one `RandomSource`
  through the passes in the original order; each pass is independently testable.
- Guarded by a new **golden-master test** (`islandOutputIsStable`) fingerprinting the exact generation output
  (centre-relative block checksum + entity/structure counts) of 5 themes covering all six planner paths. The
  refactor is behaviour-preserving: every fingerprint is byte-identical and all 17 gametests pass. Coverage
  held — orchestrator 99.3%, new classes 96.8–100% (ShapeBuilder/CustomTrees/Scatter 100%).

## [0.32.5] - 2026-06-22

### Internal
- **De-duplicated the structure templates** (codereview A2). A package-level `Built` record replaces 14 nested
  copies, and `StructureParts` now owns the shared `writeIfAbsent`/`jig`/`mobSpawner` helpers (plus the existing
  `anchor`/`lootChest`); the per-file re-implementations are gone. ~160 lines of copy-paste removed across 15
  files. Behaviour-preserving: regenerating all 46 structure `.nbt` produced zero diffs, and the gametests pass.
- Also normalized line endings (`.gitattributes` `* text=auto eol=lf`), stopping the LF/CRLF commit warnings.

## [0.32.4] - 2026-06-22

### Internal
- Raised `IslandGenerator` (the largest upcoming refactor) test coverage from **64% to ~99%** with targeted
  tests + tiny themes that exercise the previously-untested paths: river-style ponds (`riverColumns`),
  hand-built mangroves (`buildMangrove`), biome-override waterfalls (`placeWaterfalls`), and an all-bogus-ids
  theme that drives the warn/fallback branches (`resolveBlock`/`resolveScatter`/`resolveBands`/`resolveEntity`
  and unknown features). The remaining few lines are unreachable defensive branches. Overall ~76% line.

## [0.32.3] - 2026-06-22

### Internal
- Extended the GameTest suite to cover the **world-apply pipeline** that was at 0%: `IslandSeedEntity`
  (throw → arm → germinate, precise-mode targeting, and an NBT save/load round-trip) and `GenerationJob`
  (draining a structure island — block stream, jigsaw cottage, villager-at-bed, iron golem, animal pack).
  Coverage of those two classes went **0% → 71% / 77%**; overall ~73% line. Adds two tiny test-only themes
  (`skyseed:gametest/island`, `skyseed:gametest/structure`).

## [0.32.2] - 2026-06-22

### Internal
- The build now compiles with **`-Xlint:all`** (deliberately *not* `-Werror`, so warnings stay visible
  instead of pressuring suppression). Removed all three `@SuppressWarnings` and **fixed** the warnings they
  hid: `Mob.finalizeSpawn` → `EventHooks.finalizeMobSpawn` (worldgen mob spawns now fire the NeoForge
  FinalizeSpawn event) and `BlockStateBase.blocksMotion()` → a position-aware collision-shape check. The
  tree compiles warning-free.
- Added **test-coverage measurement**: `./gradlew gameTestCoverage` attaches JaCoCo to the gameTest run →
  `build/reports/jacoco/`. The GameTest suite covers ~65% of the mod's own lines (generation core well
  covered; the entity germination loop and `GenerationJob` world-apply are the main gaps).

## [0.32.1] - 2026-06-22

### Internal
- Added a **NeoForge GameTest suite** (`gametest/SkyseedGameTests.java`, run with `./gradlew
  runGameTestServer`) covering island-generation and structure invariants — every theme plans without
  error, generation is deterministic and bottom-up sorted, rocky carries ore, structure themes record a
  jigsaw site, the mansion plans its evoker garrison, and the outpost/trial-chamber pieces keep their key
  blocks. This is the safety net for the refactors tracked in the new `codereview.md`.

## [0.32.0] - 2026-06-22

### Changed
- **Pillager Outpost rebuilt — wider, with a camp.** The cramped 5×5 box became a **7×7 cobblestone-and-dark-oak
  watchtower** on a larger island, fixing both old problems:
  - The iron-golem cage sits in a **semi-open arched base** with room to walk around it to the corner ladder (you
    no longer have to break the cage to get past it).
  - The pillager spawner moved to an **enclosed middle room** (walls, floor and ceiling), so spawned pillagers
    can't fall off the island or get stuck in a tree — you fight them as you climb. Above it is an open watch
    platform under a pitched roof.
  - The base is ringed by a small **camp**: two canvas tents, an archery target, a campfire with log seats, a
    banner on a pole, and hay-bale supplies. The outpost island (and the 5%-on-a-Trade-Post variant) grew to fit.

## [0.31.0] - 2026-06-22

### Changed
- **Woodland Mansion is now a modular jigsaw structure** (the second half of the modular follow-up — both grand
  structures are now modular). The two-storey dark-oak core is the start piece, and it draws up to **three
  single-storey wings** from a pool — a storeroom (barrels), a library (bookshelves) and a checkerboard secret
  room (wool) — attached to the west, east and back walls, each with its own `chests/woodland_mansion` chest, so
  the manor sprawls a little differently every time (up to six chests now). Same guaranteed evoker → totem +
  vindicator garrison in the hall; the island is larger to hold the wings. Vertical floor-stacking via jigsaw
  was spiked and confirmed working, but the internal staircase makes horizontal wings the cleaner split.

## [0.30.0] - 2026-06-22

### Changed
- **Trial Chamber is now a modular jigsaw complex** (the flagged follow-up to v0.28.0). Instead of one fixed
  11×11 arena, the chamber is assembled from a central **hub** (the breeze boss spawner, the ominous vault and
  the ladder entrance) plus up to **four room pieces** drawn from a pool — zombie / skeleton / spider / breeze
  spawner rooms (each with a vault) and a twin-vault treasure room — so the layout varies every time you grow
  one. Still buried via `sink`, still the same self-contained spawner→key→vault loop and Bad-Omen ominous path;
  the island is a touch larger to hold the spread-out complex. (Proves buried multi-piece jigsaw assembly.)

## [0.29.0] - 2026-06-22

### Added
- **Woodland Mansion Skyseed** — the second grand structure from `SKYGRANDSTRUCTURESPLAN.md`, and the last of
  the planned grand pair. A two-storey **dark-oak manor** (13×13, a tall gabled roof) raised on a larger grassy
  island ringed with dark oaks: a red-carpet entrance hall, a staircase up to loot rooms and a small library,
  glass windows, hanging lanterns.
  - **Guaranteed totem** — an **evoker** and a pack of **vindicators** garrison the hall (spawned via the
    theme's `animals` pack). Kill the evoker for a **Totem of Undying**; throw another seed whenever you want
    more, so the mansion is a *reliable* totem destination.
  - **Loot** — three chests on the vanilla `chests/woodland_mansion` table.
  - Crafted from **dark oak + diamonds around a Totem of Undying** — your first totem comes from an Evoker Cell
    (rarely on a dark-forest Forest island), which bootstraps the mansion. New `woodland_mansion` theme + guide
    entry + advancement. *(With this, both planned grand structures are built.)*

## [0.28.0] - 2026-06-22

### Added
- **Trial Chamber Skyseed** — the first grand structure from `SKYGRANDSTRUCTURESPLAN.md`. A copper-and-tuff
  **trial chamber sunk deep into a rocky island**, entered by a single ladder shaft punched up to the surface.
  Drop into a lantern-lit arena with a **breeze trial spawner** dead centre and **four more trial spawners**
  (zombie, skeleton, spider, breeze) around it.
  - **Self-contained loop** — clear a spawner's waves for a **trial key**, spend keys on the **three vaults**
    for loot. Nothing respawns.
  - **Ominous path** — bring an **ominous bottle** (raid one from an Outpost island): the spawners turn
    ominous and feed the centre **ominous vault**, the one holding the **heavy core** for a **mace**.
  - Crafted from **tuff bricks + copper blocks around a diamond**; the island carries a little copper and iron
    ore of its own. New `trial_chamber` theme (a larger, thicker rocky island) + guide entry + advancement.

## [0.27.0] - 2026-06-22

### Added
- **Tier-1 gating chambers** — the first build toward the grand Woodland Mansion & Trial Chamber (see
  `SKYGRANDSTRUCTURESPLAN.md`). Small rare chambers that hand you the progression-gating items directly, so the
  future grand structures can be spectacle rather than gatekeepers:
  - **Evoker Cell** — a sealed dark-oak room (a mansion fragment) with an evoker inside and a woodland-mansion
    chest, **5% on a Forest grown in a `dark_forest` biome**. Break in, kill the evoker, claim a bootstrap
    **Totem of Undying**.
  - **Vault Cell** — a buried tuff/copper room with **two trial spawners and a vault**, **5% on an Ancient
    island**. Dig in, clear the spawners for **trial keys**, open the vault for the reward — a self-contained
    mini trial-chamber. The trial mechanics are native 1.21 block-entities (spawner/vault NBT schema verified
    in-game).

## [0.26.0] - 2026-06-22

### Added
- **Trail Ruins** — a buried archaeology site: a mud-brick floor under a gravel layer salted with **suspicious
  gravel** to brush for pottery sherds (the vanilla `trail_ruins` loot tables), low broken walls, and a few
  fragments poking up through the surface as the only tell. It's sunk a few blocks, so you spot the fragments,
  dig in, and brush. Appears at **10% on a Large Ancient island** (its natural home — the deep, ancient isle)
  and **5% on a Forest grown in a taiga biome** (the vanilla home for Trail Ruins). No new seed — reuses the
  buried-structure (`sink`) and brushable-block mechanisms.

## [0.25.0] - 2026-06-22

### Added
- **Every big island (except Aquatic) now has a 1% chance to grow a Ruined Portal** — the broken Nether-portal
  frame with crying obsidian and a `ruined_portal` chest, sitting on the surface. A rare find across Large
  Forest / Rocky / Desert / Mushroom / Frozen / Meadow / Badlands / Ancient / Lush. The island keeps its own
  look (verified: a Large Frozen with a portal is still snow). Datapack-only — a 1% `rare_structures` entry on
  each large theme.

## [0.24.1] - 2026-06-22

### Changed
- **Drew the Outpost seed icon** — a dark-oak watchtower with a flag, arrow slits and a grass-and-dirt base,
  in the iconographic style of the other structure seeds (it had shipped with a placeholder copied from the
  Dungeon seed).

## [0.24.0] - 2026-06-22

### Added
- **Pillager Outpost — a new island, and a Trade Post surprise.** A dark-oak watchtower: climb the inside
  ladder past arrow slits to a **pillager spawner and a `pillager_outpost` loot chest** up top, while an
  **iron golem sits caged behind dark-oak fences at the base** — break the cage and it turns on the pillagers.
  - **🗼 Outpost Island** (`skyseed:outpost`) — its own seed (dark oak planks + crossbow + iron ingot), with an
    Almanac entry.
  - **A Trade Post has a 5% chance of coming up as a Pillager Outpost instead** of a village — no villagers, a
    hostile takeover. Reuses the `rare_structures` mechanism; the caged golem spawns via the jigsaw
    `iron_golems` field (lands at the centre, inside the cage).
  - Pillager **patrol spawning is now disabled** on Skyseed worlds (alongside raids), so pillagers are an
    Outpost encounter, not random wanderers.

## [0.23.0] - 2026-06-22

### Changed
- **The Dungeon is roomier and reworked.** The cramped 3×3 cell is now a **5×5×3 cobble room** — more space to
  move and fight, especially against spiders. On the dedicated **Dungeon island** the room is now **sunk into
  the ground** (like the Desert Temple) with a **stepped stairwell down to a dark-oak door**, and the (larger)
  island is strewn with **broken ruin stubs and ruined stonework**. Spawner + two `simple_dungeon` chests as
  before; the cobble is mossed by the weathering processor.

### Added
- **A Dungeon has a 5% chance on a Large Rocky or Large Ancient island** — buried and fully sealed (no stairs),
  so the only way in is to dig down onto it: a nasty surprise and a reminder not to dig straight down. The
  spawner still rolls zombie / skeleton / spider. (New `dungeon/buried` vs `dungeon/lair` pools; the burial
  reuses the jigsaw `sink` field.)

## [0.22.0] - 2026-06-22

### Added
- **A Witch Hut can now turn up on big islands grown in the right biome** — 5% on a **Large Forest** in a
  swamp, mangrove swamp or dark-oak (`dark_forest`) biome, and 5% on a **Large Aquatic** island in a swamp or
  mangrove swamp. The witch and her cat come with it. It stands on dry swampy ground (the island's pond is
  suppressed on a hut roll, the same way the ocean ruin replaces a pond). Reuses the `biomes` rare-structure
  filter from 0.21.0 — datapack only, no new code.
  - Verified: hut + witch appear in swamp and dark-oak forests and on a swamp aquatic island (lake gone); a
    jungle forest still grows the jungle temple instead (the two forest entries coexist); plains grows neither.

## [0.21.0] - 2026-06-22

### Changed
- **The Jungle Temple is rebuilt to look the part.** Instead of the old flat box it's now a tiered
  cobblestone-and-moss ziggurat — a 9×9 base stepping up through smaller tiers, with corner columns rising
  over it and vines trailing down the walls. The trapped inner chamber is intact: two loot chests and an arrow
  dispenser wired to a tripwire (verified live after assembly), reached through a front doorway.

### Added
- **A Jungle Temple has a 5% chance on a Large Forest island grown in a jungle** — any `#minecraft:is_jungle`
  biome, so bamboo and sparse jungles count too. It stands among the jungle trees (not buried — `sink` 0).
  - New `biomes` filter on a rare structure gates the roll to matching germination biomes (same id/`#tag`
    syntax as biome overrides). Verified end-to-end: in a real jungle the forest island grows jungle trees
    *and* the temple; in plains it grows neither.

## [0.20.0] - 2026-06-22

### Added
- **Structure islands can now also appear, buried, on big islands.** First one: a **Desert Temple has a 5%
  chance on a Large Desert island**, sunk a block beneath the sand so its sandstone roof is hidden and the only
  tell is a suspicious hole in the dunes (verified: zero sandstone shows at the surface; the island's own sand
  stays intact right up to the hole). Drop in and the central pressure-plate-over-TNT trap is waiting, exactly
  like the dedicated Desert Temple island.
  - New `sink` field on a theme's jigsaw config buries the structure N blocks below the levelled surface, so
    the island's own surface covers it; the temple's shaft punches up through that surface for the hole. The
    dedicated Desert Temple island is unchanged (`sink` 0). The oasis is suppressed on a temple roll so the two
    don't fight over the island centre.

## [0.19.11] - 2026-06-22

### Changed
- **Two small roof tweaks.** Dropped the extra upside-down rake stair at each eave corner (it stuck out on the
  side), and added a full block under the ridge slab at the gable-overhang peak (a touch nicer than slab-over-air).

## [0.19.10] - 2026-06-22

### Changed
- **Gable rake upside-down stairs, corrected.** Moved them out to the overhang plane (tucked under the
  overhanging rake stair, instead of replacing the gable wall), flipped their facing to downhill, and extended
  them down to the bottom eave step. 16 per cottage (8 per gable).

## [0.19.9] - 2026-06-22

### Changed
- **Precise throw mode is now the default** (most playtesters preferred it). New installs start in Precise
  (direct placement along your look vector); press **V** to switch to Classic (the charged arc). Existing
  players keep whatever they last had — delete `config/skyseed-client.toml` or press V once to pick up the new
  default. The in-game guide and store text were updated to match.

## [0.19.8] - 2026-06-22

### Changed
- **Smoothed the gable rake with upside-down stairs.** The diagonal gable edge now has upside-down stairs
  filling the step-notches (the topmost gable-fill block under each sloped course), so the rake reads as a
  solid diagonal rather than a blocky staircase. This is what the earlier "upside-down stairs at the overhang"
  request actually meant — they belong on the gable rake, not the slope-side eaves. 8 per cottage gable.

## [0.19.7] - 2026-06-22

### Changed
- **Cleaner roof eaves.** Removed the upside-down "soffit" stairs from under the overhanging eaves (added in
  v0.19.4) — they cluttered the slope sides. The overhang is now an open stepped eave, matching the intended
  look. Affects the cottages and the witch hut (the overhanging-roof structures).

## [0.19.6] - 2026-06-22

### Changed
- **The Desert Temple is buried now, like the original.** Reworked it to anchor on its **roof** so it sits
  flush with the (all-sandstone) island surface with the chamber hanging below — the only thing on top is a
  hole in the roof centre that invites a drop-in. A single pressure plate sits dead-centre on the floor over
  TNT and the buried cache, directly under the hole: drop in carelessly and you land on it (verified — a mob
  dropped through the hole detonates the chamber). Replaces the four corner plates from v0.19.5. The buried
  interior is carved with explicit air (which the jigsaw placement does honour).

## [0.19.5] - 2026-06-22

### Added
- **The temple traps are back.** A new post-placement pass (`Traps`) re-adds the support-dependent blocks that
  the jigsaw assembler drops, so the trapped structures have their jeopardy again:
  - **Desert Temple** — a pressure plate over hidden TNT at each floor corner, sitting over the buried 3×3
    cache. Step on one and the chamber goes off (verified: a mob stepping on a plate detonates it).
  - **Jungle Temple** — a tripwire strung across the dispenser's line of fire; tripping it powers the hook
    mounted on the dispenser, which looses arrows.
  - How: the fragile blocks are baked into the templates as **wool markers** (full blocks survive the jigsaw
    path and rotate with the piece); after assembly, `Traps` swaps each marker for its real block with full
    block updates, deriving a tripwire hook's facing from the adjacent string.

## [0.19.4] - 2026-06-22

### Changed
- **Roof + structure polish (from playtest feedback):**
  - Roof ridges are now capped with a **slab** instead of a full block — a slimmer, cleaner peak.
  - The overhang roofs (cottage, witch hut) get **upside-down soffit stairs** underneath, so the eaves are
    boxed in rather than open.
  - Cottages now have an accessible **loft**: a ladder climbs the back wall and punches through the ceiling
    into the attic (lit by the gable's loft window).
  - The **chicken coop** gained a gabled roof to match the rest of the buildings.

### Fixed
- **Pasture / Wool Farm / Stable fences render as a connected ring** instead of loose posts — the fence
  connection states are now baked into the template (structure placement does no neighbour updates, so the
  connections have to be stored, like the cottage doors).
- **Enclosure mobs spawn in a clear spot** rather than inside the furniture — the Witch Hut witch no longer
  materialises sitting in her own cauldron.

## [0.19.3] - 2026-06-22

### Changed
- **Gable roofs on the rest of the buildings.** Extended the pitched stair roof from the cottages to the
  **Trade Post shops**, the **Village Center halls**, and the **Witch Hut** — no more flat lids. The roof
  geometry is now a shared `StructureParts.gableRoof` helper: the single-piece Witch Hut gets the full
  one-block overhang (spruce), while the connector-based shops/halls use flush eaves so their jigsaw
  connections and the tight plaza packing stay intact. Verified the villages still assemble — 4 shop beds, all
  13 professions + iron golem, and the witch + cat.

## [0.19.2] - 2026-06-22

### Changed
- **Hamlet cottages got a proper roof.** Replaced the flat plank lid with a pitched, overhanging **gable roof**
  built from stairs rising to a ridge beam — far nicer in silhouette. Cottages also gained log corner posts,
  glass windows on three sides, and a glass loft window in the front gable. The three variants now use distinct
  woods — **oak, spruce, birch** — instead of all sharing oak. (Built with a one-block border so the roof
  overhang stays within the template's bounds. The Trade Post shops and Village Center halls still have flat
  roofs — the same treatment can be extended to them.)

## [0.19.1] - 2026-06-22

### Fixed
- **Structures no longer sit a block too deep.** `JigsawPlacement` seats a structure's anchor block at
  `origin.y − 1`, so every island building (cottages, plazas, igloo, ruin, animal pens, dungeons, …) sank one
  block into its levelled pad and left a grass lip around it. The jigsaw origin is now passed as `gy + 1` so
  floors land flush on the pad. Uniform across all structures — the Desert Temple's TNT still buries one below.

### Changed
- **Trade Post and Village Center are now enterable without breaking blocks.** Their buildings ringed the plaza
  flush on all four sides and met at the corners, sealing it in. The plazas are now two blocks wider than their
  buildings (Trade Post 5→7, Village Center 7→9), so each building leaves the plaza's corner columns open as
  walkable sneak-gaps to the bell and the traders. The Village Center island grew slightly to fit (radius
  15–18 → 16–19, pad 11 → 12).

## [0.19.0] - 2026-06-22

### Added
- **Rare structures on ordinary islands.** A new `rare_structures` theme field rolls a chance-gated structure
  that germinates in place of the usual island (the first whose chance hits wins, at most one per island). When
  rolled, its jigsaw replaces the theme's normal one (or becomes the only one) and its own `mobs` pack spawns
  the inhabitants; `suppress_pond` lets a flooded ruin stand in for the pond. Three surprises ship with it:
  - **Igloo** — 5% on Frozen islands. A sealed snow dome (kept dark so it survives daylight) with a brewing
    stand, a water cauldron, the vanilla `igloo_chest` (golden apple!), and a trapped **zombie villager** to
    cure. Simplified from vanilla: a surface dome rather than a hidden basement, and no separate cleric.
  - **Abandoned cottage** — 10% on Hamlet islands. A cobwebbed, gap-punched oak ruin with a `village_plains_house`
    chest and **no bed** — so no normal villager spawns, only the haunting **zombie villager**.
  - **Ocean ruin** — 8% on Aquatic islands. A weathered stone-brick basin (it replaces the central pond) holding
    a contained pool, **suspicious sand** (warm — the Sniffer-egg source) and gravel, and a sunken
    `underwater_ruin_big` chest.
- Brief field notes for each surprise added to the Frozen / Hamlet / Aquatic guide entries.

## [0.18.2] - 2026-06-22

### Changed
- **Made Large Rocky a proper mining mountain.** A 10-island measurement showed it was actually *leaner* than
  the small island — ~0.75% ore by volume at y≈100 (vs the small island's ~2.75%), because its vein counts
  didn't scale with its ~6× larger volume. Raised the bulk-ore (coal / iron / copper) counts on its mid /
  high / peak bands so density now lands ~1.8–2%, and total ore rose from ~54 to ~132 per island — clearly
  richer than the small island in total, while staying in the vanilla per-block range. The emerald gateway
  and the deep diamond band are unchanged.

## [0.18.1] - 2026-06-22

### Changed
- **Toned down Rocky ore density.** A 10-island measurement at the y≈100 start height put small Rocky islands
  at ~4.3% ore by volume (up to ~10% on the smallest) — about 1.5× vanilla's richest layers. Vein *counts* on
  the mid / high / peak bands were trimmed (vein size stays 4–8) to bring it to ~2.75–3%, and the
  smallest-island spike from ~10% to ~5.75%. The deep band and Large Rocky (the dedicated mining islands) keep
  their richer tables.

## [0.18.0] - 2026-06-22

### Fixed
- **The Frozen and Large Frozen recipes were uncraftable.** They keyed the ice ingredient off
  `#minecraft:ice`, which isn't a real item tag, so the slot resolved to nothing — it showed as a broken
  red cross in the guide and couldn't be filled. Added a `#skyseed:ice` tag (ice / packed ice / blue ice)
  and pointed both recipes at it.

### Changed
- **The animal and structure island recipes now use the 2×2 shaped layout** like the other small islands,
  instead of shapeless: Pasture (both wool and beef), Poultry, Wool Farm, Stable, Aquarium, Ruined Portal,
  Desert Temple, Jungle Temple and Witch Hut are each a four-ingredient 2×2 (e.g. Ruined Portal = obsidian
  over gold, Desert Temple = sandstone + TNT over sand).

## [0.17.0] - 2026-06-21

### Changed
- **Vein sizes moved from a generator multiplier into the theme JSONs.** The v0.16.0 in-code vein scaling was
  reverted; the Rocky/Ancient ore tables now set sizes directly — **iron, coal and copper are veins of 4–8**
  at normal throw heights. (The orthogonal vein growth from v0.16.0 stays.)
- **Rocky & Ancient ore tables reworked to track the vanilla ore-by-depth curve** (a simplified per-Y-band
  heuristic): thrown **deep** → deepslate diamond / redstone / gold / lapis (the richest haul); **mid-air** →
  an iron & copper peak with coal; **high / peak** → coal- and iron-heavy with none of the deep treasures —
  so a high island gives less than one thrown low. Copper is reliably common at mid heights, and deepslate
  copper now appears in the deep bands. Verified via RCON across deep/mid/high/peak throws.

### Fixed
- **The guide book shows its custom cover again.** Making Patchouli optional had dropped the custom item
  texture; the book now points its Patchouli `model` at the restored `skyseed:guide` texture.

### Guide
- Rocky and Ancient entries (and their Large variants) now name **copper** explicitly and spell out that
  **deeper throws are richer** — high islands yield coal and iron but not the deep treasures.

## [0.16.0] - 2026-06-21

### Changed
- **Ore veins are bigger.** The generator scales each sampled vein up (≈1.4–1.9×), with the common ores
  (higher presence chance) growing the most — so patches read as proper deposits.
- **Veins grow compactly.** Vein growth now strongly favours face-adjacent steps (up/down/N/S/E/W) over
  diagonals (~80/20), so ore looks like solid clusters rather than scattered diagonal specks. Diagonal steps
  still happen, just rarely.
- **Copper is now a common ore** on Rocky and Ancient islands (and their Large variants): presence chance and
  vein count bumped to roughly iron-level (≈0.7–0.85 per island), so it shows up reliably. Copper has existed
  since MC 1.17 and was already present, but only at ~50% per island.

## [0.15.0] - 2026-06-21

### Fixed
- **Ponds no longer overflow off the island.** A carved pool now gets a **containment ring** — every land
  column touching the water is walled up to the surface with the island's own fill/surface block (the "ring
  of dirt"), placed *before* decorations — so the water can't sheet over a low edge. Pools are also kept a
  little smaller (extent ≈ 0.62× the island radius, down from ≈0.87×) so the rim always has solid ground to
  wall against; where the pool genuinely sits against the very edge, a small waterfall is left as variety.
  (Verified: pond water now spans only its own depth, ~3–5 blocks, instead of cascading down the island.)

### Added
- **Water features carry sand, clay and gravel.** Every pond/river/lake bed is dressed with sandy / gravelly
  / clay patches, and the shore gets sandy and gravelly edges — the materials you'd expect in and around
  water.

## [0.14.0] - 2026-06-21

### Added
- **Four more structure islands** (see `SKYSTRUCTURESPLAN.md`), all built on the jigsaw system:
  - **Ruined Portal** (`skyseed:ruined_portal`) — a scorched basalt scene with a broken obsidian /
    crying-obsidian frame and a `minecraft:chests/ruined_portal` chest (crying obsidian is otherwise
    unobtainable up here). Obsidian + gold ingot.
  - **Desert Temple** (`skyseed:desert_temple`) — a sealed sandstone chamber, four
    `minecraft:chests/desert_pyramid` chests over a buried 3×3 cache of TNT. Sand + sandstone + TNT.
  - **Jungle Temple** (`skyseed:jungle_temple`) — a mossy-cobblestone room with two
    `minecraft:chests/jungle_temple` chests and a lootable arrow dispenser. Jungle planks + mossy
    cobblestone + tripwire hook.
  - **Witch Hut** (`skyseed:witch_hut`) — a spruce hut with a witch and a cat (via the `animals` pack) and a
    water cauldron; no chest, the witch's drops are the reward. Oak planks + brown mushroom + cauldron.
  - Each ships theme, recipe, advancement, guide entry, icon, and item + `#skyseed:skyseeds` tag entry.

### Changed
- Mobs spawned via the `animals` pack are now `setPersistenceRequired` — harmless for farm animals, but it
  keeps structure-island mobs (the Witch Hut's witch) from despawning. A shared `StructureParts` helper now
  holds the jigsaw anchor + loot-chest block-entity NBT used by the structure templates.

### Known limitation
- Support-dependent "trap trigger" blocks (a desert temple's pressure plate, a jungle temple's tripwire) do
  not survive the jigsaw structure-placement path, so they're omitted for now: the desert's TNT is reframed as
  a minable cache and the jungle's dispenser is left lootable. Restoring live traps would need a
  post-placement fragile-block pass.

## [0.13.0] - 2026-06-21

### Added
- **Dungeon Island** (`skyseed:dungeon`) — the first structure island (see `SKYSTRUCTURESPLAN.md`). A small
  mossy cobblestone island carrying a sealed 5×5×5 cube: a vanilla mob spawner (zombie / skeleton / spider,
  the luck of the throw) and two loot chests on the vanilla `minecraft:chests/simple_dungeon` table. Sealed
  and dark so the spawner keeps running — break in, clear it, loot it (the music discs Cat and 13 are
  dungeon-only). Crafted from cobblestone around a piece of rotten flesh. Ships theme, recipe, advancement,
  guide entry and icon.
  - Structure islands reuse the existing **jigsaw** system — no new engine field needed. The spawner and the
    loot chests are block-entity NBT baked into the structure `.nbt` (the spawner's mob via three weighted
    pool variants), and the loot reuses the vanilla table by id.

## [0.12.0] - 2026-06-21

### Changed
- **Patchouli is now optional.** With Patchouli installed, the Skyfarer's Almanac is the rich illustrated book
  as before; without it, the guide is a plain vanilla written book carrying a short text edition. The mod
  loads and plays fully without Patchouli (verified by booting with it removed). The single Patchouli API
  call is isolated in a `PatchouliCompat` class that only loads when Patchouli is present; the dependency is
  `optional` in the mod metadata and compile-only in the build.
- **The guide is granted and crafted via one helper, `SkyseedGuide.book()`** (Patchouli book or written
  book), so the first-join grant and the craft recipe always match. Crafting is now a small code recipe
  (`skyseed:guide`) that turns any one `#skyseed:skyseeds` item into the Almanac.

### Removed
- The custom `skyseed:guide` item — the guide is now a real written book (or the Patchouli book), not a
  bespoke item.

## [0.11.0] - 2026-06-21

### Changed
- **Each Skyseed is now its own item** (`skyseed:<theme>_skyseed`, e.g. `skyseed:forest_skyseed`) instead of a
  single `skyseed:island_seed` carrying a `skyseed:theme` data component. 28 distinct items, registered from
  `ModItems.SEED_THEMES`, each with its own model and lang name — so every seed shows up individually in
  JEI/REI, and add-on mods can register their own seed (pointed at their own theme). All seeds share the new
  `#skyseed:skyseeds` item tag; the thrown seed reads its item's fixed theme. The `skyseed:theme` data
  component and the generic item are removed.
- **The guide book recipe is now "any single Skyseed → the Almanac"** (shapeless, keyed off
  `#skyseed:skyseeds`), replacing the vanilla-book + seed recipe — a vanilla book was awkward to obtain in skyblock.

### Fixed
- **The guide book is granted only on first join**, not every login. The "guide given" and "start-island
  placed" flags now live in the world `SavedData` keyed by player UUID, so they survive relogs reliably (the
  previous player-persistent-data flag did not).

### Migration
- Breaking: old `skyseed:island_seed` items (and the `skyseed:theme` component) no longer exist. Generated
  islands are unaffected; any uncrafted seeds sitting in inventories/chests are lost. Re-craft from the
  (unchanged) recipes — each now yields its own distinct item.

## [0.10.0] - 2026-06-21

### Added
- **Five Animal Islands** — dedicated farm islands, each a fenced enclosure (jigsaw-placed) with a guaranteed
  pack of animals rolled inside:
  - **Pasture** (`skyseed:pasture`) — a fenced field with a cow / sheep / pig breeding pair (weighted, sometimes
    mixed), a hay bale and a water trough. Two unlock paths: wool OR raw beef, + planks + dirt.
  - **Poultry** (`skyseed:poultry`) — a walled coop of four chickens with a composter. Feather + egg + dirt.
  - **Wool Farm** (`skyseed:wool_farm`) — a roomy pen of five assorted-colour sheep. 2 wool + iron + dirt.
  - **Stable** (`skyseed:stable`) — a three-stall stable of horses / donkeys (rare mule) plus a loot chest
    with a chance of a saddle or horse armour. Leather + gold + planks.
  - **Aquarium** (`skyseed:aquarium`) — a glass tank of turtles, axolotls, a squid and tropical fish over a
    coral-and-sea-lantern floor. Turtle scute + prismarine shard + sand.
  Each ships theme, recipe, advancement, guide entry and icon. Verified via RCON: correct packs, babies,
  4-colour sheep spreads, stable loot chest, and submerged aquarium life.
- **`animals` theme field** — a weighted list of packs; exactly one is rolled into the enclosure centre at
  generation time. Each entry spawns N adults + N babies, sheep are given a random wool colour, and aquatic
  animals are spawned submerged. The enclosure itself is the theme's `jigsaw` structure.

### Changed
- `levelStructurePad` now lays the foundation in the theme's own surface/fill blocks (so the sand Aquarium
  gets a sand pad rather than a grass ring) instead of always grass over dirt.

## [0.9.0] - 2026-06-21

### Added
- **Village Center Island** (`skyseed:village_center`) — the premium, late-game village island, completing
  the villager progression (Hamlet → Trade Post → Village Center). A bell-topped cobblestone plaza with four
  themed trading halls branching off it (farm / smith / scholar / craft) and an **iron golem** on guard.
  Built by the jigsaw system with each plaza connector pointing at its *own* hall pool, so the layout is
  deterministic and **all 13 vanilla professions are guaranteed** — farmer, shepherd, fletcher, butcher,
  armorer, weaponsmith, toolsmith, librarian, cartographer, cleric, mason, leatherworker, fisherman. Crafted
  from 5 emeralds + an iron ingot + planks + cobblestone. Ships theme, recipe, advancement, guide, icon.
  Verified via RCON: 13 villagers, **all 13 distinct professions claimed within ~10 s**, 1 iron golem.

### Changed
- `JigsawConfig` gained an optional `iron_golems` count (golems spawned at the structure centre once assembled).
- **Structure foundation pads are now a disc, not a square.** The village footprints are plus-shaped (corners
  empty), so a round pad covers them while staying inside a round island's rim — square corners could float
  past the edge on the larger pads. Also gives the Hamlet and Trade Post a tidier round clearing.

## [0.8.0] - 2026-06-21

### Added
- **Trade Post Island** (`skyseed:trade_post`) — the mid-tier village island. A lantern-lit cobblestone
  plaza with shops branching off its four sides, assembled by the jigsaw system: a central plaza piece
  carries outward connectors that pull buildings from a pool — real vanilla-village-style, multi-piece
  assembly (the payoff of the v0.7.0 jigsaw pivot). Each shop holds a job-site block and a bed, so its
  villager moves in and takes up that trade on its own — farmer, librarian, fisherman, fletcher, or
  toolsmith — and no two trade posts share a layout. Crafted from planks + cobblestone + 3 emeralds;
  ships with theme, recipe, advancement, guide entry, and icon.

### Changed
- **Villagers are now placed by scanning the assembled structure for beds** (one villager per bed), so the
  same code serves the Hamlet's single cottage and the Trade Post's plaza of shops. They arrive unemployed
  and claim the nearby job sites themselves, exactly as in a natural village.

## [0.7.0] - 2026-06-21

### Changed
- **Buildings now use the vanilla jigsaw system.** Placement moved from "load one `.nbt` and stamp it" to
  real jigsaw assembly: a theme's `jigsaw` config points at a `worldgen/template_pool`, and the generator
  levels a pad and runs `JigsawPlacement.generateJigsaw` at the island centre — the same machinery vanilla
  villages use. This brings, for free:
  - **Random rotation** — cottages now face any direction.
  - **Structure processors** for organic variation — the Hamlet's `hamlet_weathering` processor mosses
    cobblestone and strips the odd oak log, so even same-style cottages differ.
  - A **weighted pool** of the three cottages, now a standard template pool, and the foundation for
    multi-building islands (Trade Post, Village Center) that branch pieces off jigsaw connectors.
  Cottage `.nbt` carry a "bottom" anchor jigsaw (emitted by the dev-time writer); drop in your own
  structure-block-authored `.nbt` and add it to the pool to extend it.

## [0.6.0] - 2026-06-21

### Added
- **NBT structure templating.** Buildings are now placed from `.nbt` structure templates (the standard
  structure-block format) loaded at generation time and stamped onto a levelled pad. A theme carries a
  weighted `structures` pool, so one of several buildings is chosen per island. This is the reusable
  foundation for the larger village islands (Trade Post, Village Center) and future structure islands —
  and you can drop in a structure-block-authored `.nbt` and add it to the pool.

### Changed
- **The Hamlet now varies.** Its cottage is picked from **three templates** (oak, spruce, and a small
  cabin), so no two hamlets look quite alike — replacing the single hand-built cottage. The villager,
  bed, recipe, and raid handling are unchanged.

## [0.5.2] - 2026-06-21

### Changed
- The Almanac's **Recipes** chapter is pinned to the front of the book (a priority entry) so it's easy
  to find instead of buried among the island entries. Added a note that a small island is a 2x2 of four
  blocks and a large one a 3x3.

## [0.5.1] - 2026-06-21

### Changed
- **Consistent seed recipes.** Every small island now costs exactly **4 blocks** in a 2×2 "stack" — the
  surface/feature on the top row, the base on the bottom: Desert = 2 sand over 2 sandstone, Rocky = 2
  stone over 2 cobblestone, Forest = 2 planks over 2 dirt, Meadow = 2 flowers over 2 dirt, Frozen = 2
  snow over 2 ice, Badlands = 2 red sand over 2 terracotta, Ancient = 2 deepslate over 2 cobbled
  deepslate, Lush = 2 azalea over 2 moss, Aquatic = 2 sand over 2 clay, Mushroom = red + brown mushroom
  over 2 dirt. (Previously these ranged from 2 to 4 blocks in mixed shapes.) Hamlet keeps its emerald
  gate as 2 planks over cobblestone + emerald. Large variants are unchanged (3×3, nine blocks).

## [0.5.0] - 2026-06-21

### Added
- **Villager progression — the Hamlet Island.** The first village island: a grassy isle with a
  hand-built oak cottage (bed, crafting table, torch, windows, door) and one resident **villager**. The
  villager arrives **unemployed** — place a job-site block (composter, lectern, cauldron, …) to give it a
  trade — and is dressed for the biome it grew over; its bed gives it a home to claim, restock and breed
  from. Crafted from planks + cobblestone + an **emerald** (mine a Rocky mountain for emeralds). Full
  pattern: theme, recipe, advancement, guide entry, icon.
- **Curated structures.** A theme can name a `structure` to stamp onto the island surface (the Hamlet's
  cottage is the first); a new plan step spawns villagers once the island lands.
- **Raids disabled on Skyseed worlds** (`disableRaids` gamerule) — illagers would only path into the
  void. Villager islands still trade, breed and spawn iron golems normally.

## [0.4.1] - 2026-06-21

### Changed
- The Almanac's **Recipes** entry now gives a sourcing hint for every seed — where to find what it takes,
  not just the ingredients. E.g. Ancient = deepslate from a Rocky island thrown deep; Lush = moss from an
  Ancient island plus azalea from a Forest; Aquatic = clay and sand from a Desert island; Frozen = snow
  from a snowy island or a Rocky snow-cap.

## [0.4.0] - 2026-06-21

### Added
- **Rivers.** A pond can now have `"style": "river"` — instead of a central pool it cuts a meandering
  channel across the island (`radius` = half-width). River biomes use it: a Forest Skyseed over a river
  grows a wood with a river running through it; an Aquatic Skyseed cuts a salmon-stocked channel.

### Changed
- **Water carving has variety.** Ponds are no longer perfect circles — their edge is wobbled with a few
  angular harmonics, so each pool is a unique blob.
- **Water features are properly contained.** Every water column is only carved where the island body
  reaches below the pool floor, so water can never hang off the rim or take a slab of the island with it
  (fixes aquatic islands losing a side). Large Aquatic's lake radius trimmed 8→6 for extra margin.
- **Small Aquatic ocean reef toned down.** A small island no longer gets the full ten-piece reef (which
  looked silly at that scale) — just a couple of corals, sea pickles, seagrass, and a turtle. The Large
  Aquatic island keeps the full reef.

## [0.3.7] - 2026-06-21

### Changed
- **Large Frozen no longer always has a frozen lake — it's biome-driven.** The ice lake used to be an
  unconditional feature. Now it only forms over frozen biomes (frozen ocean/river, frozen & jagged
  peaks, ice spikes, snowy slopes), where the island also turns properly icy — packed/blue-ice surface
  and more ice spikes. Over snowy biomes (snowy plains/taiga/beach, grove) it's deep powder snow and
  spruce with no lake; elsewhere a snowy-leaning mix. Guide text updated.

## [0.3.6] - 2026-06-21

### Changed
- **Forest & Large Forest stay a forest in every biome.** The biome overrides used to *replace* the
  forest — beaches and deserts became treeless sand/dirt patches, oceans a near-empty lake, mushroom
  fields a mushroom island. They now keep grass and trees everywhere and only add the biome accent:
  a pond in watery biomes (ocean / river / swamp / mangrove), sandy ground on beaches and in deserts,
  mycelium patches with a couple of giant mushrooms over mushroom fields, and the local tree species
  elsewhere. Plains is a lighter wood rather than near-empty grass. Guide text updated to match.

## [0.3.5] - 2026-06-21

### Fixed
- **Ponds now sit flush with the island surface instead of recessed in a pit.** The water level used the
  island's un-domed base height, so on domed islands — the large variants especially — the pool sat 2–3
  blocks below the surrounding ground. Water now fills to the island top at the pond's rim. Large pond
  depths trimmed to suit (Large Aquatic 7→5, Large Lush 5→4). Bonus: sugar-cane banks survive better now
  that the shore sits at the water's edge.

## [0.3.4] - 2026-06-21

### Fixed
- **Death respawn now returns you to the start island.** First-join set the world spawn but never the
  player's own respawn point, so dying ran vanilla's area-search around the world spawn and could drop
  you onto a different, nearby island you'd built. Players without a bed are now pinned (forced
  respawn) to the start island on login; sleeping in a bed still takes over as normal. Existing
  characters are fixed on their next login (anyone who hasn't slept in a bed).

## [0.3.3] - 2026-06-21

### Fixed (guidebook)
- **Forest / Large Forest** entries no longer imply they always grow an oak forest. Both now lead with
  the biome dependence — a Forest Skyseed thrown over a desert is a treeless dirt-and-sand patch, not a
  grove. Large Forest also dropped the stale "costs oak logs" line (the recipe takes any log as of 0.3.1).

## [0.3.2] - 2026-06-21

### Fixed (guidebook)
- Corrected Skyfarer's Almanac text to match actual generation, and added throw-height hints:
  - **Rocky** — dropped "iron is guaranteed and plentiful" (really ~80%, small veins) and the "rare
    diamond in the core" claim (a normally-thrown Rocky has *no* diamond). Added a **Height is
    everything** page: ore depends on the altitude the island forms at — high → coal/iron + a chance of
    emerald (snow-capped); mid → the broad iron/copper/coal/lapis/gold spread; deep (y ≤ 8) → deepslate
    rich in diamond/redstone/lapis/gold.
  - **Ancient** — noted the same height effect (grow it deep for thicker diamond/emerald).
  - **Large Rocky** — added the deep-throw deepslate/diamond case alongside the snow cap.
  - **Mushroom** — removed the false "hostile mobs won't spawn on mycelium" claim (islands take their
    germination biome); now describes mycelium's any-light mushroom farming.
  - **Lush / Aquatic** — mention the pool axolotls and the squid / tropical fish added in 0.2.2.
  - **Introduction** — added a note that throw height matters for some islands.

## [0.3.1] - 2026-06-21

### Changed
- Skyseed recipes now accept generic material groups where it makes sense, so you aren't forced to use
  one specific variant:
  - **Forest** — any planks (was oak planks).
  - **Large Forest** — any logs, i.e. any tree (was oak logs).
  - **Frozen** / **Large Frozen** — any ice (ice / packed ice / blue ice).
  - **Lush** / **Large Lush** — azalea *or* flowering azalea.
  Recipes that are intentionally variant-specific are unchanged (Rocky, Desert, Mushroom, Badlands,
  Ancient, Aquatic) — e.g. red sand stays the Badlands signature and the two mushrooms stay required.

## [0.3.0] - 2026-06-21

### Added
- **A Large variant of every island type.** Joining Large Forest and Large Lush, there are now Large
  seeds for **Rocky, Desert, Mushroom, Frozen, Meadow, Badlands, Ancient, and Aquatic** — each a
  bigger, pricier island (crafted from a 3×3 of its theme blocks) with its own advancement-gated guide
  entry, creative-tab example, and disk icon. Each has a thematic twist beyond just scale:
  - **Large Rocky** — a tall, peaked **mountain** that rises well above its rim, carrying **emerald
    ore** and goats; snow-capped when grown high or over a snowy biome.
  - **Large Aquatic** — a **proper deep lake** (a wide, deep pool) with squid, salmon, and **glow
    squid**; a deep coral reef with tropical fish/cod/pufferfish over warm oceans.
  - **Large Desert** — sweeping dunes with a small **oasis** pool, and larger buried bone-block fossils.
  - **Large Frozen** — a glacier with a **frozen lake** of solid ice, plus foxes.
  - **Large Mushroom** — a dense giant-mushroom grove.
  - **Large Meadow** — a vast flower field with many more bee nests.
  - **Large Badlands** — a towering, thickly-banded **mesa**.
  - **Large Ancient** — a deep slab with the full deepslate ore suite, larger geodes and dripstone.

## [0.2.2] - 2026-06-21

### Added
- **Water-spawned mobs** — a `water_mobs` list on a pond spawns animals submerged inside the pool
  (placed below the surface so they don't beach). Aquatic freshwater pools get **squid**; the warm
  reef gets **tropical fish**; Lush pools get **axolotls**.
- **Large Lush island** (`skyseed:lush_large`) — a bigger, pricier Lush isle built around a deep
  central pool, home to **glow squid** (which won't settle in a small Lush pond) as well as axolotls.
  Full pattern: recipe (moss + azalea), advancement, guide entry, creative-tab example, disk icon.

## [0.2.1] - 2026-06-21

### Added
- **Bees** — Meadow bee nests now come **populated with bees** (3 per nest); they emerge to pollinate
  the flowers and return home, so the bee island finally has its bees.
- **Sugar cane** on Aquatic pond banks — grows at the water's edge (freshwater, swamp, mangrove pools).
- **Ice spikes** on Frozen islands — hand-built packed-ice spires on the glacier and deep-freeze variants.

### Fixed
- Mob sprinkles now spawn reliably on decorated islands. The 0.2.0 spawn check required the block
  above the surface to be air, so flowers/grass/mushrooms blocked most spawns; it now allows any
  non-motion-blocking block there.

### Added (branding)
- `icon.png` (CurseForge mod icon) and `description.md` (store description).

## [0.2.0] - 2026-06-21

### Added
- **Mob spawning on island generation.** Themes can now sprinkle animals onto islands via a `mobs`
  list (`{ "entity", "chance", "count" }`), settable at the theme level, per biome-override, and per
  variant (variant mobs add to the theme/override set; an override's `mobs` replaces the theme's).
  Mobs are spawned directly when the island finishes generating — independent of light or time of day.
- **Animal sprinkles on the existing islands:**
  - Forest / Large Forest: cows, pigs, sheep, chickens — plus foxes & wolves on taiga, a parrot in
    the jungle, and horses/llamas/armadillos on savanna. Mooshrooms over mushroom fields; rabbits over
    desert/badlands.
  - Meadow: sheep, cows, pigs, chickens, rabbits, and the occasional horse or donkey.
  - Mushroom: mooshrooms. Desert: rabbits. Frozen: rabbits and a polar bear. Badlands: armadillos.
  - Aquatic: frogs (swamp/mangrove), a swamp cat, and a warm-reef turtle.

### Notes
- Dedicated **Animal Islands** (Pasture, Poultry, Wool Farm, Stable, Aquarium) are still planned, not
  yet built — see `SKYANIMALSPLAN.md`.
- **Water mobs** (squid, axolotl, glow squid) are deferred — they need in-pond spawn positioning.
- Sprinkle animals use vanilla wander AI; on small islands they can roam toward the edge (per design).

## [0.1.0] - 2026-06-21

The first complete version of the mod.

### Added
- **The core loop:** a throwable, charge-to-launch **Skyseed** that arms ~2 s then germinates a
  procedurally generated floating island (irregular teardrop silhouette, layered fill, clustered ore
  veins, tick-budgeted "grow-in", overlap safety).
- **Two throw modes:** Classic (charged physics arc) and Precise (direct placement along the look
  vector), toggled by a keybind (default V) and persisted in client config.
- **All 11 island types**, each its own crafted seed with an advancement-gated guide entry and icon:
  Forest, Large Forest, Rocky, Desert, Mushroom, Frozen, Meadow, Badlands, Ancient, Lush, Aquatic.
- **Data-driven themes** (`skyseed:theme` datapack registry): shape, palette, ore tables, weighted
  variants, biome overrides, ponds, and more — new islands are pure JSON.
- **Biome-aware generation** (islands take after the biome they're thrown over) and **altitude-aware**
  ore tables on the mining islands (Rocky, Ancient).
- **Generation features:** banded vertical fill (badlands strata), underside-hanging decoration
  (dripstone, cave vines, spore blossoms, roots), contained ponds with water plants, off-rim
  waterfalls, two-tall plants, per-column surface scatter, snow peaks, and hand-built trees
  (mangrove, azalea) for vanilla features that won't place on floating islands.
- **World:** a void Skyblock world preset with a full multi-noise biome map (structures off), a
  curated soft-lock-proof start island, and a safe first-join spawn.
- **The Skyfarer's Almanac** — an in-game Patchouli guidebook whose island entries unlock as you craft.
