# Changelog

Versions follow the format **`v<Major>.<Minor>.<Feature>.<Patch>`**, with optional pre-release tags.

*Note: Releases before v0.8.1.1 use **`v<Major>.<Minor>.<Patch>`**, merging Feature and Patch numbers. Early releases ending in `.0` (v0.1.0 to v0.6.0) were published as **`v<Major>.<Minor>`**. The pre-release order below was introduced in v0.7.0-b1, and v0.7.0-pre was renamed to v0.7.0-a1 to fit it.*

| Segment     | Incremented for                                                         |
|:------------|:------------------------------------------------------------------------|
| **Major**   | Complete rewrites                                                       |
| **Minor**   | New Minecraft version support, large features, or save-breaking changes |
| **Feature** | Added or reworked features that keep compatibility                      |
| **Patch**   | Small bug fixes and optimisations                                       |

**Pre-release order** (earliest → stable):
`-a#` alpha → `-b#` beta → `-rc#` release candidate → stable

> **Example:**
> `v2.0.0.0-a1` < `v2.0.0.0-b1` < `v2.0.0.0-rc1` < `v2.0.0.0-rc2` < `v2.0.0.0`

### Minecraft version compatibility

The changelog version identifies the **mod** version only. Which Minecraft versions a release supports is stated in the `Target` line of that release's entry.

Release jar file names include the Minecraft version they target, e.g. `BrewersDelight-1.20.1-0.5.1.jar`.

---

## [v0.9.1.0] — 2027-01-02

**Target:** Minecraft 1.20.1, 1.21.1

### Added

- Serene Seasons support - bone meal works best on cattails in spring and summer, and on snow fungus in winter

### Changed

- **(1.20.1 only)** Flying Dutchman, gin and Gut Wrecker textures match the 1.21.1 ones
- **(1.20.1 only)** Mod description says that the mod is an add-on for Brewin' and Chewin' and requires Farmer's Delight
- **(1.20.1 only)** "History on Tap" advancement title uses a closer translation in 简体中文 (zh_cn) locale

### Fixed

- **(1.21.1 only)** (Regression) Froststone cheese stout looking like flaxen cheese stout
- **(1.21.1 only)** (Regression) Unused champagne texture being included in the jar
- **(1.20.1 only)** Incorrect Gut Wrecker translation in 简体中文 (zh_cn) locale

### Technical

- Both Minecraft versions are built from one branch with Stonecutter
- Gradle runs on Java 25
- **(1.20.1 only)** The mod jar includes the license, and Brewin' and Chewin' and Farmer's Delight licenses for the material used from them
- **(1.20.1 only)** Data generators are no longer included in the jar
- **(1.20.1 only)** Jar file name no longer ends with the Forge version as it did in v0.9.0.0, and the manifest has the mod version in place of it

## [v0.9.0.0] — 2026-12-31

**Target:** Minecraft 1.20.1, 1.21.1

### Added

- Froststone cheese stout advancement
- Advancements for drinks that need ingredients from other mods: "In Vino Veritas" (grapes), "Kernel of Truth" (corn) and "Spice Route" (cinnamon, ginger and raisins)
- Recipe book unlocks for compote, glühwein, Old Fashioned, vzvar, froststone cheese, froststone cheese wheel and keg from barrel recipes
- Cattails and snow fungus can be composted
- Bone meal spreads snow fungus to surrounding logs
- Қазақша (kk_kz) localisation

### Changed

- Bourbon takes charcoal in place of one corn
- "Master Brewer" advancement no longer requires kombucha, drinks from grapes and corn, spiced, vintage and challenge drinks
- "Any vintage drink" advancement renamed to "Old Ways"
- "Every vintage drink" advancement renamed to "History on Tap"
- Item, fluid, tag and advancement names in English (en_us) locale changed to Title Case (Corn Whisky, Melon Schnapps, Old Fashioned, Challenge Drinks, Master Brewer)
- Recipes that need ingredients or drinks made from ingredients from other mods only load when a loaded mod adds them
- Cattails also generate in swamp and river biomes added by other mods
- Froststone cheese fermenting temperature warm → chilly
- Compote and punch recipes no longer take nuts, bell peppers or olives
- Punch and **(1.21.1 only)** compote recipes no longer take golden apples or chorus fruit
- Croptopia rum and wine can no longer be poured back into a keg
- "On the Brew Wave" advancement no longer gives experience or shows a toast and chat message
- Clear drinks (cider, cognac, corn whisky, elderflower, gin, melon schnapps, moonshine, Old Fashioned and tequila) are less transparent in the keg
- Bourbon, froststone cheese stout, liqueur, moonshine and punch fluid colours match their textures
- Compote and glühwein are no longer tagged as fermented drinks
- Every fermenting recipe turns 1000 mB into 1000 mB (Brewin' and Chewin' parity):
  - Bitter (Liqueur 500 mB, ginger + raisins → Liqueur 1000 mB, ginger ×2 + raisins ×2; output 500 mB → 1000 mB)
  - Brandy (Cider 750 mB → 1000 mB; output 500 mB → 1000 mB)
  - Cahors (Wine 250 mB → 1000 mB; output 500 mB → 1000 mB)
  - Cider (Water 500 mB → 1000 mB; output 500 mB → 1000 mB)
  - Cognac (Wine 500 mB, grape ×2 → Wine 1000 mB, grape ×3 + charcoal; output 500 mB → 1000 mB)
  - Flaxen Cheese Stout (Vodka 250 mB, cheese wedge ×2 → Vodka 1000 mB, cheese wheel ×2; output 250 mB → 1000 mB)
  - Flying Dutchman (output 500 mB → 1000 mB)
  - Froststone Cheese Stout (Water 250 mB, cheese wedge ×2 → Water 1000 mB, cheese wheel ×2; output 250 mB → 1000 mB)
  - Grog (Rum 500 mB, sugar → Water 1000 mB, rum ×2 + sugar)
  - Gut Wrecker (Milk 250 mB → 1000 mB; output 500 mB → 1000 mB)
  - Liqueur (Honey 500 mB → 1000 mB; output 750 mB → 1000 mB)
  - Melon Schnapps from melon juice (Melon Juice 500 mB, wheat → Melon Juice 1000 mB, wheat ×2; output 750 mB → 1000 mB)
  - Melon Schnapps from water (Water 500 mB, melon slice ×2 + wheat ×2 → Water 1000 mB, melon slice ×3 + wheat; output 500 mB → 1000 mB)
  - Moonshine (Braga 500 mB → 1000 mB; output 750 mB → 1000 mB)
  - Sbiten (Beer 500 mB → 1000 mB)
  - Scarlet Cheese Stout (Beer 500 mB, cheese wedge ×2 → Beer 1000 mB, cheese wheel ×2; output 250 mB → 1000 mB)
  - Syta (Water 500 mB → 1000 mB)
  - Tequila (Water 500 mB → 1000 mB)
  - Toddy (Mead 500 mB, cinnamon + honey bottle → Mead 1000 mB, cinnamon ×2 + honey bottle ×2; output 500 mB → 1000 mB)
  - Vermouth, both kinds (Wine 500 mB → 1000 mB; output 500 mB → 1000 mB)
  - Vzvar from beer (Beer 250 mB, fruit + raisins + honey bottle → Beer 1000 mB, fruit + raisins; output 500 mB → 1000 mB)
  - Vzvar from water (Water 750 mB, fruit + raisins + honey bottle → Water 1000 mB, fruit ×2 + raisins + honey bottle)
