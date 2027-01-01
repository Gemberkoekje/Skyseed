# The quest book

**Status:** designed on 30 December 2026, and approved by Arie. All batches, 0 to 6, are built. What is in them is
here, quest by quest: [chapters 1 to 3](#batch-3-the-design), [chapters 4 and 5](#batch-4-the-design),
[chapters 6 and 7](#batch-5-the-design), and ["Stuck?" and the workshops](#batch-6-the-design). The page on CurseForge says "You won't
need the wiki open". This is the plan to make that true. The items that were open before this design are at the bottom.

To understand this, start by looking at the three pictures: [the book](../images/quests/book.png),
[one quest, now and new](../images/quests/quest.png) and [where do I find it](../images/quests/where.png).

## Why a player still needs a wiki

All 115 quests were compared with the real recipes of the mods in the pack (version with Skyseed 0.232.0). This is what we found. The
quests in the table are repaired, see "Batch 0" below.

**Quests that leave out what you need, or have it wrong**

| Quest | What goes wrong |
| --- | --- |
| Brass (B205) | Needs a Blaze Burner with a blaze in it, so a Nether Fortress. No quest in the whole book mentions the Blaze Burner. The text calls it "the zinc gate". |
| Double Your Ore (B204) | Crushing wheels are made in mechanical crafters, and those need brass. The Brass quest only opens after this one. |
| First Watts (BA01), Power Up (B206) | Need brass too. First Watts opens right after the water wheel, and the whole Power chapter hangs on it. |
| Take Flight (B216) | The jetpack needs an elytra from an End City, a copper backtank and precision mechanisms. The text names none of them, and says it flies on electricity. It flies on compressed air. |
| Inscriber Presses (B407) | The text says you press them from sky stone. They really drop from the core of the meteorite. |
| Crude Blast Furnace (B907) | Needs nether bricks and magma blocks. Not mentioned. |
| Catch the Wind (B904) | Needs treated wood, so creosote from the Coke Oven. That is on another branch, and not mentioned. |
| Set Your Home (B501) | Open from the start, but needs an ender pearl, amethyst, an emerald and obsidian. Not mentioned. |
| Wireless Watts (B212), Across the Void (BA04) | Need flux dust and an Eye of Ender. Not mentioned. They are also the same quest twice. |
| Local Wiring (BA03), Upgrade Your Pack (B402) | Need slime, and Local Wiring a rolling mill. Not mentioned. |
| Buffer It (BA02) | Asks for a Capacitor and calls it a battery. It is only a part, and stores nothing. The battery is the Accumulator, and that needs brass. |
| Double Your Ore (B204), again | Advises a Millstone, but that does nothing with ore. Crushing raw iron doesn't double it either: only the ore block does. |
| Coke Oven (B906) | Sixteen loose coal give one coke. Two blocks of coal give nine. Not mentioned. |
| Wire It Up (B905), The Engineer's Hammer (B902) | Say that you connect wires with the hammer. You click with the wire coil. |
| Fluix (B409) | Asks for plain certus as well. It is charged certus, redstone and nether quartz. |
| The Meteorite Seed (B405) | Needs a precision mechanism. Not mentioned. |
| Bigger Motors (B211) | Needs about 270 tuff per motor, and lava quartz from a spout. Not mentioned. |
| All Aboard (B213) | Asks for a whistle. You can finish it without ever having a train. |
| First Flight, Build an Engine, Take to the Skies, The Airship (B916 to B919) | Have no text at all. |

**What is missing everywhere**

- **Where to find things.** No quest mentions lapis, slime, string, leather, gunpowder, amethyst or clay. Redstone is named once, but not
  where it grows. Worse: Just Enough Resources adds a page to JEI with the ore heights of an ordinary Minecraft world. Those are wrong
  on our islands. It does this in both modpacks. (Found in the mod's code, not yet looked at in the game.)
- **What to do when it doesn't work.** No quest says a word about it.
- **The book itself.** It has no key, the player doesn't get it, and nothing at the start mentions it. The only way in is a small
  button in the inventory.
- **A road.** Ten chapters lie next to each other. Twenty quests wait for one in another chapter, but the big step isn't among them:
  Brass, First Watts and Take Flight open without the Nether, and without a word about it.
- **Useful rewards.** 58 of the 115 quests give a bottle of experience.

## The design

The book answers the four questions you would open a wiki for.

### 1. What now? One road

Seven chapters in the order that really works. Each has one goal, and that goal opens the next chapter. The next step is always on
the screen. About sixty quests; the numbers are quests we already have.

| Chapter | Goal | Quests |
| --- | --- | --- |
| 1 Land | A Rocky island | Welcome (B001), the Almanac (B002), first seed (B101), grow your world (B102, B103), *new:* aim your throw: height, biome and the J key, tools (B003), Rocky (B104), backpack (B401) |
| 2 First machines | A machine that runs on power | Andesite (B201, B202), water wheel (B203), press (B207), *new:* basin and mixer, goggles (B215), Coke Oven (B902, B906), *new:* treated wood, windmill (B904), first power with a dynamo (BA01), wires (B905), Ancient and large islands (B105, B106) |
| 3 Into the Nether | A burning Blaze Burner | Portal (B109), quartz (B110), *new:* magma and nether bricks, blast furnace (B907), steel (B908), *new:* Nether Forest, Nether Fortress (B111), *new:* catch a blaze, Bastion (split off from B111, optional) |
| 4 Brass | Power on every island | Brass (B205), *new:* electron tubes, *new:* mechanical crafters, crushing wheels (B204), alternator and motor (B206), battery (BA02), Flux network (B212, BA04 goes into it), helpers (B209), *new:* precision mechanism, a real train (B213) |
| 5 One network | The network makes things for you | Certus (B404), charger (B408), meteorite (B405, B406), presses (B407), *new:* inscriber, processors (B410), fluix (B409), controller (B411), drive (B412), terminal (B413), power (B414, BA07 goes into it), *new:* autocrafting |
| 6 The End | The dragon | Ruins and shards (B108), *new:* four quests for the relics, the rare catch as a hint (B115), portal (B112), *new:* the dragon, the way to the outer islands (B113), *new:* End City and elytra, jetpack (B216), Dragon Trophy seed (B114) |
| 7 No limits | Any three of the list | Huge islands (B116), *new:* the Wither and a beacon, Excavator (B910), Insanium (B609), MEGA cells (B417) |

- Everything else moves to a **workshop** per subject: Create, Immersive Engineering, Applied Energistics, Mystical Agriculture,
  kitchen, magic, tools and travel, building and decoration. All optional. A workshop says from which chapter on you can do it.
- First power is Immersive Engineering's windmill with a dynamo. That can be built with only the Overworld. The alternator can't.
- Quests keep their number when they move, so nobody loses progress in an existing world.

### 2. How? Steps that tick themselves

Every quest has the same form, see [the picture](../images/quests/quest.png):

- **Steps:** two to five small ones that tick themselves: have it, make it, go there, look at the machine you placed.
- **What for:** one or two sentences.
- **Where:** where the ingredients come from, for everything that isn't obvious.
- **Not working?** For every machine, the one or two mistakes people really make.
- **Links** to the Ponder film or the mod's own guide, and to the next quest.

Rewards help with the next step: for example the copper and zinc for your first brass. Things you had to tick yourself get a real check
where possible. For "I grew an island" that needs a small advancement in Skyseed itself.

### 3. Where do I find it? A page in JEI

Point at any item and press R, and you see which islands it grows on, how often, and how high to throw. Point at a seed and press U,
and you see what grows on it. [The picture](../images/quests/where.png) shows redstone with the real numbers.

- It is part of Skyseed, not of the modpack. So the vanilla pack and everybody who only uses the mod get it too.
- It reads the island files themselves, with the additions for other mods, so it can't go out of date.
- The game's client doesn't have those files when it plays on a server, and no loot tables either. So the server works it out, and
  sends the answer.
- The wrong ore heights go. Just Enough Resources can hide tabs in its settings (`hiddenTabs`).
- What mobs drop is already in JEI, from the same mod. Which island a mob lives on belongs on our page.

### 4. Why doesn't it work? A chapter "Stuck?"

Some 25 questions, in the words players use. "My mixer turns but nothing happens." "I have no slime." "My island didn't grow." "My
machines have power but do nothing." Each has a short answer and a link to the quest. The answers on "Where do I find…?" open the JEI
page directly.

### The book is in your hand

- You start with the Almanac and the quest book, and the first message says which key opens it.
- The quest book gets a key that is still free: I.
- The Almanac tells about islands, the quest book about what to do. Each has a page that points to the other.

### A check that keeps it true

`modpack-tools/questcheck.py` already proves that every quest can be finished. It didn't look at the order: it was content with brass
before the blaze, and took every vanilla item for granted. Since batch 1 there are four more rules, in `questneeds.py`:

1. If something needs the Nether, a blaze, the End or a certain machine, the quest for that comes earlier.
2. Everything a quest item needs that isn't obvious is named in the quest, or in one before it.
3. No quest without text, and no two quests that ask for the same thing.
4. Every machine has a "Not working?".

It runs with every update of the pack, and GitHub refuses a pack whose quests weren't checked. A mod that changes a recipe no longer
makes a quest wrong without anybody noticing.

## Batches

| | What | Why in this order |
| --- | --- | --- |
| 0 ✔ | Repair the quests in the table above, in the book we have. Hide the wrong ore heights. Give the book a key. | Small, and players of today have the most trouble with it |
| 1 ✔ | The check | So that the rest can't go wrong again |
| 2 ✔ | "Where do I find it?" in JEI | Answers the most questions, in both modpacks |
| 3 ✔ | Chapters 1 to 3 | Every player sees these |
| 4 ✔ | Chapters 4 and 5 | |
| 5 ✔ | Chapters 6 and 7 | |
| 6 | "Stuck?" and the workshops | Designed, see [below](#batch-6-the-design) |

### Batch 0: what changed ([#126](https://github.com/Gemberkoekje/Skyseed/pull/126))

- **Two new quests:** "Catch a Blaze" (B219) before Brass, and "Mechanical Crafters" (B21A) after it. The big machines come after that.
- **Another order** for 19 quests, so that what you need comes earlier. Quests keep their number, so nobody loses progress.
- **Another task** for three: a dynamo (BA01), an Accumulator (BA02), and a train that runs instead of a whistle (B213).
- **New texts** for about forty quests: what you need, where it comes from, and sometimes "Not working?".
- The key I, and no ore heights in JEI any more, in both modpacks.
- Measured with a script that compares every quest with the recipes: 20 quests asked for something the book had never mentioned, now
  none that matters. That script is the start of batch 1.
- **Not tried in the game:** whether I opens the book, whether the tab with ore heights is gone, and how the longer texts look.
- **Still double, harmless:** Powering the ME (B414) with One Grid, Every Machine (BA07), and Burn for Power (B915) with Heavy
  Generation (BA06). They become one quest in batches 4 and 6.
- Numbers B208 and B210 belonged to quests that were removed. Never use them again.

To understand this, start by reading `chapters/create.snbt` and `lang/en_us.snbt` in `overrides/config/ftbquests/quests/`.

### Batch 1: what changed ([#127](https://github.com/Gemberkoekje/Skyseed/pull/127))

- **For every quest the check works out what you can't do without**, whichever way you make things: from the jetpack down to the
  blaze rod. Then it looks whether the book says so in time. It takes a few seconds.
- **On the old book it finds what we found by hand:** 45 gaps, from the blaze for brass to the coke oven for the windmill. What it
  can't find is a text that is wrong about amounts, or about how you use something.
- **In the repaired book it still found fourteen**, now repaired. Some we had missed completely: the Distillation Tower doesn't make
  clean diesel, the Excavator needs nickel and silver, and the jetpack needs Deployers.
- **`quest-needs.txt`** lists per quest what you need. After a mod update `sync` says for which quests that has changed.
- **What still has to be written is on a list**, `questsLater` in `pack.json`: 27 quests about a machine without a "Not working?", and
  the two pairs that ask for the same thing. Each line names the batch that solves it. The check says when a line can go. Since batch 6
  the list is empty.
- A new kind of machine, or a machine that makes nothing, has to be added by hand. `modpack-tools/README.md` says where.

To understand this, start by reading "What gets checked" in `modpack-tools/README.md`, then `questneeds.py` and its tests in
`test_questneeds.py`.

### Batch 2: what changed ([#131](https://github.com/Gemberkoekje/Skyseed/pull/131))

- **Two pages in JEI**, on 1.21.1 and on 26.1.2: "Grows on an Island" (R on an item) and "What Grows from It" (U on a seed).
  [This is what they look like](../images/quests/where_in_jei.png), drawn with the real numbers and the game's own font. JEI's window is
  narrower than our first picture, so everything about a seed stands under each other. The biomes got a line of their own: a third
  of the rows needs one.
- **The numbers come from the same steps that grow the island.** A test grows dozens of islands of nearly every seed and counts.
  The first time it found six things we had forgotten, such as the clay at the bottom of a pond. Later it found that the caves in
  huge islands take away half of the ore. Larger islands get more veins than their file says, and that is counted too.
- **It says what you get, not only what grows:** raw iron as well as iron ore, berries of a ripe bush, a shulker's shell. A row is
  about the chance per island that you get at least one.
- **The island that gives the most comes first**, counted over all islands of that kind. A witch always drops 4 to 8 redstone, but
  four Rocky islands out of five have a few veins of it, and that is worth much more. The tooltip says about how many you get.
- **Few rows.** Heights and biomes with about the same chance are one row, and so are the sizes of a seed. The tooltip has the rest.
- **Players hear about it in two places:** an entry of its own in the guide, "Where Do I Find It?", only there with JEI, and a line in
  the quest that explains JEI. Our page is one tab among those with recipes, so both say which tab to click.
- The server works it out when the first player with JEI joins (less than a second) and keeps it until `/reload`.
- Not on the pages: what is in chests, the small finds, the rare buildings and the meteors that come by themselves. An Explore or
  Wild Skyseed shows which seed's island it grows in which biome.
- `modpack-tools` says when the pack gets another JEI than the mod is built with. JEI asks for a newer NeoForge than we build with, so
  `-PwithJei` brings both along for a test run or for `runClient`.

To understand this, start by reading `worldgen/IslandContents.java`, then `where/WhereFinder.java` and the tests in
`gametest_common/WhereRules.java`.

### Batch 3: the design

**Status:** approved and built on 31 December 2026 ([#143](https://github.com/Gemberkoekje/Skyseed/pull/143)).
Start with the pictures: [Land](../images/quests/chapter_1.png),
[First machines](../images/quests/chapter_2.png), [Into the Nether](../images/quests/chapter_3.png) and
[two of the new quests](../images/quests/new_quests.png). Those are drawings from the design.
[This is chapter 2 in the game](../images/quests/chapter_2_in_game.png); the question marks are mods that weren't there while testing.

34 quests in three chapters: 27 we have, in a better order and with real steps, and 7 new ones. The whole book goes from 117 to 124.
The chapter Introduction disappears, because all its quests move to chapter 1. The other old chapters stay until batches 4 to 6, with
what is left in them.

The order was tried with our own check, on a draft outside the pack: all 124 quests can be finished, and everything you need comes in
time. The tables below are the short version of the texts; the real ones are in `lang/en_us.snbt`.

#### Chapter 1: Land

| Quest | Steps | What it has to say | Reward |
| --- | --- | --- | --- |
| Welcome to the Void (B001) | Arrive, which ticks by itself. All of The Climb waits for it, so with a box to tick nobody saw that their first island counted | The key I opens this book | 8 bread |
| Your First Seed (B101) | Make a Wild or a Forest Skyseed | Planks or logs, and dirt, all from the start island | 16 bone meal |
| Grow Your World (B102) | See your first island grow | How to throw. Cobblestone comes from the stone inside an island | 6 string, 10 sand |
| **Aim Your Throw (B117, new)** | Make a Small Ladder Skyseed; grow it | Height and biome decide what is inside. How far you throw, and the key J. Every Ladder island takes you 20 blocks lower | 8 cobblestone |
| **Goal:** Grow a Rocky Island (B104) | Make the seed; grow it; mine copper; mine zinc | Grow it between height 9 and 69, and not over snow, or there may be no copper | 32 andesite, 2 Ladder seeds |
| Sand and Water (B103, was A Bigger World) | Grow a Desert; grow an Aquatic island | Clay, sand and kelp. The Coke Oven and Large islands need them | 4 leather |
| Pack It Up (B401), optional | Make a backpack | String and leather | 4 iron |
| Your Almanac (B002), Tools of the Trade (B003), optional | Tick them | As now | 16 and 32 torches |

- **Why the ladder comes first.** The start island is at height 100. Above 70 only 40% of the Rocky islands have copper, and none has gold,
  lapis or redstone. Between 9 and 69 copper is certain. No quest says this today.
- **Why 10 sand.** Sand only comes from an island in a desert or on a beach. Who has neither nearby is stuck. Ten is
  exactly one Desert Skyseed.
- **Why 6 string.** We found no string on the first islands. This is enough for a backpack, a hammer and goggles.
- **Why 32 andesite.** Four Rocky islands out of five have none. The machines of chapter 2 need about 28.

#### Chapter 2: First machines

| Quest | Steps | What it has to say | Reward |
| --- | --- | --- | --- |
| Andesite Alloy (B201) | Make it | W on an item shows a film of how it works | 4 alloy |
| Andesite Casing (B202) | Make it | Right-click a stripped log with alloy | 2 casings |
| Get It Spinning (B203) | Make a water wheel; let water turn it | *Not working?* The water has to flow past it, not stand still | 4 cogwheels, 2 large ones |
| Press It (B207) | Make a press; press a sheet | *Not working?* One empty block between press and depot | 8 iron sheets |
| **Mix It (B21B, new)** | Make a basin; make a mixer; let a large cogwheel drive a small one; mix something | With the mixer, alloy takes half the andesite. *Not working?* One water wheel is too slow: go from large to small twice | 4 gold |
| Goggles & Gadgets (B215), optional | Make goggles | They show speed and stress | A wrench |
| Into the Deep (B105) | Mine cobbled deepslate; mine redstone; make an Ancient Skyseed; grow it | How to get to height 8: a few Ladder islands, each from the landing of the last | 3 diamonds |
| Large Islands (B106), optional | Make a Large Wild Skyseed | Kelp from an Aquatic island | 16 bone meal |
| The Engineer's Hammer (B902) | Make it | Forms machines, makes plates | 24 clay balls |
| Coke Oven (B906) | 27 coke bricks; form it; fill a bucket with creosote | Blocks of coal, not loose coal. *Not working?* Right-click the middle with the hammer; a full oven stops | 2 blocks of coal |
| **Treated Wood (B921, new)** | 40 treated wood | Five buckets of creosote, eight planks around each. That is enough for one windmill | 4 iron |
| Catch the Wind (B904) | Make a windmill | *Not working?* It needs a clear 9 by 9 and open air in front | 8 copper |
| First Watts (BA01) | Make a dynamo; place it; put the windmill on it | First the dynamo, then the windmill | 4 wire coils |
| Wire It Up (B905) | 2 connectors; connect them | *Not working?* Click with the coil, not with the hammer. Nothing may be in the way of the wire | 4 redstone |
| **Goal: No More Coal (B922, new)** | Make an External Heater; look at it while it works | *Not working?* It charges for 15 seconds first, and takes power on one side only | 4 obsidian, flint and steel |

- **Why this ending.** "A machine that runs on power" has to be possible before brass. The External Heater is: copper, iron and one
  redstone. It replaces the coal in a furnace, so you notice it. A lamp on power needs a workbench and a blueprint first.
- **One windmill is enough,** by the numbers in the mod: 11 a tick without sails, and the heater asks 8.

#### Chapter 3: Into the Nether

| Quest | Steps | What it has to say | Reward |
| --- | --- | --- | --- |
| Through the Portal (B109) | Fill a bucket with lava; enter the Nether | An Aquatic island at height -1 or lower always has a lava lake. Rocky seldom has one | 2 Rocky Skyseeds |
| Nether Bound (B110) | Mine quartz; make a Nether Rocky Skyseed; grow it | First throw an ordinary Rocky Skyseed there | 16 bone meal |
| **Magma and Nether Bricks (B11A, new)** | 9 magma blocks; 36 nether bricks | Magma lies on most Nether Rocky islands; bricks are smelted netherrack. That is enough for one Blast Furnace | 18 bricks |
| Crude Blast Furnace (B907) | 27 blast bricks; form it | *Not working?* It burns coke or charcoal, not coal | 8 coke |
| Forged in Steel (B908) | Make steel | As now | 4 steel |
| Crush It (B909) | Form the Crusher; crush some iron | 24 steel and about 110 iron. Ore blocks give double, raw ore a third more. *Not working?* Power goes in at the plug on top; with one windmill an ore takes about half a minute | 40 treated wood, for a second windmill |
| **A Red Cap (B11B, new)** | Get a crimson fungus; get a nether wart block | Throw an ordinary Forest Skyseed in the Nether, and use bone meal on the fungus there | 16 nether bricks |
| Nether Fortress (B111, was Fortress & Bastion) | Make the seed; grow it | Where the blaze spawner is | 4 iron sheets |
| **Goal:** Catch a Blaze (B219) | Make an empty burner; catch a blaze; look at it while it burns | As now | 8 copper, 8 zinc |
| **Bastion (B11C, new)**, optional | Make the seed; grow it | Blackstone from a Nether Rocky island, crying obsidian from a Ruined Portal | 8 gold |

#### What was wrong in the plan above

- **No Nether Forest seed before the Fortress.** That seed needs warped stems and shroomlight, so it is harder than the Fortress itself. An
  ordinary Forest Skyseed thrown in the Nether gives the same fungus.
- **"I grew an island" is nearly there already.** Since the pictures in the guide, Skyseed remembers for every player which islands they
  have seen grow, and the steps can use that. Only "your first island, whichever it is" is missing: a few lines in the mod.
  Released versions up to 0.233.0 don't remember it, so this batch can only come out together with the next Skyseed.
- **The Engineer's Hammer no longer waits for aluminium.** Nothing in chapters 1 to 3 needs it.
- **The crusher comes earlier,** as `TODO.md` asks. That is the Crusher of Immersive Engineering: it needs steel but no brass, so it can
  stand right after steel. The goal of the chapter doesn't wait for it. Create's crushing wheels need brass, and stay in chapter 4.

#### What else goes with it

The list `questsLater` in `pack.json` loses its six lines of batch 3 and the one of Crush It. One of the six is about The Cooking Pot
(B802). It stays in its own chapter, and only gets its "Not working?".

#### What players in an existing world notice

A quest you finished stays finished, also when it gets new steps. New quests in between are open, and steps about islands tick by
themselves for seeds thrown before.

#### Links in a quest

A line of text that starts with `[` and ends with `]` is JSON, and there words can be links. Every kind was clicked in the game:

| What it opens | `action` | `value` |
| --- | --- | --- |
| The islands where something grows | `open_url` | `recipe:id=<item>&type=item&recipe_type=skyseed:grows_on_an_island` |
| A recipe | `open_url` | `recipe:id=<item>&type=item` |
| Another quest | `change_page` | the number of the quest |
| A film of a machine of Create | `run_command` | `/ponder <item>` |
| A page of the Almanac | `open_url` | `docs:patchouli,skyseed:guide,skyseed:<page>` |
| A page in the guide of Applied Energistics | `open_url` | `docs:guideme,ae2:guide,ae2:<folder>/<page>.md` |

JEI and the Almanac only open with **FTB XMod Compat** in the pack (156 KB, from the makers of FTB Quests). The quest check says when a
link goes nowhere, because the game itself says nothing.

#### Decided

1. FTB XMod Compat comes into the pack.
2. The External Heater is the end of chapter 2.

#### Tried in the game

With NeoForge, FTB Quests, JEI, Create, Immersive Engineering and Patchouli in the versions of the pack, in a new world:

- A thrown Wild Skyseed ticks "See your first island grow".
- Looking at the working heater ends chapter 2, and looking at a burner that you just fed with coal ends chapter 3. An empty burner doesn't.
- One windmill without sails keeps the heater going, and the furnace is even about 12% faster than on coal. The heater puts all power
  it can spare into speed.
- A quest you finished before a new one came in front of it stays done, and the quests after it are open. It is drawn grey until the
  new one is done too. "Aim Your Throw" before the Rocky island is one of those.

Not tried: the whole pack together, a world that comes from an older version, the Crusher on one windmill, and playing it from start to end.

#### Later

The next step on the screen from the first minute. FTB Quests can do it when a player pins the book (the pin at the top right). A small
script could switch that on for everybody, but then you have to see in the game whether it is in the way.

### Batch 4: the design

**Status:** approved and built on 31 December 2026. Start with the pictures: [Brass](../images/quests/chapter_4.png),
[One network](../images/quests/chapter_5.png) and [two of the quests](../images/quests/new_quests_2.png). Those are drawings from the design.

29 quests in two chapters: 21 we have and 8 new ones. One disappears, One Grid, Every Machine (BA07), because it asks for the same thing as
Power the Network. The whole book goes from 124 to 131. Create keeps 5 quests, Power 3 and Storage 5, until batch 6.

Our own check says that all 131 quests can be finished, and that everything you need comes in time. The tables below are the short version of
the texts; the real ones are in `lang/en_us.snbt`.

#### Chapter 4: Brass

| Quest | Steps | What it has to say | Reward |
| --- | --- | --- | --- |
| Brass (B205) | Make it; make a Brass Casing | As now | 16 redstone, for two tubes |
| **Electron Tubes (B21C, new)** | Make rose quartz; polish it; make a tube | Hold the quartz in one hand and the sand paper in the other. Split off from the next quest | 2 tubes |
| Mechanical Crafters (B21A) | Make 13; give them rotation | 13 is enough for an Alternator, 21 for Crushing Wheels. *Not working?* One water wheel turns 16 of them, not 21 | 4 tubes |
| Power Up (B206) | Make a Rolling Mill; make 4 copper spools; make an Alternator | It turns rotation into power. Put it right against the Flux Plug later, without a wire. *Not working?* It is too heavy for one water wheel | 16 wool, for the sails |
| **Thirty-Two Sails (B21D, new)** | Make a Windmill Bearing; make 32 sails; let the wind turn it | Four times the power of the first windmill. *Not working?* Where to click the bearing. Too many cogwheel steps, and everything stops | 1 ender pearl |
| Wireless Watts (B212) | Press flux dust; make 2 Eyes of Ender, a Flux Core and a Flux Plug | Where Endermen are. *Not working?* Switch on *Chunk Loading* in the plug, or the power stops when you are far away | 1 Eye of Ender |
| **Goal:** Across the Void (BA04) | Make a Flux Point; put it on another island and look at it | *Not working?* Same network, and it has to touch the machine | A Large Rocky Skyseed |
| Hands-Free (B209) | Make a Brass Hand; make a Deployer; give it rotation | *Not working?* It works on the block two in front of it | 4 golden sheets |
| **Precision Mechanism (B21E, new)** | Make a golden sheet; make the mechanism | One Deployer above a depot is enough, if you hand it the parts one by one. One in five fails | 8 blackstone, for two Meteorite Skyseeds |
| Double Your Ore (B204), optional | Make 2 Crushing Wheels; let them turn; crush obsidian | The Crusher from chapter 3 already doubles ore. These wheels are for obsidian dust. *Not working?* They have to turn inwards | 8 iron |
| All Aboard (B213), optional | Make track, a Train Casing, a station and the controls; put a train together | As now | 2 Train Schedules |
| Buffer It (BA02), optional | Make an Accumulator | Power goes in at the sides and comes out at the top and the bottom | 2 capacitors |
| **Rotation Anywhere (B21F, new)**, optional | Make an Electric Motor | With a Flux Point it turns machines where there is no wind or water. 16 turns cost 30 power a tick, and are as strong as four water wheels. *Not working?* It starts at 32, and that is too much | 4 connectors |

#### Chapter 5: One network

| Quest | Steps | What it has to say | Reward |
| --- | --- | --- | --- |
| Certus Quartz (B404) | Mine a block of it; make crystals | Nearly half of the Rocky and Ancient islands have some, at every height. One block is four crystals | 4 crystals |
| Spark the Crystal (B408) | Make a Charger; charge a crystal | *Not working?* Power goes in at the top or the bottom | 4 nether quartz |
| Fluix (B409) | Make 6 | That is enough for the next quest | 3 quartz fiber, for cables |
| Grow Your Own Certus (B415) | Make Budding Certus; make a Growth Accelerator; look at it while it has power | From here on you never have to look for certus again. One charged crystal gives about six | 4 steel, for two Meteorite Skyseeds |
| The Meteorite Seed (B405) | Make it; grow it | As now | 1 ender pearl |
| A Fallen Star (B406) | Mine sky stone; smelt 4 | The controller takes four. One small meteorite has 32 | 1 blaze powder |
| Inscriber Presses (B407) | Find all four | They are in the middle. A small meteorite gives one, and chance decides which. You need one of each, because an Inscriber copies them | 1 block of iron, for a copy |
| **I'm stuck, give me a hint (B41C, new)**, optional | Tick the box | Only then the text appears: **don't grow small ones until you have all four.** Make a second seed Large and then Huge. That one has all four | Nothing |
| **The Inscriber (B419, new)** | Make it; make 3 silicon; print it | *Not working?* No power: a Crank does it too, in seven turns | 4 gold |
| Processors (B410) | Make one of each kind | As now | 2 diamonds |
| The ME Controller (B411) | Make it | What a channel is, in two sentences | 8 cables |
| Power the Network (B414) | Make an Energy Acceptor; see the controller light up | *Not working?* It stays dark when there is too little power: the network asks 13 to 18 a tick, your first windmill gives 11 | 4 quartz glass |
| Never Sort a Chest Again (B412) | Make a drive | *Not working?* It needs a cell in it, and a cable to the controller | A 1k cell |
| ME Terminal (B413) | Make a terminal; make a Crafting Terminal | As now | 8 glowstone, for patterns |
| **Teach It a Recipe (B41A, new)** | Make a Pattern Encoding Terminal; make 2 blank patterns; write a recipe on one | Lay out a recipe as in a crafting table, and press the arrow | 4 blank patterns |
| **Goal: Make It For Me (B41B, new)** | Make a Pattern Provider, a Molecular Assembler and a 1k Crafting Storage; look at the last two while they have power | *Not working?* Assembler against provider, pattern in the provider, everything on the cable | A 4k cell |

#### What was wrong in the plan above

- **Certus comes first, not last.** Everything in chapter 5 together takes about 90 crystals. A Rocky island has 8 on average, so that is
  eleven islands. With a Growth Accelerator you need about 17, and after that one charged crystal gives about six new ones in half
  a minute. It doesn't need anything from the meteorite.
- **Two meteorite seeds are enough.** A small one gives one press, and chance decides which. To get all four that way takes eight islands on
  average, each with a precision mechanism. But the sky stone of the first one makes the second seed Large and then Huge. That is a hint for
  who asks for it: the other quests don't give it away.
- **"Every water wheel gives power" isn't true.** An Alternator asks 64 stress for every turn. One water wheel has 256, so it gets to
  four turns and gives 5 a tick. That is why there is a quest about a real windmill.
- **The two Flux quests stay two.** The plan had them as one, but the plug alone already takes five kinds of parts.
- **Crushing Wheels become optional.** Since batch 3 the Crusher comes before them, and only the train still needs them.

#### How much power everything takes

| Gives | FE a tick |
| --- | --- |
| First windmill with a dynamo, without sails / with eight | 11 / 33 |
| Alternator on one water wheel | 5 |
| Alternator on a windmill with 32 / 64 / 128 sails | 45 / 90 / 180 |

| Takes | FE a tick |
| --- | --- |
| ME network with a drive and terminals | 13 |
| The same, with crafting | 18 |
| One Growth Accelerator | 16 |

So 32 sails are enough for the whole of chapter 5.

#### What else goes with it

- `questsLater` in `pack.json` has no lines of batch 4 any more: eleven about "Not working?" and the pair that asked for the same thing.
- Three quests that stay behind wait for another one: Bigger Motors (B211) for Rotation Anywhere, Local Wiring (BA03) for Power Up, and Take
  Flight (B216) also for Precision Mechanism.
- The check knows three things more: that you write a pattern at the terminal, whether a page in the guide of Applied Energistics exists, and
  that JEI shows nothing for its own machines. That guide is in the game, with a page for every machine.
- A quest can keep its text hidden until it is done: `hide_text_until_complete: true`. That is how the hint works.
- It needs the same Skyseed as batch 3, and no other mods.

#### Tried in the game

With the mods from batch 3 plus Create Crafts & Additions, Applied Energistics and Flux Networks, in the versions and with the settings
of the pack:

- **32 sails** with three steps from a large to a small cogwheel turn the Alternator 32 times: exactly 45 a tick, and 2048 of the 2048
  stress. It still turns after you leave the world and come back.
- **You can click the bearing in the wrong place.** The little square in the middle of its side changes the direction, and nothing seems to
  happen. Beside that square, the sails start. The quest says so.
- **Thirteen crafters** on one water wheel use 208 of 256 stress and make a real Alternator, slowly. With 21, everything stands still.
- **The Flux Plug** takes the power right from the Alternator, without a wire. With the player in the Nether, nothing arrives while Chunk
  Loading is off, and all 45 when it is on.
- **An Accumulator** gives power to a plug on top of it, and nothing to a plug at its side.
- **An Electric Motor** starts at 32 turns. That takes 60 a tick, more than the windmill gives, so it stops again and again. At 16 it takes 30.
- **One Deployer** above a depot, with the parts given by hand, makes a precision mechanism.
- **One charged crystal** gave 7.8, 5.9 and 4.4 new ones on average, in three runs of 40 to 80 blocks: about six, and three dust. Half of
  the blocks were done after half a minute.
- **The network** takes 13 a tick, and 18 when it can craft. On 11 it stays dark; it doesn't go on and off.
- **One 1k Crafting Storage** is a whole computer. An order for planks came out.
- **A pattern** costs only the blank one. The items you lay out stay in your hand.
- **The five steps "look at it"** tick. Without power, the controller and the accelerator don't.
- **The hint** stays hidden until you tick the box, and then it is there at once.
- **All 38 links to JEI and the guide, and all nine films,** open what they should.

Not tried: the whole pack together, a world that comes from an older version, the train, and playing it from start to end.

### Batch 5: the design

**Status:** approved and built on 31 December 2026. Start with the pictures: [The End](../images/quests/chapter_6.png),
[No limits](../images/quests/chapter_7.png) and [two of the quests](../images/quests/new_quests_3.png). Those are drawings from the design.

18 quests in two chapters: 10 we have and 8 new ones. Nothing disappears, so the whole book goes from 131 to 139. The old chapter Skyseed
goes, because only Good Neighbours (B107) is left in it. That one moves to Tools & Travel. Create keeps 4 quests, Immersive Engineering 7,
Storage 4 and Mystical Agriculture 8, until batch 6.

Our own check says that all 139 quests can be finished, and that everything you need comes in time. The tables below are the short version of
the texts; the real ones are in `lang/en_us.snbt`.

#### Chapter 6: The End

| Quest | Steps | What it has to say | Reward |
| --- | --- | --- | --- |
| Ruins & Landmarks (B108) | Make a Dungeon Skyseed; grow it; find a Portal Frame Shard | The whole plan: four shards from dungeons, eight relics from eight buildings, together four edges. A Large Dungeon gives four shards in about two islands | 1 ender pearl, 1 blaze powder, for a Large Dungeon |
| **Two Temples (B118, new)** | Find the relic of the desert and of the jungle; make the edge | What the seeds need and where that is: TNT, jungle planks, mossy cobblestone | 4 copper blocks, for a Trial Chamber |
| **Outpost and Trial (B119, new)** | The same, for these two | Dark oak, a crossbow, tuff bricks. Trial spawners drop the keys, and the relic is behind a key | 4 nether bricks, 1 soul sand |
| **Fortress and Bastion (B11D, new)** | The same | Both seeds only grow in the Nether | 4 ender pearls, for Eyes of Ender |
| **Mansion and Monument (B11E, new)** | The same | The Mansion needs a Totem, the Monument four sponges. Says honestly that an Evoker is really rare on an ordinary Forest island, and that there is a hint | 3 blaze rods, for Eyes of Ender |
| I'm stuck, give me a hint (B115), was The Rare Catch, optional | Tick the box | The hint. Only then the text appears: the quick way to a Totem and to sponge | Nothing |
| Eye of the End (B112) | Make the End Portal Skyseed; grow it; make 12 Eyes of Ender | As now | 8 ender pearls, for two ways home |
| **Goal: The Dragon (B11F, new)** | Step into the End; beat the dragon | What to take. The island is 55 blocks straight ahead, in the dark. A Skyseed grows into a bridge. How you get home before it is beaten | 1 shulker shell |
| The Chorus Path (B113) | Go through the gateway; grow a Chorus Forest; make the End City Skyseed | The gateway hangs outside the island, 12 blocks higher. Where the shulkers are | 16 chorus fruit |
| **The End City (B120, new)** | Grow it; find the elytra on the ship | There is always a ship. *Not working?* The seed does nothing in the middle, in the barrens and on the small islands. Look for highlands or midlands | 2 precision mechanisms, for the jetpack |
| Take Flight (B216), optional | Make a Copper Backtank; make the jetpack | *Not working?* It flies on air: fill it on a turning shaft | 8 andesite alloy |
| The Dragon's Trophy (B114), optional | Catch the dragon's breath; make the seed; grow it; take the egg; put it on the pedestal and look at it | Hit the egg and it jumps away. A piston breaks it loose. Four End Crystals bring the dragon back | 2 ender pearls, 2 blaze powder |

#### Chapter 7: No limits

A list, not a road. After any three of the five, the goal ticks itself.

| Quest | Steps | What it has to say | Reward |
| --- | --- | --- | --- |
| Huge Horizons (B116) | Make a Huge Wild Skyseed; see a huge island grow | Every huge seed comes from its large one. It is 50 to 65 blocks across, so throw it far from your other islands | 2 ender pearls, 2 blaze powder, for two more |
| **Star of the Nether (B121, new)** | Make a Wither Arena Skyseed; grow it; find 3 skulls; win the Nether Star; light a beacon | You fight for the skulls in a guard room of the Nether Fortress, or grow them with Mystical Agriculture. Set your spawn at the anchor first. *Not working?* The walls stop its skulls, but every time you hit it, it breaks the blocks around it. Take blocks, and stay away from the edge | 1 netherite scrap |
| The Excavator (B910) | Make Survey Tools; build the Excavator | There is ore under nearly nine of ten places, and chance decides which. First it digs away the eleven blocks under its wheel. *Not working?* It asks as much power as one Diesel Generator gives | 16 steel |
| The Insane Tier (B609) | Make a Master Infusion Crystal; make 1 insanium | One insanium is 1,024 inferium and 341 turns of the crystal. An ordinary one is worn out after 1,000, a Master one never | 4 diamonds |
| MEGA Storage (B417) | Make a Matter Condenser; make a Singularity; make the press; make the 1M cell | The Singularity takes 256,000 items. *Not working?* With less than a 64k component in the condenser it never comes | 16 fluix |
| **Goal: No Limits (B122, new)** | Three of the five above | What is left is yours: the workshops, and islands without end | A Huge Explore Skyseed |

#### What was wrong in the plan above

- **The Rare Catch isn't something for later.** The plan had it in chapter 7. But the Mansion, the Monument and the Trial Chamber each have
  a relic, and without those there is no portal. So it goes to chapter 6, as the hint. The Wither takes its place in the list: nothing in
  the book was about it yet.
- **"About 1 in 20" for the Evoker is wrong,** in the quest and in the Almanac. That is the chance of any building at all. For an
  Evoker it is 1 in 67. With an Explore Skyseed over a dark forest it is 1 in 5.
- **The Bastion Relic was nearly impossible.** It only lay in the treasure room, and fewer than one in four Bastions have that. See the first
  answer below.
- **Three skulls from the Fortress are nearly impossible too.** We grew 60 Fortress islands and found 42 Wither Skeletons. One in forty drops
  its skull, so three skulls take about 170 islands. No others ever appear, because our islands aren't a fortress for the game. So one
  fortress in four has a guard room with a spawner now. The quest names it, and it says how you grow the skulls: with four full Soulium
  Jars you make their seed, and eight essence and a Blank Skull are one skull. **That second way doesn't work yet:** nobody
  can make the jars, see [batch 6](#what-was-wrong-in-the-old-quests).
- **Nobody says how you get from the portal to the dragon.** You stand on a small floor and see only black.
- **The Wither Arena doesn't hold.** The Almanac says the Wither can't break it. Its ordinary skulls can't, but the Wither itself can,
  as soon as you hit it. Obsidian too.
- **MEGA Storage hides its price.** Its press takes a Singularity, and the quest didn't mention it.

#### How many islands it takes

Counted on islands we grew, and then thrown 40,000 times by the computer. Each chest has a relic one time in four, and a dungeon chest
has a shard two times in five.

| What you want | From | On average | Nine of ten players are done after |
| --- | --- | --- | --- |
| Four shards | Dungeon / Large Dungeon | 5 / 2 | 8 / 3 |
| Desert Relic | Desert Temple | 1.5 | 3 |
| Jungle, Outpost or Monument Relic | Its own building | 2.3 | 5 |
| Trial Relic | Trial Chamber | 2 | 4 |
| Fortress Relic | Nether Fortress | 1.8 | 3 |
| Mansion Relic | Woodland Mansion | 1.2 | 2 |
| **Bastion Relic, now** | Bastion | **18** | **40** |
| Bastion Relic, now | Wither Arena | 4 | 9 |
| Bastion Relic, if every chest in a Bastion can have it | Bastion | 2.5 | 5 |
| Totem of Undying | Forest / Explore Skyseed, over a dark forest | 67 / 5 | 121 / 7 |
| **Two shulker shells, now** | Chorus Forest | **about 20** | **38** |
| One shell, and the dragon gives the other | Chorus Forest | 10 | 22 |
| The same, with a shulker on every second forest | Chorus Forest | 4 | 9 |

The whole portal is about 36 buildings now, and half of those are Bastions. With the change it is about 21. The Trial Chamber is the least
sure number: that half of the trial spawners drop a key is what the game itself does, and we didn't count it.

#### What else goes with it

- **Skyseed has one more advancement,** `first_huge_island`, made like `first_island`, with a test on both versions. A Huge Wild island had none,
  so the book couldn't see it grow. It goes out in the same Skyseed as batch 3.
- **The Almanac** has the right chance for the Evoker and points to the Explore Skyseed. It says what the Wither does to its arena, and no longer
  tells you to jump into the Desert Temple: right below the hole lies a pressure plate, with TNT under it.
- **The check has learned** a goal that opens after any three quests, the step that ticks that goal, and that Survey Tools can be made. It also
  says when JEI shows no recipe because AE2 JEI Integration is missing, and when a loose `&` would make a title unreadable.
- **Six quests of chapter 5** link to JEI for the machines of Applied Energistics.
- `questsLater` in `pack.json` has no lines of batch 5 any more: Take Flight and The Excavator.
- Quests that stay behind and wait for these keep doing that. Only the jetpack waits for the End City instead of The Chorus Path.

#### Tried in the game

With the mods of batch 4 plus MEGA Cells and AE2 JEI Integration:

- **The road through the End,** from the portal to the End City: arriving, the dragon, the egg, the gateway and growing the city. Every step
  there that waits for an advancement got it.
- **A Forest Skyseed at the arrival floor** grew an island of end stone against it, 16 blocks further. So two or three seeds are a bridge.
- **Every End City had a ship** with an elytra, ten of ten.
- **The Singularity** came after exactly 4,000 stacks with a 64k component. With 16k the condenser stays full at half, for ever.
- **Ore for the Excavator** is under 2,727 of the 3,136 chunks we counted.
- **The Wither in its arena,** against two iron golems. Half a minute of skulls did nothing to the walls. Then we hit it, and with a third of its
  health gone, 50 of the 986 blocks of the arena were gone as well.
- **"Any three of five".** The goal opens at the third one, not earlier. A quest without any step never finishes, not even after all five. With a
  step that is always true it ticks itself at that moment.

And while building, with the real chapters:

- **Every step of The Dragon's Trophy, Star of the Nether and Huge Horizons** ticks: the egg on its pedestal, the beacon that burns, and a huge
  island from a seed we threw.
- **The Excavator** forms when you hit the middle of its back. It first digs away eleven blocks, one layer right under the wheel, and then the ore
  comes. A full buffer lasts 15 ticks, so it really needs its 4,096 a tick.
- **Survey Tools** name the vein below when you hold right-click on dirt. The 4,342 veins in our test world are 45 blocks across on average.
- **A shulker** was on 56 of 120 Chorus Forests.
- **Wet sponges** were on 10 of 12 Large Aquatic islands over an ocean, 2.7 on average.
- **A full Soulium Jar** takes 81 coal in the Soul Extractor.
- **The hint** stays hidden until you tick the box. **No Limits** ticks itself after three of the five.
- **All 47 links** to JEI and the guide open what they should.

Not tried: the fight itself (a command killed the dragon), the button that writes a pattern from JEI, a world that comes from an older
version, and the whole pack together.

#### What was decided

1. **The Bastion Relic** is in every chest of a Bastion, one time in four. That makes it 2.5 Bastions instead of 18. The Piglin Trading Post took its
   loot from the same list. It has its own now, without the relic, or that cheap seed would be the quickest way.
2. **Shulkers** are on every second Chorus Forest, and the dragon gives the other shell.
3. **The Singularity** stays 256,000 items, and the quest says so. Nobody has to do it, because three of the five are enough.
4. **[AE2 JEI Integration](https://www.curseforge.com/projects/1074338) comes into the pack.** JEI shows no pages for the machines of Applied
   Energistics without it. We tried version 1.2.1: pages for the Inscriber (15), the Charger (3), the Matter Condenser (2), what you throw into
   water (8), growing certus (8), the P2P Tunnels (8) and the Entropy Manipulator (10).

### Batch 6: the design

**Status:** approved on 31 December 2026, and built and tried in the game on 1 January 2027. Start with the pictures:
[the new book](../images/quests/workshops.png), [all eight workshops](../images/quests/workshops_all.png),
[Stuck?](../images/quests/stuck.png) and [one new quest and two questions](../images/quests/new_quests_4.png). Those are drawings from the
design. [This is "Stuck?" in the game](../images/quests/stuck_game.png).

The road of seven chapters stays as it is: 81 quests. The other 58 get eight workshops. Two of them are new and two go, because another
quest asks the same. "Stuck?" has 32 questions. So the book goes from 139 to 171.

The order was tried with our own check, on a draft outside the pack: every quest can be finished, and everything you need comes in time.
`questsLater` in `pack.json` ends up empty. We compared all 58 quests with the recipes and the code of the mods. About 30 texts were
wrong or left something out, and the pack itself had two faults. Both are in the questions at the end.

What we tried in the game, and what was different there, is in [a list below](#tried-in-the-game).

#### "Stuck?"

- **Every question is a quest of its own, with the question as its title.** Ctrl+F in the quest book searches the titles. So you type
  "mixer", and there it is.
- **A question has no steps and no reward.** Such a quest never locks and doesn't keep a chapter below 100%. FTB Quests finishes it when
  somebody joins the world, so every question and the chapter have `disable_toast: true`. Without that a new player gets 33 messages
  "Quest completed!" at once. Arie found that in the test run of 0.234.0.
- The answer is two or three lines, with a link to the quest that tells more.
- It stands right below the road, so you see it without looking for it.

| About | The question | The answer, in short | The link goes to |
| --- | --- | --- | --- |
| My islands | My seed came back | There was no room. Aim at open sky, away from your other islands. Some seeds also want the right world: a Fortress only grows in the Nether. | Aim Your Throw |
|  | There is hardly any ore on my island | Height decides. Above 70 there is little copper and no gold or redstone. From 9 to 69 there is always copper. At 8 or lower there is redstone, and usually diamond. | Aim Your Throw |
|  | The same seed grew something else | It should. The biome and the height count, and there is some luck. JEI says what grows where. | Aim Your Throw |
|  | I fell into the void. Are my things gone? | No. They are in a Totem of Holding, in a small shrine with four lights where you fell, at the height of your islands. Hit it until it is empty. Get there before you die again, or it drops everything. | Set Your Home |
| Where do I find…? | Where do I find redstone, clay, leather…? | A list of fifteen things. Each one opens the page in JEI that says which island has it. | JEI |
|  | I have no slime | You make it. Wheat on top of a Millstone gives flour, flour and a water bucket give dough, dough and lime dye give slime. | JEI |
| Create | Everything stopped at once | There is more on it than your wheel can turn. Take the last thing off, or add a water wheel. Engineer's Goggles show how much is left. | Thirty-Two Sails |
|  | My press turns, but never comes down | There has to be exactly one empty block between the press and the depot. | Press It |
|  | My mixer turns, but nothing happens | It is too slow. Let a large cogwheel drive a small one, twice. | Mix It |
|  | My mixer mixes, but I get no brass | The burner has to stand right under the basin, and it has to burn. Feed it. | Brass |
|  | My Mechanical Crafters stand still | Every crafter has to hold an item, and all arrows have to lead to one crafter. One water wheel turns 16 of them. | Mechanical Crafters |
|  | My Crushing Wheels take nothing in | Seen from above, both have to turn down into the gap. | Double Your Ore |
|  | My windmill bearing does nothing | Click near the edge of it, not on the little square. It needs at least eight sails. | Thirty-Two Sails |
| Power | The hammer does nothing | Click the block that the Engineer's Manual shows, mostly the middle of a side. One wrong block and it doesn't form. | The Engineer's Manual |
|  | My windmill hardly turns | It needs a clear 9 by 9 around it, and open air in front. Sails make it faster. | Catch the Wind |
|  | My machine has power, but does nothing | Power goes in at one place only: mostly the plug on top. Many machines also stop, or start, with a redstone signal. | Crush It |
|  | The power stops when I go away | Your windmill stands still when nobody is near. Switch on Chunk Loading in the Flux Plug. | Wireless Watts |
|  | My battery gives nothing back | Power comes out at the top and the bottom only. | Buffer It |
|  | These two wires don't fit together | Create and Immersive Engineering have their own wires. The power is the same, so put a connector of each on one Accumulator. | Local Wiring |
| Applied Energistics | My Charger stays dark | Power goes in at the top or the bottom. No power yet? Put a Crank on it. | Spark the Crystal |
|  | My network goes dark | There is too little power. 13 a tick for a small one, 18 when it can craft. | Power the Network |
|  | I can't find the presses | They are in the middle of a Meteorite Island. There is a quest with a hint. | I'm stuck, give me a hint |
|  | It doesn't make what I ask for | The pattern goes in the provider, the assembler touches the provider, and the network needs Crafting Storage. | Make It For Me |
| The Nether and the End | I can't catch a blaze | Hold an empty Blaze Burner and right-click the blaze, or the cage it comes from. | Catch a Blaze |
|  | I find no relic in the chests | Grow the building again. Every new one has new chests. For the rare ones there is a hint. | I'm stuck, give me a hint |
|  | I am in the End and see only black | The island is about 55 blocks straight ahead. Throw a Skyseed: here it grows into end stone, and that is your bridge. | The Dragon |
|  | My End City Skyseed does nothing | Not in the middle of the End, and not on the small islands. Go a few hundred blocks further. | The End City |
| Farming, flying, enchanting | My Infusion Altar does nothing | All eight pedestals, exactly where the altar shows them. Then a redstone signal. | Climb the Tiers |
|  | My pot keeps its harvest | Only a Hopper Botany Pot empties itself, into a chest right under it. | Hands-Free Harvest |
|  | My aircraft won't start | It has no fuel. Sit in it, press E, and look at the slot. | Build an Engine |
|  | My enchanting table looks different | In this pack you buy pieces with lapis and levels, and lay them in a grid. Two of the same kind make a stronger one. | |
|  | My jetpack doesn't take off | It is empty. It flies on compressed air, not on fuel or power. | Take Flight |

#### The workshops

- **All free to do.** The road never waits for a workshop. The dotted lines are side quests inside one.
- Below the title stands from which chapter on you can start.
- **"Storage & Networks" instead of "Applied Energistics".** The road took nearly all of that mod, and two quests aren't a workshop.
  Together with the backpack, the barrels and the big Flux battery there are five.
- The old chapter Power goes. Its quests are in Create, in Storage & Networks and in Immersive Engineering.
- **No quest gives experience bottles any more.** 36 of the 58 gave nothing else. Now you get something for the next step.
- **Five boxes you had to tick yourself are real steps now,** and the sixth (On the Map) is part of Set Your Home.

#### Workshop: Create (from chapter 2)

Wires on one island, stronger motors, a garden that runs on rotation, and enchanting.

| Quest | Steps | What changes in the text | Reward |
| --- | --- | --- | --- |
| New Horizons (B217) | Make Prismarine Alloy | What it is for: Create under water. Where prismarine comes from | 8 prismarine shards |
| **A Garden on Gears (B220, new)** | Make a Mechanical Insolator | A garden that runs on rotation: flowers for dye, sugar cane, cactus, kelp, nether wart. It wants water every time. It does nothing with essence seeds or saplings | 8 sugar cane |
| Local Wiring (BA03) | Make a Rolling Mill; two Small Connectors; a copper spool | Comes from Power. When you use this wire and when the one of Immersive Engineering. The wrench says what is in and what is out | 2 copper spools |
| Bigger Motors (B211) | Make a Starter Motor; make a Basic Motor | Names the brass sheets, the spools and the Mechanical Crafters. No power on the wire? Set the speed low first | 8 gold ingots |
| Enchanted Industry (B214) | Find the smithing template; make the Blaze Enchanter | The template is in one of ten chests in a Fortress, and always in the treasure chest of a Bastion. The Enchanter works on liquid experience. You choose the level on its front first, and give your sword to its head | 32 nuggets of experience |

#### Workshop: Immersive Engineering (from chapter 3)

High voltage, and fuel for it: from the ground, or from your own field.

| Quest | Steps | What changes in the text | Reward |
| --- | --- | --- | --- |
| The Engineer's Manual (B903) | Make the Engineer's Manual | Comes first now. It shows every multiblock in 3D, layer by layer. The book points to it from here on | 2 iron components |
| High Voltage (B901) | Smelt 6 aluminium; make high voltage connectors | Was Bauxite & Aluminium, which didn't say what aluminium is for. This is it: a copper connector lets 256 a tick through, this one 4,096 | 4 aluminium ingots |
| **Fuel from the Field (B923, new)** | Form the Squeezer; the Fermenter; the Refinery; fill a bucket with biodiesel | **The fuel that never runs out,** and the book never mentioned it. Seven wheat seeds and seven potatoes make a bucket | 8 steel sheetmetal |
| Burn for Power (B915) | Form the Diesel Generator | Together with Heavy Generation (BA06), which asked for the same. It starts when something takes the power, so connect that first | 16 steel ingots |
| Fluid Pump (B911) | Make a Fluid Pump | It is iron and copper, not steel. It takes whole source blocks and leaves cobblestone. The hammer sets in and out | 8 fluid pipes |
| Striking Oil (B912) | Fill a bucket with crude oil | **Says honestly that a pocket is empty one day.** A Rocky island at height 8 or lower has one in half of the throws, with 3 to 5 blocks of oil in it | 1 Metal Barrel |
| Refine It (B913) | Form the Distillation Tower; fill a bucket with sulfurized diesel | That diesel burns as it is. The other three things that come out also have a use | 8 fluid pipes |
| Clean Diesel (B914, side quest) | Form the High-Pressure Refinery Unit; fill a bucket with diesel | Side quest now. Clean diesel gives 13% more, and sulfur for gunpowder | 16 gunpowder |

#### Workshop: Storage & Networks (from chapter 1)

What your backpack and barrels can do, and what is left to add to your networks.

| Quest | Steps | What changes in the text | Reward |
| --- | --- | --- | --- |
| Upgrade Your Pack (B402) | Make a Pickup Upgrade | Which three upgrades are worth it first | 16 redstone |
| Barrels & Boxes (B403) | Make a barrel that you can upgrade | 6 planks, 2 slabs and a lever. It takes the same kind of upgrades as your backpack | 4 gold ingots |
| The Flux Bank (BA05) | Make a Basic Flux Storage | 6 Flux Blocks and 2 panes of glass. It has to be put on your network before it does anything | 8 flux dust |
| Wireless Access (B416) | Make an Access Point; a Wireless Crafting Terminal; the Universal Terminal | How you link it, charge it, and put two terminals together | 2 wireless boosters |
| Create Meets AE (B418, side quest) | Make a Stock Link; a Stock Ticker; the AE Stock Bridge | Names all parts. Click your stock network with the bridge before you place it, and put a second Packager against it | 16 cardboard |

#### Workshop: Mystical Agriculture (from chapter 2)

Grow iron, gold and diamonds in a pot.

| Quest | Steps | What changes in the text | Reward |
| --- | --- | --- | --- |
| Pot It Up (B601) | Make a Botany Pot | Five terracotta and a flower pot, all from clay. You put a block of soil in it, so you need no farmland | 3 Botany Pots |
| Prosperity Found (B602) | Find a Prosperity Shard | Which islands have it, with a link | 16 Inferium Essence |
| First Essence (B603) | Make Inferium Farmland; make a Prosperity Seed Base | Where inferium comes from before you have a farm | 4 Inferium Farmland |
| Sow a Seed (B604) | Make Inferium Seeds | Eight essence and wheat seeds, without a seed base. **All other seeds only come from the Infusion Altar,** and the old text said the opposite | 4 Prosperity Seed Bases |
| Climb the Tiers (B605) | Make the crystal; the altar; eight pedestals; infuse your first seed | Names the gold, the red wool and the diamond. The altar shows where the pedestals go. Better farmland in the pot is what makes it faster | 8 Prosperity Shards |
| Hands-Free Harvest (B606) | Make a Hopper Botany Pot | **This does what the Insolator can't.** A hopper and a pot. It drops its harvest in a chest right under it | 2 hoppers |
| Tree Farm (B607) | Plant a sapling in a pot | A real step instead of a tick box | 16 bone meal |
| Soul Harvest (B608) | Make a Soulium Dagger; make a Soul Jar | What the jar is made of and where that grows. The dagger fills it, and so does a Soul Extractor | 8 Inferium Essence |

#### Workshop: The Kitchen (from chapter 1)

Better food than bread, up to dishes from the Nether and the End.

| Quest | Steps | What changes in the text | Reward |
| --- | --- | --- | --- |
| Wild Harvest (B801) | Find an onion | Which seed over which biome gives which vegetable | 4 onions |
| A Sharp Edge (B804) | Make a Cutting Board; cut something on it | Comes before the pot now, because it is the cheaper one | 1 iron knife |
| The Cooking Pot (B802) | Make a Cooking Pot; put it on a fire | What counts as a fire | 16 bowls |
| The Skillet (B803) | Make a Skillet; fry something in your hand | Good for one quick dish, and a good weapon | 8 raw beef |
| A Hearty Meal (B805) | Make vegetable soup; eat something nourishing | It takes a carrot, a potato, a beetroot and a cabbage. The old text said that any vegetable will do | 4 rich soil |
| Rice Paddies (B806) | Find rice | Where it grows | 8 rice |
| Nether Kitchen (B807) | Find a Powdery Cannon | Where it grows | 8 raw porkchops |
| Taste of the End (B808) | Find a Chorus Succulent | Where it grows | 1 shulker shell |

#### Workshop: Magic & Exploration (from your first dungeon)

Buildings on demand, and the spells, relics and artifacts in their chests.

| Quest | Steps | What changes in the text | Reward |
| --- | --- | --- | --- |
| The Explore Seed (BB01) | Make an Explore Skyseed | The biome and the height decide which building you get | 1 Dungeon Skyseed |
| Wider Horizons (BB02) | Make a Large one | Made like the small one, from the large seeds. The bigger buildings need the bigger island | 1 Dungeon Skyseed |
| The Grand Frontier (BB03, side quest) | Make a huge one | Names the three buildings that only come here | 4 ender pearls |
| A Spell Scroll (BB04) | Find a scroll | **In every dungeon, temple, outpost and fortress,** and best in the Nether. The old text only named the Explore islands | 4 common ink |
| A Spellbook (BB06) | Make an Inscription Table; a Copper Spell Book; put it in its own slot | Which key opens that slot, and how you cast | 4 arcane essence |
| Arcane Essence (BB05) | Find 4 arcane essence | The same chests, and three in four in the Nether | 6 arcane essence |
| The Scroll Forge (BB07) | Make a Scroll Forge | Four crying obsidian and three polished deepslate, and where those are | 16 paper |
| The Arcane Anvil (BB08) | Make an Arcane Anvil | What you can do on it | 8 arcane essence |
| The Upgrade Orb (BB09, side quest) | Get an Upgrade Orb | **You can make it.** The old text said it only drops on the huge islands. It lies in four kinds of treasure chests too | 2 diamonds |
| Claim a Relic (BB0A) | Find any Relic | A real step instead of a tick box. How you wear it | 16 lapis lazuli |
| Don an Artifact (BB0B) | Find any Artifact | The same | 8 golden carrots |

#### Workshop: Tools & Travel (from chapter 1)

A pickaxe of your own, a way home, and wings.

| Quest | Steps | What changes in the text | Reward |
| --- | --- | --- | --- |
| Forge a Tool (B301) | Make a blueprint; make the pickaxe | The blueprint comes first: paper with blue dye, and sticks | 6 iron ingots |
| Make It Yours (B302) | Make a Crude Repair Kit | Template boards: cut a log with a knife | 2 diamonds |
| Set Your Home (B501) | Make a Waystone; activate two | Together with On the Map (B502), which was only a tick box. One at home, and one on every island you go back to | 4 ender pearls |
| First Flight (B916) | Make a Gyrodyne | It flies without fuel | 9 string |
| Build an Engine (B917) | Make an engine | See the first question for Arie | 4 blocks of coal |
| Take to the Skies (B918) | Make a Biplane | It needs a runway | 8 blocks of coal |
| The Airship (B919) | Make an Airship | The easy one | 8 blocks of coal |
| Aviation Fuel (B920, side quest) | Make a Metal Barrel | Was: a bucket of kerosene, and a bucket doesn't work. A barrel with biodiesel or diesel does, and a bucket of it is worth twelve pieces of coal | 1 Metal Barrel |

#### Workshop: Building & Villages (from chapter 1)

Neighbours, new kinds of wood and dye, and blocks to make a factory look like a home.

| Quest | Steps | What changes in the text | Reward |
| --- | --- | --- | --- |
| Good Neighbours (B107) | Make a Hamlet Skyseed; grow it; make a Village Center Skyseed | Growing it is a step now. Comes from Tools & Travel | 4 emeralds |
| Make It Beautiful (B218) | Make a chisel; make andesite bars | Comes from Create | 8 andesite alloy |
| Into the Wilds (B701) | Get any plank of the new trees | Which biomes have them | 16 bone meal |
| Mill the Blooms (B702) | Pick a flower of the wild biomes; grind something in a Millstone | Real steps instead of a tick box | 8 white dye |
| Grow Something Grand (B703) | Plant a sapling | The same. Four together make the big tree | 16 bone meal |

#### What was wrong in the old quests

The big ones. The small ones are in the tables.

- **Aircraft don't burn coal in our pack.** Three quests say they do. A mod that we added for the fuel of Immersive Engineering switches
  coal off, and that is its default. Only a Metal Barrel with fuel works. A player who follows the book builds a Biplane and can't fly it.
  See question 1.
- **Nobody can make a Soul Jar.** It takes Soulstone, and that only comes with the making of a new world. Our Nether is empty, so it isn't
  there. Without it there are no seeds of mobs, no Blank Skull and no Awakening Altar. The way to grow Wither Skeleton skulls, which we
  wrote in Star of the Nether in batch 5, doesn't work either. That was our mistake: we tried it with a jar that we gave ourselves. See
  question 2.
- **The Mechanical Insolator doesn't grow essence.** Hands-Free Harvest says so, but the machine has no recipe for a single seed of Mystical
  Agriculture. It is good for flowers and sugar cane, so it gets a quest of its own.
- **Oil doesn't stream.** "A steady stream" can't be: the Pumpjack needs bedrock, and a pocket holds 3 to 5 blocks. Biodiesel never runs out.
- **Diesel doesn't have to be cleaned.** The generator burns it as it comes out of the tower.
- **A Growth Accelerator under a Botany Pot does nothing.** It only works on plants in the ground.
- **Falling into the void isn't the end of your things.** Skyseed saves them since 0.182.0, and neither the quest book nor the Almanac says so.

#### What else goes with it

- **Skyseed:** Soulstone on the Nether Soul islands and a little Reggarfonite on the Ancient ones. Four jars take 48 Soulstone. The Almanac gets
  a page about the void and the Totem of Holding.
- **The pack:** five small advancements of our own in `kubejs/data/gyow`, for the steps that were tick boxes: a sapling in a pot, a sapling in the
  ground, any relic, any artifact, a flower of the wild biomes. And one line in `iaie-common.toml`, so that aircraft burn coal.
- **The check learns** the Squeezer and the Fermenter, Mystical Agriculture's farmland, amethyst, waystones, and that a question in "Stuck?" has no
  steps. **And one new rule: every coloured word in a text has to be something you can get.** That finds the Soul Jar. We tried it on the
  book of today, and it finds that and the Blank Skull. The rest are machines you build out of blocks, and three blocks nobody has to
  pick up.
- The Changelog and the page on CurseForge, and the picture of the book there.

#### What players in an existing world notice

- Quests keep their number, so what you finished stays finished.
- Hands-Free Harvest (B606) and Aviation Fuel (B920) ask for something else. Did you finish them already? Then nothing changes for you.
- Heavy Generation (BA06) and On the Map (B502) are gone, and their numbers are never used again.

#### Tried in the game

With nearly all mods of the pack: only the ones for graphics and sound were left out. All 58 quests of the workshops were finished, and every step
ticks: also the five of our own, the two waystones and the slot of the spell book. The machines were built from the manual, hit with the hammer
and run.

**It works as the texts say**

- *Biodiesel.* Ten wheat seeds give 800, seven potatoes give 560, and the Refinery makes a bucket of seven and seven. The saltpeter stays.
- *The Diesel Generator.* A bucket lasts twelve and a half seconds and gives a million.
- *Aircraft.* An airship flies on coal. A filled Metal Barrel works too, and the rest stays in the barrel. A bucket doesn't fit.
- *The Hopper Botany Pot* puts its logs in the chest below.
- *The motors* run on low speed and take little there.
- *A death in the void.* The totem came up from −61 to a shrine at 101, and the one of an earlier death broke.
- *"Stuck?"* Ctrl+F finds the questions by one word, and every row has its name in front.

**What was different, and is in the texts now**

- *AE Stock Bridge.* Create doesn't see your ME network until a second Packager stands right against the bridge. The text didn't name it.
- *Blaze Enchanter.* You give your sword to the blaze itself, and not to something in front of it. On its front you click the number.
- *Millstone.* Clicking with a flower does nothing. You throw it on top.
- *Skillet.* When you look at the campfire, your food goes onto the fire and not into the pan.
- *The flowers.* The bushes of Allium Shrubland, the first place the quest sends you to, didn't count as a flower of the wild biomes.

**Not known yet:** how often a chest has a Relic, and whether Crushing Wheels grind the flowers of the wild biomes too. The texts promise neither.

#### Questions for Arie

1. **Should aircraft burn coal?** **Yes** (Arie). One line in a config. The first engine then works with what everybody has, and the barrel with
   biodiesel is the step up.
2. **Soulstone on the Nether Soul islands?** **Yes** (Arie). It is the only way to the seeds of mobs. It needs a new Skyseed. An island gives about 40
   on average, and never fewer than 20 in the 300 islands that we counted. A jar takes 12.
   - **How it was missed.** The old plan for Mystical Agriculture (June 2026) says that Soulium *Ore* sits in Soulstone in the Nether, and put the
     ore on the Nether Soul islands. The stone around it was not in that plan, and the test only looks for the ore. With the ore you make the
     Soulium Dagger, so it looked complete. The jar for it needs the stone.
3. **Reggarfonite on the Ancient islands?** **Yes** (Arie), a little. Its ore grew nowhere, and a motor took some 270 tuff through the
   Crushing Wheels.
4. **The three Quark quests (#43)?** **No chapter, but one more question in "Stuck?"** (Arie). Quest by quest:
   - *Sort Your Life Out* is a button beside your inventory. The game can't see that you pressed it, so it would be a tick box, and those are just
     what batch 6 takes out. It becomes a line in Barrels & Boxes.
   - *Hold That Thought* would ask you to die. Somebody who needs it looks in "Stuck?", and there it is now.
   - *Enter the Matrix* **has to be explained after all.** Quark replaces every enchanting table as soon as you place or open one: you buy pieces
     with lapis and levels, and lay them in a grid. The book never says so. So: "My enchanting table looks different", the 32nd question.
     Our first advice, to leave it out, was wrong.
5. **The ores of Silent Gear?** **Later,** it is on the [to-do list](../TODO.md) (Arie). We looked for every block that mods only bring with the making of a world. Besides Soulstone and
   Reggarfonite, these are missing for good: Azure Silver, Bort, and the wild flax and fluffy plants. Crimson Iron only comes as ingots from chests in
   the Nether. Without them there is no Azure Electrum, Tyrian Steel, Metal Press, Refabricator or Recrystallizer. No quest asks for them. Our
   advice: Crimson Iron and Bort on islands we have, Azure Silver in the End, the two plants on Meadow. That is work of its own, after batch 6. *Done since:
   they grow there now, so a quest may ask for them.*
   - Create's coloured stones don't grow either, but there are other ways to them. The glowing mushrooms of Quark are off on purpose.
   - Some 70 plants and blocks of Biomes We've Gone came out of the same search. We haven't checked those one by one.
   - The check does this search every time now. It doesn't see everything yet. The whole list, by name, is in the [to-do list](../TODO.md), item 8.

### After batch 6

Then comes the real test: somebody who doesn't know the pack plays it, and writes down every time they want to look something up.
Each note is a missing line in the book.

## To find out while building

- **Slime.** None of our island files gives any. Players can make it: dough (wheat flour and water) with lime dye. The quests say so
  now. Whether an island should have it is still open.
- **Reggarfonite.** Solved in batch 6: the ore of Better Motors grows on the Ancient islands now.

## Older open items
- **#43 Quark chapter** — answered in batch 6: no chapter, see [question 4](#questions-for-arie). It was three quests: *Sort Your Life Out*
  (sorting, and the other comforts for chests), *Enter the Matrix* (Matrix Enchanting) and *Hold That Thought* (getting your things back
  with the Totem of Holding after a death in the void).
- **#44 Productive Bees chapter** — deferred; mod not installed, overlaps shipped content. Decide keep-or-drop.
- **#47 "BYG content" scope** — resolve: the (uninstalled) BYG mod vs. deeper BWG coverage beyond B701–B703. A
  decision, not yet buildable.
- **#19** (standing rule) — every new mod integration is followed by its chapter.

## Keep as reference (authoring conventions)
- The FTB smart-filter **tag-task trap** — smart-filter item tasks don't expand tags; use an advancement task.
- The house tone/task/reward style for future chapters.
