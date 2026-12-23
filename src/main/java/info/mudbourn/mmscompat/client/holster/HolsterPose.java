package info.mudbourn.mmscompat.client.holster;

import com.mojang.blaze3d.vertex.PoseStack;
import info.mudbourn.mmscompat.mixin.combatamenities.HolsterLayerAccessor;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.client.resources.model.cuboid.ItemTransforms;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.ArrayList;
import java.util.List;

public final class HolsterPose {

    public static final List<Float> UNIT = List.of(1.0F, 1.0F, 1.0F);
    public static final List<Float> ZERO = List.of(0.0F, 0.0F, 0.0F);

    private static final TagKey<Item> SHIELDS = TagKey.create(
        Registries.ITEM,
        Identifier.fromNamespaceAndPath("rpg_series", "weapon_type/shield")
    );

    private static final float LONG_RATIO = 1.5F;
    private static final float FLAT_DEPTH = 0.08F;
    private static final float SPRITE_HALF_DEPTH = 0.03125F;
    private static final float RAISED = 0.7F;
    private static final float RIM = 0.9F;
    private static final float BODY_HALF_DEPTH = 0.125F;
    private static final float LEG_WIDTH = 0.25F;
    private static final float BELT_SHIELD_TILT = (float) Math.toRadians(90.0D);

    private static final List<HeldLayer> LAYERS = new ArrayList<>();
    private static final Matrix4f BODY = new Matrix4f();
    private static float slant;
    private static float gripRoom;
    private static float shieldTilt;
    private static boolean resolving;

    private HolsterPose() {
    }

    public static void begin(ItemDisplayContext slotContext, List<Float> slotRotation) {
        slant = slotContext == ItemDisplayContext.FIXED ? (float) Math.toRadians(slotRotation.get(2)) : 0.0F;
    }

    public static void body(PoseStack poseStack) {
        BODY.set(poseStack.last().pose());
    }

    public static float outward(PoseStack poseStack, boolean belt) {
        Matrix4f slot = BODY.invert(new Matrix4f()).mul(poseStack.last().pose());

        gripRoom = belt ? LEG_WIDTH : slot.m32() + BODY_HALF_DEPTH - 2.0F * SPRITE_HALF_DEPTH;
        shieldTilt = belt ? Math.copySign(BELT_SHIELD_TILT, slot.m20()) : 0.0F;

        float facing = belt ? slot.m20() * slot.m30() : slot.m22();

        return facing < 0.0F ? -1.0F : 1.0F;
    }

