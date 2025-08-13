package com.example;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class MarModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		MarMod.LOGGER.info("MarMod client initialized!");
		
		// Client-side initialization complete
		// Note: Tooltip modifications would require additional client-side API setup
		// For now, the server-side functionality provides the core pickaxe enhancements
	}
}
