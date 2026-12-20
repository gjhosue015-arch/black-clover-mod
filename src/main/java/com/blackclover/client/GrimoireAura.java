package com.blackclover.client;

import com.blackclover.BlackCloverMod;
import com.blackclover.GrimoireItem;
import com.blackclover.GrimoireType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

/** Actualiza la animacion del libro y genera las particulas de aura de cada grimorio. */
@Mod.EventBusSubscriber(modid = BlackCloverMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class GrimoireAura {

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !event.side.isClient()) return;

        Player player = event.player;
        GrimoireState state = GrimoireState.get(player.getUUID());

        ItemStack held = player.getMainHandItem();
        boolean holding = held.getItem() instanceof GrimoireItem;
        if (holding) {
            state.type = ((GrimoireItem) held.getItem()).getType();
        }
        state.tick(holding);

        if (player.isInvisible() || player.isSpectator()) return;

        boolean open = state.open > 0.3F && state.type != null;
        GrimoireType type;
        double x, y, z;
        double yaw = Math.toRadians(player.yBodyRot);
        Minecraft mc = Minecraft.getInstance();

        if (open) {
            type = state.type;
            if (player == mc.player && mc.options.getCameraType().isFirstPerson()) {
                Vec3 eye = player.getEyePosition();
                Vec3 look = player.getViewVector(1.0F);
                Vec3 right = look.cross(new Vec3(0.0D, 1.0D, 0.0D)).normalize();
                x = eye.x + look.x * 0.85D - right.x * 0.22D;
                y = eye.y + look.y * 0.85D - 0.22D;
                z = eye.z + look.z * 0.85D - right.z * 0.22D;
            } else {
                x = player.getX() - Math.sin(yaw) * GrimoireFloat.FRONT_DIST;
                z = player.getZ() + Math.cos(yaw) * GrimoireFloat.FRONT_DIST;
                y = player.getY() + GrimoireFloat.SHOULDER_Y + GrimoireFloat.FRONT_HEIGHT
                        + GrimoireFloat.bob(player.tickCount);
            }
        } else {
            ItemStack stack = GrimoireFloat.find(player);
            if (!(stack.getItem() instanceof GrimoireItem grimoire)) return;
            type = grimoire.getType();
            x = player.getX() + Math.cos(yaw) * GrimoireFloat.SIDE;
            z = player.getZ() + Math.sin(yaw) * GrimoireFloat.SIDE;
            y = player.getY() + GrimoireFloat.SHOULDER_Y + GrimoireFloat.HEIGHT
                    + GrimoireFloat.bob(player.tickCount) + 0.15D;
        }

        spawn(player.level(), type, x, y, z, player.tickCount, open);
    }

    private static void spawn(Level level, GrimoireType type, double x, double y, double z, int tick, boolean open) {
        RandomSource r = level.random;
        int count = open ? 3 : 1;
        double radius = open ? 0.5D : 0.3D;

        for (int k = 0; k < count; k++) {
            double a = tick * 0.35D + k * 2.1D;
            double rx = x + Math.cos(a) * radius;
            double rz = z + Math.sin(a) * radius;
            double ry = y + (r.nextDouble() - 0.5D) * 0.7D;
            double sx = x + (r.nextDouble() - 0.5D) * 0.9D;
            double sz = z + (r.nextDouble() - 0.5D) * 0.9D;

            switch (type) {
                case ONE_LEAF -> { // Fuego morado
                    level.addParticle(new DustColorTransitionOptions(
                            new Vector3f(0.75F, 0.25F, 1.0F), new Vector3f(0.18F, 0.0F, 0.35F), 1.8F),
                            rx, ry, rz, 0.0D, 0.06D, 0.0D);
                    if (r.nextBoolean()) {
                        level.addParticle(ParticleTypes.DRAGON_BREATH, sx, y - 0.2D, sz, 0.0D, 0.03D, 0.0D);
                    }
                    if (r.nextBoolean()) {
                        level.addParticle(ParticleTypes.WITCH, rx, ry, rz, 0.0D, 0.02D, 0.0D);
                    }
                    if (r.nextInt(4) == 0) {
                        level.addParticle(ParticleTypes.PORTAL, rx, ry, rz, 0.0D, 0.1D, 0.0D);
                    }
                }
                case TWO_LEAF -> { // Tierra
                    level.addParticle(new DustParticleOptions(new Vector3f(0.55F, 0.35F, 0.15F), 1.3F),
                            rx, ry, rz, 0.0D, 0.0D, 0.0D);
                    level.addParticle(new DustParticleOptions(new Vector3f(1.0F, 0.75F, 0.25F), 0.8F),
                            sx, ry, sz, 0.0D, 0.02D, 0.0D);
                    if (r.nextBoolean()) {
                        level.addParticle(new BlockParticleOption(ParticleTypes.FALLING_DUST,
                                Blocks.DIRT.defaultBlockState()), sx, y + 0.4D, sz, 0.0D, 0.0D, 0.0D);
                    }
                }
                case THREE_LEAF -> { // Agua
                    level.addParticle(new DustParticleOptions(new Vector3f(0.2F, 0.55F, 1.0F), 1.3F),
                            rx, ry, rz, 0.0D, 0.0D, 0.0D);
                    level.addParticle(new DustParticleOptions(new Vector3f(0.7F, 0.9F, 1.0F), 0.8F),
                            sx, ry, sz, 0.0D, 0.02D, 0.0D);
                    if (r.nextBoolean()) {
                        level.addParticle(ParticleTypes.FALLING_WATER, sx, y + 0.3D, sz, 0.0D, 0.0D, 0.0D);
                    }
                    if (r.nextInt(3) == 0) {
                        level.addParticle(ParticleTypes.DRIPPING_WATER, sx, y + 0.2D, sz, 0.0D, 0.0D, 0.0D);
                    }
                }
                case FOUR_LEAF -> { // Viento
                    level.addParticle(new DustParticleOptions(new Vector3f(0.25F, 0.9F, 0.4F), 1.2F),
                            rx, ry, rz, 0.0D, 0.0D, 0.0D);
                    level.addParticle(ParticleTypes.CLOUD, rx, ry, rz,
                            -Math.sin(a) * 0.05D, 0.01D, Math.cos(a) * 0.05D);
                    if (r.nextInt(3) == 0) {
                        level.addParticle(ParticleTypes.HAPPY_VILLAGER, sx, ry, sz, 0.0D, 0.0D, 0.0D);
                    }
                }
                case FIVE_LEAF -> { // Antimagia: aura roja y negra
                    level.addParticle(new DustParticleOptions(new Vector3f(0.0F, 0.0F, 0.0F), 1.8F),
                            rx, ry, rz, 0.0D, 0.03D, 0.0D);
                    level.addParticle(new DustColorTransitionOptions(
                            new Vector3f(0.9F, 0.05F, 0.1F), new Vector3f(0.2F, 0.0F, 0.02F), 1.4F),
                            sx, ry, sz, 0.0D, 0.05D, 0.0D);
                    if (r.nextInt(3) == 0) {
                        level.addParticle(ParticleTypes.SMOKE, sx, y + 0.2D, sz, 0.0D, 0.05D, 0.0D);
                    }
                    if (r.nextInt(5) == 0) {
                        level.addParticle(ParticleTypes.ELECTRIC_SPARK, rx, ry, rz, 0.0D, 0.0D, 0.0D);
                    }
                }
            }
        }
    }
}
