package net.spriteclient;

import java.util.ArrayList;
import java.util.List;

public final class Modules {
    public static final String[] CATEGORIES = {"HUD", "Info", "Player"};

    public static final List<Module> ALL = new ArrayList<>();

    // ---------------- HUD ----------------
    public static final Module WATERMARK  = add("Watermark",    "Sprite badge in the top-left corner.", "HUD", true, false);
    public static final Module KEYSTROKES = add("Keystrokes",   "WASD, mouse buttons and space, lit live.", "HUD", true, false);
    public static final Module ARMOR      = add("Armor Status", "Worn armor and durability on the left.", "HUD", true, false);

    // ---------------- Info ---------------
    public static final Module FPS        = add("FPS",          "Live frames-per-second readout.", "Info", true, false);
    public static final Module COORDS     = add("Coordinates",  "Your XYZ position.", "Info", false, false);
    public static final Module SPEED      = add("Speed",        "Current speed in blocks per second.", "Info", false, false);
    public static final Module CPS        = add("CPS",          "Left | right clicks per second.", "Info", false, false);
    public static final Module COMPASS    = add("Compass",      "Facing direction and axis.", "Info", false, false);
    public static final Module CLOCK      = add("Clock",        "Your real-world time.", "Info", false, false);

    // ---------------- Player -------------
    public static final Module AUTO_SPRINT = add("Auto Sprint", "Sprint automatically while moving forward.", "Player", false, false);
    public static final Module ALWAYS_SNEAK = add("Always Sneak", "Hold sneak for you.", "Player", false, false);
    public static final Module FULLBRIGHT  = add("Fullbright",  "See in the dark (client-side night vision).", "Player", false, false);
    public static final Module ZOOM        = add("Zoom",        "Hold the zoom key (default C) to zoom in.", "Player", true, false);
    public static final Module FLIGHT      = add("Flight",      "Creative-style flight. Server needs allow-flight.", "Player", false, false);

    private static Module add(String n, String d, String c, boolean on, boolean spOnly) {
        Module m = new Module(n, d, c, spOnly);
        m.enabled = on;
        m.anim = on ? 1f : 0f;
        ALL.add(m);
        return m;
    }

    public static List<Module> inCategory(String cat) {
        List<Module> out = new ArrayList<>();
        for (Module m : ALL) if (m.category.equals(cat)) out.add(m);
        return out;
    }

    private Modules() {}
}
