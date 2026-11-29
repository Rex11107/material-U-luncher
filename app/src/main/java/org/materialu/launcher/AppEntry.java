package org.materialu.launcher;

import android.content.ComponentName;
import android.graphics.drawable.Drawable;
import android.os.UserHandle;

/** Un'app avviabile: etichetta, componente, profilo, icona già a tema e categoria. */
final class AppEntry {
    String label;
    ComponentName component;
    UserHandle user;
    Drawable icon;
    String category;
    /** Chiave stabile: componente + profilo. */
    String key;
    boolean hidden;
}
