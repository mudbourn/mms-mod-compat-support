package info.mudbourn.mmscompat.mixin.nekomasfixed;

import info.mudbourn.mmscompat.nekoma.RimeSnowballGoal;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(targets = "net.greenjab.nekomasfixed.registry.entity.Rime")
public abstract class RimeMixin extends Zombie {

    protected RimeMixin(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
    }

    @ModifyArg(
        method = "addBehaviourGoals",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/ai/goal/GoalSelector;addGoal(ILnet/minecraft/world/entity/ai/goal/Goal;)V"
        ),
        index = 1
    )
    private Goal mmsCompat$throwOnlyWhenOutrun(Goal ranged) {
        return new RimeSnowballGoal(this);
    }

    // Spear users back away from close targets, so rimes never hold one.
    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        super.populateDefaultEquipmentSlots(random, difficulty);

        if (this.getMainHandItem().has(DataComponents.ATTACK_RANGE)) {
            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        }
    }

    @Override
    public boolean canHoldItem(ItemStack stack) {
        return !stack.has(DataComponents.ATTACK_RANGE) && super.canHoldItem(stack);
    }
}
