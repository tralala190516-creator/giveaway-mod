package sk.giveaway;

/** Casovac efektu po vyhre (3 sekundy). */
public final class Win {
    private static long start;
    private static boolean running;

    private Win() { }

    public static void start() {
        start = Round.now();
        running = true;
        Fx.start();
    }

    public static void stop() {
        running = false;
        Fx.stop();
    }

    public static float progress() {
        if (!running) return 1;
        return Math.min(1, (Round.now() - start) / 3000f);
    }

    public static boolean active() {
        return running && Round.now() - start < 3000;
    }

    /** Volane kazdy tik. */
    public static void update() {
        Fx.tick();
    }
}
