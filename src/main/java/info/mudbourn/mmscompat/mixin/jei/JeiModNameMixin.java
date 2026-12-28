package info.mudbourn.mmscompat.mixin.jei;

import info.mudbourn.mmscompat.label.LiveLabels;
import mezz.jei.api.ingredients.ITypedIngredient;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Pseudo
@Mixin(targets = "mezz.jei.library.helpers.ModIdHelper", remap = false)
public abstract class JeiModNameMixin {
    @Inject(
        method = "getModNameForTooltip",
        at = @At("HEAD"),
        cancellable = true,
        remap = false
    )
    private <T> void mmsCompat$liveLabel(ITypedIngredient<T> ingredient, CallbackInfoReturnable<Optional<Component>> cir) {
        if (!(ingredient.getIngredient() instanceof ItemStack stack)) {
            return;
        }

        String label = LiveLabels.of(stack);

        if (label == null) {
            return;
        }

        cir.setReturnValue(
            Optional.of(
                Component.literal(label).withStyle(
                    ChatFormatting.BLUE,
                    ChatFormatting.ITALIC
                )
            )
        );
    }
}
