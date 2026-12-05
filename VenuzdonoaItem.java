package net.example.thanosmod.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Venuzdonoa - ดาบของ Anos Voldigoad ("ผู้ลบล้างเหตุผล")
 *  - ฟันโดน: ลบเอฟเฟกต์ทั้งหมดของเป้าหมาย + ดาเมจทำลายล้างเพิ่ม 8 (ข้ามเกราะ/Resistance/โล่ดูดซับ/ช่วงอมตะ)
 *  - คลิกขวา: Abolish Slash คลื่นฟันด้านหน้า 16 บล็อก ดาเมจทำลายล้าง 30 (ข้ามทุกการป้องกัน) คูลดาวน์ 4 วินาที
 */
public class VenuzdonoaItem extends Item {
    public VenuzdonoaItem(Properties properties) {
        super(properties);
    }


    /** ลบล้างตรรกะ: ลบเอฟเฟกต์ทั้งหมด แล้วหักเลือดตรง ๆ (ไม่ผ่านเกราะ/ช่วงอมตะ) ถ้าเลือดหมดให้ kill */
    private static void abolish(ServerLevel sl, LivingEntity e, float amount) {
        e.removeAllEffects();
        float hp = e.getHealth() - amount;
        if (hp <= 0f) {
            e.kill(sl);
        } else {
            e.setHealth(hp);
        }
    }

    // 26.x: displayClientMessage ถูกแทนที่ด้วย sendOverlayMessage
    private static void actionbar(Player p, Component c) {
        if (p instanceof ServerPlayer sp) {
            sp.sendOverlayMessage(c);
        }
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.postHurtEnemy(stack, target, attacker);
        if (target.level() instanceof ServerLevel sl) {
            abolish(sl, target, 8.0f);   // ลบเอฟเฟกต์ + หักเลือดตรง ๆ ข้ามเกราะ/Resistance/ช่วงอมตะ
            sl.sendParticles(ParticleTypes.SQUID_INK,
                    target.getX(), target.getY() + target.getBbHeight() / 2, target.getZ(),
                    25, 0.3, 0.5, 0.3, 0.05);
            sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                    target.getX(), target.getY() + target.getBbHeight() / 2, target.getZ(),
                    10, 0.3, 0.5, 0.3, 0.02);
        }
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(level instanceof ServerLevel sl)) {
            return InteractionResult.SUCCESS;
        }
        ItemStack stack = player.getItemInHand(hand);
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();

        // วาดเส้นฟันตามทิศที่มอง
        for (int i = 1; i <= 16; i++) {
            Vec3 p = eye.add(look.scale(i));
            sl.sendParticles(ParticleTypes.SWEEP_ATTACK, p.x, p.y, p.z, 1, 0, 0, 0, 0);
            sl.sendParticles(ParticleTypes.SQUID_INK, p.x, p.y, p.z, 4, 0.2, 0.2, 0.2, 0.01);
        }

        List<LivingEntity> targets = sl.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(16),
                e -> e != player && e.isAlive() && e.distanceTo(player) <= 16);
        int hit = 0;
        for (LivingEntity e : targets) {
            Vec3 dir = e.position().add(0, e.getBbHeight() / 2, 0).subtract(eye).normalize();
            if (dir.dot(look) > 0.85) {
                abolish(sl, e, 30.0f);
                hit++;
            }
        }
        sl.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.5f, 0.5f);
        sl.playSound(null, player.blockPosition(), SoundEvents.WITHER_SHOOT, SoundSource.PLAYERS, 1f, 0.6f);
        actionbar(player, Component.literal("Venuzdonoa - Abolish (" + hit + ")").withStyle(ChatFormatting.DARK_RED));
        player.getCooldowns().addCooldown(stack, 20 * 4);
        return InteractionResult.SUCCESS;
    }
}
