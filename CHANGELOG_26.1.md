# Changelog — Minecraft 26.1.2 build

Notable changes to the **26.1.2** Skyseed build. Skyseed is one codebase built for multiple Minecraft versions (see
[docs/developing.md](docs/developing.md)); the **1.21.1** build's history is in [CHANGELOG_1.21.1.md](CHANGELOG_1.21.1.md). Both builds share
the version-number sequence, so a version can appear in one changelog and not the other.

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
- **Lava no longer runs out of an island.** A pocket could lie at the outside of the rock, and then it ran down into the void. Now there is rock all around
  every pocket, also where a cave or a crater comes close. A pool no longer runs over the edge either. Islands you already have stay as they are.
- **A pond no longer runs out beside a building.** The ground around a building was made level, and that could take away the bank of a pond. Then the water ran out
  over the land. Now the bank stays.
- **A watermill on a huge Aquatic island has a lake beside it.** There was no lake at all.
- **A waterfall runs down the side of its island.** It could also start farther in. Then the water went straight through the ground and came out at the bottom.

## [0.235.0] - 2027-01-02

### In short
- **A new island that runs away from you: the Bridge.** Look where you want to go, throw, and walk there. There is a Small and a Large one.
- **The guide says how you get every recipe.**
- **More of what you find counts:** every kind of ladder, every flower, terracotta of any colour, every egg.
- **Less danger on normal Nether islands.** Hoglins and ghasts only live on larger ones now.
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
- **Tiny and normal Nether islands are less dangerous.** Hoglins and ghasts don't come with them any more, and only turn up by themselves where there is as much
  ground as on a Large island. The tiny islands that Overworld seeds make in the Nether bring fewer skeletons and magma cubes, and wild packs of those stay away from
  them. A ghast can still fly over from a larger island.
- **The guide says how low to throw an Ancient Skyseed.** At 20 or lower four in five have redstone and three in ten have diamonds. At 96 or higher there
  is no redstone at all.

### Fixed
- **Every kind of ladder makes a Ladder Skyseed,** also the birch ones and the other woods of Quark. Only the ordinary ladder counted.
- **Every flower makes a Meadow Skyseed,** also the tall ones such as rose bushes, lilacs, peonies and sunflowers. Only the small ones counted.
- **Terracotta of any colour makes a Badlands Skyseed,** in every size. Only the plain kind counted.
- **Every egg makes a Poultry Skyseed,** also the brown and the blue ones.
- **The guide names everything you need.** Eleven Large pages left out the small Skyseed, so their recipe never came. The pages of the Large
  Nether Wild, Large Wild, Large Mushroom, Trade Post and End City missed something too.

## [0.234.0] - 2027-01-01

### In short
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
  grows what a mob drops. It grew nowhere, because the mod only puts it in an ordinary Nether.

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
- **A large Ruined Chapel on huge islands,** with a bell tower, a gallery and a crypt under the floor.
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
  shortcut. A setting (`finds`) turns them off. More will follow.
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
  These mods aren't there for 26.1.2 yet. Without them the three buildings don't come, and nothing else changes.
