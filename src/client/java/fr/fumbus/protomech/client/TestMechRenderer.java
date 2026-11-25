package fr.fumbus.protomech.client;

import com.geckolib.model.DefaultedEntityGeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import fr.fumbus.protomech.Protomech;
import fr.fumbus.protomech.entities.BaseMech;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.jspecify.annotations.NonNull;

/**
 * @author Jérémy Laurent <poulpy2k>
 * @see "https://github.com/poulpy2k"
 */
public final class TestMechRenderer extends GeoEntityRenderer<BaseMech, EntityRenderState> {
    public TestMechRenderer(EntityRendererProvider.Context context) {
        super(context, new DefaultedEntityGeoModel<>(Protomech.id("scout")));
    }

    @Override
    protected float calculateYRot(@NonNull BaseMech mech, float headYaw, float partialTick) {
        return mech.getYRot(partialTick);
    }
}
