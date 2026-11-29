package dev.aurora;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.particle.TintedParticleEffect;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.concurrent.ThreadLocalRandom;

/** Осенние листья, снег и лёгкая атмосфера. Только ванильные частицы, без шейдеров. */
public final class Weather {
    private static final int[] LEAF_COLORS = {
            0xFFE8731A, 0xFFF2A81D, 0xFFC4411E, 0xFFD9951C, 0xFFB5651D, 0xFF9C3B1B
    };

    private Weather() {
    }

    public static void tick(MinecraftClient mc) {
        ClientWorld w = mc.world;
        ClientPlayerEntity p = mc.player;
        if (w == null || p == null || mc.isPaused()) return;
        if (w.getRegistryKey() != World.OVERWORLD) return;

        ThreadLocalRandom r = ThreadLocalRandom.current();
        double t = (System.currentTimeMillis() % 1_000_000L) / 1000.0;
        double gust = Math.sin(t * 0.35) * 0.5 + 0.5;               // 0..1, порывы
        double wind = Config.wind / 100.0;
        double wx = wind * (0.01 + 0.05 * gust);
        double wz = wind * 0.02 * Math.sin(t * 0.21);

        double px = p.getX(), py = p.getY(), pz = p.getZ();
        BlockPos.Mutable pos = new BlockPos.Mutable();

        boolean autumn = Config.season.equals("autumn");
        boolean winter = Config.season.equals("winter");
        if (autumn || winter) {
            double perTick = (Config.density / 100.0) * (autumn ? 2.5 : 9.0);
            int n = (int) perTick + (r.nextDouble() < perTick - (int) perTick ? 1 : 0);
            for (int i = 0; i < n; i++) {
                double x = px + (r.nextDouble() * 2 - 1) * 14;
                double z = pz + (r.nextDouble() * 2 - 1) * 14;
                double y = py + 2 + r.nextDouble() * 9;
                pos.set(x, y, z);
                if (!w.isSkyVisible(pos)) continue;
                ParticleEffect fx = autumn
                        ? TintedParticleEffect.create(ParticleTypes.TINTED_LEAVES,
                                LEAF_COLORS[r.nextInt(LEAF_COLORS.length)])
                        : ParticleTypes.SNOWFLAKE;
                mc.particleManager.addParticle(fx, x, y, z, wx, -0.03, wz);
            }
        }

        if (Config.atmosphere && r.nextDouble() < 0.6) {
            double x = px + (r.nextDouble() * 2 - 1) * 10;
            double z = pz + (r.nextDouble() * 2 - 1) * 10;
            double y = py - 1 + r.nextDouble() * 7;
            mc.particleManager.addParticle(ParticleTypes.WHITE_ASH, x, y, z, wx * 0.5, 0.0, wz * 0.5);
        }
    }
}