- Drinks rebalanced to not make another drink or something else useless (excluding tipsy, intoxication):
  - Absinthe (Speed II 3:00 + Regeneration 2:00 + 30% Nausea 0:30 → Speed II 1:00 + Regeneration 0:30 + Nausea 0:20)
  - Bitter (Regeneration 2:00 + Nourishment 5:00 → Haste 1:30 + Regeneration 0:30 + Nourishment 1:00)
  - Bourbon (Resistance 2:00 + Fire Resistance 8:00 + Nourishment 3:00 → Resistance 0:20 + Fire Resistance 1:30 + Nourishment 1:00)
  - Brandy (Speed II 3:00 + Jump Boost 2:00 → Speed II 1:00 + Jump Boost 1:00)
  - Cahors (Absorption 3:00 + 80% Luck 3:00 + Nourishment 3:00 → Luck 8:00 + Nourishment 1:00)
  - Cider (Regeneration 1:00 → Speed 1:30)
  - Cognac (Resistance 3:00 + 60% Saturation + Nourishment 3:00 → Resistance 0:45 + Nourishment 1:00)
  - Compote (Nourishment 5:00 → 0:45)
  - Corn Whisky (Strength 3:00 + 80% Hunger 2:00 → Strength 0:45 + Hunger 1:30)
  - Elderflower (Jump Boost II 2:00 + 30% Luck 3:00 + 50% Speed 2:00 → Jump Boost II 0:45 + Luck 1:00)
  - Flying Dutchman (Dolphin's Grace + Bad Omen → Dolphin's Grace + Bad Omen + Mining Fatigue II + Slowness II, all 10:00)
  - Gin (Speed 3:00 + 80% Night Vision 2:00 → Speed 1:30 + Night Vision 0:30)
  - Glühwein (Fire Resistance 3:00 + Nourishment 3:00 → Fire Resistance 1:00 + Nourishment 0:45)
  - Gut Wrecker (Health Boost II 10:00 + Nausea III 3:00 + 50% Slowness 5:00 → Health Boost II + Weakness + Slowness + Hunger II, all 10:00, + Nausea 0:15; saturation modifier 2.0 → 0.2)
  - Kvass (Nourishment 5:00 → 1:30)
  - Liqueur (Sweet Heart 5:00 + 70% Regeneration 2:00 + Nourishment 5:00 → Sweet Heart 1:30 + Regeneration 0:20 + Nourishment 1:00)
  - Melon Schnapps (Saturation + Nourishment 2:00 → Nourishment 0:30; nutrition 3 → 5, saturation modifier 0.3 → 0.8)
  - Moonshine (90% Night Vision 2:00 + Speed 3:00 → Strength 2:00 + Blindness 0:10)
  - Old Fashioned (Resistance 3:00 + Strength 2:00 + Nourishment 3:00 → Resistance 0:30 + Strength 0:45 + Nourishment 1:00)
  - Rum (Raging 3:00 + Nourishment 3:00 → Raging 0:45 + Nourishment 1:00)
  - Sake (Absorption 3:00 + Nourishment 3:00 → Absorption 0:30 + Nourishment 1:00)
  - Sbiten (Haste II 8:00 + Fire Resistance 3:00 + Nourishment 8:00 → Haste II 1:00 + Fire Resistance 1:00 + Nourishment 1:00)
  - Syta (Nourishment 2:00 → Sweet Heart 0:15)
  - Tequila (Speed II 3:00 + Jump Boost II 2:00 + Weakness 3:00 + 20% Instant Damage → Speed II 1:30 + Weakness 1:30 + 20% Instant Damage)
  - Vermouth, glow berries (70% Night Vision 5:00 + 30% Glowing 5:00 → Night Vision 1:30 + Glowing 1:30)
  - Vermouth, mushroom (Health Boost 5:00 + 30% Poison 1:00 + Nourishment 5:00 → Health Boost 2:00 + 30% Poison 0:05 + Nourishment 1:00)
  - Vzvar (Nourishment 5:00 + Saturation → Nourishment 1:00 + Saturation)
  - Whisky (Resistance 3:00 + Nourishment 3:00 → Resistance 0:30 + Nourishment 1:00)
