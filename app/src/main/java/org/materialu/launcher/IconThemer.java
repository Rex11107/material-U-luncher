package org.materialu.launcher;

import android.graphics.drawable.AdaptiveIconDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.InsetDrawable;
import android.os.Build;

/**
 * Icone a tema come sui telefoni con Material You: se l'app offre il livello monocromatico (Android 13+)
 * lo si colora con i colori dello sfondo; le altre restano com'è, quelle vecchie sono messe su una base.
 */
final class IconThemer {
    private IconThemer() {
    }

    static Drawable make(Drawable src, MuColors col) {
        if (src instanceof AdaptiveIconDrawable) {
            if (Build.VERSION.SDK_INT >= 33) {
                Drawable mono = ((AdaptiveIconDrawable) src).getMonochrome();
                if (mono != null) {
                    Drawable.ConstantState cs = mono.getConstantState();
                    Drawable fg = (cs != null ? cs.newDrawable() : mono).mutate();
                    fg.setTint(col.onPrimaryContainer);
                    return new AdaptiveIconDrawable(new ColorDrawable(col.primaryContainer), fg);
                }
            }
            return src;
        }
        // icona non adattiva: base in tinta con la forma di sistema
        return new AdaptiveIconDrawable(new ColorDrawable(col.container), new InsetDrawable(src, 0.2f));
    }
}
