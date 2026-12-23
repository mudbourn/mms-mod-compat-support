package info.mudbourn.mmscompat.mixin.combatamenities;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import info.mudbourn.mmscompat.client.holster.HolsterPose;
import net.hollowed.combatamenities.data.read.BeltTransformData;
import net.hollowed.combatamenities.renderer.BeltSlotFeatureRenderer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BeltSlotFeatureRenderer.class)
public abstract class HolsterBeltMixin {

    @WrapOperation(
        method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/AvatarRenderState;FF)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/hollowed/combatamenities/data/read/BeltTransformResourceReloadListener;getTransform(Lnet/minecraft/resources/Identifier;Ljava/lang/String;)Lnet/hollowed/combatamenities/data/read/BeltTransformData;"
        )
    )
    private BeltTransformData mmsCompat$neutralSlot(
        Identifier itemId,
        String component,
        Operation<BeltTransformData> original
    ) {
        BeltTransformData data = original.call(itemId, component);

        HolsterPose.begin(data.mode(), data.rotation());

        return new BeltTransformData(
            data.item(),
            HolsterPose.UNIT,
            HolsterPose.ZERO,
            HolsterPose.ZERO,
            ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,
            data.sway(),
            data.componentTransforms(),
            data.flip(),
            data.secondaryTransforms(),
            data.tertiaryTransforms()
        );
    }

    @WrapOperation(
        method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/AvatarRenderState;FF)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/model/geom/ModelPart;translateAndRotate(Lcom/mojang/blaze3d/vertex/PoseStack;)V"
        )
    )
    private void mmsCompat$bodyPose(
        ModelPart body,
        PoseStack poseStack,
        Operation<Void> original
    ) {
        original.call(body, poseStack);

        HolsterPose.body(poseStack);
    }

    @WrapOperation(
        method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/AvatarRenderState;FF)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/item/ItemModelResolver;updateForLiving(Lnet/minecraft/client/renderer/item/ItemStackRenderState;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/world/entity/LivingEntity;)V",
            ordinal = 2
        )
    )
    private void mmsCompat$heldModel(
        ItemModelResolver resolver,
        ItemStackRenderState state,
        ItemStack stack,
        ItemDisplayContext context,
        LivingEntity entity,
        Operation<Void> original,
        @Local(argsOnly = true) PoseStack poseStack
    ) {
        HolsterPose.resolve(
            state,
            stack,
            HolsterPose.outward(poseStack, true),
            () -> original.call(resolver, state, stack, context, entity)
        );
    }
}