- **(1.21.1 only)** Compote, punch and flaxen cheese stout recipes no longer take fruit or grain seeds
- **(1.21.1 only)** Flying Dutchman, gin and Gut Wrecker textures slightly changed
- **(1.21.1 only)** Mod description says that the mod is an add-on for Brewin' and Chewin' and requires Farmer's Delight

### Fixed

- Bourbon or corn whisky never fermenting, as both used the same ingredients
- "Exquisite Elixir" advancement being granted by any Brewin' and Chewin' drink
- Cattail disappearing without a drop when a block is placed into it
- Cattail drops ignoring explosion decay
- Bone meal being used up on cattails that have no room to spread, and on swamp ground when no cattail grows from it
- Upper half of a placed cattail appearing with a delay
- Cattail roots being tinted by biome
- Snow fungus having the outline and shadow of a full block
- Brewin' and Chewin's "Acquired Taste" advancement being granted for compote and glühwein
- Mod logo being blurry in the mod list
- Froststone cheese wedge restoring less than the other cheese wedges (nutrition 2 → 4)
- "Old Fashioned" fluid being referred to as "Old fashion" in English (en_us) locale
- Mistakes in Русский (ru_ru) locale:
  - Brewer's Delight tab name not matching Farmer's Delight tab name
  - Challenge drinks being called exceptional
  - Froststone cheese wheels and wedge not following the names of Brewin' and Chewin' cheeses
  - Elderflower being named after the whole plant
  - "On the Brew Wave" advancement asking for beer specifically
  - Corn whisky using the wrong grammatical gender
  - Challenge drink names being in Title Case
  - "Master Brewer" advancement title missing a hyphen
  - Punctuation mistakes in "Was the Sea Calling?" and "A Waste of Good Milk" advancement descriptions
- Mistakes in Русскій дореформенный (rpr) locale:
  - Various spelling mistakes
  - Old Fashioned being called outdated, and sake being called rice vodka
  - Kelp and spider eye not matching their vanilla names in advancement descriptions
- Mistakes in 简体中文 (zh_cn) locale:
  - Missing snow fungus and froststone cheese names
  - Vintage drinks being called aged
  - Elderflower being called champagne
  - Cider having the same name as Farmer's Delight apple cider
  - Melon juice and schnapps being called honeydew ones
  - Flaxen and scarlet cheese stouts not matching the names of Brewin' and Chewin' cheeses
  - Cahors being named after the French wine, and braga after the Portuguese city
  - "On the Brew Wave" advancement asking for beer specifically
  - Flying Dutchman being the unwelcome guest instead of the player in "Was the Sea Calling?" advancement description
  - **(1.21.1 only)** Incorrect Gut Wrecker translation
- **(1.21.1 only)** (Regression) Glühwein being unobtainable, as both its recipes failed to load
- **(1.21.1 only)** Cahors kegs fermenting into cognac or stalling
- **(1.21.1 only)** No particles when bone meal grows cattails
- **(1.20.1 only)** Brandy, liqueur (and so bitter and Old Fashioned), melon schnapps from melon juice, moonshine and vzvar from water never fermenting
- **(1.20.1 only)** Compote still being unobtainable without Croptopia (incomplete fix in v0.8.2.0)
- **(1.20.1 only)** Croptopia still not being recognised as optional dependency (incomplete fix in v0.8.2.0)

### Technical

- Translation notes (`TRANSLATION_NOTES.md`) explaining wordplay, references and names that must match other mods
- Locale sync script also syncs Қазақша (kk_kz) locale
- Advancement translation keys `advancements.<name>` → `advancements.brewersdelight.<name>`
- Item tags for recipe ingredients, in place of several tags listed in each recipe: `brewersdelight:apples`, `brewersdelight:barley`, `brewersdelight:fruits`, `brewersdelight:ginger`, `brewersdelight:grapes`, `brewersdelight:vzvar_fruits` and **(1.21.1 only)** `brewersdelight:grain`
- Biome tag for cattail generation: `brewersdelight:has_cattails`
- "On the Brew Wave" and "Exquisite Elixir" advancements check tags instead of listing Brewin' and Chewin' drinks, so they may have to be earned again in existing worlds
- Drink textures are composited on top of Brewin' and Chewin's tankard texture
- Removed the empty mixin config
- Unused glass drink and pickles textures are no longer included in the jar
- CI validates the Gradle wrapper and fails when generated data is out of date
- **(1.21.1 only)** The mod jar includes the license, and Brewin' and Chewin' and Farmer's Delight licenses for the material used from them
- **(1.21.1 only)** Data generators are no longer included in the jar
- **(1.21.1 only)** CI runs separately per branch
- **(1.20.1 only)** CI no longer builds Brewin' and Chewin' from source

## [v0.8.2.0] — 2026-11-04

**Target:** Minecraft 1.20.1, 1.21.1

### Changed

- Recipes using grapes, ginger, barley or cherries accept more tag spellings
- Vzvar and glühwein from apples recipes accept vanilla apples

### Fixed

- Froststone cheese missing from Brewin' and Chewin' cheese tags and not being mineable with knives
- Ripe froststone cheese wheel dropping nothing when broken
- Crafting Old fashioned creating extra tankards
- Froststone cheese stout missing fermenting recipe
- (Regression) Sake item using glass variant texture
- **(1.21.1 only)** Froststone cheese dupe (cutting board turns one froststone cheese wheel into 8 wedges, and 4 wedges craft back into a wheel)
- **(1.21.1 only)** (Regression) Cattail not being plantable on flooded farmland (caused by NeoForge behaviour change)
- **(1.20.1 only)** Froststone cheese cutting recipe not loading
- **(1.20.1 only)** Glühwein from apples recipe using empty `forge:fruits/apples` tag
- **(1.20.1 only)** Punch and compote being unobtainable without Croptopia
- **(1.20.1 only)** Croptopia not being recognised as optional dependency

