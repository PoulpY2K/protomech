package fr.fumbus.protomechmechs.client;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import fr.fumbus.protomechmechs.entities.BaseMech;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.EntityType;

/**
 * @author Jérémy Laurent <poulpy2k>
 * @see "https://github.com/poulpy2k"
 */
public final class TestMechRenderer<R extends EntityRenderState & GeoRenderState> extends GeoEntityRenderer<BaseMech, R> {
    public TestMechRenderer(EntityRendererProvider.Context context, EntityType<BaseMech> entityType) {
        super(context, entityType);
    }

    @Override
    protected float calculateYRot(BaseMech mech, float headYaw, float partialTick) {
        return mech.getYRot(partialTick);
    }
}
