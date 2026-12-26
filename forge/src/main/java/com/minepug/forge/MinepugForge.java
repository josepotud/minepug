package com.minepug.forge;

import com.minepug.Minepug;
import com.minepug.MinepugCommands;
import com.minepug.MinepugEntityTypes;
import com.minepug.MinepugItems;
import com.minepug.MinepugLoot;
import com.minepug.PugEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.RegisterEvent;

/** Minepug en Forge. */
@Mod(Minepug.MOD_ID)
public final class MinepugForge {
	public MinepugForge(FMLJavaModLoadingContext context) {
		var modBus = context.getModBusGroup();
		RegisterEvent.getBus(modBus).addListener(MinepugForge::register);
		EntityAttributeCreationEvent.BUS.addListener(event ->
				event.put(MinepugEntityTypes.PUG, PugEntity.createAttributes().build()));
		FMLCommonSetupEvent.getBus(modBus).addListener(event -> Minepug.ready());

		RegisterCommandsEvent.BUS.addListener(event -> MinepugCommands.register(event.getDispatcher()));
		LootTableLoadEvent.BUS.addListener(event -> {
			if (MinepugLoot.hasPugBall(event.getName())) {
				event.getTable().addPool(MinepugLoot.pugBallPool().build());
			}
		});
		BuildCreativeModeTabContentsEvent.BUS.addListener(MinepugForge::fillCreativeTab);

		if (FMLEnvironment.dist.isClient()) {
			MinepugForgeClient.init(modBus);
		}
	}

	private static void register(RegisterEvent event) {
		event.register(Registries.ENTITY_TYPE, helper -> MinepugEntityTypes.register(helper::register));
		event.register(Registries.ITEM, helper -> MinepugItems.register(helper::register));
	}

	private static void fillCreativeTab(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
			event.getEntries().putAfter(new ItemStack(Items.WOLF_SPAWN_EGG), new ItemStack(MinepugItems.PUG_SPAWN_EGG),
					CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
		} else if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
			event.accept(MinepugItems.PUG_BALL);
		}
	}
}
