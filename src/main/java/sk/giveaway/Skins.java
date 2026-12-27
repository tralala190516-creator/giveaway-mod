package sk.giveaway;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.client.Minecraft;

/** Pomocky. */
public final class Skins {
    private Skins() { }

    public static String pickOne(Collection<String> names, long seed) {
        List<String> list = new ArrayList<>(names);
        if (list.isEmpty()) return "";
        return list.get(Round.pick(list.size(), seed));
    }

    /** Farba hraca (nahradza hlavu zo skinu). */
    public static int color(String name) {
        int h = Math.abs(name.hashCode());
        return 0xFF000000
                | ((70 + (h & 0x7F)) << 16)
                | ((70 + ((h >> 8) & 0x7F)) << 8)
                | (70 + ((h >> 16) & 0x7F));
    }

    public static int width(String text) {
        return Minecraft.getInstance().font.width(text);
    }
}
