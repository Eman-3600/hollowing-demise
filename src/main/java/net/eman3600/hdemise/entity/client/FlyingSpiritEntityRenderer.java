package net.eman3600.hdemise.entity.client;

import net.eman3600.hdemise.entity.FlyingSpiritEntity;
import net.eman3600.hdemise.init.entity.ModEntityModelLayers;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.*;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.EntityModelPartNames;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import org.joml.Quaternionf;

import static net.eman3600.hdemise.HDemise.MODID;

@Environment(EnvType.CLIENT)
public class FlyingSpiritEntityRenderer extends EntityRenderer<FlyingSpiritEntity, FlyingSpiritEntityRenderer.FlyingSpiritEntityRenderState> {

    private static final Identifier TEXTURE = Identifier.of(MODID, "textures/entity/projectiles/flying_spirit.png");
    private final FlyingSpiritEntityModel model;


    public FlyingSpiritEntityRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.model = new FlyingSpiritEntityModel(context.getPart(ModEntityModelLayers.FLYING_SPIRIT));
    }

    @Override
    protected int getBlockLight(FlyingSpiritEntity entity, BlockPos pos) {
        return 15;
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData modelPartData = modelData.getRoot();
        modelPartData.addChild(EntityModelPartNames.BODY, ModelPartBuilder.create().uv(0, 0).cuboid(-7.0F, -13F, -7.0F, 14.0F, 14.0F, 14.0F), ModelTransform.NONE);
        modelPartData.addChild(EntityModelPartNames.TAIL, ModelPartBuilder.create().uv(0, 28).cuboid(-7.0F, -13F, 7.0F, 14.0F, 14.0F, 14.0F), ModelTransform.NONE);
        return TexturedModelData.of(modelData, 64, 64);
    }

    @Override
    public FlyingSpiritEntityRenderState createRenderState() {
        return new FlyingSpiritEntityRenderState();
    }

    @Override
    public void render(FlyingSpiritEntityRenderState renderState, MatrixStack matrices, OrderedRenderCommandQueue queue, CameraRenderState cameraState) {
        matrices.push();
        matrices.multiply(new Quaternionf().rotationYXZ(renderState.yaw * MathHelper.RADIANS_PER_DEGREE, -renderState.pitch * MathHelper.RADIANS_PER_DEGREE, 0));
        matrices.scale(-1f, -1f, -1f);

        queue.submitModel(
                this.model,
                new Object(),
                matrices,
                this.model.getLayer(TEXTURE),
                renderState.light,
                OverlayTexture.DEFAULT_UV,
                renderState.outlineColor,
                null
        );

        matrices.pop();

        super.render(renderState, matrices, queue, cameraState);
    }

    @Override
    public void updateRenderState(FlyingSpiritEntity entity, FlyingSpiritEntityRenderState state, float tickProgress) {
        super.updateRenderState(entity, state, tickProgress);

        state.yaw = entity.getYaw();
        state.pitch = entity.getPitch();
    }

    public static class FlyingSpiritEntityRenderState extends EntityRenderState {
        public float yaw = 0f;
        public float pitch = 0f;
    }
}
