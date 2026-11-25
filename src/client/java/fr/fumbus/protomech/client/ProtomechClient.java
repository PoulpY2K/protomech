package fr.fumbus.protomech.client;

import fr.fumbus.protomech.entities.types.MechEntityTypes;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.entity.EntityRenderers;

import static fr.fumbus.protomech.Protomech.LOGGER;

public class ProtomechClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// This entrypoint is suitable for setting up client-specific logic, such as rendering.
		EntityRenderers.register(MechEntityTypes.TEST_MECH, context -> new TestMechRenderer<>(context, MechEntityTypes.TEST_MECH));
		LOGGER.info("Protomech client is initialized and ready !");
	}
}
