package com.mochiv2.skill;

import com.mochiv2.entity.MochiFxEntity;
import com.mochiv2.util.MochiUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * [X] Pastry River. Dòng thời gian (tick):
 *  0  : hồ bột trắng lan ra phía trước
 *  10 : vòm sóng bột phồng lên, Hit 1 + làm chậm cực mạnh + giữ chân
 *  32 : cụm gai bột đâm lên từ vũng mochi dưới chân mỗi mục tiêu + sóng áp lực, Hit 2 hất tung
 */
public final class PastryRiverSkill extends Skill {
    private static final float RADIUS = 5.5f;
    private static final int HIT1_TICK = 10;
    private static final int HIT2_TICK = 32;
    private static final float HIT1_DAMAGE = 5f;
    private static final float HIT2_DAMAGE = 8f;

    public PastryRiverSkill() {
        super(1, "X", 200, 0);
    }

    @Override
    public void onPress(ServerPlayerEntity player, MochiState state) {
        ServerWorld world = MochiUtil.world(player);
        Vec3d look = player.getRotationVec(1.0f);
        Vec3d flatLook = new Vec3d(look.x, 0, look.z);
        Vec3d forward = flatLook.lengthSquared() < 1.0e-4 ? new Vec3d(0, 0, 1) : flatLook.normalize();

        Vec3d flat = new Vec3d(player.getX() + forward.x * 6.0, player.getY(), player.getZ() + forward.z * 6.0);
        Vec3d ground = AimUtil.groundBelow(world, player, flat.add(0, 2.5, 0), 9.0);
        Vec3d center = ground != null ? ground : flat;

        state.tasks.add(new Task(center));
        MochiAbility.startCooldown(state, index);
        player.swingHand(Hand.MAIN_HAND);
        MochiUtil.sound(world, player.getX(), player.getY(), player.getZ(), SoundEvents.ENTITY_SLIME_SQUISH, 1.2f, 0.6f);
    }

    private static final class Task implements ActiveTask {
        private final Vec3d center;
        private final List<LivingEntity> caught = new ArrayList<>();
        private int t;

        Task(Vec3d center) {
            this.center = center;
        }

        @Override
        public boolean tick(ServerWorld world, ServerPlayerEntity owner) {
            if (t == 0) {
                // Hồ bột lan rộng trong 10 tick rồi tan dần (tổng ~3.7s)
                Fx.spawn(world, MochiFxEntity.PUDDLE, center.add(0, 0.02, 0), 0, 0, RADIUS, 10f, 74);
                MochiUtil.sound(world, center.x, center.y, center.z, SoundEvents.BLOCK_HONEY_BLOCK_PLACE, 2.0f, 0.6f);
            }
            if (t == HIT1_TICK) hit1(world, owner);
            if (t > HIT1_TICK && t < HIT2_TICK) holdCaught();
            if (t == HIT2_TICK) hit2(world, owner);
            t++;
            return t > HIT2_TICK + 2;
        }

        private void hit1(ServerWorld world, ServerPlayerEntity owner) {
            Fx.spawn(world, MochiFxEntity.DOME, center, 0, 0, RADIUS * 0.95f, 0f, 22);
            caught.addAll(victims(world, owner));
            for (LivingEntity e : caught) {
                Combat.hit(world, owner, e, HIT1_DAMAGE);
                // Slowness VII (amplifier 6) = đứng yên gần như hoàn toàn
                e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 40, 6, false, false));
            }
            world.spawnParticles(ParticleTypes.CLOUD, center.x, center.y + 0.3, center.z, 40, RADIUS * 0.4, 0.3, RADIUS * 0.4, 0.05);
            MochiUtil.sound(world, center.x, center.y, center.z, SoundEvents.ENTITY_SLIME_SQUISH, 2.0f, 0.5f);
        }

        /** Giữ chân: triệt tiêu vận tốc ngang mỗi tick trong lúc vòm bột còn đó. */
        private void holdCaught() {
            for (LivingEntity e : caught) {
                if (!e.isAlive()) continue;
                Vec3d v = e.getVelocity();
                Combat.setVelocity(e, new Vec3d(0, Math.min(0, v.y), 0));
            }
        }

        private void hit2(ServerWorld world, ServerPlayerEntity owner) {
            ThreadLocalRandom rnd = ThreadLocalRandom.current();
            Fx.spawn(world, MochiFxEntity.SHOCK_RING, center.add(0, 0.05, 0), 0, 0, RADIUS, 0f, 14);

            // Mỗi mục tiêu bị một cụm gai lớn đâm lên ngay dưới chân; không ai trúng thì mọc một cụm lớn ở giữa hồ
            boolean any = false;
            for (LivingEntity e : caught) {
                if (!e.isAlive()) continue;
                any = true;
                spawnSpire(world, new Vec3d(e.getX(), center.y, e.getZ()), 4.2f + rnd.nextFloat() * 1.2f);
            }
            if (!any) {
                spawnSpire(world, center, 4.6f);
            }
            // Thêm vài cụm nhỏ hơn rải trên mặt hồ
            int extra = 4 + rnd.nextInt(3);
            for (int i = 0; i < extra; i++) {
                double a = rnd.nextDouble(Math.PI * 2);
                double d = (0.35 + 0.6 * rnd.nextDouble()) * RADIUS;
                spawnSpire(world, new Vec3d(center.x + Math.cos(a) * d, center.y, center.z + Math.sin(a) * d),
                        2.0f + rnd.nextFloat() * 1.4f);
            }

            for (LivingEntity e : caught) {
                if (!e.isAlive()) continue;
                Combat.hit(world, owner, e, HIT2_DAMAGE);
                Vec3d v = e.getVelocity();
                Combat.setVelocity(e, new Vec3d(v.x * 0.2, 1.2, v.z * 0.2)); // hất tung lên cao
            }
            world.spawnParticles(ParticleTypes.EXPLOSION, center.x, center.y + 0.5, center.z, 6, RADIUS * 0.4, 0.4, RADIUS * 0.4, 0);
            world.spawnParticles(ParticleTypes.CLOUD, center.x, center.y + 0.2, center.z, 60, RADIUS * 0.5, 0.2, RADIUS * 0.5, 0.15);
            MochiUtil.sound(world, center.x, center.y, center.z, SoundEvents.ENTITY_GENERIC_EXPLODE, 1.5f, 1.2f);
            MochiUtil.sound(world, center.x, center.y, center.z, SoundEvents.BLOCK_SLIME_BLOCK_BREAK, 2.0f, 0.6f);
        }

        /** Một cụm gai bột (1 gai giữa cao {@code height} + gai cong xung quanh + vũng bột chân + mảnh bột văng). */
        private static void spawnSpire(ServerWorld world, Vec3d pos, float height) {
            float seed = ThreadLocalRandom.current().nextFloat() * 100f;
            Fx.spawn(world, MochiFxEntity.SPIRE, pos.add(0, 0.02, 0), 0, 0, height, seed, 26);
        }

        private List<LivingEntity> victims(ServerWorld world, ServerPlayerEntity owner) {
            List<LivingEntity> list = new ArrayList<>();
            Box box = new Box(center.x - RADIUS, center.y - 1.0, center.z - RADIUS,
                    center.x + RADIUS, center.y + 3.5, center.z + RADIUS);
            for (Entity e : world.getOtherEntities(owner, box)) {
                if (!Combat.canHit(owner, e)) continue;
                double dx = e.getX() - center.x;
                double dz = e.getZ() - center.z;
                if (dx * dx + dz * dz <= RADIUS * RADIUS) list.add((LivingEntity) e);
            }
            return list;
        }
    }
}
