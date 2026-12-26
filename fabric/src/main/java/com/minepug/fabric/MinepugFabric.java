package com.minepug.fabric;

import com.minepug.Minepug;
import com.minepug.MinepugCommands;
import com.minepug.MinepugEntityTypes;
import com.minepug.MinepugItems;
import com.minepug.MinepugLoot;
import com.minepug.PugEntity;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Items;

/** Minepug en Fabric. */
public class MinepugFabric implements ModInitializer {
	@Override
	public void onInitialize() {
		MinepugEntityTypes.register((id, type) -> Registry.register(BuiltInRegistries.ENTITY_TYPE, id, type));
		MinepugItems.register((id, item) -> Registry.register(BuiltInRegistries.ITEM, id, item));
		FabricDefaultAttributeRegistry.register(MinepugEntityTypes.PUG, PugEntity.createAttributes());
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, selection) ->
				MinepugCommands.register(dispatcher));
		LootTableEvents.MODIFY.register((key, table, source, registries) -> {
			if (source.isBuiltin() && MinepugLoot.hasPugBall(key.identifier())) {
				table.withPool(MinepugLoot.pugBallPool());
			}
		});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(output ->
				output.insertAfter(Items.WOLF_SPAWN_EGG, MinepugItems.PUG_SPAWN_EGG));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output ->
				output.accept(MinepugItems.PUG_BALL));
		Minepug.ready();
	}
}
