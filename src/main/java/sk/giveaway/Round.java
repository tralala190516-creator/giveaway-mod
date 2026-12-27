package sk.giveaway;

import java.util.LinkedHashSet;
import java.util.Set;

/** Stav kola. Bezi dalej aj ked zavries obrazovku. */
public final class Round {
    /** Vsetky hry. */
    public static final String[] GAMES = {
            "Sumo", "Boat Racing", "Horse Racing", "Spin the Wheel",
            "Floor is Lava", "Red Light Green Light"
    };

    public static volatile int gameIndex;
    public static volatile int duration = 30;
    public static volatile String prize = "1000000";
    public static volatile String status = "Manual (use Test player)";
    public static volatile boolean live;
    public static volatile boolean finished;
    public static volatile long start;
    public static volatile String winner = "";
    public static final Set<String> players = new LinkedHashSet<>();

    private Round() { }

    public static long now() { return System.currentTimeMillis(); }

    public static String game() { return GAMES[Math.max(0, Math.min(gameIndex, GAMES.length - 1))]; }

    /** Rovnake cislo pre vsetkych divakov. */
    public static long seed() { return start * 31L + gameIndex * 7L; }

    /** 0..1, ako daleko je kolo. */
    public static float progress() {
        if (!live) return 1;
        float p = (now() - start) / (duration * 1000f);
        return Math.max(0, Math.min(1, p));
    }

    public static long secondsLeft() {
        return Math.max(0, (start + duration * 1000L - now() + 999) / 1000);
    }

    public static void begin() {
        players.clear();
        winner = "";
        Win.stop();
        start = now();
        live = true;
        finished = false;
    }

    public static void finish() {
        winner = players.isEmpty() ? "" : Skins.pickOne(players, seed() * 17L);
        live = false;
        finished = true;
        Win.start();
    }

    public static void reset() {
        live = false;
        finished = false;
        players.clear();
        winner = "";
        Win.stop();
    }

    public static void tick() {
        Win.update();
        if (live && now() - start >= duration * 1000L) finish();
    }

    /** Hrac sa prihlasil do giveawayu. */
    public static void join(String user) {
        if (live && !players.contains(user)) players.add(user);
    }

    /** Nahodne cislo 0..n-1 pre dane semeno. */
    public static int pick(int n, long seed) {
        long x = seed * 6364136223846793005L + 1442695040888963407L;
        x ^= x >>> 33;
        x *= 0xff51afd7ed558ccdL;
        x ^= x >>> 33;
        return (int) Math.floorMod(x, Math.max(1, n));
    }
}
