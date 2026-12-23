package info.mudbourn.mmscompat.client.spellengine;

public final class SpellHotbarToggle {
    private static boolean on = true;

    private SpellHotbarToggle() {}

    public static boolean on() {
        return on;
    }

    public static void set(boolean value) {
        on = value;
    }
}
