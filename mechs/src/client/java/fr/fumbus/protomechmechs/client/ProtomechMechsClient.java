package fr.fumbus.protomechmechs.client;

import fr.fumbus.protomechmechs.entities.types.MechEntityTypes;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.entity.EntityRenderers;

import static fr.fumbus.protomechmechs.ProtomechMechs.LOGGER;

public class ProtomechMechsClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// This entrypoint is suitable for setting up client-specific logic, such as rendering.
		EntityRenderers.register(MechEntityTypes.TEST_MECH, context -> new TestMechRenderer<>(context, MechEntityTypes.TEST_MECH));
		LOGGER.info("ProtomechMechs client is initialized and ready !");
	}
}
