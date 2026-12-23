package info.mudbourn.mmscompat.nekoma;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

// Claims no movement flag, so the melee chase keeps running while snowballs fly.
public final class RimeSnowballGoal extends Goal {
    private static final int CHASE_TICKS = 60;
    private static final int THROW_INTERVAL = 40;
    private static final double RANGE_SQR = 15.0 * 15.0;

    private final Zombie rime;
    private int chaseTicks;
    private int throwCooldown;

    public RimeSnowballGoal(Zombie rime) {
        this.rime = rime;
    }

    @Override
    public boolean canUse() {
        return this.rime.getTarget() instanceof Player player && player.isAlive();
    }

    @Override
    public void start() {
        this.chaseTicks = 0;
        this.throwCooldown = 0;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity target = this.rime.getTarget();

        if (target == null) {
            return;
        }

        if (this.rime.isWithinMeleeAttackRange(target)) {
            this.start();
            return;
        }

        this.chaseTicks++;
        this.throwCooldown--;

        if (this.chaseTicks < CHASE_TICKS || this.throwCooldown > 0) {
            return;
        }

        if (this.rime.distanceToSqr(target) > RANGE_SQR || !this.rime.getSensing().hasLineOfSight(target)) {
            return;
        }

        this.throwSnowball(target);
        this.throwCooldown = THROW_INTERVAL;
    }

    private void throwSnowball(LivingEntity target) {
        Snowball snowball = new Snowball(this.rime.level(), this.rime, new ItemStack(Items.SNOWBALL));

        double dx = target.getX() - this.rime.getX();
        double dy = target.getY(1.0 / 3.0) - snowball.getY();
        double dz = target.getZ() - this.rime.getZ();
        double lift = Math.sqrt(dx * dx + dz * dz) * 0.2;

        snowball.shoot(
            dx,
            dy + lift,
            dz,
            1.6F,
            14.0F
        );

        this.rime.swingForAttack(InteractionHand.MAIN_HAND);
        this.rime.playSound(
            SoundEvents.SNOW_GOLEM_SHOOT,
            1.0F,
            0.4F / (this.rime.getRandom().nextFloat() * 0.4F + 0.8F)
        );
        this.rime.level().addFreshEntity(snowball);
    }
}
