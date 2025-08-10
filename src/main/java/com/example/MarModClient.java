package com.example;

import net.fabricmc.api.ClientModInitializer;

public class MarModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// This entrypoint is suitable for setting up client-specific logic, such as rendering.
		MarMod.LOGGER.info("MarMod client initialized!");
	}
}
