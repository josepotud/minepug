# Minepug 🐶

A mod for **Minecraft Java Edition 26.4.1 and 26.3**, on **Fabric, Forge and NeoForge**. Some wolves secretly carry the **pug gene**: find two of them, breed them and, with a bit of luck, the puppy will be a **pug (carlino)**.

> **Important:** Minepug is a third-party, unofficial mod. It is built **for** Minecraft Java Edition, but it is **not** part of Minecraft, not part of any Minecraft drop, and not a Mojang Studios product. It is not affiliated with or endorsed by Mojang or Microsoft.

## Which file do I need?

Pick the jar for your mod loader and your Minecraft version, and put it in the `mods` folder. The server and everyone who joins it need the same Minecraft version and the mod.

| Loader | Minecraft 26.4.1 | Minecraft 26.3 | Also needs |
|---|---|---|---|
| Fabric | `minepug-fabric-26.4.1-1.1.0.jar` | `minepug-fabric-26.3-1.1.0.jar` | Fabric API |
| Forge | `minepug-forge-26.4.1-1.1.0.jar` | `minepug-forge-26.3-1.1.0.jar` | — |
| NeoForge | `minepug-neoforge-26.4.1-1.1.0.jar` | `minepug-neoforge-26.3-1.1.0.jar` | — |

NeoForge for 26.4.1 was still a beta when this version was built (26.4.1.7-beta).

## How it works

Pugs work like vanilla's brown pandas: the pug look is a **recessive gene**. Every dog has two copies of the gene and passes one of them, at random, to each puppy.

- **Two pug copies**: the dog is a pug.
- **One pug copy**: it looks like any other wolf, but it is a **carrier**. About 1 in 3 wild wolves are carriers.
- **No pug copies**: just a wolf.

**How to spot a carrier:** every 30 to 90 seconds it snorts like a pug, with a little puff at its nose. Wild wolves do it too, so watch the pack before choosing who to tame.

| Parents            | Pug puppy | Carrier puppy |
|--------------------|-----------|---------------|
| carrier + carrier  | 27 %      | 50 %          |
| pug + carrier      | 52 %      | 48 %          |
| pug + plain wolf   | 3 %       | 97 %          |
| carrier + plain    | 2 %       | 51 %          |
| plain + plain      | 0.1 %     | 6 %           |
| pug + pug          | 100 %     | –             |

- These figures include a small **mutation** (1 in 32 per parent, the same as vanilla pandas), so even a family without the gene can end up with a carrier.
- **Worlds from older versions**, where the chance grew with each generation: pugs stay pugs, wolves that were bred by the player become carriers, and the rest have the usual 1 in 3 chance.
- The pug is a full pet: it can sit and follows its owner. It is 30 % smaller than a wolf.
- Includes a **pug spawn egg** (in the Spawn Eggs tab of the creative inventory, or `/give @s minepug:pug_spawn_egg`). Using the egg on an adult pug produces a baby pug.

## Pug behavior

The pug has its own personality on top of the vanilla wolf AI:

