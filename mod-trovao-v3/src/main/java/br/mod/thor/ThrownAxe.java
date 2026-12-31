package br.mod.thor;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class ThrownAxe extends ThrowableItemProjectile {
    public ThrownAxe(EntityType<? extends ThrownAxe> type, Level level) {
        super(type, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ThorMod.AXE;
    }

    // "sem gravidade" marca que o machado está voltando (sincroniza com o cliente)
    @Override
    public void tick() {
        if (!isNoGravity()) {
            super.tick();
            if (tickCount > 20) setNoGravity(true);
            return;
        }
        baseTick();
        Entity owner = getOwner();
        if (owner != null) {
            Vec3 way = owner.getEyePosition().subtract(position());
            if (!level().isClientSide() && way.length() < 1.5) {
                discard();
                return;
            }
            setDeltaMovement(way.normalize().scale(1.6));
        }
        setPos(position().add(getDeltaMovement()));
        if (!level().isClientSide() && (owner == null || !owner.isAlive() || tickCount > 120)) discard();
    }

    @Override
    protected void onHit(HitResult hit) {
        if (!(level() instanceof ServerLevel server) || isNoGravity()) return;
        Entity owner = getOwner();
        if (hit instanceof EntityHitResult entityHit) {
            if (entityHit.getEntity() == owner) return;
            entityHit.getEntity().hurtServer(server, damageSources().thrown(this, owner), 12.0F);
        }
        if (owner != null && owner.position().distanceTo(hit.getLocation()) >= 5.0) {
            LightningBolt bolt = new LightningBolt(EntityType.LIGHTNING_BOLT, server);
            bolt.snapTo(hit.getLocation());
            server.addFreshEntity(bolt);
        }
        setNoGravity(true);
    }
}
