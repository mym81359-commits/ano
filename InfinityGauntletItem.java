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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Shift + คลิกขวา = สลับพลัง,  คลิกขวา = ใช้พลัง
 *  0 SNAP  : สิ่งมีชีวิต (ที่ไม่ใช่ผู้เล่น) รัศมี 32 บล็อก ตายครึ่งหนึ่งแบบสุ่ม
 *  1 POWER : ระเบิดตรงจุดที่เล็ง
 *  2 TIME  : ฟื้นเลือด/โล่ดูดซับ/กันไฟ/มองเห็นในที่มืด
 *  3 SPACE : เทเลพอร์ตไปจุดที่เล็ง
 */
public class InfinityGauntletItem extends Item {
    private static final String[] MODES = {"SNAP", "POWER", "TIME", "SPACE"};
    private static final ChatFormatting[] COLORS = {
            ChatFormatting.GOLD, ChatFormatting.DARK_PURPLE, ChatFormatting.GREEN, ChatFormatting.BLUE};

    // โหมดเก็บต่อผู้เล่นในหน่วยความจำ (รีเซ็ตเมื่อรีสตาร์ทเซิร์ฟ)
    private static final Map<UUID, Integer> PLAYER_MODE = new HashMap<>();

    public InfinityGauntletItem(Properties properties) {
        super(properties);
    }


    // 26.x: displayClientMessage ถูกแทนที่ด้วย sendOverlayMessage (ใช้ได้กับ ServerPlayer)
    private static void actionbar(Player p, Component c) {
        if (p instanceof ServerPlayer sp) {
            sp.sendOverlayMessage(c);
        }
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(level instanceof ServerLevel sl)) {
            return InteractionResult.SUCCESS;
        }
        ItemStack stack = player.getItemInHand(hand);
        int mode = PLAYER_MODE.getOrDefault(player.getUUID(), 0);

        if (player.isShiftKeyDown()) {
            mode = (mode + 1) % MODES.length;
            PLAYER_MODE.put(player.getUUID(), mode);
            actionbar(player, Component.literal("Infinity Stone: " + MODES[mode]).withStyle(COLORS[mode]));
            sl.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1f, 1.5f);
            return InteractionResult.SUCCESS;
        }

        switch (mode) {
            case 0 -> snap(sl, player, stack);
            case 1 -> power(sl, player, stack);
            case 2 -> time(sl, player, stack);
            case 3 -> space(sl, player, stack);
        }
        return InteractionResult.SUCCESS;
    }

    private void snap(ServerLevel sl, Player player, ItemStack stack) {
        List<LivingEntity> list = sl.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(32),
                e -> !(e instanceof Player) && e.isAlive());
        int killed = 0;
        for (LivingEntity e : list) {
            if (sl.getRandom().nextBoolean()) {
                double y = e.getY() + e.getBbHeight() / 2;
                sl.sendParticles(ParticleTypes.ASH, e.getX(), y, e.getZ(), 60, 0.4, 0.6, 0.4, 0.05);
                sl.sendParticles(ParticleTypes.SMOKE, e.getX(), y, e.getZ(), 30, 0.3, 0.5, 0.3, 0.1);
                e.kill(sl);
                killed++;
            }
        }
        sl.playSound(null, player.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 1f, 0.5f);
        actionbar(player, Component.literal("*snap*  (" + killed + "/" + list.size() + ")").withStyle(ChatFormatting.GOLD));
        player.getCooldowns().addCooldown(stack, 20 * 30);
    }

    private void power(ServerLevel sl, Player player, ItemStack stack) {
        HitResult hit = player.pick(60.0, 0.0f, false);
        Vec3 p = hit.getLocation();
        sl.explode(player, p.x, p.y, p.z, 5.0f, Level.ExplosionInteraction.TNT);
        player.getCooldowns().addCooldown(stack, 20 * 5);
    }

    private void time(ServerLevel sl, Player player, ItemStack stack) {
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20 * 30, 2));
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 20 * 30, 3));
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 20 * 30, 0));
        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 20 * 30, 0));
        sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1, player.getZ(),
                40, 0.5, 1, 0.5, 0.1);
        player.getCooldowns().addCooldown(stack, 20 * 20);
    }

    private void space(ServerLevel sl, Player player, ItemStack stack) {
        HitResult hit = player.pick(40.0, 0.0f, false);
        Vec3 p = hit.getLocation();
        sl.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1, player.getZ(),
                60, 0.4, 0.8, 0.4, 0.3);
        if (player instanceof ServerPlayer sp) {
            Vec3 dest = p.subtract(player.getLookAngle().scale(0.5));
            sp.connection.teleport(dest.x, dest.y, dest.z, sp.getYRot(), sp.getXRot());
        }
        sl.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1f, 1f);
        player.getCooldowns().addCooldown(stack, 20 * 2);
    }
}