### Technical

- Recipe id `brewersdelight:frostsone_cheese_wheel_from_wedges` → `brewersdelight:froststone_cheese_wheel_from_wedges`
- New recipe type `brewersdelight:cocktail`

## [v0.8.1.1] — 2026-10-22

**Target:** Minecraft 1.20.1

### Fixed

- Game crashing without Croptopia installed
- Froststone cheese fluid display pointing at a missing item
- `forge:cattail` tag failing to load unless every listed mod was installed
- Croptopia wine and rum pouring recipes logging errors without Croptopia installed

## [v0.8.1] — 2026-10-17

**Target:** Minecraft 1.20.1, 1.21.1

### Fixed

- Cattail loot table not loading
- Snow fungus and unripe froststone cheese wheel missing loot tables
- Snow fungus and froststone cheese fluid missing translation strings

## [v0.8.0] — 2026-10-17

**Target:** Minecraft 1.20.1, 1.21.1

### Added

- Minecraft 1.21.1 NeoForge support
- Snow fungus
- Froststone cheese
- Froststone Cheese Stout
- **(1.21.1 only)** Snow fungus also generates in the three windswept biomes
- **(1.21.1 only)** Elderflower can also be fermented with chorus flowers and spore blossoms
- **(1.21.1 only)** Gut Wrecker can also be fermented with pufferfish

### Changed

- Cattail stem tinting depending on biome grass colour

### Removed

- Croptopia water bottle pouring recipe

## [v0.7.2] — 2026-07-07

**Target:** Minecraft 1.20.1

### Added

- Bonemealing an existing cattail occasionally spreads cattails to neighbouring blocks, if cattail can live there
- Bonemealing ground underwater in swamps and mangrove swamps can naturally spawn cattails with 1/8 chance

### Changed

- Cattails can no longer survive when bottom half is exposed to air or top half is submerged in water

## [v0.7.1] — 2026-07-05

**Target:** Minecraft 1.20.1

### Added

- Cattails, which generate in river and swamp biomes in shallow water

### Fixed

- Melon slices being added to `brewersdelight:melons` instead of `forge:melons` tag

## [v0.7.0] — 2026-07-03

**Target:** Minecraft 1.20.1

### Added

- Vanilla melon slices to `brewersdelight:melons` tag
- Drinks:
  - Absinthe
  - Bitter
  - Glühwein
  - Grog
  - Punch
  - Toddy
  - Vermouth mushroom variant
- Recipes:
  - Whisky from barley
  - Sbiten from cinnamon
- Recipe book unlocks for fermenting recipes, except vzvar

### Changed

- Renamed martini to vermouth
- Renamed champagne to elderflower
- Tipsy/intoxication duration on every drink scaled down (tipsy 2:00–32:00 → 1:30–4:00, intoxication 1:30–24:00 → 1:15–3:30), tipsy strength now I–IV depending on the drink
- Nourishment effect added to many alcoholic buff drinks to offset intoxication
- Comfort removed from glow berry vermouth
- Comfort replaced with Nourishment
- Some fluids recoloured to closer resemble real-life counterparts
- Most drink item textures updated to match average colour to new fluid colours
- Effects (excluding tipsy, intoxication):
  - Bourbon (Fire Resistance + Regeneration → Resistance + Fire Resistance + Nourishment)
  - Braga (Strength + Slowness → none; nutrition 6 → 4)
  - Brandy (Regeneration + Fire Resistance → Speed II + Jump Boost)
  - Cahors (Absorption II + Instant Health + Weakness → Absorption + Luck + Nourishment)
  - Cider (Regeneration II → Regeneration)
  - Cognac (Resistance II + Regeneration + Saturation + Slowness → Resistance + Saturation + Nourishment)
  - Compote (Instant Health + Absorption → Nourishment)
  - Corn whisky (Strength II + Hunger → Strength + Hunger)
  - Flaxen Cheese Stout (Nausea VI 7:00 → Nausea 1:30, Blindness 3:30 → 1:00)
  - Gut Wrecker (Nausea 5:00 → 3:00)
  - Kvass (Haste → Nourishment)
  - Liqueur (Regeneration II + Health Boost → Sweet Heart + Regeneration + Nourishment)
  - Melon schnapps (Strength + Hunger → Saturation + Nourishment; +nutrition 3)
  - Moonshine (Health Boost II + Night Vision → Night Vision + Speed)
  - Old fashioned (Strength + Regeneration II + Luck → Resistance + Strength + Nourishment)
  - Rum (Strength II + Water Breathing + Nausea → Raging + Nourishment)
  - Sake (Absorption + Saturation → Absorption + Nourishment)
  - Sbiten (Haste II + Fire Resistance + Health Boost → Haste II + Fire Resistance + Nourishment)
  - Scarlet Cheese Stout (Nausea VI 7:00 → Nausea 1:30, Blindness 3:30 → 1:00)
  - Syta (Comfort + Regeneration + Speed → Nourishment)
  - Tequila (Speed II + Jump Boost II + Instant Damage → Speed II + Jump Boost II + Instant Damage + Weakness)
  - Vermouth, glow berries (Comfort → Glowing + Night Vision)
  - Vermouth, mushroom (Comfort → Health Boost + brief Poison + Nourishment)
  - Vzvar (Comfort + Regeneration + Absorption + Saturation → Nourishment + Saturation)
  - Whisky (Resistance + Fire Resistance + Weakness → Resistance + Nourishment)
