package com.minepug.neoforge;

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
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/** Minepug en NeoForge. */
@Mod(Minepug.MOD_ID)
public final class MinepugNeoForge {
	public MinepugNeoForge(IEventBus modBus) {
		modBus.addListener(MinepugNeoForge::register);
		modBus.addListener((EntityAttributeCreationEvent event) ->
				event.put(MinepugEntityTypes.PUG, PugEntity.createAttributes().build()));
		modBus.addListener((FMLCommonSetupEvent event) -> Minepug.ready());
		modBus.addListener(MinepugNeoForge::fillCreativeTab);

		NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> MinepugCommands.register(event.getDispatcher()));
		NeoForge.EVENT_BUS.addListener((LootTableLoadEvent event) -> {
			if (MinepugLoot.hasPugBall(event.getName())) {
				event.getTable().addPool(MinepugLoot.pugBallPool().build());
			}
		});
	}

	private static void register(RegisterEvent event) {
		event.register(Registries.ENTITY_TYPE, helper -> MinepugEntityTypes.register(helper::register));
		event.register(Registries.ITEM, helper -> MinepugItems.register(helper::register));
	}

	private static void fillCreativeTab(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
			event.insertAfter(new ItemStack(Items.WOLF_SPAWN_EGG), new ItemStack(MinepugItems.PUG_SPAWN_EGG),
					CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
		} else if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
			event.accept(MinepugItems.PUG_BALL);
		}
	}
}
