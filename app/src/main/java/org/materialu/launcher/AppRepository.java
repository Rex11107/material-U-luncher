package org.materialu.launcher;

import android.content.Context;
import android.content.pm.LauncherActivityInfo;
import android.content.pm.LauncherApps;
import android.graphics.drawable.Drawable;
import android.os.Process;
import android.os.UserHandle;
import android.os.UserManager;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Legge le app installate (di tutti i profili) con le API standard di Android. */
final class AppRepository {
    private AppRepository() {
    }

    /** Icona già disegnata alla dimensione della griglia: il cassetto non la ridisegna a ogni scorrimento. */
    private static Drawable toBitmap(Drawable d, Context c) {
        float dp = c.getResources().getDisplayMetrics().density;
        int s = Math.max(1, Math.round(56 * dp));
        android.graphics.Bitmap b = android.graphics.Bitmap.createBitmap(s, s, android.graphics.Bitmap.Config.ARGB_8888);
        d.setBounds(0, 0, s, s);
        d.draw(new android.graphics.Canvas(b));
        return new android.graphics.drawable.BitmapDrawable(c.getResources(), b);
    }

    /** Da chiamare fuori dal thread principale: carica icone e le mette a tema. */
    static List<AppEntry> load(Context c, MuColors col, Store store) {
        LauncherApps la = c.getSystemService(LauncherApps.class);
        UserManager um = c.getSystemService(UserManager.class);
        List<AppEntry> out = new ArrayList<>();
        java.util.Map<String, String> overrides = store.overrides();
        java.util.Map<String, String> hidden = store.hidden();
        boolean themed = store.themedIcons();
        UserHandle me = Process.myUserHandle();
        for (UserHandle u : um.getUserProfiles()) {
            boolean other = !u.equals(me);
            for (LauncherActivityInfo i : la.getActivityList(null, u)) {
                String pkg = i.getComponentName().getPackageName();
                if (pkg.equals(c.getPackageName())) continue;
                AppEntry a = new AppEntry();
                a.label = String.valueOf(i.getLabel());
                a.component = i.getComponentName();
                a.user = u;
                Drawable raw = other ? i.getBadgedIcon(0) : i.getIcon(0);
                a.icon = toBitmap(other || !themed ? raw : IconThemer.make(raw, col), c);
                a.key = a.component.flattenToString() + "@" + u.hashCode();
                a.hidden = hidden.containsKey(a.key);
                String ov = overrides.get(a.key);
                a.category = ov != null ? ov
                        : Categorizer.categorize(pkg, a.label, i.getApplicationInfo().category, other);
                out.add(a);
            }
        }
        final Collator coll = Collator.getInstance();
        coll.setStrength(Collator.PRIMARY);
        Collections.sort(out, (x, y) -> coll.compare(x.label, y.label));
        if (store.sort() == 1) {
            final java.util.Map<String, Integer> counts = store.counts();
            Collections.sort(out, (x, y) -> Integer.compare(counts.getOrDefault(y.key, 0), counts.getOrDefault(x.key, 0)));
        }
        return out;
    }
}