- Recipes:
  - Bourbon (Water 1000 mB, 8 min, normal temp, `forge:seeds/corn` ×2 + apple ×2 → Water 1000 mB, 16 min, warm temp, `forge:crops/corn` ×4)
  - Brandy (Water 1000 mB, 8 min, normal temp → Cider 750 mB, 16 min, warm temp; output 1000 mB → 500 mB)
  - Cahors (Wine 250 mB, grape ×4 → grape ×2 + sugar ×2)
  - Cognac (Wine 250 mB, 8 min, normal temp, grape ×2 + apple ×2 → Wine 500 mB, 16 min, warm temp, grape ×2)
  - Compote (apple ×4 → `forge:fruits` tag ×4)
  - Corn whisky (8 min, `forge:vegetables/corn` ×4 → 4 min, `forge:crops/corn` ×4)
  - Elderflower (grape ×2 + flowers ×2, normal temp → flowers ×2 + sugar ×2, chilly temp)
  - Gut Wrecker (Milk 500 mB → 250 mB; output 1000 mB → 500 mB)
  - Melon schnapps from melon juice (Melon juice 250 mB, 8 min → Melon juice 500 mB, 4 min; output 500 mB → 750 mB)
  - Melon schnapps from water (8 min → 4 min)
  - Moonshine (Braga 250 mB, 8 min, `forge:vegetables/corn` ×2 + sugar ×2 → Braga 500 mB, 4 min, `forge:crops/corn` ×2 + sugar ×2; output 500 mB → 750 mB)
  - Old fashioned (vodka + bourbon + tequila + whisky → bourbon or whisky + sugar + bitter; output ×4 → ×2)
  - Rum (sugar cane ×3 → ×4)
  - Rum from molasses (Croptopia molasses ×3, normal temp → `forge:molasses` tag ×3, warm temp)
  - Sake (normal temp → chilly temp)
  - Scarlet Cheese Stout (Beer 250 mB → 500 mB)
  - Syta (8 min → 4 min)
  - Tequila (Vodka 500 mB, cactus ×2 + fruit → Water 500 mB, cactus ×4)
  - Vermouth, glow berries (Wine 250 mB → 500 mB)
  - Vermouth, mushroom (Wine 250 mB → 500 mB)
  - Vzvar from beer (output 750 mB → 500 mB)
  - Whisky (8 min, normal temp → 16 min, warm temp)

### Fixed

- Typo in "Fermented drinks" tag in Русский (ru_ru) locale ("Ферментитрованные напитки" → "Ферментированные напитки")
- "Old fashioned" item being referred to as "Old fashion"
- Brewer's Delight resources datapack missing the name and showing as incompatible in the datapack selection menu

### Removed

- All glass drink variants
- Fluids:
  - Red Wine
  - White Wine

### Technical

- `brewersdelight:absinthe` item id, fluid id and translation key added
- `brewersdelight:bitter` item id, fluid id and translation key added
- `brewersdelight:gluhwein` item id, fluid id and translation key added
- `brewersdelight:grog` item id, fluid id and translation key added
- `brewersdelight:punch` item id, fluid id and translation key added
- `brewersdelight:toddy` item id, fluid id and translation key added
- `brewersdelight:vermouth_mushroom` item id, fluid id and translation key added
- `brewersdelight:champagne` item id, fluid id and translation key renamed to `brewersdelight:elderflower`
- `brewersdelight:martini` item id, fluid id and translation key renamed to `brewersdelight:vermouth_glow_berries`
- `brewersdelight:old_fashion` item id, fluid id and translation key renamed to `brewersdelight:old_fashioned`
- `brewersdelight:braga_glass` item id removed
- `brewersdelight:brandy_glass` item id removed
- `brewersdelight:gin_glass` item id removed
- `brewersdelight:kvass_glass` item id removed
- `brewersdelight:liqueur_glass` item id removed
- `brewersdelight:martini_glass` item id removed
- `brewersdelight:melon_schnapps_glass` item id removed
- `brewersdelight:old_fashion_glass` item id removed
- `brewersdelight:sake_glass` item id removed
- `brewersdelight:tequila_glass` item id removed
- `brewersdelight:whisky_glass` item id removed
- `brewersdelight:red_wine` fluid id removed
- `brewersdelight:white_wine` fluid id removed

## [v0.7.0-b1] — 2026-06-25

**Target:** Minecraft 1.20.1

### Added

- Rum
- Croptopia rum support
- Farmer's Delight melon juice support
- Melon schnapps from melon juice recipe
- Melon juice, red wine and white wine fluids
- Drinks now give intoxication effect where applicable
- Translation strings for melon juice and three wine fluids for Русскій дореформенный (rpr) locale
- Advancements for obtaining challenge drinks:
  - Flying Dutchman
  - Gut Wrecker
- Old fashion glass variant crafting recipe
- Glass variants for drinks:
  - Braga
  - Brandy
  - Gin
  - Kvass
  - Liqueur
  - Martini
  - Melon schnapps
  - Old fashion
  - Sake
  - Tequila
  - Whisky
- Rum from Croptopia molasses fermenting recipe
- Croptopia water bottle pouring recipe

### Changed

- Replaced every instance of "beverage" with more appropriate "drink"
- Русскій дореформенный (rpr) locale mostly rewritten to remove hypercorrection and provide better overall styling for its time period
- Brandy tankard texture to add more colour variety, similar to its glass variant
- Increased fermenting temperatures:
  - Flaxen Cheese Stout (normal → warm)
  - Gut Wrecker (normal → warm)
  - Scarlet Cheese Stout (warm → hot)
