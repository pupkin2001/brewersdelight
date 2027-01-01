package pupkin.brewersdelight.misc;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
//~ if <1.21 'neoforged.neoforge.registries.DeferredHolder' -> 'minecraftforge.registries.RegistryObject'
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
//~ if <1.21 'neoforged.neoforge.registries.NeoForgeRegistries' -> 'minecraftforge.registries.ForgeRegistries'
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import pupkin.brewersdelight.BrewersDelight;
//? if <1.21
//import umpaz.brewinandchewin.common.fluid.AlcoholFluidType;

import java.awt.*;

public class BrewersFluids
{
	//~ if <1.21 'NeoForgeRegistries' -> 'ForgeRegistries'
	public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, BrewersDelight.MOD_ID);
	public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, BrewersDelight.MOD_ID);
	
	// Farmer's Delight compat
	public static final FluidRegistryObject
			MELON_JUICE = alcohol("melon_juice", new Color(210, 0, 0, 255)),
	//TOMATO_SAUCE = alcohol("tomato_sauce", new Color(210, 0, 0, 255)),
	
	// Cheese
	FROSTSTONE_CHEESE = alcohol("froststone_cheese", new Color(82, 114, 128, 255)),
	
	// Bases / fillers
	BRAGA = alcohol("braga", new Color(180, 140, 90, 209)),
			GROG = alcohol("grog", new Color(205, 132, 66, 200)),
			PUNCH = alcohol("punch", new Color(255, 179, 201, 230)),
			TODDY = alcohol("toddy", new Color(208, 150, 64, 220)),
			WINE = alcohol("wine", new Color(114, 47, 55, 190)),
	//      RED_WINE = alcohol("red_wine", new Color(153, 0, 18, 190)), // TODO
	//      WHITE_WINE = alcohol("white_wine", new Color(238, 237, 196, 190)), // TODO
	
	// Utility (no tipsy)
	COMPOTE = alcohol("compote", new Color(190, 49, 66, 194)),
			GLUHWEIN = alcohol("gluhwein", new Color(150, 45, 38, 210)),
			KVASS = alcohol("kvass", new Color(139, 69, 19, 255)),
			MELON_SCHNAPPS = alcohol("melon_schnapps", new Color(199, 89, 73, 200)),
	
	// Cheap convenience (potion-clones)
	BRANDY = alcohol("brandy", new Color(181, 107, 42, 207)),
			CIDER = alcohol("cider", new Color(245, 213, 107, 200)),
			CORN_WHISKY = alcohol("corn_whisky", new Color(216, 138, 11, 200)), // corn
			ELDERFLOWER = alcohol("elderflower", new Color(255, 236, 139, 200)),
			GIN = alcohol("gin", new Color(235, 240, 209, 200)),
			VERMOUTH_GLOW_BERRIES = alcohol("vermouth_glow_berries", new Color(223, 206, 169, 227)),
			VERMOUTH_MUSHROOM = alcohol("vermouth_mushroom", new Color(195, 233, 177, 227)),
	
	// Tradeoff (strong buff + cost)
	ABSINTHE = alcohol("absinthe", new Color(124, 252, 0, 255)),
			MOONSHINE = alcohol("moonshine", new Color(171, 138, 52, 200)), // corn
			TEQUILA = alcohol("tequila", new Color(230, 214, 160, 200)),
	
	// Clean buff (no-potion effect + Nourishment)
	BITTER = alcohol("bitter", new Color(139, 0, 0, 255)),
			BOURBON = alcohol("bourbon", new Color(240, 183, 122, 218)), // corn
			CAHORS = alcohol("cahors", new Color(90, 30, 30, 252)), // grape
			COGNAC = alcohol("cognac", new Color(212, 161, 60, 200)), // grape
			LIQUEUR = alcohol("liqueur", new Color(255, 216, 97, 214)),
			RUM = alcohol("rum", new Color(160, 92, 32, 255)),
			SAKE = alcohol("sake", new Color(191, 188, 171, 255)),
			WHISKY = alcohol("whisky", new Color(185, 116, 40, 212)),
	
	// Cocktails
	OLD_FASHIONED = alcohol("old_fashioned", new Color(179, 89, 42, 200)),
	
	// Vintage
	SBITEN = alcohol("sbiten", new Color(179, 71, 26, 199)),
			SYTA = alcohol("syta", new Color(224, 180, 82, 199)),
			VZVAR = alcohol("vzvar", new Color(156, 90, 45, 189)),
	
	// Challenge
	FLAXEN_CHEESE_STOUT = alcohol("flaxen_cheese_stout", new Color(241, 194, 50, 255)),
			SCARLET_CHEESE_STOUT = alcohol("scarlet_cheese_stout", new Color(153, 0, 0, 255)),
			FROSTSTONE_CHEESE_STOUT = alcohol("froststone_cheese_stout", new Color(93, 123, 136, 255)),
			FLYING_DUTCHMAN = alcohol("flying_dutchman", new Color(147, 196, 125, 218)),
			GUT_WRECKER = alcohol("gut_wrecker", new Color(56, 118, 29, 255));
	
	private static FluidRegistryObject alcohol(String name, Color tint)
	{
		DeferredHolder<FluidType, FluidType> type = FLUID_TYPES.register(name, () -> new AlcoholFluidType(tint.getRGB()));
		// Holders exist before their values, and Properties only stores the suppliers,
		// so the source/flowing forward-reference is resolved when the fluids are constructed.
		BaseFlowingFluid.Properties[] props = new BaseFlowingFluid.Properties[1];
		DeferredHolder<Fluid, FlowingFluid> source = FLUIDS.register(name, () -> new BaseFlowingFluid.Source(props[0]));
		DeferredHolder<Fluid, FlowingFluid> flowing = FLUIDS.register("flowing_" + name, () -> new BaseFlowingFluid.Flowing(props[0]));
		props[0] = new BaseFlowingFluid.Properties(type, source, flowing);
		return new FluidRegistryObject(type, source, flowing);
	}
	
	public static void register(IEventBus bus)
	{
		FLUID_TYPES.register(bus);
		FLUIDS.register(bus);
	}
	
	public record FluidRegistryObject(
			DeferredHolder<FluidType, FluidType> type,
			DeferredHolder<Fluid, FlowingFluid> source,
			DeferredHolder<Fluid, FlowingFluid> flowing)
	{
		
		public ResourceLocation id()
		{
			return source.getId();
		}
	}
}
