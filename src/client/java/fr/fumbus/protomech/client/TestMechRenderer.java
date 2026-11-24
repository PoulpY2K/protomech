package fr.fumbus.protomech.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import fr.fumbus.protomech.entities.BaseMech;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.NonNull;

/**
 * @author Jérémy Laurent <poulpy2k>
 * @see "https://github.com/poulpy2k"
 */
public final class TestMechRenderer extends EntityRenderer<BaseMech, TestMechRenderer.State> {
    private static final BlockDisplayContext DISPLAY = BlockDisplayContext.create();
    private final BlockModelResolver blockModels;

    public TestMechRenderer(EntityRendererProvider.Context context) {
        super(context);
        blockModels = context.getBlockModelResolver();
    }

    @Override
    public @NonNull State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(@NonNull BaseMech mech, @NonNull State state, float partialTick) {
        super.extractRenderState(mech, state, partialTick);
        state.yaw = mech.getYRot(partialTick);
        blockModels.update(state.model, Blocks.IRON_BLOCK.defaultBlockState(), DISPLAY);
    }

    @Override
    public void submit(@NonNull State state, PoseStack pose, @NonNull SubmitNodeCollector nodes, @NonNull CameraRenderState camera) {
        pose.pushPose();
        pose.rotateDegrees(Axis.YP, -state.yaw);
        pose.translate(-0.5, 0.0, -0.5);
        state.model.submit(pose, nodes, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.popPose();
        super.submit(state, pose, nodes, camera);
    }

    public static final class State extends EntityRenderState {
        private final BlockModelRenderState model = new BlockModelRenderState();
        private float yaw;
    }
}
