package cz.jirnec.callandsmsstats;

import android.graphics.drawable.Drawable;

/**
 * Spotřeba mobilních dat jedné aplikace (UID) za dané období – přijatá + odeslaná.
 */
public class AppDataUsage {

    public final String label;
    public final long bytes;
    /** App icon, or null when none is available. */
    public final Drawable icon;

    public AppDataUsage(String label, long bytes, Drawable icon) {
        this.label = label;
        this.bytes = bytes;
        this.icon = icon;
    }
}
