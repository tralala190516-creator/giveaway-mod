package sk.giveaway;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Animacie vsetkych sest hier. */
public final class Games {
    private Games() { }

    /** Hrac na obrazovke: farebny blok, meno a stav. */
    private static void player(GuiGraphicsExtractor g, Font font, String name, String state, int x, int y, int color) {
        int w = 10 + font.width(name) + (state.isEmpty() ? 0 : font.width(state) + 8);
        g.fill(x - w / 2, y, x + w / 2, y + 16, color);
        g.fill(x - w / 2 + 2, y + 2, x - w / 2 + 14, y + 14, Skins.color(name));
        g.text(font, name, x - w / 2 + 18, y + 4, 0xFFFFFFFF);
        if (!state.isEmpty()) g.text(font, state, x - w / 2 + 24 + font.width(name), y + 4, 0xFFFFDDDD);
    }

    private static void title(GuiGraphicsExtractor g, Font font, int width, String text) {
        g.centeredText(font, text, width / 2, 16, 0xFFFFD700);
    }

    /** Vsetky hry naraz kresli toto jedine volanie. */
    public static void render(GuiGraphicsExtractor g, Font font, int width, int height) {
        List<String> names = new ArrayList<>(Round.players);
        int cx = width / 2, cy = height / 2;
        String game = Round.game();
        title(g, font, width, game.toUpperCase());
        if (names.isEmpty()) {
            g.centeredText(font, "Cakam na hracov", cx, cy, 0xFFFFFFFF);
            return;
        }
        long seed = Round.seed();
        int win = Round.pick(names.size(), seed);
        float t = Round.progress();
        switch (game) {
            case "Sumo" -> sumo(g, font, width, height, cx, cy, names, win, t);
            case "Boat Racing" -> race(g, font, width, height, names, win, t, false);
            case "Horse Racing" -> race(g, font, width, height, names, win, t, true);
            case "Spin the Wheel" -> wheel(g, font, width, height, cx, cy, names, win, t);
            case "Floor is Lava" -> lava(g, font, width, height, cx, cy, names, win, t);
            default -> traffic(g, font, width, height, cx, cy, names, win, t);
        }
    }

    /** Sumo: kruh sa zmensuje, hraci vypadaju. */
    private static void sumo(GuiGraphicsExtractor g, Font font, int width, int height, int cx, int cy,
                             List<String> names, int winner, float t) {
        int ring = (int) (Math.min(cx, cy) * (1 - t * 0.65f));
        g.fill(cx - ring, cy - ring, cx + ring, cy + ring, 0xAA8B6231);
        g.fill(cx - ring - 4, cy - ring - 4, cx + ring + 4, cy - ring, 0xFF6B4A16);
        g.fill(cx - ring - 4, cy + ring, cx + ring + 4, cy + ring + 4, 0xFF6B4A16);
        for (int i = 0; i < names.size(); i++) {
            double a = 2 * Math.PI * i / Math.max(1, names.size());
            float r = ring * 0.85f;
            int x = cx + (int) (Math.cos(a) * r);
            int y = cy + (int) (Math.sin(a) * r);
            boolean out = i != winner && t > 0.45f + i * 0.05f;
            player(g, font, names.get(i), out ? "OUT" : "", x, y, out ? 0xAAFF3333 : 0xAA33AA33);
        }
        g.centeredText(font, "Ring: " + (ring * 2) + "   " + names.size() + " fighters", cx, height - 40, 0xFFFFFFFF);
    }

    /** Preteky: kone alebo clny. */
    private static void race(GuiGraphicsExtractor g, Font font, int width, int height, List<String> names,
                             int winner, float t, boolean horse) {
        int left = 30, right = width - 40;
        int top = 44;
        int lane = Math.max(18, Math.min(24, (height - top - 40) / Math.max(1, names.size())));
        for (int i = 0; i < names.size(); i++) {
            int y = top + i * lane;
            double end = i == winner ? 1 : 0.72 + (i * 7 % names.size()) * 0.2 / names.size();
            double p = end * t + Math.sin(t * 12 + i * 2) * 0.07 * Math.sin(Math.PI * t);
            p = Math.max(0, Math.min(i == winner ? 1 : 0.96, p));
            int x = left + (int) (p * (right - left));
            g.fill(left, y, right, y + 17, horse ? 0xAA5A3D1E : 0xAA1D4E89);
            g.fill(right - 3, y, right, y + 17, 0xFFFFFFFF);
            if (horse) {
                g.fill(x, y + 6, x + 10, y + 12, 0xFFC68642);
                g.fill(x + 9, y + 2, x + 13, y + 8, 0xFFC68642);
                g.fill(x + 1, y + 12, x + 3, y + 16, 0xFF3B2410);
                g.fill(x + 8, y + 12, x + 10, y + 16, 0xFF3B2410);
            } else {
                g.fill(x, y + 9, x + 14, y + 14, 0xFFB5763A);
                g.fill(x + 6, y + 2, x + 8, y + 9, 0xFFFFFFFF);
            }
            g.text(font, names.get(i), left + 4, y + 4, 0xFFFFFFFF);
        }
        g.text(font, horse ? "FINISH" : "FINISH", right - 30, top - 12, 0xFFFFFFFF);
    }