- Recipes:
  - Cider (Water 1000 mB, 8 min → Water 500 mB, 16 min; output 1000 mB → 500 mB)
  - Compote (apple ×3 → apple ×4 + sugar)
  - Melon schnapps from water (Water 1000 mB → 500 mB; output 1000 mB → 500 mB)
  - Scarlet Cheese Stout (Water → Beer)
  - Vzvar from beer (Beer 500 mB → 250 mB; output 1000 mB → 750 mB)
  - Vzvar from water (Water 1000 mB → 750 mB)
- Tipsy strength I–VI → I, except both cheese stouts (II) and Gut Wrecker (V), duration 1:00–20:00 → 2:00–32:00; syta and vzvar no longer give it
- Effects of all drinks except cider and the challenge drinks (excluding tipsy, intoxication):
  - Bourbon (Fire Resistance → Fire Resistance + Regeneration)
  - Braga (Strength + Speed → Strength + Slowness; +nutrition 6)
  - Brandy (Water Breathing → Regeneration + Fire Resistance)
  - Cahors (Invisibility + Regeneration III → Absorption II + Instant Health + Weakness)
  - Champagne (Jump Boost II → Jump Boost II + Luck + Speed)
  - Cognac (Resistance III → Resistance II + Regeneration + Saturation + Slowness)
  - Compote (Instant Health + Absorption 3:00 → Instant Health + 50% Absorption 2:00; +nutrition 4)
  - Corn whisky (Levitation II → Strength II + Hunger)
  - Gin (Speed II → Speed + Night Vision)
  - Kvass (Instant Health → Haste)
  - Liqueur (Regeneration II → Regeneration II + Health Boost)
  - Martini (Comfort II → Comfort)
  - Melon schnapps (Strength II + Blindness → Strength + Hunger)
  - Moonshine (Health Boost III → Health Boost II + Night Vision)
  - Old fashion (Strength II + Fire Resistance + Resistance II + Speed II → Strength + Regeneration II + Luck)
  - Sake (Absorption II → Absorption + Saturation)
  - Sbiten (Haste II → Haste II + Fire Resistance + Health Boost; nutrition 6 → 4)
  - Syta (Comfort → Comfort + Regeneration + Speed; +nutrition 2)
  - Tequila (Resistance II + Speed II → Speed II + Jump Boost II + Instant Damage)
  - Vzvar (Comfort + Regeneration → Comfort + Regeneration + Absorption + Saturation; +nutrition 5)
  - Whisky (Strength II → Resistance + Fire Resistance + Weakness)

### Fixed

- Game crashing due to missing registry entries when Forge decides to load Brewin' and Chewin' or Farmer's Delight after Brewer's Delight
- Pouring recipes not displaying output item icons
- Missing translation string for wine fluid
- Drinks never being able to refill kegs
- Vzvar from beer fermenting recipe not loading
- Vzvar from beer recipe using incorrect ingredients (bread ×4 → fruit + raisins + honey bottle)
- Incorrect fluid colours (Hex colour code ordering RGBA → ARGB)
- Drinks without fermenting recipes missing pouring recipe
- Flying Dutchman recipe requiring items with non-existent `forge:fruits/apple` tag instead of apples
- (Regression) Drinks not giving tipsy effect

### Removed

- Unfinished drinks from v0.7.0-a1, except rum

### Technical

- `brewersdelight:any_challenge_beverage` advancement id renamed to `brewersdelight:any_challenge_drink`
- `brewersdelight:any_vintage_beverage` advancement id renamed to `brewersdelight:any_vintage_drink`
- `brewersdelight:every_beverage` advancement id renamed to `brewersdelight:every_drink`
- `brewersdelight:every_challenge_beverage` advancement id renamed to `brewersdelight:every_challenge_drink`
- `brewersdelight:every_vintage_beverage` advancement id renamed to `brewersdelight:every_vintage_drink`
- `brewersdelight:challenge_beverages` item tag renamed to `brewersdelight:challenge_drinks`
- `brewersdelight:vintage_beverages` item tag renamed to `brewersdelight:vintage_drinks`

## [v0.7.0-a1] (former v0.7.0-pre) — 2025-11-09

**Target:** Minecraft 1.20.1

### Added

- Fluids for every beverage (Brewin' and Chewin' v3.0 support)
- Recipe datagen
- Русский (ru_ru) translation for all tags
- Croptopia wine support
- Wine fermenting recipe
- 33 unfinished drinks

### Changed

- Most fermenting temperatures warm → normal
- Sbiten fermenting temperature hot → warm
- Flying Dutchman fermenting temperature frigid → chilly
- Martini effect changed from satisfaction II to comfort II, syta effect from satisfaction to comfort
- Fermenting times 10 min → 8 min (sbiten 20 min → 16 min, vzvar from beer 10 min → 4 min)
- Recipes (one drink is 250 mB):
  - Flying Dutchman (output ×4 → 500 mB)
  - Gin (Vodka ×1 → 1000 mB; output ×2 → 1000 mB)
  - Gut Wrecker (Water 1000 mB → Milk 500 mB)
  - Kvass (wheat + wheat bread + honeycomb → wheat ×2 + honeycomb)
  - Liqueur (honey bottle ×1 → Honey 500 mB; output ×4 → 750 mB)
  - Sbiten (Beer ×1 → 500 mB; output ×2 → 1000 mB)
  - Scarlet Cheese Stout (Vodka ×1 → Water 250 mB)
  - Syta (Water 1000 mB → 500 mB)
  - Tequila (Vodka ×1 → 500 mB; output ×2 → 1000 mB)

### Removed

- `brewersdelight:beverages` item tag in favour of Brewin' and Chewin' "Fermented Drinks" tag
- Tipsy level tooltips, as Brewin' and Chewin' v3.0 shows tipsy like any other effect

## [v0.6.2] — 2025-03-28

**Target:** Minecraft 1.20.1

### Added

