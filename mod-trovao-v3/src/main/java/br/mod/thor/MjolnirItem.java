package br.mod.thor;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class MjolnirItem extends Item {
    public MjolnirItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        if (!player.isShiftKeyDown()) {
            // Arremesso: usa o mesmo projetil do machado, com a aparencia do martelo
            ThrownAxe thrown = new ThrownAxe(ThorMod.THROWN, level);
            thrown.setItem(stack.copy());
            thrown.setOwner(player);
            thrown.setPos(player.getX(), player.getEyeY() - 0.2, player.getZ());
            thrown.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.8F, 0.0F);
            level.addFreshEntity(thrown);
            player.getCooldowns().addCooldown(stack, 40);
        } else if (player.getXRot() < -20.0F) {
            Vec3 look = player.getLookAngle().scale(2.2);
            player.push(look.x, look.y + 0.3, look.z);
            player.hurtMarked = true;
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 160));
            player.getCooldowns().addCooldown(stack, 40);
        } else {
            HitResult hit = player.pick(64.0, 0.0F, false);
            if (hit.getType() == HitResult.Type.MISS
                    || hit.getLocation().distanceTo(player.position()) < 5.0) {
                return InteractionResult.FAIL;
            }
            LightningBolt bolt = new LightningBolt(EntityType.LIGHTNING_BOLT, level);
            bolt.snapTo(hit.getLocation());
            level.addFreshEntity(bolt);
            player.getCooldowns().addCooldown(stack, 20);
        }
        return InteractionResult.SUCCESS;
    }
}
