package pupkin.brewersdelight.misc;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import umpaz.brewinandchewin.common.registry.BnCEffects;
import vectorwing.farmersdelight.common.registry.ModEffects;

//~ if <1.21 'alwaysEdible()' -> 'alwaysEat()', 'saturationModifier(' -> 'saturationMod(' as _
public class BrewersProperties
{
	public static final int
			BRIEF_DURATION = 300, QUICK_DURATION = 400, VERY_SHORT_DURATION = 600,
			SHORT_DURATION = 900, MEDIUM_DURATION = 1200, MODERATE_DURATION = 1800,
			EXTENDED_DURATION = 2400, PROLONGED_DURATION = 9600, VERY_LONG_DURATION = 12000;
	
	// Food
	public static final FoodProperties
			FROSTSTONE_CHEESE_WEDGE = (new FoodProperties.Builder())
			.nutrition(4)
			.saturationModifier(1.0F)
			.build(),
	
	//  Bases / fillers
	BRAGA = light(new FoodProperties.Builder().alwaysEdible().nutrition(4).saturationModifier(0.2F)).build(),
			GROG = light(new FoodProperties.Builder().alwaysEdible()).build(),
			PUNCH = light(new FoodProperties.Builder().alwaysEdible()).build(),
			TODDY = light(new FoodProperties.Builder().alwaysEdible()
			                                          .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, VERY_SHORT_DURATION, 0), 1.0F)).build(),
			WINE = light(new FoodProperties.Builder().alwaysEdible()).build(),
	//		RED_WINE = light(new FoodProperties.Builder().alwaysEdible()).build(), // TODO
	//		WHITE_WINE = light(new FoodProperties.Builder().alwaysEdible()).build(), // TODO
	
	//  Utility (no tipsy)
	KVASS = new FoodProperties.Builder().alwaysEdible()
	                                    .effect(() -> nourish(MODERATE_DURATION), 1.0F).nutrition(3).saturationModifier(0.3F).build(),
			COMPOTE = new FoodProperties.Builder().alwaysEdible()
			                                      .effect(() -> nourish(SHORT_DURATION), 1.0F).nutrition(4).saturationModifier(0.3F).build(),
			GLUHWEIN = new FoodProperties.Builder().alwaysEdible()
			                                       .effect(() -> new MobEffectInstance(MobEffects.FIRE_RESISTANCE, MEDIUM_DURATION, 0), 1.0F)
			                                       .effect(() -> nourish(SHORT_DURATION), 1.0F).nutrition(3).saturationModifier(0.4F).build(),
			MELON_SCHNAPPS = light(new FoodProperties.Builder().alwaysEdible()
			                                                   .effect(() -> nourish(VERY_SHORT_DURATION), 1.0F).nutrition(5).saturationModifier(0.8F)).build(),
	
	//  Cheap convenience (potion-clones)
	BRANDY = medium(new FoodProperties.Builder().alwaysEdible()
	                                            .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, MEDIUM_DURATION, 1), 1.0F)
	                                            .effect(() -> new MobEffectInstance(MobEffects.JUMP, MEDIUM_DURATION, 0), 1.0F)).build(),
			CIDER = light(new FoodProperties.Builder().alwaysEdible()
			                                          .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, MODERATE_DURATION, 0), 1.0F)).build(),
			CORN_WHISKY = medium(new FoodProperties.Builder().alwaysEdible()
			                                                 .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, SHORT_DURATION, 0), 1.0F)
			                                                 .effect(() -> new MobEffectInstance(MobEffects.HUNGER, MODERATE_DURATION, 0), 1.0F)).build(),
			ELDERFLOWER = light(new FoodProperties.Builder().alwaysEdible()
			                                                .effect(() -> new MobEffectInstance(MobEffects.JUMP, SHORT_DURATION, 1), 1.0F)
			                                                .effect(() -> new MobEffectInstance(MobEffects.LUCK, MEDIUM_DURATION, 0), 1.0F)).build(),
			GIN = medium(new FoodProperties.Builder().alwaysEdible()
			                                         .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, MODERATE_DURATION, 0), 1.0F)
			                                         .effect(() -> new MobEffectInstance(MobEffects.NIGHT_VISION, VERY_SHORT_DURATION, 0), 1.0F)).build(),
			VERMOUTH_GLOW = medium(new FoodProperties.Builder().alwaysEdible()
			                                                   .effect(() -> new MobEffectInstance(MobEffects.GLOWING, MODERATE_DURATION, 0), 1.0F)
			                                                   .effect(() -> new MobEffectInstance(MobEffects.NIGHT_VISION, MODERATE_DURATION, 0), 1.0F)).build(),
			VERMOUTH_MUSHROOM = medium(new FoodProperties.Builder().alwaysEdible()
			                                                       .effect(() -> new MobEffectInstance(MobEffects.HEALTH_BOOST, EXTENDED_DURATION, 0), 1.0F) // the leftover effect
			                                                       .effect(() -> new MobEffectInstance(MobEffects.POISON, 100, 0), 0.3F)
			                                                       .effect(() -> nourish(MEDIUM_DURATION), 1.0F)).build(),
	
	//  Tradeoff (strong buff + redirect)
	ABSINTHE = strong(new FoodProperties.Builder().alwaysEdible()
	                                              .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, MEDIUM_DURATION, 1), 1.0F)
	                                              .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, VERY_SHORT_DURATION, 0), 1.0F)
	                                              .effect(() -> new MobEffectInstance(MobEffects.CONFUSION, QUICK_DURATION, 0), 1.0F)).build(), // brief wormwood gimmick
			MOONSHINE = spirit(new FoodProperties.Builder().alwaysEdible() // tipsy is most of the cost
			                                               .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, EXTENDED_DURATION, 0), 1.0F)
			                                               .effect(() -> new MobEffectInstance(MobEffects.BLINDNESS, 200, 0), 1.0F)).build(), // badly distilled
			TEQUILA = strong(new FoodProperties.Builder().alwaysEdible()
			                                             .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, MODERATE_DURATION, 1), 1.0F)
			                                             .effect(() -> new MobEffectInstance(MobEffects.WEAKNESS, MODERATE_DURATION, 0), 1.0F) // can't fight
			                                             .effect(() -> new MobEffectInstance(MobEffects.HARM, 1, 0),
			                                                     0.2F)).build(), // cacti don't, in fact, dissolve in water completely. xd
	
	//  Clean buff (no-potion effect + Nourishment)
	BITTER = medium(new FoodProperties.Builder().alwaysEdible()
	                                            .effect(() -> new MobEffectInstance(MobEffects.DIG_SPEED, MODERATE_DURATION, 0), 1.0F)
	                                            .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, VERY_SHORT_DURATION, 0), 1.0F)
	                                            .effect(() -> nourish(MEDIUM_DURATION), 1.0F)).build(),
			BOURBON = strong(new FoodProperties.Builder().alwaysEdible()
			                                             .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, QUICK_DURATION, 0), 1.0F)
			                                             .effect(() -> new MobEffectInstance(MobEffects.FIRE_RESISTANCE, MODERATE_DURATION, 0), 1.0F)
			                                             .effect(() -> nourish(MEDIUM_DURATION), 1.0F)).build(),
			CAHORS = strong(new FoodProperties.Builder().alwaysEdible()
			                                            .effect(() -> new MobEffectInstance(MobEffects.LUCK, PROLONGED_DURATION, 0), 1.0F)
			                                            .effect(() -> nourish(MEDIUM_DURATION), 1.0F)).build(),
			COGNAC = strong(new FoodProperties.Builder().alwaysEdible()
			                                            .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, SHORT_DURATION, 0), 1.0F)
			                                            .effect(() -> nourish(MEDIUM_DURATION), 1.0F)).build(),
			LIQUEUR = strong(new FoodProperties.Builder().alwaysEdible()
			                                             .effect(() -> new MobEffectInstance(BnCEffects.SWEET_HEART, MODERATE_DURATION, 0), 1.0F)
			                                             .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, QUICK_DURATION, 0), 1.0F)
			                                             .effect(() -> nourish(MEDIUM_DURATION), 1.0F)).build(),
			RUM = strong(new FoodProperties.Builder().alwaysEdible()
			                                         .effect(() -> new MobEffectInstance(BnCEffects.RAGING, SHORT_DURATION, 0), 1.0F)
			                                         .effect(() -> nourish(MEDIUM_DURATION), 1.0F)).build(),
			SAKE = strong(new FoodProperties.Builder().alwaysEdible()
			                                          .effect(() -> new MobEffectInstance(MobEffects.ABSORPTION, VERY_SHORT_DURATION, 0), 1.0F)
			                                          .effect(() -> nourish(MEDIUM_DURATION), 1.0F)).build(),
			WHISKY = strong(new FoodProperties.Builder().alwaysEdible()
			                                            .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, VERY_SHORT_DURATION, 0), 1.0F)
			                                            .effect(() -> nourish(MEDIUM_DURATION), 1.0F)).build(),
	
	// Cocktails
	OLD_FASHIONED = strong(new FoodProperties.Builder().alwaysEdible()
	                                                   .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, VERY_SHORT_DURATION, 0), 1.0F)
	                                                   .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, SHORT_DURATION, 0), 1.0F)
	                                                   .effect(() -> nourish(MEDIUM_DURATION), 1.0F)).build(),
	
	// Vintage
	SBITEN = strong(new FoodProperties.Builder().alwaysEdible()
	                                            .effect(() -> new MobEffectInstance(MobEffects.DIG_SPEED, MEDIUM_DURATION, 1), 1.0F)
	                                            .effect(() -> new MobEffectInstance(MobEffects.FIRE_RESISTANCE, MEDIUM_DURATION, 0), 1.0F)
	                                            .effect(() -> nourish(MEDIUM_DURATION), 1.0F).nutrition(4).saturationModifier(0.5F)).build(),
			SYTA = new FoodProperties.Builder().alwaysEdible()
			                                   .effect(() -> new MobEffectInstance(BnCEffects.SWEET_HEART, BRIEF_DURATION, 0), 1.0F).nutrition(2).saturationModifier(0.3F).build(),
			VZVAR = new FoodProperties.Builder().alwaysEdible()
			                                    .effect(() -> nourish(MEDIUM_DURATION), 1.0F)
			                                    .effect(() -> new MobEffectInstance(MobEffects.SATURATION, 1, 0), 1.0F).nutrition(5).saturationModifier(0.7F).build(),
	
	// Challenge
	FLAXEN_CHEESE_STOUT = spirit(new FoodProperties
			.Builder().alwaysEdible()
	                  .effect(() -> new MobEffectInstance(MobEffects.UNLUCK, 8400, 0), 1.0F)
	                  .effect(() -> new MobEffectInstance(MobEffects.CONFUSION, 1800, 0), 0.8F)
	                  .effect(() -> new MobEffectInstance(MobEffects.HUNGER, 2100, 1), 0.8F)
	                  .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 4200, 0), 0.5F)
	                  .effect(() -> new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 4200, 0), 0.5F)
	                  .effect(() -> new MobEffectInstance(MobEffects.HARM, 1, 0), 0.25F)
	                  .effect(() -> new MobEffectInstance(MobEffects.POISON, 2100, 0), 0.25F)
	                  .effect(() -> new MobEffectInstance(MobEffects.BLINDNESS, 1200, 0), 0.1F)
	                  .nutrition(4).saturationModifier(0.4F)).build(),
			SCARLET_CHEESE_STOUT = spirit(new FoodProperties
					.Builder().alwaysEdible()
			                  .effect(() -> new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 19200, 0), 1.0F)
			                  .effect(() -> new MobEffectInstance(MobEffects.UNLUCK, 8400, 0), 1.0F)
			                  .effect(() -> new MobEffectInstance(MobEffects.CONFUSION, 1800, 0), 0.8F)
			                  .effect(() -> new MobEffectInstance(MobEffects.BLINDNESS, 1200, 0), 0.8F)
			                  .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 4200, 0), 0.5F)
			                  .effect(() -> new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 4200, 0), 0.5F)
			                  .effect(() -> new MobEffectInstance(MobEffects.HARM, 1, 0), 0.25F)
			                  .effect(() -> new MobEffectInstance(MobEffects.WITHER, 2100, 0), 0.25F)
			                  .effect(() -> new MobEffectInstance(MobEffects.HUNGER, 2100, 1), 0.1F)
			                  .nutrition(4).saturationModifier(0.4F)).build(),
			FROSTSTONE_CHEESE_STOUT = spirit(new FoodProperties
					.Builder().alwaysEdible()
			                  .effect(() -> new MobEffectInstance(MobEffects.SLOW_FALLING, 19200, 0), 1.0F)
			                  .effect(() -> new MobEffectInstance(MobEffects.UNLUCK, 8400, 0), 1.0F)
			                  .effect(() -> new MobEffectInstance(MobEffects.CONFUSION, 1800, 0), 0.8F)
			                  .effect(() -> new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 6000, 1),
			                          0.8F)
			                  .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 6000, 1), 0.5F)
			                  .effect(() -> new MobEffectInstance(MobEffects.HARM, 1, 0), 0.25F)
			                  .effect(() -> new MobEffectInstance(MobEffects.HUNGER, 2100, 1), 0.1F)
			                  .nutrition(4).saturationModifier(0.4F)).build(),
			FLYING_DUTCHMAN = strong(new FoodProperties
					.Builder().alwaysEdible()
			                  .effect(() -> new MobEffectInstance(MobEffects.DOLPHINS_GRACE, VERY_LONG_DURATION, 0), 1.0F)
			                  .effect(() -> new MobEffectInstance(MobEffects.DIG_SLOWDOWN, VERY_LONG_DURATION, 1), 1.0F) // sail anywhere, take nothing
			                  .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, VERY_LONG_DURATION, 1), 1.0F)
			                  .effect(() -> new MobEffectInstance(MobEffects.BAD_OMEN, VERY_LONG_DURATION, 0), 1.0F)).build(),
			GUT_WRECKER = spirit(new FoodProperties
					.Builder().alwaysEdible()
			                  .effect(() -> new MobEffectInstance(MobEffects.HEALTH_BOOST, VERY_LONG_DURATION, 1), 1.0F)
			                  .effect(() -> new MobEffectInstance(MobEffects.WEAKNESS, VERY_LONG_DURATION, 0), 1.0F) // hard to kill, too sick to hit
			                  .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, VERY_LONG_DURATION, 0), 1.0F)
			                  .effect(() -> new MobEffectInstance(MobEffects.HUNGER, VERY_LONG_DURATION, 1), 1.0F)
			                  .effect(() -> new MobEffectInstance(MobEffects.CONFUSION, BRIEF_DURATION, 0), 1.0F).nutrition(6).saturationModifier(0.2F)).build();
	
	//  Alcohol tiers
	// tipsy (duration, amp) + intox (duration, amp 0 —).
	private static FoodProperties.Builder light(FoodProperties.Builder b)
	{
		return b.effect(() -> new MobEffectInstance(BnCEffects.TIPSY, 1800, 0), 1.0F)
		        .effect(() -> new MobEffectInstance(BnCEffects.INTOXICATION, 1500, 0, false, false), 1.0F);
	}
	
	private static FoodProperties.Builder medium(FoodProperties.Builder b)
	{
		return b.effect(() -> new MobEffectInstance(BnCEffects.TIPSY, 2400, 1), 1.0F)
		        .effect(() -> new MobEffectInstance(BnCEffects.INTOXICATION, 1800, 0, false, false), 1.0F);
	}
	
	private static FoodProperties.Builder strong(FoodProperties.Builder b)
	{
		return b.effect(() -> new MobEffectInstance(BnCEffects.TIPSY, 3600, 2), 1.0F)
		        .effect(() -> new MobEffectInstance(BnCEffects.INTOXICATION, 3000, 0, false, false), 1.0F);
	}
	
	private static FoodProperties.Builder spirit(FoodProperties.Builder b)
	{
		return b.effect(() -> new MobEffectInstance(BnCEffects.TIPSY, 4800, 3), 1.0F)
		        .effect(() -> new MobEffectInstance(BnCEffects.INTOXICATION, 4200, 0, false, false), 1.0F);
	}
	
	private static MobEffectInstance nourish(int d) { return new MobEffectInstance(ModEffects.NOURISHMENT, d, 0); }
}
