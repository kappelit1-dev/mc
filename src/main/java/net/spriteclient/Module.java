package net.spriteclient;

public class Module {
    public final String name;
    public final String description;
    public final String category;
    /** Cheat-style modules that only run in singleplayer worlds. */
    public final boolean singleplayerOnly;
    public boolean enabled;
    /** 0..1 animation value used by the GUI switch. */
    public float anim;

    public Module(String name, String description, String category, boolean singleplayerOnly) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.singleplayerOnly = singleplayerOnly;
    }

    public String id() {
        return name.toLowerCase().replace(' ', '_');
    }

    public void toggle() {
        enabled = !enabled;
    }
}
