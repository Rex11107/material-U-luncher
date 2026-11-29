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

    /** Da chiamare fuori dal thread principale: carica icone e le mette a tema. */
    static List<AppEntry> load(Context c, MuColors col) {
        LauncherApps la = c.getSystemService(LauncherApps.class);
        UserManager um = c.getSystemService(UserManager.class);
        List<AppEntry> out = new ArrayList<>();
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
                a.icon = other ? raw : IconThemer.make(raw, col);
                a.category = Categorizer.categorize(pkg, a.label, i.getApplicationInfo().category, other);
                out.add(a);
            }
        }
        final Collator coll = Collator.getInstance();
        coll.setStrength(Collator.PRIMARY);
        Collections.sort(out, (x, y) -> coll.compare(x.label, y.label));
        return out;
    }
}
