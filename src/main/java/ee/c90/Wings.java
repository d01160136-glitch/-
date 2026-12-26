package ee.c90;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** Flat flapping wings, drawn only on your own player. */
public class Wings extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    public Wings(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) { super(context); }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider consumers, int light,
                       PlayerEntityRenderState state, float limbAngle, float limbDistance) {
        int n = Data.get("wings");
        if (n == 0 || state.invisible) return;
        if (!MinecraftClient.getInstance().getSession().getUsername().equals(state.name)) return;
        VertexConsumer buffer = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(
                Identifier.of("c90", "textures/wings/wings_" + n + ".png")));
        float flap = 30F + 15F * MathHelper.sin(state.age * 0.15F);
        matrices.push();
        getContextModel().body.rotate(matrices);
        matrices.translate(0F, 0F, 0.16F);
        for (int side = -1; side <= 1; side += 2) {
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-side * flap));
            MatrixStack.Entry entry = matrices.peek();
            vertex(buffer, entry, 0F, -0.3F, 0F, 0F, light);
            vertex(buffer, entry, 0F, 0.8F, 0F, 1F, light);
            vertex(buffer, entry, side * 1.1F, 0.8F, 1F, 1F, light);
            vertex(buffer, entry, side * 1.1F, -0.3F, 1F, 0F, light);
            matrices.pop();
        }
        matrices.pop();
    }

    private static void vertex(VertexConsumer buffer, MatrixStack.Entry entry,
                               float x, float y, float u, float v, int light) {
        buffer.vertex(entry, x, y, 0F).color(-1).texture(u, v)
                .overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0F, 0F, 1F);
    }
}