- **Two more large buildings on huge islands, fed by wind and water.** That makes six. They too come on two kinds of islands,
  with four parts in three versions each, and three chests with the same loot as in the small one.
    - **The Substation** (Rocky and Frozen, with Immersive Engineering and Applied Energistics 2). A round power hall under a glass dome, with a
      gallery, a control room on legs, and a cellar where crystals grow. A windmill on a mast feeds the crystals and the lamps; throw
      the switch in the control room for the light there. The other mast fell through the wall, and you can walk up over it.
    - **The Distillery** (Badlands and Desert, with Immersive Engineering and Iron's Spells). The building is the still itself. Follow the steam:
      from the fire into the copper pot, up into its neck, over the roof to the cooling tower, and down round the falling water to
      the casks in the cellar. The water turns a wheel outside, which lights two lamps by the path.
  These mods aren't there for 26.1.2 yet either.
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
- The Magitech Workshop, the FE→ME Substation, the Alchemist's Distillery, the Sky-Freight Depot and the Essence Farm are rebuilt
  too. They only grow when the two mods each of them belongs to are installed. See
  [CHANGELOG_1.21.1.md](https://github.com/Gemberkoekje/Skyseed/blob/v0.233.0/CHANGELOG_1.21.1.md) for what they look like now.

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
- **The illustrated guide has its pages again.** With Modonomicon 2 its chapters were empty. The guide no longer works with older
  versions of Modonomicon, so update Modonomicon together with Skyseed.
- **No more ice pillars below frozen oceans.** The empty world is really empty, at least in areas you haven't visited yet.
- **Every villager on a new island has a bed.**
- **Things stay where they belong.** No water runs off the Ocean Monument's island, and plants, snow and dripstone no longer come
  loose.

Islands you already have stay as they are. All details are below.

### Changed
- **Shared structure change** (full notes in [CHANGELOG_1.21.1.md](https://github.com/Gemberkoekje/Skyseed/blob/v0.232.0/CHANGELOG_1.21.1.md) [0.232.0]): the Witch Hut, the
  outside of the Wither Arena, all village shops, the Poultry Coop, the Bandit and Prospector's Camps, the Desert Temple,
  the End City's base, wing, ship tower and ship, the Dungeon rooms, the Nether Fortress keep and Blaze Room, the Aquarium,
  the Graveyard, six Trial Chamber rooms, the Overgrown Well, the Cairn, the Cobblestone Dungeon, both Mineshafts, the
  Collapsed Cabin, the Tool Shed, the Mine Head, the Farmstead, the Hunter's Blind, the Igloo, the Pasture, the Wool Farm,
  the Impaled Boat, the Fishing Camp, the Cursed Obelisk, the Wizard's Hut, the Jungle Temple, the
  Woodland Mansion, the Citadel, the Ruined Portal, the Piglin Trading Post, the Bastion, the village forges, the Great
  Hall, the Biomes We've Gone homes, the village squares and gardens, the Fossil Dig, the Broken Windmill,
  the Derelict Watermill, the Ancient City, the Frozen Warren, the Return Portal, the Dragon Monument, the Trail Ruins,
  both Ocean Monuments, the AE2 Lab, the IE Factory, the Abandoned Train Shed, the Rusted Drill Rig, the Fallen Powerline,
  the Catacombs, the Evoker Cell, the Pillager Outpost and the Overgrown Cook's Homestead are rebuilt.
  The mansion's long hall gets all four of its wings, checked by the
  gametest `mansionHasAWingAtEveryDoorway`. Mob entries get
  an optional `height`, and the gametests `witchSpawnsOnTheHutFloor`, `chickensStayInTheCoop`, `aquariumKeepsItsAnimals`, `buildingsLeaveRoomForTheirMobs`, `rebuiltBuildingsCanBeWalkedInto`,
  `endCityAlwaysHasItsShip`, `dungeonStairsNeedNoJump`, `mobsNeverStartInsideABlock`, `animalsStayInTheirPens`,
  `monumentWaterStaysInTheBasin`, `guardiansStartInOpenWater`, `trailRuinsKeepTheirFinds`, `cryptSpawnersStayInTheDark`,
  `cryptSkullsLookIntoTheRoom`, `outpostSpawnerHasADarkRoom` and `illagerBannersShowTheirPatterns` are new.

### Fixed
- **The empty world is really empty.** Hundreds of small pillars of snow and ice floated below frozen oceans, at height -6 to -1.
  The game builds icebergs after the terrain, and our world settings gave them a surface at height 0. In a world you already have,
  new areas are empty; pillars that are already there stay. Only on 26.1.2, since its first version. New gametest:
  `the_empty_world_stays_empty`.
- **The Almanac was empty with Modonomicon 2.** Modonomicon 2.0 (June 2026) wants more fields in every page, such as an `id`, and
  no longer lets an advancement unlock one. It couldn't read any of our 84 pages, and said so only in the log. `generateGuide`
  now writes the new format for 26.1.2, with a "research" node for each advancement, which opens the page. Pages you had already
  unlocked open when you join your world: Modonomicon waits with those until you craft or earn something, so Skyseed opens them.
  New ones open right away: NeoForge only tells other mods about advancements that have a display, and our unlocks have none, so
  Skyseed passes them on itself (also on 1.21.1). The Meteorite pages and the Biomes We've Gone page only show with their mod
  installed, as in the Patchouli edition. Modonomicon 1.x can't read this format. 1.21.1 has another Modonomicon and keeps the
  old format.
  The tests missed it because they used Modonomicon 1.134.2 and only counted the files. They now run with 2.6.0, and the new
  gametest `every_guide_page_loads_and_unlocks` checks that Modonomicon reads every page, that an advancement opens one, and that it
  is still open when you join again.
- **Shared guide fix** (full notes in [CHANGELOG_1.21.1.md](https://github.com/Gemberkoekje/Skyseed/blob/v0.232.0/CHANGELOG_1.21.1.md) [0.232.0]): "Where to Begin",
  the Large Nether pages and the Large Meteorite page name the right ingredients. The End City Skyseed has a new page about the
  gateway to the outer End.
- **Shared crash fix** (full notes in [CHANGELOG_1.21.1.md](https://github.com/Gemberkoekje/Skyseed/blob/v0.232.0/CHANGELOG_1.21.1.md) [0.232.0]): an error in one growing
  island or thrown seed no longer stops the server, now or at the next restart, and an island no longer cancels a
  `/forceload` on its chunks. Four new gametests.
- **Shared world fixes** (full notes in [CHANGELOG_1.21.1.md](https://github.com/Gemberkoekje/Skyseed/blob/v0.232.0/CHANGELOG_1.21.1.md) [0.232.0]): villages and portal twins no
  longer overwrite nearby builds, seeds respect land you may not build on, snow stays on stair roofs, Trial Chamber
  gravel holds something, turning raids back on lasts, mushrooms stay where they grow, every villager has a bed, and tall mobs
  appear where they fit. Eleven new gametests, shared with 1.21.1.
- **Shared structure fix:** the chest in the Mineshaft's big room opens; a log lay on top of it.
- **Shared building fixes** (full notes in [CHANGELOG_1.21.1.md](https://github.com/Gemberkoekje/Skyseed/blob/v0.232.0/CHANGELOG_1.21.1.md) [0.232.0]): island trees keep out
  of buildings, the ground slopes down from a building instead of ending in a ledge, the Nether Fortress keep has a gate at
  ground level, the Graveyard and the Mine Head have room in front of their entrances, closed lofts are lit, and the
  Woodland Mansion stands on stone. Four new gametests. The shops of the Biomes We've Gone villages are fixed in the shared
  files too.
- **More shared building fixes** (full notes in [CHANGELOG_1.21.1.md](https://github.com/Gemberkoekje/Skyseed/blob/v0.232.0/CHANGELOG_1.21.1.md) [0.232.0]): the Jungle
  Temple's trap guards its chests, you can walk up the Woodland Mansion's stairs without a jump, and the way to the Pillager
  Outpost's ladder is free. The hides on the Fishing Camp's and the Hunter's Blind's racks no longer float, and the
  Mineshafts' spider spawner no longer closes off the tunnel. Three new gametests.
- **Shared worldgen fix** (full notes in [CHANGELOG_1.21.1.md](https://github.com/Gemberkoekje/Skyseed/blob/v0.232.0/CHANGELOG_1.21.1.md) [0.232.0]): sugar cane no longer
  pops off a new island's shore beside a meteor crater, a structure or a mangrove. Three new gametests.
- **Shared plant fixes** (full notes in [CHANGELOG_1.21.1.md](https://github.com/Gemberkoekje/Skyseed/blob/v0.232.0/CHANGELOG_1.21.1.md) [0.232.0]): no water runs off the Ocean
  Monument's island, plants only go where they can stay, and dripstone no longer comes loose in the caves of huge islands. Two
  new gametests.

## [0.231.0] - 2026-12-28

### Fixed
- **Players could be disconnected while joining a world**
  ([#69](https://github.com/Gemberkoekje/Skyseed/issues/69), thanks to SimonMeskens for the report and the fix). The
  Almanac recipe's two codecs each held their own `GuideRecipe`, so `StreamCodec.unit` refused to encode the loaded one
  (`Can't encode 'GuideRecipe@…', expected 'GuideRecipe@…'`) whenever NeoForge synced recipes to the client. Both now
  share one instance. 26.1.2 only — the 1.21.1 build uses a different serializer and was never affected.
- **Shared-engine worldgen/structure fixes from the code-review pass** (full notes in
  [CHANGELOG_1.21.1.md](CHANGELOG_1.21.1.md) [0.231.0]): the meteor crater's uncarved centre mound without AE2
  (`MeteorPlacer`), the lone-half `tall_seagrass` in a sloped pond's shallow rim column (`PondCarver`), the
  wrong-way blocks (dragon heads, three hip roofs, the great-hall benches, village and igloo furnaces, eleven loot
  chests, the trial chambers' ceiling trim, the Citadel's chiseled bookshelves), and the multi-`theme_override`
  rare-structure debug-index offset (`ThemeScanner`). All live in the shared codebase and `.nbt`, so they apply here
  too. The golden master covers only the `gametest/*` themes and is unchanged; the `ThemeScanner` fix is debug-tab only.

### Changed
- **Shared structure change** (full notes in [CHANGELOG_1.21.1.md](CHANGELOG_1.21.1.md) [0.231.0]): the Stable, the
  Abandoned Cottage and the Wizard's Tower are rebuilt, with the `rebuiltBuildingsHoldTogether` gametest.
- **Shared cleanups + documentation pass** (see [CHANGELOG_1.21.1.md](CHANGELOG_1.21.1.md) [0.231.0]): the
  behaviour-neutral `GenerationJob`/`WoodlandMansionTemplates` cleanups and the `WarBarrow`/`Cairn` coordinate nudges,
  plus the stale-comment corrections, the README theme-codec reference completion, and the dangling retired-plan-doc
  reference sweep (repointed at [PLANOFPLANS.md](PLANOFPLANS.md)). The doc changes are version-agnostic; the structure
  fixes are shared code.

## [0.230.0] - 2026-07-07

### Changed
- **Shared-engine change from the pre-release polish pass** (full notes in [CHANGELOG_1.21.1.md](CHANGELOG_1.21.1.md)
  [0.230.0]): removed the two B4 portal-twin diagnostic `LOGGER.info` probes — the residual twin drift is a vanilla
  portal-linking limitation, **accepted as-is** ([SIGNOFFPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/SIGNOFFPLAN.md) B4). The crude-oil (T1) and Quark-shale
  (B2b) tunes are 1.21.1-pack compat data and **inert on 26.1.2** (ids skipped before any RNG — generation stays
  byte-identical, golden master unchanged). Both nodes green.

## [0.229.0] - 2026-07-06

### Changed
- **Shared-engine fixes from the 1.21.1 throw-test pass** (full notes in [CHANGELOG_1.21.1.md](CHANGELOG_1.21.1.md)
  [0.229.0], tracked in [SIGNOFFPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/SIGNOFFPLAN.md)): the `canAbsorb` superset-tolerant `theme_override` band merge
  (was exact-match `sameSelectorAs`), `forceOneTree`'s surface-aware planting pad, the new `grow` ground-entry (bonemeal
  a `BonemealableBlock` crop to a varied stage), the Rocky "deepslate beats biome at low throws" band reorder, and the
  vertical-only Ruined-Portal twin placement. All live in the shared codebase, so the code changes apply here too; the
  **affected content is 1.21.1-pack data (Quark/IE/AE2/MND overrides, the Rocky reorder) and is inert on 26.1.2** — the
  ids are skipped before any RNG, so generation stays byte-identical and the golden master is unchanged. Both nodes green
  (26.1.2 **221** gametests, incl. the new `rockySnowyBandsMergeModOresAndDeepslateWins` guard).

## [0.228.0] - 2026-07-05

### Added
- **Prairie House** — BWG's prairie farmhouse (intact + abandoned, 50/50), resurrected as a hamlet variant (→
  [STRUCTURELONGTAILPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/d97b70c16b22c1d8ae8e3b160f9a4e2369ecf28f/STRUCTURELONGTAILPLAN.md) Phase D, #49): the Hamlet seed over BWG's `prairie` biome grows
  the BWG farmhouse (with a shape override enlarging the small hamlet island) instead of a hamlet. A second biome-keyed
  `theme_override` on the hamlet seed, **inert without BWG**. Golden-master gametest in this suite; both nodes green
  (26.1.2 220). The rugged fossil is left recorded (terrain-matching placement + already covered by `fossil_dig`). See
  the 1.21.1 changelog for the full note.

## [0.227.0] - 2026-07-05

### Added
- **Three new Trial Chamber pieces** (→ [STRUCTURELONGTAILPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/d97b70c16b22c1d8ae8e3b160f9a4e2369ecf28f/STRUCTURELONGTAILPLAN.md) Phase C, #33): a 4-way
  **crossing** (passages cross into a grid, not just a tree), an **alcove corridor** (a straight hall that spurs a
  trial chamber off an L-shaped side alcove), and a grand **multi-cell vaulted chamber** (four corner spawner/vault
  cells around a central ominous-vault sanctum under a stepped groin vault). Woven into the halls/rooms pools; new
  assembly gametests in this suite stamp each piece + assert wiring and mosaic. Both nodes green (26.1.2 219). See the
  1.21.1 changelog for the full note.

## [0.226.0] - 2026-07-05

### Added
- **Aspen Manor + Bog Trial** — BWG's two special structures, resurrected as biome variants of existing seeds (→
  [STRUCTURELONGTAILPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/d97b70c16b22c1d8ae8e3b160f9a4e2369ecf28f/STRUCTURELONGTAILPLAN.md), #26/#27). The Woodland-Mansion seed over a BWG `aspen_boreal`
  biome grows BWG's own Aspen Manor (both designs, 50/50) with the mansion's evoker → Totem garrison; the Trial-Chamber
  seed over `pale_bog` grows BWG's own Bog Trial (seated 1 block lower). Delivered as a biome-keyed `theme_override`
  (the BWG-village mechanism), **inert without BWG** (the host biome can't exist, so the vanilla mansion/trial grows
  byte-identical). Golden-master gametests in this suite assert both override bands resolve. See the 1.21.1 changelog
  for the full note.

### Fixed
- **IE HV connectors were rendering upside-down on their posts** (the Factory wire-post, the Powerline insulators, the FE→ME
  Substation mast). `connector_hv` `facing` is the mount direction, so a post-top connector needs `facing=down` (dish up), not
  `up` (which flips it x:180). Corrected all five placements; regenerated the shared `factory.nbt`/`pylon.nbt`/`substation.nbt`.
  Both nodes green.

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
  Audited every overworld biome (vanilla + Oh The Biomes We've Gone + Quark) against the two-layer biome→look resolution
  (`ExploreThemes` biome→theme + each theme's `biome_overrides`). Root cause of the gaps: snowy/desert bands key off
  explicit vanilla ids (no vanilla `#is_snowy`/`#is_desert` tag), so modded snowy/desert biomes fell through to a green
  Forest island. Eight fixes, all **inert without the mod** (byte-identical on the vanilla pack): F1 BWG deserts→Desert,
  F2 BWG frozen (snowy/icy)→Frozen + `frosted_*` snow bands, F3 vanilla `sparse_jungle` open band, F4 BWG plains→Meadow
  (activates the pre-authored BWG flower-field bands + new `pumpkin_valley`), F5 `cypress_wetlands`, F6 `howling_peaks`
  snow, F7 Quark `glimmering_weald`→Lush, F8 `orchard` forest band (adversarial-review find; also corrected a
  `crimson_tundra`→Frozen mis-route — it's a temperate grassland, temp 0.75). Both nodes green (1.21.1: 209, 26.1.2: 211).

## [0.222.0] - 2026-07-05

### Changed
- **Structure Variety Phase 4 — the weight-tuning pass (→ [VARIETYSTRUCTUREPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/Modpack-growyourownworld/VARIETYSTRUCTUREPLAN.md)
  §8), the last item on PLANOFPLANS #68.** An analytical pass over every overworld theme's weighted rare table.
  **Flagship dilution confirmed** — citadel 0.48%, woodland mansion 0.93%, ocean monument ~1.9%, ancient city 1.5% per
  fitting seed (genuine standouts). **Rebalanced the rare-heavy `huge_` tiers** by mirroring the base-tier small commons up
  (the user OK'd small structures on large islands): huge_meadow/badlands/desert/forest/rocky had lacked the Band-1 vanilla
  commons their base siblings carry, so they skewed rare/epic-heavy (huge_rocky was 0% common). After mirroring: huge_meadow
  26→51% common, huge_badlands 24→51%, huge_desert 38→64%, huge_forest 33→62%, huge_rocky 0→28% (still premium-dense but with
  ordinary variety), and the flagships diluted further (mansion 1.67→0.93%). Base + `_large` tiers were already balanced and
  untouched. **Theme-JSON only** — every added building is a pre-existing, already-reviewed common, so no structure geometry
  changed (no walking-path risk). Both nodes green (1.21.1: 209, 26.1.2: 211). **Closes PLANOFPLANS #68 bar subjective in-game
  feel-tuning.**

## [0.221.0] - 2026-07-05

### Added
- **Structure Variety Band 3 COMPLETE — the Sky-Freight Depot (→ [VARIETYSTRUCTUREPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/Modpack-growyourownworld/VARIETYSTRUCTUREPLAN.md)
  §3 B30), the last build in the B1–B30 catalog.** A `requires:["create","immersiveengineering"]` epic (w1, Rocky) that
  only germinates where **both** Create and IE are installed: a freight yard where a Create train sits stalled at an IE
  loading dock — an open gravel-and-cobble pad with a vanilla rail siding carrying a stalled train (Create `small_bogey`
  bogeys under brass/copper/railway-casing car bodies + a loco cab), an IE loading platform (a conveyor line, stacked
  crates, a fuel barrel), and a vanilla cobblestone signal mast + lantern. Built to the floating-block rule the earlier
  review established (**no vanilla block rests on a modded one**), so the all-Create train + all-IE platform vanish cleanly
  together without their mods, leaving the vanilla shell. **D4:** Create → `andesite_alloy` (husks on a plain rail); IE →
  iron plate (conveyor/crate husks). Wired w1 across all three Rocky tiers; adversarial review clean. Both nodes green
  (1.21.1: 209, 26.1.2: 211). **Band 3 is now complete (B25–B30)** and the whole B1–B30 Structure Variety catalog has
  shipped — only the in-game weight-tuning pass is left on PLANOFPLANS #68.

## [0.220.0] - 2026-07-05

### Added
- **Structure Variety Band 3 — the Alchemist's Distillery (→ [VARIETYSTRUCTUREPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/Modpack-growyourownworld/VARIETYSTRUCTUREPLAN.md)
  §3 B29).** A `requires:["immersiveengineering","irons_spellbooks"]` epic (w1, Badlands) that only germinates where **both**
  IE and Iron's Spells are installed: an IE refinery repurposed as an arcane still gone cold — a roofless rusty-sheetmetal
  shed around a lava-cauldron fire, a weathered-copper still-head + brewing stand, a weathered-copper **condenser column**
  with a lightning-rod vent, a water receiver, IE fluid tanks + a capacitor, and an amethyst focus / bookshelf study /
  essence-scrap chest. IE machinery via the `modNames` side-map; Iron's is a mob/item mod so the still + arcane fittings are
  all vanilla (the still stands on vanilla copper, so it doesn't float without IE — the gametest shell). **D4:** IE loot is an
  iron plate (husk still, no working multiblock); Iron's loot is `arcane_essence` only. Wired w1 across all three Badlands
  tiers. **Adversarial review (afterwards)** reworked the still off a full-width barrier into a left-side cluster so the
  central doorway axis stays a clear walkway to the loot. Both nodes green (1.21.1: 208, 26.1.2: 210).

## [0.219.0] - 2026-07-05

### Added
- **Structure Variety Band 3 — the FE→ME Substation (→ [VARIETYSTRUCTUREPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/Modpack-growyourownworld/VARIETYSTRUCTUREPLAN.md)
  §3 B28), the sharpest D4 case in the plan.** A `requires:["immersiveengineering","ae2"]` epic (w1, Rocky) that only
  germinates where **both** IE and AE2 are installed: a derelict power-conversion station — a gutted roofless hall with an
  IE concrete/sheetmetal west end (wire-mast + post-transformer husk + capacitor), a certus-quartz/fluix AE2 east end, and
  a scorched **conversion column** (deepslate + a broken conduit antenna) between them, over the **empty controller pit** (a
  deepslate mount where the ME Controller was torn out). **D4 — sharpest gate:** NO `sky_stone_*` / `controller` / press /
  processor anywhere (the pit is empty); loot is fluix + a copper wire coil only. Both mods' machinery via the `modNames`
  side-map; the vanilla deepslate column/pit + end-rod antenna + chest + lantern are the gametest shell. Wired w1 across all
  three Rocky tiers. Both nodes green (1.21.1: 207, 26.1.2: 209).

### Fixed
- **FE→ME Substation stale-mod-id placement** (caught by the new gametest + the adversarial review): the scrap chest + the
  lantern sat on the back-wall line where the wall loop had already stamped a mod id, so the chest emitted as
  `ae2:quartz_block` — moved both to clear interior cells.

## [0.218.0] - 2026-07-05

### Added
- **Structure Variety Band 3 — the Automated Essence Farm (→ [VARIETYSTRUCTUREPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/Modpack-growyourownworld/VARIETYSTRUCTUREPLAN.md)
  §3 B27).** A `requires:["create","mysticalagriculture"]` epic (w1, Meadow) that only germinates where **both** Create and
  Mystical Agriculture are installed: a mechanised inferium field seized up mid-harvest — a derelict essence plot (inferium
  farmland rows, some trampled, crops at mixed growth) straddled by a stalled harvester **gantry** (a vanilla oak frame of
  six posts → two side-rails → a cross-bridge, from which a **Create** `mechanical_drill` husk hangs with its casing body +
  a cogwheel drive), a hanging gantry lantern, a west control station (casing panel + scrap chest), and a derelict tier-1
  `growth_accelerator` + coolant cauldron behind a broken oak-fence rail. Create machinery + MA crops via the `modNames`
  side-map; the gantry frame is deliberately vanilla (the gametest shell). **D4 compounding gate:** Create → `andesite_alloy`
  (husk drill, no working contraption); MA → tier-1 `inferium_essence` only (no seeds/higher-tier essence/prosperity/infusion).
  Wired w1 across all three Meadow tiers; a new gametest per mirror. **Adversarial physical review clean** — the whole gantry
  is carried (nothing floats), the chest is openable, the field stays 2-blocks walkable. Both nodes green (1.21.1: 206,
  26.1.2: 208).

## [0.217.0] - 2026-07-05

### Fixed
- **Structure Variety — physical-playability review (floating blocks).** An adversarial pass over the surprise buildings
  authored this wave caught a repeated mistake — a soul-lantern/lantern hung from a roof beam that was itself unsupported,
  so both floated. Fixed by carrying the beam wall-to-wall in the **Ruined Chapel** (B25, two supported cross-beams) and
  the **Magitech Workshop** (B26), and by raising the **Cook's Homestead** (B24) kitchen lantern so it hangs from the ridge
  slab rather than from air. Rechecked the rest (Iron's spire lanterns on fence poles + the obelisk beacon on its solid tip
  are supported; chests stay openable; doorways are 2 tall). Both nodes green (1.21.1: 205, 26.1.2: 207).

## [0.216.0] - 2026-07-05

### Added
- **Structure Variety Band 3 — the Magitech Workshop (→ [VARIETYSTRUCTUREPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/Modpack-growyourownworld/VARIETYSTRUCTUREPLAN.md)
  §3 B26), the first multi-mod epic.** A `requires:["create","irons_spellbooks"]` epic (w1, Rocky) that only germinates
  where **both** Create and Iron's Spells are installed: an arcane-forge workshop, *not a box* — an andesite-and-stone hall
  with a caved roof, a breached wall and a broken brick forge-flue, holding a **Create** machine husk (`andesite_casing`
  gearbox → cogwheel + shaft → a `mechanical_press`) beside the **arcane** half (an enchanting table ringed with amethyst
  and candles, a bookshelf study, a brewing nook). Create machinery via the `modNames` side-map; Iron's contributes the two
  mages (`archevoker` + `magehunter_vindicator`) and loot, so the vanilla arcane fittings are the gametest shell. **D4
  compounding gate:** Create loot tops out at `andesite_alloy` (husk press, no working contraption); Iron's loot is
  `arcane_essence` + an uninscribed `blank_rune` (inert without a gated Upgrade Orb) — never a spellbook/scroll/Orb. Wired
  w1 across all three Rocky tiers; a new gametest per mirror. Both nodes green (1.21.1: 205, 26.1.2: 207).

## [0.215.0] - 2026-07-05

### Added
- **Structure Variety Band 3 begins — the Ruined Chapel (→ [VARIETYSTRUCTUREPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/Modpack-growyourownworld/VARIETYSTRUCTUREPLAN.md)
  §3 B25), plus the last theme migration.** An all-vanilla **epic** (w1) showpiece: a stone-brick chapel fallen to ruin —
  a caved nave open to the sky, arched shattered windows, a tall front bell-cote holding a hanging **bell**, and a chiseled
  chancel altar lit by a soul lantern behind a broken rose window with the reliquary chest (emeralds, an enchanted book, the
  odd diamond / golden apple). Wired **w1** across all three tiers of Meadow + Rocky, and — as the shared reward-bearing
  `explorable` Explore-floor — the thin Lush + Mushroom themes. **Finished the weighted-gate migration (D5):** `huge_lush`
  and `huge_mushroom` (the last two legacy overworld themes) were migrated to `rare_structure_chance: 0.05` + weighted
  entries; every overworld theme now runs the flat-5% weighted gate (only the Explore seed + Nether/End stay legacy by
  design). A new assembly gametest per mirror. Both nodes green (1.21.1: 204, 26.1.2: 206).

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
  (26.1.2: 204/204).

## [0.213.0] - 2026-07-05

### Added
- **Structure Variety Band 2 COMPLETE — the Farmer's Delight batch (→ [VARIETYSTRUCTUREPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/Modpack-growyourownworld/VARIETYSTRUCTUREPLAN.md)
  §3 B24).** The last single-mod Band 2 build — a `requires`-gated rare surprise building that germinates on an ordinary
  island only when **Farmer's Delight** is installed: the **Overgrown Cook's Homestead** (Forest / Meadow, no mobs) — a
  kitchen cottage abandoned to the weeds, with a 5×5 log-and-cobble cabin, a caved roof, a breached wall where a cold
  campfire hearth vents up an external cobblestone chimney jutting broken above the ridge, the Farmer's Delight kitchen
  inside (a cold stove + cooking pot, skillet, cutting board, cabinets, the scrap chest), and a weed-choked front garden of
  FD crops on vanilla farmland with a rotting stack of produce crates. Vanilla shell with modded fittings (authored via the
  `modNames` side-map over `SMOKER`/`STONE`/`WHEAT` analogs, so they resolve to air without the mod and the vanilla shell is
  the gametest anchor). Loot is flavour-only (FD has no progression gate): a vanilla larder-scrap chest + two inert
  `add_drop` GLMs layering a little raw produce (onion) and rope. Wired **w3** across all three tiers of Forest + Meadow; an
  adversarial review before the regen fixed two corner-post overwrites. Both nodes green (1.21.1: 200, 26.1.2: 202).
  **Band 2 is now complete (B13–B24)** — eleven mod-gated rare surprise buildings across Create, Immersive Engineering,
  Applied Energistics 2, Iron's Spells, Mystical Agriculture and Farmer's Delight, each inert without its mod.

## [0.212.0] - 2026-07-05

### Added
- **Structure Variety Band 2 — the Mystical Agriculture batch (→ [VARIETYSTRUCTUREPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/Modpack-growyourownworld/VARIETYSTRUCTUREPLAN.md)
  §3 B23).** One more `requires`-gated rare surprise building that germinates on an ordinary island only when **Mystical
  Agriculture** is installed: the **Abandoned Inferium Plot** (Meadow / Hamlet) — an essence farm gone to seed, with an
  irregular tilled bed of inferium farmland (rows trampled to coarse dirt, several bare) around a water-cauldron trough, a
  scatter of tier-1 essence crops, a lop-sided carved-pumpkin scarecrow, a caved tool lean-to over the scrap chest, a
  toppled inferium growth accelerator, hay straw and a broken oak-fence perimeter with a swung-open gate. Mostly-vanilla:
  only the farmland/crops/accelerator are modded (authored via the `modNames` side-map over `FARMLAND`/`WHEAT`/`STONE`
  analogs, so they resolve to air without the mod and the vanilla shell is the gametest anchor). Loot is gate-safe (D4/§5):
  a vanilla farm-scrap chest + two inert `add_drop` GLMs layering a little tier-1 Inferium Essence / Prosperity Shard, never
  a seed, a higher-tier essence or a prosperity/infusion component. Wired **w3** across all three tiers of Meadow + Hamlet;
  an adversarial review before the regen fixed three placement bugs. Both nodes green (1.21.1: 199, 26.1.2: 201).

## [0.211.0] - 2026-07-05

### Added
- **Structure Variety Band 2 — the Iron's Spells & Spellbooks batch (→ [VARIETYSTRUCTUREPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/Modpack-growyourownworld/VARIETYSTRUCTUREPLAN.md)
  §3 B20–B22).** Three more `requires`-gated rare surprise buildings that germinate on an ordinary island only when
  **Iron's Spells** is installed: a **Small Wizard's Hut** (Forest / Meadow) under a pointed witch-hat spire, a two-storey
  **Wizard's Tower** (Rocky / Ancient) with a laddered shaft, arrow-slits and a jutting balcony, and a **Cursed Obelisk**
  (Ancient / Badlands) — a tapering blackstone/deepslate spire over a soul-lantern altar with a wither rose and a carved
  necromancer alcove. All three are **all-vanilla** architecture (Iron's is a mob/item mod, so there is no `modNames`
  side-map — the flavour is the `requires: ["irons_spellbooks"]` gate, the mage `mobs` pack, and the loot). Loot is
  gate-safe (D4/§5): a vanilla arcane-scrap chest + two inert `add_drop` GLMs layering a token Arcane Essence / Common Ink,
  never an Upgrade Orb or named scroll. Wired **w3** across all three tiers of Forest+Meadow (Hut), Rocky+Ancient (Tower),
  Ancient+Badlands (Obelisk); an adversarial review before the regen fixed three placement bugs. Both nodes green
  (1.21.1: 198, 26.1.2: 200).

## [0.210.0] - 2026-07-05

### Added
- **Structure Variety Band 2 — the Applied Energistics 2 batch (→ [VARIETYSTRUCTUREPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/Modpack-growyourownworld/VARIETYSTRUCTUREPLAN.md)
  §3 B19).** The AE2-gated **Gutted AE2 Lab** (Rocky/Ancient) ships to this node too (shared authoring code + the
  1.21.1-authored `.nbt` via DataFixerUpper). Germinates only with Applied Energistics 2 (`requires: ["ae2"]`, filtered
  before any RNG) and is inert-safe without it: the `ae2:` certus/fluix quartz blocks resolve to air, the vanilla ruin
  shell + gate-safe scrap loot load clean. **D4-safe** — no sky stone / controller / press (the meteorite-island gate).
  Wired w3 across all three tiers of the two families. One new assembly gametest on this suite mirror. Gametests green (197).

## [0.209.0] - 2026-07-05

### Added
- **Structure Variety Band 2 — the Immersive Engineering batch (→ [VARIETYSTRUCTUREPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/Modpack-growyourownworld/VARIETYSTRUCTUREPLAN.md)
  §3 B17–B18).** The two IE-gated rare buildings — **Dilapidated IE Factory** (Rocky/Badlands) and **Fallen Powerline**
  (Meadow/Desert) — ship to this node too (shared authoring code + the 1.21.1-authored `.nbt` via DataFixerUpper). Each
  germinates only with Immersive Engineering (`requires: ["immersiveengineering"]`, filtered before any RNG) and is
  inert-safe without it: the `immersiveengineering:` machinery resolves to air, the vanilla ruin shell + gate-safe scrap
  loot load clean. Wired w3 across all three tiers of the four families. Two new assembly gametests on this suite mirror.
  Gametests green (196).

## [0.208.0] - 2026-07-04

### Added
- **Structure Variety Band 2 — the Create batch (→ [VARIETYSTRUCTUREPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/Modpack-growyourownworld/VARIETYSTRUCTUREPLAN.md)
  §3 B13–B16).** The four Create-gated rare surprise buildings — **Broken Windmill**, **Derelict Watermill**, **Abandoned
  Train Shed**, **Rusted Drill Rig** — ship to this node too: shared authoring code + the 1.21.1-authored structure `.nbt`
  loaded here via DataFixerUpper. Each germinates only when Create is installed (`requires: ["create"]`, filtered before
  any RNG) and is inert-safe without it — the `create:` machinery resolves to air and the gate-safe scrap loot loads
  clean. Wired at weight 3 across all three tiers of Meadow/Aquatic/Rocky/Badlands/Desert + the Hamlet windmill. Five new
  gametests on this suite mirror (four on-pad assembly tests + a `requires`-gate inert test). Gametests green (194).

## [0.207.0] - 2026-07-04

### Added
- **Iron's Spells exploration pillar — the mod side (→ [IRONSCONTENTGAPPLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/d97b70c16b22c1d8ae8e3b160f9a4e2369ecf28f/Modpack-growyourownworld/IRONSCONTENTGAPPLAN.md)).**
  The "Explore" seed tiers + `explore` theme, five home-curated structure rebuilds (Frozen Warren, War Barrow, Citadel,
  Impaled Boat, and the new grand **Catacombs** — a descending deepslate crypt that restores the **Dead King** boss via
  a baked dormant `dead_king_corpse` + `catacombs_zombie` spawners), **mithril ore** on the Rocky/Ancient families
  (`deep_core`), the missing casters/bosses homed onto structure mob-packs, and the Iron's arcane-essence/upgrade-orb
  loot modifiers all ship to this node (shared code + the 1.21.1-authored structure `.nbt` loaded here via DFU). All
  inert-safe — the crypt's baked modded entities simply skip without the mod. Gametests green (177). (The modpack-side
  content — jars, quests, configs — is 1.21.1-only; see [CHANGELOG_1.21.1.md](CHANGELOG_1.21.1.md).)

### Changed
- **Badlands `wooded` variant now reads badlands-first** — a coarse-dirt cap with sparse dark oaks instead of a grass
  forest, and rarer, across all three badlands tiers.

## [0.206.0] - 2026-07-04

### Added
- **Meteorite island family + Meteorite Core (the mod side of the Applied Energistics 2 integration, CONTENTPLAN #18 →
  [AE2PLAN.md](https://github.com/Gemberkoekje/Skyseed/blob/d97b70c16b22c1d8ae8e3b160f9a4e2369ecf28f/Modpack-growyourownworld/AE2PLAN.md)).** The `meteorite` / `meteorite_large` / `huge_meteorite` themes
  (a crater + sky-stone globe + a tiered **Meteorite Core** press source — skyseed's first custom block), the
  AE2-compat layer (seed + jar recipe present only with AE2), the 1 % wild-meteor `wildMeteorChance` common config, and
  the tiered/iron-tier press loot all ship to this node too. Gametests green (165). (The modpack-side content — jars,
  quests, KubeJS — is 1.21.1-only; see [CHANGELOG_1.21.1.md](CHANGELOG_1.21.1.md).)

## [0.203.0] - 2026-07-03

### Changed
- **Trial chamber phase-2 rollout — the whole warren now shares the atrium's look (#61).** Applied the framed-panel
  MOSAIC wall texturer + laid-floor tiler to every remaining piece (rooms, small cell, corridor, corner, junction,
  descent, end room): tuff-brick-framed copper panels (warm + oxidized, chiseled/grate motifs), cut-copper corner posts,
  studded laid floors/ceilings — replacing the old per-block speckle. The cell gains the cornice + greebling; the
  descent's treads are laid floor over a plain substructure. Regenerated all 11 non-hub trial `.nbt` on 1.21.1, loaded
  here via DFU; a gametest now asserts the end room carries the mosaic. Both nodes green (154 / 163).

## [0.202.0] - 2026-07-03

### Changed
- **Ore now scales to island size at runtime — uniformly across every size, Y-band, and theme.** `OrePlanner` multiplies
  vein count by the island's core volume vs a baseline (~0.7× density on the biggest tier); Y-bands scale automatically
  (a band changes the shape/volume). The extra veins use a separate deterministic RNG, so normal-size islands stay
  byte-identical and downstream rolls (lava/decoration) are unaffected. All the per-tier hand-scaled counts (rocky/ancient
  large+huge + Create/MA/Quark compat) collapsed back to one base-density baseline. Both nodes green.

## [0.201.0] - 2026-07-03

### Fixed
- **Trial chamber — atrium/descent fixes (TRIALCHAMBERPLAN #61):** atrium dais back to a 2-block raise (exit sits under
  the ridge, not blocked by it); cornice/ridge corners are a clean top slab (stairs can't hook at an inner corner); the
  descent staircase is roomier and now draws the rooms pool, so a staircase down always lands in a trial room. Hub +
  descent `.nbt` regenerated on 1.21.1, loaded here via DFU; both nodes green.

## [0.200.0] - 2026-07-02

### Fixed
- **Mining islands now reliably carry their staple ores.** Each ore's `chance` is rolled once per island, so a fail
  dropped it entirely — the rocky/ancient staples were gated (coal 0.5–0.7 = often absent). Raised iron/copper/coal to
  always-present and gold to 0.55 (still deep) across all rocky/ancient tiers, so a stone island always has iron/coal
  like vanilla. Data-only, shared with 1.21.1; both nodes green. *(Deep/high/snowy Y-band overrides still use smaller
  counts — a follow-up.)*

## [0.199.0] - 2026-07-02

### Fixed
- **Trial atrium geometry fixes (TRIALCHAMBERPLAN #61):** the dais step is now a proper 3-step staircase facing the
  right way (south), the ladder moved off the corner onto the −X wall, and the cornice/ridge stairs face outward. Hub
  `.nbt` regenerated on 1.21.1, loaded here via DFU; both nodes green.

## [0.198.0] - 2026-07-02

### Changed
- **Trial atrium reshaped — rectangular 11×13 with a raised back dais + stair step (two floor levels), an elevated
  passage exit, warmer non-weathered copper in the wall mosaic, and a mid-wall ridge breaking up the tall walls
  (TRIALCHAMBERPLAN #61).** Hub `.nbt` regenerated on 1.21.1, loaded here via DFU; both nodes green.

## [0.197.0] - 2026-07-02

### Changed
- **Compat ore overrides now scale with island size too** (clears the v0.195.0 caveat): Create zinc, MA
  inferium/prosperity, and Quark stones on the large/huge rocky/ancient/lush tiers scaled by the same per-tier factors
  as the vanilla ores (huge ~0.7× normal density). MA nether-soul left as-is (tiny Nether islands). Data-only, shared
  with 1.21.1; both nodes green.

## [0.196.0] - 2026-07-02

### Changed
- **Trial atrium walls are now a decorated framed-panel MOSAIC, not random speckle (TRIALCHAMBERPLAN #61, phase 1).**
  A position-aware texturer replaces the per-block `mix()` hash: tuff-brick frames grid each wall into panels, each a
  patch of one copper patina with a chiseled/grate motif centre + cut-copper corner posts + a laid floor tile — the
  vanilla decorated-temple read. Atrium first (showcase); rolls out to the warren next. Hub `.nbt` regenerated (1.21.1),
  loaded here via DFU; both nodes green.

## [0.195.0] - 2026-07-02

### Changed
- **Ore scales with island size on the mining islands now** — a huge island had ~18× lower ore-by-volume than a normal
  one (ore `count` is fixed per theme and never grew with the ~72× volume). Rescaled `rocky_large`/`huge_rocky`/
  `ancient_large`/`huge_ancient` ore tables to core volume via bigger + more veins (large ≈ normal density, huge ≈ 0.7×).
  Data-only, shared with 1.21.1; both nodes green. *(Compat ore overrides — Create/MA/Quark — still under-scale on huge;
  a follow-up.)*

## [0.194.0] - 2026-07-02

### Changed
- **Trial chamber is now a corridor WARREN, not chambers bolted onto the atrium (plannednotes #61).** The jigsaw flow
  now reads like a real (smaller) vanilla trial dungeon: atrium edges open onto **passages** (new `halls` pool) that
  wind (`corridor`/`corner`) and branch at T-`junction`s, with spawner/treasure **chambers on junction spurs** (`rooms`
  pool) + a small 5×5 `cell` for size variety; the `descent` staircase drops the warren a storey. `gallery` retired,
  jigsaw `depth` 3→5 (sprawl capped to the existing island). NBTs regenerated on 1.21.1, loaded here via DFU; gametest
  `trialWarrenWiring` guards the flow; both nodes green.

## [0.193.0] - 2026-07-02

### Changed
- **More Quark stone on the mining islands (QUARKISLANDPLAN #71).** Limestone made abundant (Rocky chance 0.55→0.95,
  much bigger/more veins) + jasper/shale bumped on Rocky/Ancient across base/large/huge; corundum stays rare. Data-only,
  shared with 1.21.1; all six overrides updated together (base→large→huge mirror rule), gametest-guarded per tier.

## [0.192.0] - 2026-07-02

### Fixed
- **Quark island stones now appear at every throw depth (QUARKISLANDPLAN #71).** They were only on the top-level ore
  list, which a matched Y-band override replaces, so Quark stones only generated at Rocky Y 8–70 / Ancient Y 20–96.
  Added same-selector band patches across the six `quark_{rocky,ancient}{,_large,_huge}.json` overrides so the veins
  merge into every overworld Y-band (mirroring `create_rocky.json`'s deepslate-zinc patch). Data-only, shared with the
  1.21.1 build; ids verified against `Quark-4.1-481.jar`; gametest `quarkStonesReachYBands` guards it.

## [0.191.0] - 2026-07-02

### Added
- **Trial chamber greebling — the vanilla atmosphere layer (plannednotes #25, phase 3).** The atrium and chambers now
  carry deterministic set-dressing — **cobwebs** in ceiling corners, **lit candles** + **decorated pots** on the floor, a
  brushable **suspicious gravel** dig (`archaeology/trial_chambers` loot) and a **moss** patch — placed via
  `TrialChamberTemplates.greeble()` in `hub`/`room`/`end`, guarded so it can never bury a spawner/vault/lamp/ladder/
  connector/cornice. The hub gametest also asserts a decorated pot. NBTs regenerated on 1.21.1, loaded here via
  DataFixerUpper; both nodes green.

## [0.190.0] - 2026-07-02

### Added
- **Trial chamber is now multi-story, leaning downward (plannednotes #24, phase 2).** New **`descent`** staircase
  corridor whose exit (`chamber_edge`, redrawing the rooms pool) sits a storey (5 blocks) below its entrance
  (`room_door`) so the jigsaw seats the next piece a level down — its box sits beyond the parent's footprint so it never
  overlaps (STRUCTUREPLAN #28) — and a terminal **`end`** chamber capped with an **ominous vault** + breeze spawner.
  Both added to the `trial_chamber/rooms` pool; gametests `trialDescentDropsALevel` + `trialEndRoomHasOminousVault` guard
  them (NBTs regenerated on 1.21.1, loaded here via DataFixerUpper). *(Phase 3 greebling to follow; in-world read yours.)*

## [0.189.0] - 2026-07-02

### Changed
- **Trial chamber — vanilla aged-copper look, bigger & on a deeper island (plannednotes #24, phase 1 of the redesign).**
  `TrialChamberTemplates.mix()` is now tuff-brick dominant with the **waxed weathered/oxidized copper** family (copper +
  cut + chiseled + grate) for the signature green-teal patina; the hanging lanterns become lit **waxed copper bulbs on
  iron chains** (`iron_chain` on this node) with a cut-copper stair **cornice**; the hub is a 9×9 two-storey **atrium**
  (was 7×7), rooms are 7×7, the corridor 5×7. The purpose-built trial island grew to radius 24–30 with a deep uncapped
  underside + `sink`/`pad` 10/14 so the taller chamber fits under the surface. NBTs regenerated on the 1.21.1 node
  (loaded here via DataFixerUpper — incl. the `chain`→`iron_chain` rename); gametests green (atrium boss/vault +
  copper-bulb). *(Phase 2 multi-story descent + phase 3 greebling to follow; in-world vanilla-compare is the user's.)*

## [0.188.0] - 2026-07-02

### Added
- **Cypress swampland villages grow as a stilted overwater bayou (BWGSWAMPVILLAGEPLAN #73).** The three cypress village
  bands carve a broad **island-filling** shallow swamp (the #64 `pond` lever, `extent 0.9`) on a `mud` surface and stand
  the village on stilts + plank boardwalks over the open water. A stilted build **skips the levelled pad** (no dry
  footing disc displaces the water) and lifts the whole village by a data-driven **`stilt_height`** (`JigsawConfig`;
  cypress bands use 2 — the in-game floor-clearance knob). The pond is **`contained`** (new `Pond` flag) so it walls its
  un-backed rim like a river, staying hemmed in bar a few deliberate waterfalls. The **village-center island is huge-sized**
  (its own `shape`: radius 24–30, `top_dome` 2–3, `max_under_depth` 18; pond `radius` 40 so `extent` governs) instead of
  the base 3-island cluster. Engine in `PathSurfacer`: **`supportStilts`** hangs willow legs from a floor down *through
  the water* to the bed (never over pure void — no dangling stub / reach to another island); **`boardwalk`** lays a plank
  deck on sparse pier posts, **railed only along open-water edges** (never a lane tile or a solid block, so a rail can't
  overwrite a house or fence a road); and every resolved path tile has a stray tree trunk/canopy stripped above it
  (`clearCanopyAbove`) so **no village gets trees growing on its roads**. Legs/decks/rails use willow (oak fallback,
  BWG-free CI); a stilted island also clears its surface decoration. Gametests
  `pathSurfacerStiltsDescendThroughWater` + `pathSurfacerBoardwalksOverWater` (+ the resolve test) guard it. The other
  five styles are untouched (bar the shared tree-on-road fix); inert without BWG. *(Over-water look + exact
  `stilt_height`/`extent` are an in-world tuning pass.)*

## [0.187.0] - 2026-07-02

### Fixed
- **Village front doors now sit flush with the outside wall, not recessed inward (BWGVILLAGEPLAN #72).** A closed door
  with `FACING=NORTH` on a `z=0` front wall renders on the interior (`+Z`) edge of its cell, leaving a street-side
  recess — the "doors face inward" read from the Phase-5 sign-off. Flipped the front-door `FACING` `NORTH → SOUTH` (panel
  now on the exterior `−Z` edge) across the shared pattern: `BwgVillageTemplates` (`door()` + porch, all six BWG styles),
  `TradePostTemplates` (shop shell / great hall / blacksmith, all four variants), `VillageCenterTemplates` (four plaza
  halls) and `RareStructureTemplates` (evoker cell). `HamletTemplates` was already correct (it chooses the facing by
  wall) and untouched. The 163 affected door-bearing `.nbt` were regenerated on the 1.21.1 node (shared source; loaded
  here via DataFixerUpper); all 158 gametests green on this node, 149 on 1.21.1. *(In-world visual sign-off still yours.)*

## [0.186.0] - 2026-07-02

### Changed
- **Wet-wood islands: broad shallow swamp/marsh instead of a deep round pond (BWGPLAN #64).** The four AQUATIC wet-wood
  bands on all three tiers now carve a shallow (`depth: 2`), `slope`d marsh with a raised `extent` (0.6/0.62/0.68) so
  water sheets across the island (the Huge tier read as "not enough water"). Extent kept under 0.7 to leave a wooded rim.
- **Wet/semi forest biomes read as real forests (BWGPLAN #22).** Primary tree `tries` for the held wet/semi Forest bands
  (`flower_forest`, `cherry_grove`, `grove`, `mangrove_swamp`, `swamp`, `#is_river`, `mushroom_fields`, `bamboo_jungle`)
  lifted to the canonical per-tier forest density — **7 / 40 / 120** (base/large/huge) — matching the v0.170.0 pure-forest
  pass. Secondary trees / mushrooms / spacing / ponds / ground flora unchanged; genuinely open biomes stay scattered.

### Fixed
- **Wet-wood zero-tree floor (BWGPLAN #65).** `forceOneTree` now grades a real planting clearing (a 5×5 dirt pad under a
  tall air column) before its last-resort placement, giving the big NBT trees BWG uses (willow, cypress) room to grow —
  they were silently failing to fit and leaving small/huge wet-wood islands bare. Runs only when every normal site
  failed. Base-tier wet-wood tree `tries` lifted 4 → 6. Gametest `biomeswevegoneWetWoodPondsAreShallowMarshes` guards the
  shallow-marsh config; the tree floor still wants an in-game re-throw to confirm.

### Modpack (Grow-your-own-world)
- **Quest B602 "Prosperity Found" refreshed for the Lush ore source (MYSTICALPLAN #69)** — leads with the accessible Lush
  stone ores (v0.172.0), Ancient framed as the richer deepslate option.

## [0.185.0] - 2026-07-02

### Added
- **Quark island integration Phases 2 & 3 + myalite End (QUARKISLANDPLAN #71) — completes the Quark island work.**
  Blossom trees + saplings as a merged accent variant on the Forest tiers' snowy/swamp/savanna/plains/badlands bands
  (`quark_forest{,_large,_huge}.json`); Ancient Tomes loot extended to the Trial Chamber + Nether-fortress chests
  (config); myalite veins the rocky/ancient End form. Extras only, inert without Quark. Gametests
  `quarkBlossomBandsMergeOntoForestTiers` / `quarkMyaliteReachesEndForm`.

## [0.184.0] - 2026-07-02

### Added
- **Quark materials on the Rocky & Ancient mining islands (QUARKISLANDPLAN #71, Phase 1).** `theme_override`s add
  limestone/jasper (Rocky) and jasper/shale (Ancient) veins + a deep blue-corundum geode across base/large/huge tiers.
  Extras only, no seed; inert without Quark. Gametests `quarkStonesCompatTargetsRocky` / `quarkStonesCompatTargetsAncient`.

### Fixed
- **Exotic Woods guide: "Eleven wood families" → twenty** (`exotic_biomes.json`), matching the current Forest-seed set.

## [0.183.0] - 2026-07-02

### Fixed
- **The void-death Totem shrine only ADDS blocks now — never overwrites an island** (fell-straight-down-through-an-island
  case). Shrine fills air cells only; the totem rises to the first clear cell so it's never embedded. Shared with the
  1.21.1 build.

## [0.182.0] - 2026-07-02

### Added
- **Quark's Totem of Holding now works in the void (QUARKPLAN).** A void death used to drop the totem at the bottom of
  the world, unreachable without flight. A freshly-spawned `quark:totem` below y50 now keeps its x/z, is raised to the
  island band, and gets a small **lit shrine** built under it (3×3 stone-brick pad, glowing centre, four soul-lantern
  posts) — bridge-reachable and beacon-visible. Matched by entity id (no-ops without Quark Oddities); Skyseed worlds only.
  Shared handler with the 1.21.1 build.

## [0.181.0] - 2026-07-01

### Added
- **Every villager profession is now obtainable in village islands (vanilla + all six BWG styles).** Added the four
  missing shops — armorer/cleric/weaponsmith/leatherworker — so with the forge (toolsmith) all 13 professions can
  appear. Animal-pen trough → water basin (frees the cauldron for the leatherworker). Gametest
  `village_offers_every_profession`.

### Fixed
- **Tower-house loft ladder no longer breaks on glass** (back-wall column made solid + a mid-floor shaft hole); the
  same fix applied to the vanilla Hamlet cottage. **Smithy less cramped** — the smithing table moved out of the bed's
  column (BWG forge + vanilla blacksmith). Weaponsmith grindstone placed floor-attached.

## [0.180.0] - 2026-07-01

### Fixed
- **BWG village shrine hall (the "temple") no longer has a freestanding door in its open colonnade aisle.** Shared with
  the 1.21.1 build; the six `shrine_hall.nbt` were regenerated.

## [0.179.0] - 2026-07-01

### Added
- **BWG villages — a variety pass across all six styles (BWGVILLAGEPLAN Phase 4).** Shared with the 1.21.1 build: two
  new house shapes (porch cottage + longhouse), a HIP roof option on some shops, and three new decoration plots
  (animal pen, market stall, and a signature-flora grove), all palette-driven into the `fillers` pool. Gametest
  `bwg_village_decor_variety` on this node too.

## [0.178.0] - 2026-07-01

### Added
- **BWG villages — the Hamlet and Village-Center tiers, all six styles (BWGVILLAGEPLAN Phase 3).** Shared with the
  1.21.1 build: Hamlet + Village-Center seeds over a BWG village biome grow that style's hub / dense cluster village in
  its BWG blocks, reusing the per-style piece sets (no new templates). Wired via `biomeswevegone_hamlet.json` +
  `biomeswevegone_village_center.json` + per-style `hamlet_start` pools. Gametests `bwg_hamlet_and_center_bands_wired`
  + `bwg_hamlet_and_center_assemble` on this node too. Inert without BWG.

## [0.177.0] - 2026-07-01

### Added
- **BWG villages — all six styles at the Trade Post tier (BWGVILLAGEPLAN Phase 2).** Shared with the 1.21.1 build:
  Forgotten / Pumpkin Patch / Red Rock / Salem / Swamp join the Skyris pilot, each a full per-style piece set in that
  biome's real BWG 2.6.0 blocks (the hermetic mod-id engine mixes vanilla + BWG per cell), wired via
  `biomeswevegone_trade_post.json` bands. `Style` gained `bookshelf` + `flora` slots. Gametests
  `bwg_all_village_bands_wired_on_trade_post` + `bwg_village_styles_assemble` run on this node too. Inert without BWG.

## [0.176.0] - 2026-07-01

### Added
- **BWG villages, pilot: the Skyris style (BWGVILLAGEPLAN).** Shared with the 1.21.1 build: a Trade Post grown over
  `biomeswevegone:skyris_vale` assembles a Skyris-styled village (Skyseed's own jigsaw village mechanics in BWG's
  Skyris block palette). New `BwgVillageTemplates` authors the piece set; `StructureWriter` gained a `modNames`
  overload that writes `biomeswevegone:` block ids via a vanilla-analog state so the `.nbt` are authored with no BWG
  on the classpath. Inert without BWG. Gametests `bwg_skyris_village_band_on_trade_post` +
  `bwg_skyris_village_assembles` run on this node too. The remaining five styles + the Hamlet/Village-Center tiers
  follow.

## [0.175.0] - 2026-07-01

### Added
- **A light BWG-flower sprinkle on the exotic-wood Forest islands.** Shared datapack with the 1.21.1 build: the
  Forest-family BWG bands (`biomeswevegone_forest.json` + `_large`/`huge_`) gain a few-% ground-cover sprinkle of
  each biome's own signature BWG flower (orange daisy / iris / guzmania / rose / anemones / kovan flower / japanese
  orchid / california poppy / fairy slipper / foxglove / white sage / black rose / delphinium / protea, etc.) for
  colour — trees stay the focus. The two vanilla placeholders became authentic BWG blooms (enchanted → fairy
  slipper + cyan rose; florus → pink daffodil + angelica). Every flower verified as a real BWG 2.6.0 block; inert
  without BWG (`Lookup.hasBlock`). Ground flora is per-column, so the 3 tier files share identical bands.

## [0.174.0] - 2026-07-01

### Added
- **Millable BWG flowers now grow on islands (backlog #9).** Shared datapack with the 1.21.1 build: two new
  `theme_override` families place create-otbwg-millable BWG flowers as island ground cover — **Meadow**
  (`biomeswevegone_meadow.json` + `_large`/`huge_`, 8 floral-grassland biomes: alliums/amaranths/roses/tulips/
  anemones/daffodils/sages/poppy) and **Lush** (`biomeswevegone_lush.json` + `_large`/`huge_`, 3 jungle biomes:
  begonia/bistort/guzmania/incan-lily/lazarus-bellflower/richea/delphinium/protea). Deliberate Q2 multi-seed overlap:
  `tropical_rainforest`/`fragment_jungle` are trees-first on Forest, flora-first here. Every flower verified as a real
  BWG 2.6.0 block AND a `create-otbwg-compat-1.0` milling input; inert without BWG. Ground flora is per-column, so the
  3 tier files per family share identical bands. Mirrored `biomeswevegone_compat_places_meadow_flowers` +
  `_places_lush_flowers` gametests into the 26.1.2 native suite.

## [0.173.0] - 2026-07-01

### Added
- **Every BWG plank obtainable — last 5 growable woods shipped (backlog #63).** Shared datapack with the 1.21.1 build:
  new Forest-family bands (`biomeswevegone_forest.json` + `_large`/`_huge`, inert without BWG) for **florus**
  (`forgotten_forest` → `florus_trees`), **holly** (`dacite_ridges` → `holly_trees`), **pine** (`black_forest` →
  `pine_tree1` + `pine_tree2`, no aggregate exists), **mahogany** (`tropical_rainforest` → `mahogany_trees`) and
  **rainbow_eucalyptus** (`fragment_jungle` → `rainbow_eucalyptus_trees`) — each on its dedicated feature. Ids verified
  against BWG 2.6.0. `#skyseed:exotic_woods` reveal tag extended. Mirrored the extended
  `biomeswevegone_compat_prepends_forest_bands` assertions into the 26.1.2 native suite.

### Notes
- **fir intentionally non-growable** (BWG 2.6.0 has `fir_planks` but no configured fir tree feature) — excluded from the
  bands + tag; a gametest guards that no band references a `fir_*` feature. 24/25 planks are island-obtainable.
- **Spirit-band failure (#66) diagnosed, no change needed** — a matched `pale_bog` band replaces variants (emits only
  `spirit_trees`, never oak/birch), so the reported oak/birch result means the seed wasn't over `pale_bog` (a
  re-test/reachability item). Biome + feature both exist; spirit uses the same NBT feature type as the working siblings.

## [0.172.0] - 2026-07-01

### Added
- **Mystical Agriculture ore on the Lush island.** Shared datapack with the 1.21.1 build: new `mysticalagriculture_lush.json`
  (+ `_large`/`_huge`, inert without MA) adds the **stone** `inferium_ore`/`prosperity_ore` to the Lush stone core — the
  accessible bootstrap source MYSTICALPLAN intended, pairing with the **deepslate** variants that already ship on Ancient.
  Off-dimension forms stay clean (overworld-only theme → neutral empty ores in End/Nether). Mirrored
  `mystical_agriculture_compat_targets_lush` gametest added to the 26.1.2 native suite.

## [0.171.0] - 2026-07-01

### Added
- **BWG wet-woods + fantasy-woods islands finalized (ids verified against BWG 2.6.0).** Shared datapack with the 1.21.1
  build: the wet-woods bands on the **Aquatic** family (water-first: cypress, willow, white-mangrove, palm) and the
  fantasy-woods bands on the **Forest** family (trees-first: enchanted, skyris, spirit + a cypress multi-seed demo) ship
  for real, every `biomeswevegone:` id confirmed against `Oh-The-Biomes-Weve-Gone-NeoForge-2.6.0.jar`. Inert without BWG.

### Fixed
- **Corrected guessed BWG ids** (drafted before a jar was available): willow → `bayou` biome / `bayou_trees` feature
  (no `willow_trees` exists); white-mangrove → `white_mangrove_marshes` (not `pale_bog`); spirit is growable via
  `pale_bog` (no `spirit_woods` biome). And the `#skyseed:exotic_woods` reveal tag: dropped the non-existent
  `#biomeswevegone:planks`, `white_sakura_planks` → `sakura_planks`, `enchanted_planks` → `blue_enchanted_planks` +
  `green_enchanted_planks`.

### Tests
- Mirrored into the 26.1.2 native suite: new `biomeswevegone_compat_prepends_aquatic_bands` plus the extended
  forest-bands test that locks in the corrected ids.

## [0.170.0] - 2026-06-30

### Added
- **First-party Oh The Biomes We've Gone compat (ships with Skyseed, inert without BWG).** A `theme_override` adapts the
  **Forest** island (+ large/huge) to **11 BWG wood biomes** (aspen, baobab, cika, jacaranda, maple, ebony, redwood,
  zelkova, witch-hazel, sakura, ironwood) so a Forest seed thrown over one grows that biome's BWG trees. Inert without
  BWG (unknown ids never match) — byte-identical generation.
- **Optional / random water features (`pond.chance` + `pond.river`)** — a pond can be carved only `chance` of the time
  and, when it is, be a 50/50 pick between the pool and a `river`. The Huge Forest uses it for 25% lake / 25% river /
  50% dry. Plain ponds (chance 1, no river) are unchanged and consume no extra RNG.
- **Rivers are walled in and never sheer** — the planned river-to-rim follow-up: a river's banks always soften, and where
  it meets the island edge it is walled into a contained channel with only ~1-in-4 coarse rim stretches left open as
  deliberate waterfalls. Every river (forest / aquatic / huge forest); pond carving unchanged.

### Changed
- **`theme_override` biome bands now take precedence over the base theme's bands (prepend, not append).** Shared with the
  1.21.1 build: a patch band whose selector matches no base band is prepended so it wins the first-match over a base
  theme's vanilla `#is_*` catch-alls (BWG's biomes are transitively under `#is_forest` via `#biomeswevegone:forest`).
- **Auto debug seeds now cover `theme_override` biome bands** (`ThemeScanner` scans `theme_override/` too) — so the BWG
  wood biomes get debug seeds attributed to their `target` theme.
- **Denser forests on the large/huge tiers** — forest-character biomes (vanilla `#is_forest`/dark/birch/taiga/jungle +
  the BWG wood biomes) get much higher tree `tries` on the large/huge Forest islands; open biomes (plains/savanna/beach/
  desert) keep their scattered counts, and the BWG bands now scale per tier.
- **Rounded banks on the deep lakes** — the deep (depth ≥ 4) water pools (Huge Forest lake, Large Aquatic ponds, Large
  Lush pond) get `pond.slope: true` instead of a sheer drop; shallow base ponds and lava lagoons keep their steep edge.

## [0.166.0] - 2026-06-29

### Added
- **Theme overrides** — the `skyseed:theme_override` datapack merge layer (shared with the 1.21.1 build; see
  [CHANGELOG_1.21.1.md](CHANGELOG_1.21.1.md) for the full description). Lets the modpack / other mods extend Skyseed
  islands by dropping a datapack patch (e.g. add `create:zinc_ore` to the rocky island). Pure codec/Java — no per-node
  `//?` needed; both nodes' gametests green.

## [0.165.0] - 2026-06-29

### Added
- **`skyseed:void` chunk generator** (shared with the 1.21.1 build — see [CHANGELOG_1.21.1.md](CHANGELOG_1.21.1.md)
  for the full description). Suppresses biome-feature decoration in the void overworld/Nether and natural structures
  in every dimension, so biome mods (BYG/BWG/Terralith…) can't leak features at the void floor (~y=-64) and the
  "Generate Structures" toggle is moot. Only node difference: 26.1.2's `createStructures` takes a 6th
  `ResourceKey<Level>` param, handled with a `//?` guard (`applyBiomeDecoration` is identical across nodes).

## [0.164.0] - 2026-06-28

### Changed
- **Pale Garden is now a biome override, not a dedicated seed.** Dropped the 26.1.2-only Pale Garden Skyseed and folded
  its Creaking (`pale_oak_creaking`) into the `pale_garden` biome override — now on the **forest, forest_large, AND
  huge_forest** seeds (tree counts scaled per size). Throw any forest-line seed over a pale_garden biome to grow the full
  eerie pale variant: creaking pale oak, pale moss + carpet, eyeblossom, hanging-moss underside. Removed the whole
  modern-only-seed apparatus for it (the `//?`-gated `SEED_THEMES` entry, the recipe, the craft/gathered/reveal
  advancements, the `#skyseeds` tag entry, the guide entry, lang/model/texture). 26.1.2 seed items 70 → 69 (now matching
  1.21.1); the generic modern-only-content pattern stays wired (unused) for future node-only content.

## [0.163.0] - 2026-06-28

### Fixed
- **Guide entries are gated by their reveal advancement again** — only relevant/unlocked seeds show, instead of every
  entry appearing from the start. 0.158.0 wrongly dropped the entry-level `modonomicon:advancement` condition while
  chasing the premature "found it!"; that turned out to be the page-level checklist (fixed separately in 0.161.0), so
  the entry gating was correct all along. Restored it.

## [0.162.0] - 2026-06-28

### Changed
- **Trimmed the superfluous found-it explanation from "The Rare Catch" intro** (the "A green [x] turns up under each
  once you've gathered the makings" line) — players notice the checkmarks without being told. Removed from the shared
  Patchouli source, so both guide backends drop it.

## [0.161.0] - 2026-06-28

### Fixed
- **The Modonomicon guide really stops showing "found it!" now.** 0.158.0 dropped the entry-level reveal *condition*,
  but the false "found it!" was the page-level checklist in "The Rare Catch": each `[x] … found it!` page is gated by a
  page-level `advancement` that Patchouli hides until earned — and Modonomicon doesn't honour page gates, so they all
  showed. `generateGuide` now drops those gated progress-checklist pages from the Modonomicon book. (The Patchouli book
  keeps them; page gating works there.)

## [0.160.0] - 2026-06-28

1.21.1-only fix (see [CHANGELOG_1.21.1.md](CHANGELOG_1.21.1.md)): the 0.157.0 guide-icon fix crashed the 1.21.1 client
at startup (`RegisterAdditional` rejected the `inventory` variant). **No 26.1.2 change** — its guide icon was never
affected (it uses the generated `items/guide.json` definition).

## [0.159.0] - 2026-06-28

### Fixed
- **The seed throw wind-up (raise-to-throw) animation plays again.** The port mapped 1.21.1's `UseAnim.SPEAR` to the
  literal `ItemUseAnimation.SPEAR`, but on 26.1.2 that enum split: the trident raise (what 1.21.1's SPEAR was) is now
  `ItemUseAnimation.TRIDENT`, while `SPEAR` is a new spear-weapon animation that shows no wind-up for a thrown item.
  The seed now returns `TRIDENT`. Visual only — throwing and landing already worked.

## [0.158.0] - 2026-06-28

### Fixed
- **The Modonomicon guide no longer shows "found it!" on entries nothing has been found for.** Patchouli's per-entry
  `advancement` (reveal-when-found) was translated to a `modonomicon:advancement` condition, which Modonomicon renders
  as an always-already-met "found it!" completion flag — worse than no gating. `generateGuide` no longer emits the
  condition, so Modonomicon entries are simply always visible. (The Patchouli book keeps reveal-on-found.)

## [0.157.0] - 2026-06-28

1.21.1-only fix (see [CHANGELOG_1.21.1.md](CHANGELOG_1.21.1.md)): the Modonomicon guide-book icon. **No 26.1.2
change** — the book already renders the Skyfarer's Almanac there via its generated `items/guide.json` definition (0.156.0).

## [0.156.0] - 2026-06-28

The first real `:26.1.2:runClient` session surfaced runtime issues the headless gametests can't (no client model load, no integrated-server→client handshake). All fixed.

### Fixed — 26.1.2 runClient
- **`runClient` no longer hangs on "Loading terrain".** `test_instance` is a network-synced registry, so the client handshake (`RegistrySynchronization.packRegistry`) serializes every gametest — and the code-registered tests' codec threw. Registered a real `skyseed:gametest` codec in `TEST_INSTANCE_TYPE` and backed `SkyseedTest.codec()` with it (encode is all the handshake needs; decode → no-op). New gametest `every_test_instance_serializes_for_client_sync` guards it. Verified: the client reaches "joined the game".
- **All item icons render.** On 1.21.5+ every item needs an `assets/<ns>/items/<id>.json` definition or it renders as the missing-texture checkerboard; Skyseed shipped none (1.21.1 uses the old `models/item/` system + a bake hook, which has no base model to copy here). A new `generateItemModelDefinitions` task emits one per item — the committed seed/relic/edge/guide models **and** the generated debug-seed models (237 total). Missing-item-model warnings: ~230 → 0.
- **The Modonomicon guide book shows the Skyfarer's Almanac icon** (its `items/guide.json` definition + the book's `model: skyseed:guide` field), instead of the default brown book.
- **Dropped the obsolete global-loot-modifier index** (`data/neoforge/loot_modifiers/global_loot_modifiers.json`): on 1.21.5+ NeoForge loads each `loot_modifiers/` file as a codec GLM, so the legacy `{replace,entries}` index logged `ERROR: No key type`. The per-relic GLMs load directly and still drop.

## [0.155.0] - 2026-06-28

The whole 26.1.2 port landed under this version (1.21.1 stays byte-for-byte identical — the shared data additions below
are inert on 1.21.1, so its build is functionally unchanged).

### Added — the 26.1.2 build
- **Production code compiles + builds on 26.1.2** (NeoForge `26.1.2.76`, Java 25), driven entirely from `compat`
  directives. ~18 months of MC + NeoForge churn resolved: `ResourceLocation`→`Identifier` (the crux, 171×, via
  String-id codecs + the facade), the entity NBT rewrite (`ValueInput`/`ValueOutput`), `SavedData`→Codec, the recipe
  API, the `LootModifier` codec, GameRules→registry, the spawn/respawn API, the client model/key APIs, mob-class
  reorg, `MobSpawnType`→`EntitySpawnReason`, `registryOrThrow`→`lookupOrThrow`, and the scattered 1-offs. The void
  noise-settings gained `preliminary_surface_level` (shared JSON; verified by `void_worldgen_setup_loads_and_is_void`).
- **A native 26.1.2 gametest harness — 134 tests** (was *GAMETESTPLAN*). A separate `gametest_26_1_2` source set on the
  new `GameTestInstance` framework (the old `@GameTest`/`@GameTestHolder` annotations were removed), registered via
  `RegisterGameTestsEvent`. Covers all four phases (generation invariants, world-apply, structure, book/icon incl.
  recipe-resolution, loot, and a 26.1.2-captured golden master that is 4/5 byte-identical to the 1.21.1 suite). The
  1.21.1 suite stays frozen as the regression witness.
- **Golden-source recipe generation** (was *RECIPEGENPLAN*). Recipes are authored once as "golden" (modern string-
  ingredient form) under `recipes/`; the `generateRecipes` Gradle task emits version-correct JSON per node (26.1.2
  verbatim, 1.21.1 downgraded to `{item}`/`{tag}`). A `recipes/_modern_only/` subtree is version-gated out of the
  1.21.1 build.
- **The guide is now an optional Modonomicon book** (was *MODONOMICONPLAN*), preferred over Patchouli on every version
  (Patchouli kept as a first-class fallback; graceful if both are installed). The Modonomicon book is generated by
  `generateGuide` from the golden Patchouli content; `$(br)`/`$(li)` emit Markdown hard breaks so single line breaks
  render. `SkyseedGuide.book()` walks Modonomicon → Patchouli → written book.
- **All production stubs wired to real APIs:** `ThemeScanner` walks `IModFile.getContents().visitContent` (the 152 auto
  debug seeds regenerate); the bonus chest reads `server.getWorldGenSettings().options()`; `FMLEnvironment.isProduction()`;
  the auto-debug-seed icon hook uses `ModelEvent.ModifyBakingResult.getBakingResult().itemStackModels()`.
- **CI / multi-version build (Stage 3 start):** `chiseledBuild` + `chiseledRunGameTestServer` fan a task across all
  version nodes; the `build.yml` GitHub Actions job runs those chiseled tasks to build + gametest each node on its JDK (1.21.1→21, 26.1.2→25).

### Added — worldgen content (the 1.21.4 / 1.21.5 delta; inert on 1.21.1)
- **Pale Garden** — a `pale_garden` biome override on the Forest line (pale oak, pale moss, eyeblossom, hanging moss),
  plus a **dedicated 26.1.2-only Pale Garden seed** (pale-oak with creaking hearts → a Creaking at night). The seed is
  the template for modern-only content: `//?`-gated `SEED_THEMES` entry, modern-only recipe, tag-based advancements,
  `required:false` `#skyseeds` tag entry, and a guide-gen filter.
- **1.21.5 vegetation** — leaf litter, bush, firefly bush, wildflowers, golden dandelion (forest, meadow); short/tall
  dry grass, cactus flower (desert, badlands); and **fallen logs** (forest/taiga/jungle — a jar-diff caught these).
- **New mobs** — nautilus + zombie nautilus (aquatic), parched + camel husk (desert), happy ghast (huge meadow, a sky-
  mount reward), copper golem (the big village). The cow/pig/chicken biome-temperature variant defaults automatically
  through the existing spawn path (`finalizeMobSpawn` → biome selection) — verified, no change.
- A vanilla **jar diff confirmed 0 new structures / 0 new structure sets / 1 new biome** (pale_garden) between 1.21.1
  and 26.1.2; all 109 new blocks are obtainable.

### Added — bootstrap (Stage 2a, historical)
- The `26.1.2` node (NeoForge `26.1.2.76`, Java 25) added to the Stonecutter matrix, with per-node MC / NeoForge / Java
  / Parchment / Patchouli selection from the version-keyed root `gradle.properties`.