- **Less damage** than wolves and **cannot wear wolf armor**.
- **Alert bark**: when a hostile mob comes close (12 blocks), the pug barks (like all its voice, softer and higher-pitched than a wolf's) — even while sitting or away from the player's spawn. If it can reach the mob, it chases it down (without biting) to scare it off; creepers make it run to hide with its owner instead, and ghasts and wardens are only watched from a distance.
- **Sniffing**: when items are dropped nearby it walks over and sniffs them, head down. If the item is food (meat, fish, anything edible except golden apples) it eats **one** of them after a short pause. If it can't reach the item it gives up after a few seconds.
- **Furnace watch**: if there is food cooking in a nearby furnace (or smoker/blast furnace) it sits down in front of it and watches.
- **Curiosity**: it occasionally approaches players, passive animals, hostile mobs and dropped items, planting itself and visibly turning and tilting its head to stare at whatever caught its eye.
- **Zoomies**: it bursts into running in smooth circles (with dust puffs at its paws) for a few seconds, then sits for a few seconds, when it meets a passive mob, when it runs into a dog it hasn't seen in a while (not always), and occasionally at random.
- **Pug + pug breeding always produces a pug**; with a wolf, it depends on whether the wolf carries the gene.

## Hidden personality

Every pug rolls two hidden traits on creation (persisted with it and **inherited from its pug parents**: the average of both parents plus a little variation):

- **Clinginess** (0 = independent, 1 = total velcro dog): higher clinginess keeps it closer to its owner and makes it pay less attention to ambient things (fewer zoomies and curiosities). When it is cold or wet it sticks even closer.
- **Obedience** (0 = disobedient, 1 = obedient): with low obedience it will more easily get up to do its own thing even after being told to sit. If it is also clingy and can reach you, it comes trotting after you; otherwise it wanders a while within a radius that grows as its obedience drops.

The distance it will travel for ambient activities (sniffing, curiosity, zoomies, furnace watching, chasing, cooling off) scales with both traits: independent, disobedient pugs roam far; clingy, obedient pugs stay close to you.

Use **`/minepug info`** to reveal the traits of the pug nearest to you (including whether it likes fetch games and whether it brings the toy back).

## Looks: banner style or classic

Pugs have two looks. This setting is per player and only changes how they look on your own computer:

- **Banner** (default): a new model drawn to match the promo banner. It has a big square head set low on the chest on a thick, wide neck, the big eyes of the classic model, a black snout that sticks out (with the classic's highlights and the tongue showing), black folded ears, a short chunky body, short thick legs (the front ones a little wider and further apart) and a tail curled over the back. When it sits, the body tilts back, a flat cream chest panel faces forward and its whole bottom rests flat on the ground, with the hind legs stretched out in front. Every time it sits it picks a pose at random: head as high as when standing or slightly lower (never higher), and hind legs both straight or one splayed out to either side. Black pugs have a black version.
- **Classic**: the original model and textures (MorePugMod), untouched.

Switch with the client command **`/pugstyle banner`** or **`/pugstyle classic`** (plain `/pugstyle` tells you which one is on). Your choice is saved in `config/minepug-client.properties`.

The banner textures are generated by `tools/gen_banner_textures.py`. To tweak the colours, edit the palettes at the top of the script and run `python tools/gen_banner_textures.py`.

The spawn egg, the Pug Ball sprite and the mod icon are drawn by `tools/gen_icons.py` in the same way.

## Colour variant and litters

- **Black pugs**: a rarer variant (10 % of pug births, 30 % with one black parent, 75 % with two). Black parents pass it on; it can also show up from plain pugs. Newborns from spawn eggs have a 15 % chance.
- **Litters**: pugs sometimes have **twins** — 10 % of pug births, 25 % when both parents are pugs.

## Other quirks

- **Owner reunion**: if you've been away for a couple of minutes it greets you with happy barks and zoomies.
- **Tail chasing**: some random zoomies are a quick little spin chasing its own tail.
- **Play with dogs**: when it re-meets a dog it hasn't seen in a while, it runs play circles around it.
- **Creeper fear**: it never chases creepers; instead it runs to hide with its owner (or flees the other way if it has none).
- **Heat and cold**: in hot biomes during sunny days it looks for water and lies down to cool off; when it's cold or raining it stays extra close to you.
- **Sploot**: from time to time it flops belly-down to rest (with little snores), preferring a cushion (or else a bed) if there is one nearby.
- **Fetch games**: some pugs (about 20 %) love to play fetch. Throw the **Pug Ball** (right-click to throw it: it flies like a snowball but does not break) or a stick / bone / slime ball — anything in the `minepug:fetch_toys` item tag. The pug runs to get it; 40 % of the fetch lovers bring it back to their owner, the rest run circles around the owner carrying it in their mouth before dropping it. After carrying it for a while it drops it. Two pugs after the same toy **argue over it without hurting each other** (growls, hops and stares) until one gives up. If there is already a toy lying near you, they use that one instead of fetching more. And if the toy is locked inside a chest, the fetch lover sits in front of the chest and barks asking for it. The Pug Ball **cannot be crafted**: it shows up rarely (≈4 %) in dungeon, village and abandoned mineshaft chests, so the game does not happen constantly.
- **Begging**: if you hold food it comes over, sits on its own and hops for a treat.
- **Pug noises**: higher-pitched voice, snorts when sniffing, snores when resting and the occasional pug puff 💨.

Despite all of this... it's still a pug.

## Chances

Values live in `src/main/java/com/minepug/MinepugConfig.java`:

```java
WILD_CARRIER_CHANCE = 1.0 / 3.0 // wild wolves that carry the gene
MUTATION_CHANCE = 1.0 / 32.0    // per parent
TWIN_CHANCE = 0.10              // twins in a pug birth
PUG_PAIR_TWIN_CHANCE = 0.25     // twins when both parents are pugs
```

## Building

Requirements: **JDK 25** in `JAVA_HOME` (JDK 27 is too new for some of the build plugins). The first build of each version downloads and prepares Minecraft; for Forge that can take over half an hour.

```
gradlew.bat build                                  # 26.4.1, all three loaders
gradlew.bat build -Pmc=26.3                        # 26.3, all three loaders
gradlew.bat build -Pmc=26.3 -Ploaders=fabric       # just one loader
```

In PowerShell, quote the version: `"-Pmc=26.3"`. The jars are written to `build/dist/`.

`gradlew.bat :fabric:runClientGameTest` opens the game and checks that a sitting pug is never taller than a standing one, in every pose, and that its voice is softer and higher than a wolf's.

## Project structure

```
src/                         # everything the loaders share
├── main/java/com/minepug/
│   ├── Minepug.java             # mod id and start-up message
│   ├── MinepugEntityTypes.java  # pug and thrown Pug Ball
│   ├── MinepugItems.java        # spawn egg and Pug Ball
│   ├── MinepugLoot.java         # Pug Balls in dungeon chests
│   ├── MinepugCommands.java     # /minepug
│   ├── PugEntity.java           # the pug (extends Wolf)
│   ├── PugGene.java             # inheritance rules and the carriers' snort
│   ├── PugBreeding.java         # which puppy is born, and twins
│   ├── MinepugConfig.java       # probabilities
│   ├── mixin/                   # hidden gene in wolves, breeding hook
│   └── client/                  # models, renderers and /pugstyle
└── main/resources/          # textures, models, languages, item tags
fabric/  forge/  neoforge/   # what each loader needs to start the mod
├── src/main/                    # entry points and mod metadata
├── src/26.3/  src/26.4.1/       # the little that changes between versions
└── (fabric) src/gametest/       # in-game test
versions/                    # Minecraft and loader versions for each build
```

The pug model is a dedicated **pug-shaped model** (big head, chunky body, curled tail) ported from MorePugMod, with walk/sit/water-shake animations based on the vanilla wolf. Babies reuse the same model, drawn at half size.

## Promotional material

The `promo/` folder contains a banner (21:9) and a promotional image (16:9). The pug in both is a render of the banner model with its textures, composited into the scenes. In the banner, the background left behind by the previous pug was filled in with Gemini before compositing.

## License

MIT — see `LICENSE`.

### Pug model & texture

The pug model geometry and texture come from **MorePugMod** (pugpoggg, MIT) and were ported to current Minecraft versions. Full details and the complete license text are in [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md).
