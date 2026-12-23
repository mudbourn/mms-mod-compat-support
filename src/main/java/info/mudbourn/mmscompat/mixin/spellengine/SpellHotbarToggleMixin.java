package info.mudbourn.mmscompat.mixin.spellengine;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.KeyMapping;
import info.mudbourn.mmscompat.client.spellengine.SpellHotbarToggle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.spell_engine.client.input.SpellHotbar")
public abstract class SpellHotbarToggleMixin {
    @WrapOperation(
        method = "handleSlotsInternal",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;isDown()Z", ordinal = 0)
    )
    private boolean mmsCompat$bypassUnlessToggled(KeyMapping bypass, Operation<Boolean> original) {
        return original.call(bypass) || !SpellHotbarToggle.on();
    }
}
