package org.materialu.launcher;

import android.content.Context;
import android.content.res.Configuration;

import java.util.Objects;

/**
 * Palette Material You letta dai colori di sistema (system_accent / system_neutral),
 * che Android ricava dallo sfondo: cambiando sfondo cambiano anche cassetto, chip e icone.
 */
final class MuColors {
    final boolean night;
    final int surface, container, onSurface, onSurfaceVariant;
    final int primary, onPrimary, primaryContainer, onPrimaryContainer;
    final int secondaryContainer, onSecondaryContainer;
    /** Firma della palette: se cambia (nuovo sfondo, tema chiaro/scuro) l'interfaccia si ricostruisce. */
    final int sig;

    MuColors(Context c) {
        night = (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        surface = c.getColor(night ? android.R.color.system_neutral1_900 : android.R.color.system_neutral1_10);
        container = c.getColor(night ? android.R.color.system_neutral1_800 : android.R.color.system_neutral2_50);
        onSurface = c.getColor(night ? android.R.color.system_neutral1_100 : android.R.color.system_neutral1_900);
        onSurfaceVariant = c.getColor(night ? android.R.color.system_neutral2_200 : android.R.color.system_neutral2_700);
        primary = c.getColor(night ? android.R.color.system_accent1_200 : android.R.color.system_accent1_600);
        onPrimary = c.getColor(night ? android.R.color.system_accent1_800 : android.R.color.system_accent1_0);
        primaryContainer = c.getColor(night ? android.R.color.system_accent1_700 : android.R.color.system_accent1_100);
        onPrimaryContainer = c.getColor(night ? android.R.color.system_accent1_100 : android.R.color.system_accent1_900);
        secondaryContainer = c.getColor(night ? android.R.color.system_accent2_700 : android.R.color.system_accent2_100);
        onSecondaryContainer = c.getColor(night ? android.R.color.system_accent2_100 : android.R.color.system_accent2_900);
        sig = Objects.hash(night, surface, primary, primaryContainer, secondaryContainer);
    }

    static int alpha(int color, int a) {
        return (color & 0x00FFFFFF) | (a << 24);
    }
}
