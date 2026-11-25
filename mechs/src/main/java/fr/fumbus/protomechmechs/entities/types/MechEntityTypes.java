package fr.fumbus.protomechmechs.entities.types;

import fr.fumbus.protomechmechs.ProtomechMechs;
import fr.fumbus.protomechmechs.entities.BaseMech;
import lombok.experimental.UtilityClass;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/**
 * @author Jérémy Laurent <poulpy2k>
 * @see "https://github.com/poulpy2k"
 */

@UtilityClass
public final class MechEntityTypes {
    private static final ResourceKey<EntityType<?>> TEST_MECH_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, ProtomechMechs.id("test_mech"));

    public static final EntityType<BaseMech> TEST_MECH = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            TEST_MECH_KEY,
            EntityType.Builder.of(BaseMech::new, MobCategory.MISC)
                    .sized(1.0F, 1.0F)
                    .build(TEST_MECH_KEY)
    );

    public static void initialize() {
        // This method is intentionally left empty. It is used to trigger the static initialization of this class.
    }
}