    public static void record(ItemStackRenderState.LayerRenderState layer, ItemTransforms transforms) {
        if (!resolving) {
            return;
        }

        LAYERS.add(new HeldLayer(
            layer,
            transforms.getTransform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND),
            transforms.getTransform(ItemDisplayContext.FIXED),
            new Matrix4f()
        ));
    }

    public static void resolve(
        ItemStackRenderState state,
        ItemStack stack,
        float outward,
        Runnable update
    ) {
        LAYERS.clear();
        resolving = true;

        try {
            update.run();
        } finally {
            resolving = false;
        }

        if (!LAYERS.isEmpty()) {
            lay(state, stack, outward);
        }

        LAYERS.clear();
    }

    private static void lay(ItemStackRenderState state, ItemStack stack, float outward) {
        for (HeldLayer held : LAYERS) {
            held.model().set(((HolsterLayerAccessor) held.layer()).mmsCompat$localTransform());
            held.layer().setItemTransform(ItemTransform.NO_TRANSFORM);
        }

        Vector3f offset = new Vector3f();
        place(new Quaternionf(), offset);
        Bounds shape = Bounds.of(state);

        if (shape.isEmpty()) {
            return;
        }

        Quaternionf turn = turn(stack, shape, outward);
        place(turn, offset);
        Bounds laid = Bounds.of(state);

        float depth = laid.size().z / 2.0F - SPRITE_HALF_DEPTH;
        laid.centre().negate(offset);
        offset.z += outward * Math.max(depth, 0.0F);

        if (isShield(stack)) {
            offset.z -= outward * Math.clamp(laid.grip(state, outward), 0.0F, Math.max(gripRoom, 0.0F));
        }

        place(turn, offset);
    }

    private static void place(Quaternionf turn, Vector3f offset) {
        for (HeldLayer held : LAYERS) {
            Matrix4f local = new Matrix4f()
                .translation(0.5F, 0.5F, 0.5F)
                .translate(offset)
                .rotate(turn)
                .scale(held.hand().scale())
                .translate(-0.5F, -0.5F, -0.5F)
                .mul(held.model());

            held.layer().setLocalTransform(local);
        }
    }

    private static Quaternionf turn(ItemStack stack, Bounds shape, float outward) {
        ItemTransform hand = LAYERS.getFirst().hand();
        ItemTransform frame = LAYERS.getFirst().frame();

        boolean solid = stack.getItem() instanceof BlockItem || isShield(stack);
        Vector3f size = shape.size();
        int longest = size.maxComponent();
        int thinnest = size.minComponent();
        int middle = 3 - longest - thinnest;

        if (!solid && longest != thinnest && size.get(longest) >= size.get(middle) * LONG_RATIO) {
            return new Quaternionf()
                .rotateZ(slant)
                .mul(alongDiagonal(hand, shape, longest, thinnest));
        }

        Quaternionf rest = frame == ItemTransform.NO_TRANSFORM
            ? new Quaternionf().rotateY((float) Math.PI)
            : rotation(frame);
        boolean plainSprite = size.z <= FLAT_DEPTH && hand.rotation().length() == 0.0F;

        if (solid || plainSprite) {
            Quaternionf upright = outward > 0.0F
                ? new Quaternionf().rotateX((float) Math.PI)
                : new Quaternionf().rotateZ((float) Math.PI);

            upright.mul(rest);

            return isShield(stack) ? upright.rotateLocalZ(shieldTilt) : upright;
        }

        if (size.z <= FLAT_DEPTH && isMirroredSprite(hand)) {
            rest.rotateZ((float) -Math.PI / 2.0F);
        }

        return new Quaternionf()
            .rotateZ(slant)
            .mul(rest);
    }

    private static boolean isShield(ItemStack stack) {
        return stack.getItem() instanceof ShieldItem || stack.is(SHIELDS);
    }

    private static boolean isMirroredSprite(ItemTransform hand) {
        Vector3f towardTopLeft = new Vector3f(-1.0F, 1.0F, 0.0F).normalize();

        return rotation(hand).transform(towardTopLeft).y > RAISED;
    }

    private static Quaternionf alongDiagonal(ItemTransform hand, Bounds shape, int longest, int thinnest) {
        Vector3f grip = hand.translation().negate(new Vector3f());
        rotation(hand).transformInverse(grip);

        float head = shape.centre().get(longest) < grip.get(longest) ? -1.0F : 1.0F;
        Vector3f along = new Vector3f().setComponent(longest, head);
        Vector3f through = new Vector3f().setComponent(thinnest, 1.0F);

        Quaternionf upright = new Quaternionf()
            .lookAlong(through, along);

        return new Quaternionf()
            .rotateZ((float) Math.PI / 4.0F)
            .rotateY((float) Math.PI)
            .mul(upright);
    }

    private static Quaternionf rotation(ItemTransform transform) {
        Vector3fc degrees = transform.rotation();

        return new Quaternionf().rotationXYZ(
            (float) Math.toRadians(degrees.x()),
            (float) Math.toRadians(degrees.y()),
            (float) Math.toRadians(degrees.z())
        );
    }

    private record HeldLayer(
        ItemStackRenderState.LayerRenderState layer,
        ItemTransform hand,
        ItemTransform frame,
        Matrix4f model
    ) {
    }

    private record Bounds(Vector3f min, Vector3f max) {

        static Bounds of(ItemStackRenderState state) {
            Bounds bounds = new Bounds(new Vector3f(Float.POSITIVE_INFINITY), new Vector3f(Float.NEGATIVE_INFINITY));

            state.visitExtents(point -> {
                bounds.min.min(point);
                bounds.max.max(point);
            });

            return bounds;
        }

        boolean isEmpty() {
            return this.min.x > this.max.x;
        }

        Vector3f size() {
            return this.max.sub(this.min, new Vector3f());
        }

        Vector3f centre() {
            return this.min.add(this.max, new Vector3f()).mul(0.5F);
        }

        // How far the handle reaches toward the wearer past the shield's rim.
        float grip(ItemStackRenderState state, float outward) {
            Vector3f centre = this.centre();
            Vector3f reach = this.size().mul(RIM / 2.0F);
            Bounds rim = new Bounds(new Vector3f(Float.POSITIVE_INFINITY), new Vector3f(Float.NEGATIVE_INFINITY));

            state.visitExtents(point -> {
                if (Math.abs(point.x() - centre.x) >= reach.x || Math.abs(point.y() - centre.y) >= reach.y) {
                    rim.min.min(point);
                    rim.max.max(point);
                }
            });

            return outward > 0.0F ? rim.min.z - this.min.z : this.max.z - rim.max.z;
        }
    }
}