- Full datagen coverage for advancements with non-specific criteria.
- `brewersdelight:challenge_beverages` and `brewersdelight:vintage_beverages` item tags.
- Tipsy VII–X effect tooltips.
- Tipsy I–III effect tooltip translations for Русский (ru_ru) and Русскій дореформенный (rpr) locales.
- 简体中文 (zh_cn) localisation.

### Changed

- Brewer's Delight tab name updated for Русский (ru_ru) and Русскій дореформенный (rpr) to better match Farmer's Delight tab name.
- Experience for "On the Brew Wave" 0 → 100, and for "Exquisite Elixir" and "Any vintage beverage" 50 → 100.

### Fixed

- Inconsistencies between advancement names and their criteria.

## [v0.6.1] — 2025-02-13

**Target:** Minecraft 1.20.1

### Added

- `brewersdelight:beverages` item tag, listing every beverage both from Brewer's Delight and Brewin' and Chewin'.

### Fixed

- Gut Wrecker recipe being inconsistent with the texture.
- Keg from barrel recipe using `minecraft:barrel` as tag.
- Duplicate keg from barrel recipe.

## [v0.6.0] — 2025-02-08

**Target:** Minecraft 1.20.1

### Added

- Beverages:
  - Compote.
  - Flying Dutchman.
  - Gut Wrecker.
  - Old fashion.
  - Syta.
  - Vzvar.
- Advancement "Any vintage beverage".
- Advancement "Every vintage beverage".
- Datagen for models.
- Recipe for turning barrels into kegs.
- Display of tipsy effect levels IV–VI on hover.

### Changed

- Effects:
  - Kvass now increases duration of tipsy effect if it is already applied (spam healing with it while under effects of other beverages now has consequences).
  - Level and duration of speed effect given by braga reduced to level I and 2 minutes (because it was a cheap speed II potion).
  - Duration of strength effect given by braga reduced to 1 minute (because it was a cheap strength potion).
  - Potency and duration of tipsy effect given by braga increased to level II and 3 minutes.
  - Level of speed given by gin reduced to II.
  - Duration of strength given by melon schnapps reduced to 1 minute (overshadowed strength potions).
  - Duration of blindness given by melon schnapps reduced to 30 seconds ("blind rage" it gave is useless).
  - Level and duration of absorption effect given by sake reduced to level II and 6 minutes.
  - Potency and duration of tipsy effect given by sake increased to level III and 5 minutes.
  - Potency and duration of tipsy effect given by tequila increased to level VI and 20 minutes.
  - Duration of regeneration effect given by cahors decreased to 30 seconds.
  - Duration of jump boost effect given by champagne reduced to 2 minutes (overshadowed jump boost potions).
  - Potency of tipsy effect given by cahors increased to level V.
  - Potency of tipsy effect given by cognac increased to level V.
  - Duration of tipsy effect given by flaxen cheese stout increased to 12 minutes.
  - Duration of tipsy effect given by scarlet cheese stout increased to 14 minutes.
  - Duration of strength given by whisky reduced to 1 minute.
  - Changed effect given by martini to satisfaction II.
  - Rounded duration of tipsy effect for some beverages to preset values.
- Amount of experience given by flaxen cheese stout advancement reduced from 50 to 25.
- Amount of experience given by scarlet cheese stout advancement reduced from 50 to 25.

### Fixed

- Cahors giving impossible invisibility level II effect.

## [v0.5.2] — 2024-11-03

**Target:** Minecraft 1.20.1

### Changed

- Advancements "On the Brew Wave" and "Master brewer" now also count Brewin' and Chewin' beverages; Dread Nog, Steel Toe Stout and Withering Dross count as challenge beverages.

### Removed

- Minecraft 1.18.2 support.

## [v0.5.1] — 2024-11-02

**Target:** Minecraft 1.18.2, 1.20.1

### Added

- Advancement "On the Brew Wave" for brewing any beverage.
- Advancement "Master brewer" ("Legendary brewer" on 1.18.2) for brewing every beverage.
- **(1.20.1 only)** Scarlet Cheese Stout.
- **(1.20.1 only)** Advancement "Exquisite Elixir" for brewing any challenge beverage.
- **(1.20.1 only)** Advancement for brewing Scarlet Cheese Stout.
- **(1.20.1 only)** Advancement "Legendary brewer" for brewing every challenge beverage.

### Changed

- **(1.20.1 only)** Increased temperature for most fermenting recipes to warm.
- **(1.20.1 only)** Increased result of fermenting recipes - everything using water or honey results in 4, anything else 2, except challenge beverages that only result in one.
- **(1.20.1 only)** Sbiten ingredient requirements set to honey block and wheat instead of two honey bottles.
- **(1.20.1 only)** Cheese Stout renamed to Flaxen Cheese Stout.
- **(1.20.1 only)** Flaxen Cheese Stout liquid requirement changed to vodka instead of milk.
- **(1.20.1 only)** Advancement "Why did you brew \*that\*?!" id changed from `brewersdelight:cheese_stout` to `brewersdelight:flaxen_cheese_stout`, and its description updated to match.

### Fixed

- **(1.20.1 only)** Fermenting recipes not loading properly.
- **(1.20.1 only)** Creative mode tab translation key displaying as raw string.

## [v0.5.0] — 2024-11-01

**Target:** Minecraft 1.18.2, 1.20.1

### Added

- Minecraft 1.20.1 support.
- Beverages:
  - Tequila.
  - Cheese Stout.
- Advancement for brewing cheese stout.

### Changed

- Recipes:
  - Sake - added `minecraft:water_bucket` liquid requirement.
  - Cahors - added `italian_delight:sweet_berry_wine` liquid requirement.
