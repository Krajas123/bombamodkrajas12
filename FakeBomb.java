package pl.twojnick.bombamod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Stan efektu - wszystko lokalne, tylko wizualne. */
public final class FakeBomb {
    public static final long LAG_MS = 10_000;   // faza 1: bardzo mocne lagi
    public static final long FADE_MS = 10_000;  // faza 2: gracz znika
    public static final long TOTAL_MS = LAG_MS + FADE_MS;

    private record Bomb(String nick, long start) {}

    private static final Map<String, Bomb> RUNNING = new ConcurrentHashMap<>();
    private static final Set<String> KICKED = ConcurrentHashMap.newKeySet();

    private FakeBomb() {}

    private static String norm(String s) {
        if (s == null) return "";
        String stripped = Formatting.strip(s);
        return (stripped == null ? "" : stripped).toLowerCase(Locale.ROOT);
    }

    private static boolean hit(String k, PlayerEntity p) {
        return k.equals(norm(p.getName().getString()))
            || k.equals(norm(p.getNameForScoreboard()))
            || norm(p.getDisplayName().getString()).contains(k);
    }

    public static void start(String nick) {
        String k = norm(nick);
        if (RUNNING.containsKey(k) || KICKED.contains(k)) return;
        RUNNING.put(k, new Bomb(nick, System.currentTimeMillis()));
    }

    public static void restore(String nick) {
        String k = norm(nick);
        RUNNING.remove(k);
        KICKED.remove(k);
    }

    /** -1 = nie wystartowano; 0..TOTAL_MS = w trakcie; TOTAL_MS = gracz wyrzucony */
    public static long elapsed(String nick) {
        String k = norm(nick);
        if (KICKED.contains(k)) return TOTAL_MS;
        Bomb b = RUNNING.get(k);
        if (b == null) return -1;
        return Math.min(TOTAL_MS, System.currentTimeMillis() - b.start);
    }

    /** Czy gracz o tym nicku jest teraz widoczny w swiecie. */
    public static boolean playerNearby(String nick) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null) return false;
        String k = norm(nick);
        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p != mc.player && hit(k, p)) return true;
        }
        return false;
    }

    /** Wolane co klatke z mixina - czy gracz ma byc ukryty. */
    public static boolean shouldHide(PlayerEntity p) {
        if (RUNNING.isEmpty() && KICKED.isEmpty()) return false;
        for (String k : KICKED) {
            if (hit(k, p)) return true;
        }
        for (Map.Entry<String, Bomb> e : RUNNING.entrySet()) {
            if (!hit(e.getKey(), p)) continue;
            long el = System.currentTimeMillis() - e.getValue().start;
            long group;
            double chance;
            if (el < LAG_MS) {
                // faza 1: bardzo mocne lagi - szybkie mrugniecia, ~50-60% czasu schowany
                group = el / 110;
                chance = 0.45 + 0.15 * (el / (double) LAG_MS);
            } else {
                // faza 2: coraz rzadziej widoczny, az calkiem znika
                group = el / 250;
                double t = Math.min(1.0, (el - LAG_MS) / (double) FADE_MS);
                chance = 0.6 + 0.4 * t;
            }
            return rand(group, e.getKey().hashCode()) < chance;
        }
        return false;
    }

    private static double rand(long slot, int salt) {
        long h = slot * 0x9E3779B97F4A7C15L ^ salt;
        h ^= h >>> 33; h *= 0xff51afd7ed558ccdL; h ^= h >>> 33;
        return (h >>> 11) * 0x1.0p-53;
    }

    public static void tick(MinecraftClient mc) {
        if (RUNNING.isEmpty()) return;
        long now = System.currentTimeMillis();
        for (Map.Entry<String, Bomb> e : RUNNING.entrySet()) {
            if (now - e.getValue().start >= TOTAL_MS) {
                RUNNING.remove(e.getKey());
                KICKED.add(e.getKey());
                if (mc.inGameHud != null) {
                    mc.inGameHud.getChatHud().addMessage(
                        Text.literal(e.getValue().nick + " left the game").formatted(Formatting.YELLOW));
                }
            }
        }
    }
}