    /** Koleso stastia. */
    private static void wheel(GuiGraphicsExtractor g, Font font, int width, int height, int cx, int cy,
                              List<String> names, int winner, float t) {
        int n = Math.max(1, names.size());
        int active = (int) Math.floor((1 - Math.pow(1 - t, 3)) * (n * 6 + winner)) % n;
        int r = Math.max(50, Math.min(140, cy - 70));
        for (int i = 0; i < n; i++) {
            double a = 2 * Math.PI * i / n - Math.PI / 2;
            int x = cx + (int) (Math.cos(a) * r * 1.9);
            int y = cy + (int) (Math.sin(a) * r * 0.9);
            int w = Math.max(38, font.width(names.get(i)) / 2 + 12);
            g.fill(x - w, y - 6, x + w, y + 15, i == active ? 0xFFE0A000 : 0xAA333355);
            g.fill(x - w + 3, y - 3, x - w + 15, y + 12, Skins.color(names.get(i)));
            g.text(font, names.get(i), x - w + 19, y + 2, 0xFFFFFFFF);
        }
        g.centeredText(font, names.get(active), cx, cy, 0xFFFFFF55);
        g.centeredText(font, "Spinning...", cx, height - 40, 0xFFFFFFFF);
    }

    /** Floor is Lava: lava stuha zo spodu. */
    private static void lava(GuiGraphicsExtractor g, Font font, int width, int height, int cx, int cy,
                             List<String> names, int winner, float t) {
        int lava = (int) (height * (0.25f + t * 0.6f));
        g.fill(0, height - lava, width, height, 0xAAFF4400);
        g.fill(0, height - lava, width, height - lava + 5, 0xFFFFAA00);
        g.text(font, "FLOOR IS LAVA", 12, 34, 0xFFFF6600);
        for (int i = 0; i < names.size(); i++) {
            int col = i % 6;
            int row = i / 6;
            int x = 60 + col * 90;
            int base = height - 70 - row * 30;
            int y = base - (int) ((base - 60) * (1 - t) * (0.4f + (i % 3) * 0.2f));
            int top = height - lava;
            boolean burned = y > top - 10;
            player(g, font, names.get(i), burned ? "BURNED" : "", x, burned ? top - 8 : y,
                    burned ? 0xAAFF3333 : 0xAA33AA33);
        }
        g.centeredText(font, "Lava height: " + lava + "   safe " + Math.max(0, names.size() - (int) (t * names.size())),
                cx, height - 36, 0xFFFFFFFF);
    }

    /** Red Light Green Light: hrac sa hybe len pri zelenej. */
    private static void traffic(GuiGraphicsExtractor g, Font font, int width, int height, int cx, int cy,
                                List<String> names, int winner, float t) {
        boolean green = ((int) (Round.now() / 700)) % 2 == 0;
        g.fill(cx - 120, 40, cx - 40, 80, green ? 0xFF22AA22 : 0xFF331111);
        g.fill(cx + 40, 40, cx + 120, 80, green ? 0xFF331111 : 0xFFFF2222);
        g.centeredText(font, green ? "GREEN LIGHT - RUN!" : "RED LIGHT - FREEZE!", cx, 90, green ? 0xFF55FF55 : 0xFFFF5555);
        int finish = 60;
        for (int i = 0; i < names.size(); i++) {
            int y = 120 + i * Math.max(20, Math.min(28, (height - 190) / Math.max(1, names.size())));
            boolean caught = i != winner && t > 0.5f + i * 0.04f;
            double p = (1 - t) * 0.9 + (green ? 0.05 : 0);
            int x = finish + (int) (p * (width - 120));
            if (caught) x = finish + 20;
            player(g, font, names.get(i), caught ? "CAUGHT" : "", x, y, caught ? 0xAAFF3333 : 0xAA33AA33);
        }
        g.text(font, "FINISH", width - 70, 100, 0xFFFFFFFF);
    }
}
