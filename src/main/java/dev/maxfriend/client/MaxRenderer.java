package dev.maxfriend.client;

import dev.maxfriend.MaxEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer;
import net.minecraft.util.Identifier;

public class MaxRenderer extends MobEntityRenderer<MaxEntity, MaxModel> {
    private static final Identifier TEXTURE = Identifier.of("maxfriend", "textures/entity/max.png");

    public MaxRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new MaxModel(ctx.getPart(MaxModel.LAYER)), 0.35f);
        addFeature(new HeldItemFeatureRenderer<>(this, ctx.getHeldItemRenderer()));
    }

    @Override
    public Identifier getTexture(MaxEntity entity) { return TEXTURE; }
}