- Beverages:
  - Braga's tipsy effect strength set to I, duration set to 2 minutes.
  - Braga's effect set to strength for 2 minutes, speed II for 3 minutes.
  - Brandy's tipsy effect strength set to II, duration set to 4 minutes.
  - Brandy's effect set to water breathing for 3 minutes.
  - Cider's tipsy effect strength set to II, duration set to 3 minutes.
  - Cider's effect set to regeneration II for 1 minute.
  - Gin's tipsy effect strength set to III, duration set to 5 minutes.
  - Gin's effect set to speed III for 4 minutes.
  - Kvass no longer gives tipsy effect.
  - Kvass' effect set to instant health.
  - Kvass' nutrition set to 3, saturation modifier to 0.1.
  - Liqueur's tipsy effect strength set to III, duration set to 4 minutes.
  - Liqueur's effect set to regeneration II for 3 minutes.
  - Martini's tipsy effect strength set to II, duration set to 2 minutes.
  - Martini's effect set to comfort for 2 minutes.
  - Melon schnapps' tipsy effect strength set to II, duration set to 15 minutes.
  - Melon schnapps' effect set to blindness for 3 minutes, strength II for 3 minutes.
  - Sake's tipsy effect strength set to I, duration set to 4 minutes.
  - Sake's effect set to absorption III for 8 minutes.
  - Sbiten's tipsy effect strength set to I, duration set to 2 minutes.
  - Sbiten's effect set to haste II for 8 minutes.
  - Sbiten's nutrition set to 6, saturation modifier to 0.3.
  - Whisky's tipsy effect strength set to III, duration set to 19 minutes.
  - Whisky's effect set to strength II for 7 minutes.
  - Bourbon's tipsy effect strength set to III, duration set to 11 minutes.
  - Bourbon's effect set to fire resistance for 8 minutes.
  - Corn whisky's tipsy effect strength set to II, duration set to 8 minutes.
  - Corn whisky's effect set to levitation II for 1 minute.
  - Moonshine's tipsy effect strength set to III, duration set to 20 minutes.
  - Moonshine's effect set to health boost III for 5 minutes.
  - Cahors' tipsy effect strength set to I, duration set to 1 minute.
  - Cahors' effect set to invisibility II for 2 minutes, regeneration III for 2 minutes.
  - Champagne's tipsy effect strength set to I, duration set to 1 minute.
  - Champagne's effect set to jump boost II for 3 minutes.
  - Cognac's tipsy effect strength set to II, duration set to 17 minutes.
  - Cognac's effect set to resistance III for 4 minutes.

### Fixed

- Beverages not giving appropriate potion effects after drinking.
- Beverages stacking up to 64 instead of 16.
- Beverages not giving empty tankard back after drinking.

## [v0.4.0] — 2024-10-28

**Target:** Minecraft 1.18.2

### Added

- Logo in readme.

### Changed

- Replaced placeholder texture in logo.
- Textures:
  - Brandy.
  - Cider.
  - Gin.
  - Kvass.
  - Liqueur.
  - Martini.
  - Melon schnapps.
  - Sake.
  - Whisky.
  - Bourbon.
  - Corn whisky.
  - Moonshine.
  - Cahors.
  - Cognac.

## [v0.3.0] — 2024-10-28

**Target:** Minecraft 1.18.2

### Changed

- Textures:
  - Braga.
  - Brandy.
  - Cider.
  - Gin.
  - Kvass.
  - Liqueur.
  - Martini.
  - Melon schnapps.
  - Sake.
  - Sbiten.
  - Whisky.
  - Bourbon.
  - Corn whisky.
  - Moonshine.
  - Cahors.
  - Champagne.
  - Cognac.

## [v0.2.0] — 2024-10-27

**Target:** Minecraft 1.18.2

### Added

- Corn Delight compatibility beverages:
  - Bourbon.
  - Corn whisky.
  - Moonshine.
- Italian Delight compatibility beverages:
  - Cahors.
  - Champagne.
  - Cognac.

### Changed

- Recipes:
  - Braga - replaced `minecraft:bread` item with `forge:bread` tag.
  - Brandy - replaced `minecraft:sweet_berries` item with `forge:berries` tag.
  - Gin - replaced `minecraft:wheat_seeds` item with `forge:seeds/wheat` tag; `minecraft:sweet_berries` item with `forge:berries` tag; `minecraft:water_bucket` with `brewinandchewin:vodka`.
  - Kvass - replaced `minecraft:wheat` item with `forge:grain/wheat` tag; `minecraft:bread` item with `forge:bread/wheat` tag.
  - Liqueur - replaced `minecraft:sweet_berries` item with `forge:berries` tag; `minecraft:water_bucket` with `minecraft:honey_bottle`.
  - Martini from glow berries - replaced `minecraft:water_bucket` with `italian_delight:sweet_berry_wine`.
  - Martini from mushroom - replaced `minecraft:brown_mushroom` item with `forge:mushrooms` tag; `minecraft:water_bucket` with `italian_delight:sweet_berry_wine`.
  - Melon schnapps - replaced `minecraft:wheat` item with `forge:grain/wheat` tag.
  - Sake - replaced `farmersdelight:rice` item with `forge:grain/rice` tag, removed liquid.
  - Whisky - replaced `minecraft:wheat` item with `forge:grain/wheat` tag.
- Localisations:
  - Русскій дореформенный (rpr).

## [v0.1.0] — 2024-10-26

**Target:** Minecraft 1.18.2

### Added

- Brewer's Delight creative tab (group).
- Beverages:
  - Braga.
  - Brandy.
  - Cider.
  - Gin.
  - Kvass.
  - Liqueur.
  - Martini.
  - Melon schnapps.
  - Sake.
  - Sbiten.
  - Whisky.
- Localisations:
  - English (en_us).
  - Русский (ru_ru).
  - Русскій дореформенный (rpr).
