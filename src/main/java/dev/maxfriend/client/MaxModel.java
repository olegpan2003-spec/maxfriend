package dev.maxfriend.client;

import dev.maxfriend.MaxEntity;
import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.ModelWithArms;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public class MaxModel extends SinglePartEntityModel<MaxEntity> implements ModelWithArms {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Identifier.of("maxfriend", "max"), "main");
    private final ModelPart root, head, lids, tail, rightArm, leftArm, rightLeg, leftLeg;

    public MaxModel(ModelPart root) {
        this.root = root;
        head = root.getChild("head");
        lids = head.getChild("lids");
        tail = root.getChild("tail");
        rightArm = root.getChild("right_arm");
        leftArm = root.getChild("left_arm");
        rightLeg = root.getChild("right_leg");
        leftLeg = root.getChild("left_leg");
    }

    public static TexturedModelData data() {
        ModelData model = new ModelData();
        ModelPartData root = model.getRoot();
        ModelPartData head = root.addChild("head", ModelPartBuilder.create()
                .uv(0, 0).cuboid(-4, -6, -3, 8, 6, 6)
                .uv(32, 0).cuboid(-4, -8, -1, 2, 2, 1)
                .uv(32, 0).cuboid(2, -8, -1, 2, 2, 1), ModelTransform.pivot(0, 10, 0));
        head.addChild("lids", ModelPartBuilder.create()
                .uv(40, 40).cuboid(-3, -4, -3.05f, 2, 2, 0)
                .uv(40, 40).cuboid(1, -4, -3.05f, 2, 2, 0), ModelTransform.NONE);
        root.addChild("body", ModelPartBuilder.create().uv(0, 16).cuboid(-3, 0, -2, 6, 8, 4),
                ModelTransform.pivot(0, 10, 0));
        root.addChild("tail", ModelPartBuilder.create().uv(24, 16).cuboid(-1, -1, 0, 2, 2, 8),
                ModelTransform.pivot(0, 17, 2));
        root.addChild("right_arm", ModelPartBuilder.create().uv(0, 32).cuboid(-2, -1, -1, 2, 7, 2),
                ModelTransform.pivot(-3, 11, 0));
        root.addChild("left_arm", ModelPartBuilder.create().uv(0, 32).cuboid(0, -1, -1, 2, 7, 2),
                ModelTransform.pivot(3, 11, 0));
        root.addChild("right_leg", ModelPartBuilder.create().uv(8, 32).cuboid(-1, 0, -1, 2, 6, 2),
                ModelTransform.pivot(-1.5f, 18, 0));
        root.addChild("left_leg", ModelPartBuilder.create().uv(8, 32).cuboid(-1, 0, -1, 2, 6, 2),
                ModelTransform.pivot(1.5f, 18, 0));
        return TexturedModelData.of(model, 64, 64);
    }

    @Override
    public void setAngles(MaxEntity e, float limb, float amount, float time, float yaw, float pitch) {
        head.yaw = yaw * MathHelper.RADIANS_PER_DEGREE;
        head.pitch = pitch * MathHelper.RADIANS_PER_DEGREE;
        // моргание: раз в 3-4 секунды, иногда двойное
        int t = (e.age + e.getId() * 7) % 75;
        lids.visible = t < 3 || (t >= 6 && t < 8 && (e.age / 75) % 3 == 0);
        rightLeg.pitch = MathHelper.cos(limb * 0.66f) * amount;
        leftLeg.pitch = -rightLeg.pitch;
        leftArm.pitch = rightLeg.pitch;
        rightArm.pitch = -rightLeg.pitch - MathHelper.sin(handSwingProgress * MathHelper.PI) * 1.8f;
        tail.pitch = 0.6f + MathHelper.sin(time * 0.05f) * 0.15f;
        tail.yaw = MathHelper.sin(time * 0.09f) * 0.5f;
    }

    @Override
    public ModelPart getPart() { return root; }

    @Override
    public void setArmAngle(Arm arm, MatrixStack matrices) {
        (arm == Arm.RIGHT ? rightArm : leftArm).rotate(matrices);
        matrices.translate(0, -0.15, 0);
    }
}
