package pl.twojnick.bombamod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.ParticleTypes;

import java.util.concurrent.ThreadLocalRandom;

/** Swiateczny snieg - czysto wizualne czasteczki po stronie klienta. */
public final class SnowEffect {
    public static boolean enabled = true;

    private SnowEffect() {}

    public static void tick(MinecraftClient mc) {
        if (!enabled || mc.world == null || mc.player == null || mc.isPaused()) return;
        ThreadLocalRandom r = ThreadLocalRandom.current();
        double px = mc.player.getX();
        double py = mc.player.getY();
        double pz = mc.player.getZ();

        // platki sniegu
        for (int i = 0; i < 18; i++) {
            double x = px + (r.nextDouble() - 0.5) * 30;
            double z = pz + (r.nextDouble() - 0.5) * 30;
            double y = py + 3 + r.nextDouble() * 7;
            mc.world.addParticle(ParticleTypes.SNOWFLAKE, x, y, z,
                (r.nextDouble() - 0.5) * 0.02, -0.06, (r.nextDouble() - 0.5) * 0.02);
        }

        // spadajace sniezki
        for (int i = 0; i < 2; i++) {
            double x = px + (r.nextDouble() - 0.5) * 22;
            double z = pz + (r.nextDouble() - 0.5) * 22;
            double y = py + 5 + r.nextDouble() * 4;
            mc.world.addParticle(ParticleTypes.ITEM_SNOWBALL, x, y, z, 0, -0.25, 0);
        }
    }
}
