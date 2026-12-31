package br.mod.thor;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class RachaTrovaoItem extends AxeItem {
    public RachaTrovaoItem(Properties properties) {
        super(ToolMaterial.NETHERITE, 6.0F, -3.0F, properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;

        if (!player.isShiftKeyDown()) {
            ThrownAxe axe = new ThrownAxe(ThorMod.THROWN, level);
            axe.setOwner(player);
            axe.setPos(player.getX(), player.getEyeY() - 0.2, player.getZ());
            axe.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.8F, 0.0F);
            level.addFreshEntity(axe);
            player.getCooldowns().addCooldown(stack, 40);
        } else if (player.getXRot() < -20.0F) {
            Vec3 look = player.getLookAngle().scale(2.2);
            player.push(look.x, look.y + 0.3, look.z);
            player.hurtMarked = true;
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 160));
            player.getCooldowns().addCooldown(stack, 40);
        } else {
            for (LivingEntity mob : level.getEntitiesOfClass(LivingEntity.class,
                    player.getBoundingBox().inflate(6.0), e -> e != player)) {
                mob.hurtServer(server, player.damageSources().playerAttack(player), 10.0F);
                Vec3 away = mob.position().subtract(player.position()).normalize();
                mob.push(away.x * 1.5, 0.6, away.z * 1.5);
                mob.hurtMarked = true;
            }
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    player.getX(), player.getY() + 0.3, player.getZ(), 200, 3.0, 0.2, 3.0, 0.2);
            player.getCooldowns().addCooldown(stack, 100);
        }
        return InteractionResult.SUCCESS;
    }
}
