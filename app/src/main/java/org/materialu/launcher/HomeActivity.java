package org.materialu.launcher;

import android.app.Activity;
import android.app.ActivityOptions;
import android.content.Intent;
import android.content.pm.LauncherApps;
import android.content.pm.ShortcutInfo;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.UserHandle;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.SubMenu;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.animation.PathInterpolator;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Schermata Home: sfondo del telefono, dock con le app preferite, cassetto a sezioni (scorri in alto).
 * Pressione lunga sullo sfondo: impostazioni del launcher. Solo API standard di Android.
 */
public class HomeActivity extends Activity implements AppHost {
    private static final PathInterpolator EMPHASIZED = new PathInterpolator(0.05f, 0.7f, 0.1f, 1f);

    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private FrameLayout root;
    private LinearLayout dock;
    private MuColors col;
    private Store store;
    private DrawerView drawer;
    private int insetTop, insetBottom, lastRev;
    private boolean drawerOpen, sortDirty;
    private List<AppEntry> apps = new ArrayList<>();
    private final List<AppTile.Badge> dockBadges = new ArrayList<>();
    private LauncherApps launcherApps;
    private FrameLayout.LayoutParams bottomLp;
    private View bottomBar;

    private final OnBackInvokedCallback backCallback = () -> {
        if (drawerOpen) closeDrawer();
    };

    private final LauncherApps.Callback packageCallback = new LauncherApps.Callback() {
        @Override
        public void onPackageRemoved(String p, UserHandle u) {
            reload();
        }

        @Override
        public void onPackageAdded(String p, UserHandle u) {
            reload();
        }

        @Override
        public void onPackageChanged(String p, UserHandle u) {
            reload();
        }

        @Override
        public void onPackagesAvailable(String[] p, UserHandle u, boolean replacing) {
            reload();
        }

        @Override
        public void onPackagesUnavailable(String[] p, UserHandle u, boolean replacing) {
            reload();
        }
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        store = new Store(this);
        getWindow().setDecorFitsSystemWindows(false);
        root = new FrameLayout(this);
        setContentView(root);
        launcherApps = getSystemService(LauncherApps.class);
        launcherApps.registerCallback(packageCallback);
        build();
        reload();
    }

    @Override
    protected void onResume() {
        super.onResume();
        BadgeService.setListener(this::refreshBadges);
        // sfondo cambiato, tema scuro/chiaro o impostazioni modificate: si ricostruisce
        if (new MuColors(this).sig != col.sig || store.rev() != lastRev) {
            build();
            reload();
        } else {
            if (sortDirty) {
                sortDirty = false;
                reload(); // "più usate": l'ordine si aggiorna dopo aver aperto un'app
            }
            refreshBadges();
        }
    }

    @Override
    protected void onPause() {
        BadgeService.setListener(null);
        super.onPause();
    }

    @Override
    public void onConfigurationChanged(Configuration c) {
        super.onConfigurationChanged(c);
        if (new MuColors(this).sig != col.sig) {
            build();
            reload();
        }
    }

    @Override
    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        // il tasto Home mentre si è già qui chiude il cassetto
        if (Intent.ACTION_MAIN.equals(i.getAction()) && drawerOpen) closeDrawer();
    }

    @Override
    protected void onDestroy() {
        launcherApps.unregisterCallback(packageCallback);
        io.shutdownNow();
        super.onDestroy();
    }

    // ---------- interfaccia ----------

    private void build() {
        col = new MuColors(this);
        lastRev = store.rev();
        if (drawer != null) drawer.closeDialogs();
        root.removeAllViews();
        dockBadges.clear();
        drawerOpen = false;
        getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(backCallback);
        final float dp = getResources().getDisplayMetrics().density;

        WindowInsetsController wic = getWindow().getInsetsController();
        if (wic != null) {
            int light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            wic.setSystemBarsAppearance(col.night ? 0 : light, light);
        }

        // gesti: scorrere in su = cassetto, pressione lunga = impostazioni
        final GestureDetector gd = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDown(MotionEvent e) {
                return true;
            }

            @Override
            public boolean onFling(MotionEvent a, MotionEvent b, float vx, float vy) {
                if (a == null) return false;
                float dy = b.getY() - a.getY();
                if (vy < -800 && dy < -48 * dp) {
                    openDrawer();
                    return true;
                }
                return false;
            }

            @Override
            public void onLongPress(MotionEvent e) {
                startActivity(new Intent(HomeActivity.this, SettingsActivity.class));
            }
        });
        root.setOnTouchListener((v, e) -> gd.onTouchEvent(e));

        // parte bassa: pulsante del cassetto e dock
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.VERTICAL);
        bar.setGravity(Gravity.CENTER_HORIZONTAL);

        dock = new LinearLayout(this);
        dock.setGravity(Gravity.CENTER);
        dock.setPadding(Math.round(8 * dp), Math.round(4 * dp), Math.round(8 * dp), Math.round(4 * dp));
        GradientDrawable dockBg = new GradientDrawable();
        dockBg.setColor(MuColors.alpha(col.container, 0xE6));
        dockBg.setCornerRadius(36 * dp);
        dock.setBackground(dockBg);

        ImageView open = new ImageView(this);
        open.setImageResource(R.drawable.ic_cat_misc);
        open.setColorFilter(col.onPrimaryContainer);
        open.setContentDescription(getString(R.string.open_drawer));
        open.setScaleType(ImageView.ScaleType.CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(col.primaryContainer);
        bg.setCornerRadius(28 * dp);
        open.setBackground(bg);
        open.setOnClickListener(v -> openDrawer());
        LinearLayout.LayoutParams ol = new LinearLayout.LayoutParams(Math.round(72 * dp), Math.round(48 * dp));
        ol.bottomMargin = Math.round(12 * dp);
        bar.addView(open, ol);
        LinearLayout.LayoutParams dl = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        bar.addView(dock, dl);

        bottomBar = bar;
        bottomLp = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM);
        bottomLp.bottomMargin = Math.round(16 * dp) + insetBottom;
        root.addView(bar, bottomLp);

        drawer = new DrawerView(this, col, this, store);
        drawer.setVisibility(View.GONE);
        root.addView(drawer, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        drawer.setInsets(insetTop, insetBottom);

        root.setOnApplyWindowInsetsListener((v, in) -> {
            android.graphics.Insets bars = in.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            android.graphics.Insets ime = in.getInsets(WindowInsets.Type.ime());
            insetTop = bars.top;
            insetBottom = Math.max(bars.bottom, ime.bottom);
            bottomLp.bottomMargin = Math.round(16 * dp) + bars.bottom;
            bottomBar.setLayoutParams(bottomLp);
            drawer.setInsets(insetTop, insetBottom);
            return in;
        });
        root.requestApplyInsets();
        drawer.setApps(visibleApps());
        fillDock();
    }

    private List<AppEntry> visibleApps() {
        List<AppEntry> out = new ArrayList<>();
        for (AppEntry a : apps) if (!a.hidden) out.add(a);
        return out;
    }

    private void fillDock() {
        dock.removeAllViews();
        dockBadges.clear();
        final float dp = getResources().getDisplayMetrics().density;
        int n = 0;
        for (String key : store.dock()) {
            for (AppEntry a : apps) {
                if (!a.key.equals(key)) continue;
                View t = AppTile.create(this, col, a, false, this, dockBadges);
                dock.addView(t, new LinearLayout.LayoutParams(Math.round(64 * dp), Math.round(76 * dp)));
                n++;
                break;
            }
        }
        dock.setVisibility(n == 0 ? View.GONE : View.VISIBLE);
    }

    private void refreshBadges() {
        AppTile.refresh(dockBadges);
        if (drawer != null) drawer.refreshBadges();
    }

    private void reload() {
        final MuColors c = col;
        io.execute(() -> {
            final List<AppEntry> list = AppRepository.load(this, c, store);
            runOnUiThread(() -> {
                if (isDestroyed() || c != col) return;
                apps = list;
                drawer.setApps(visibleApps());
                fillDock();
            });
        });
    }

    // ---------- azioni sulle app ----------

    @Override
    public void launch(AppEntry a, View v) {
        store.countLaunch(a.key);
        if (store.sort() == 1) sortDirty = true;
        try {
            Rect r = new Rect();
            v.getGlobalVisibleRect(r);
            Bundle opts = ActivityOptions.makeScaleUpAnimation(v, 0, 0, v.getWidth(), v.getHeight()).toBundle();
            launcherApps.startMainActivity(a.component, a.user, r, opts);
        } catch (Exception ignored) {
            // app rimossa o non avviabile: la lista si aggiorna da sola
        }
    }

    private static final int M_INFO = 1, M_DOCK = 2, M_HIDE = 3, M_UNINSTALL = 4, M_AUTO = 5,
            M_FOLDER_NEW = 6, M_FOLDER_OUT = 7, M_SHORTCUT = 100, M_SECTION = 200, M_FOLDER_ADD = 300;

    @Override
    public void longPress(AppEntry a, View v) {
        PopupMenu pm = new PopupMenu(this, v);
        Menu m = pm.getMenu();

        // scorciatoie dell'app (es. "Nuovo messaggio")
        final List<ShortcutInfo> shortcuts = new ArrayList<>();
        try {
            LauncherApps.ShortcutQuery q = new LauncherApps.ShortcutQuery()
                    .setPackage(a.component.getPackageName())
                    .setQueryFlags(LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC
                            | LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST
                            | LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED);
            List<ShortcutInfo> list = launcherApps.getShortcuts(q, a.user);
            if (list != null) {
                for (ShortcutInfo s : list) {
                    if (s.isEnabled() && shortcuts.size() < 4) shortcuts.add(s);
                }
            }
        } catch (Exception ignored) {
            // senza il permesso di launcher predefinito l'elenco non è disponibile: si salta
        }
        for (int i = 0; i < shortcuts.size(); i++) {
            CharSequence label = shortcuts.get(i).getShortLabel();
            m.add(Menu.NONE, M_SHORTCUT + i, Menu.NONE, label == null ? "" : label);
        }

        m.add(Menu.NONE, M_INFO, Menu.NONE, R.string.app_info);
        boolean inDock = store.dock().contains(a.key);
        m.add(Menu.NONE, M_DOCK, Menu.NONE, inDock ? R.string.remove_dock : R.string.add_dock);
        SubMenu sm = m.addSubMenu(Menu.NONE, 0, Menu.NONE, R.string.move_to);
        final java.util.Map<String, String> names = store.sectionNames();
        for (int i = 0; i < Categories.ALL.length; i++) {
            Categories.Cat cat = Categories.ALL[i];
            if (!cat.key.equals(a.category)) sm.add(Menu.NONE, M_SECTION + i, Menu.NONE, Categories.label(this, names, cat));
        }
        // cartelle della stessa sezione
        SubMenu fm = m.addSubMenu(Menu.NONE, 0, Menu.NONE, R.string.folder);
        final List<Store.Folder> folders = store.folders();
        for (int i = 0; i < folders.size() && i < 50; i++) {
            Store.Folder f = folders.get(i);
            if (f.section.equals(a.category) && !f.keys.contains(a.key)) {
                fm.add(Menu.NONE, M_FOLDER_ADD + i, Menu.NONE, getString(R.string.add_to_folder, f.name));
            }
        }
        fm.add(Menu.NONE, M_FOLDER_NEW, Menu.NONE, R.string.new_folder);
        if (store.folderOf(a.key) != null) fm.add(Menu.NONE, M_FOLDER_OUT, Menu.NONE, R.string.remove_from_folder);
        if (store.overrides().containsKey(a.key)) m.add(Menu.NONE, M_AUTO, Menu.NONE, R.string.section_auto);
        m.add(Menu.NONE, M_HIDE, Menu.NONE, R.string.hide_app);
        if (!Categorizer.WORK.equals(a.category) || a.user.equals(android.os.Process.myUserHandle())) {
            m.add(Menu.NONE, M_UNINSTALL, Menu.NONE, R.string.uninstall);
        }

        pm.setOnMenuItemClickListener((MenuItem it) -> {
            int id = it.getItemId();
            if (id >= M_SECTION && id < M_SECTION + Categories.ALL.length) {
                store.setOverride(a.key, Categories.ALL[id - M_SECTION].key);
            } else if (id >= M_FOLDER_ADD && id < M_FOLDER_ADD + 50) {
                store.addToFolder(folders.get(id - M_FOLDER_ADD).id, a.key);
            } else if (id == M_FOLDER_OUT) {
                store.removeFromFolders(a.key);
            } else if (id == M_FOLDER_NEW) {
                Dialogs.prompt(this, R.string.folder_name, "", name -> {
                    if (name.isEmpty()) return;
                    store.newFolder(name, a.category, a.key);
                    build();
                    reload();
                });
                return true;
            } else if (id >= M_SHORTCUT && id < M_SHORTCUT + 10) {
                try {
                    launcherApps.startShortcut(shortcuts.get(id - M_SHORTCUT), null, null);
                } catch (Exception ignored) {
                }
                return true;
            } else if (id == M_INFO) {
                launcherApps.startAppDetailsActivity(a.component, a.user, null, null);
                return true;
            } else if (id == M_DOCK) {
                toggleDock(a);
            } else if (id == M_AUTO) {
                store.setOverride(a.key, null);
            } else if (id == M_HIDE) {
                store.hide(a.key, a.label);
                Toast.makeText(this, R.string.hidden_toast, Toast.LENGTH_SHORT).show();
            } else if (id == M_UNINSTALL) {
                try {
                    startActivity(new Intent(Intent.ACTION_DELETE, Uri.parse("package:" + a.component.getPackageName())));
                } catch (Exception ignored) {
                }
                return true;
            } else {
                return false;
            }
            build();
            reload();
            return true;
        });
        pm.show();
    }

    @Override
    public void storeChanged() {
        lastRev = store.rev();
    }

    private void toggleDock(AppEntry a) {
        List<String> d = store.dock();
        if (d.remove(a.key)) {
            store.setDock(d);
        } else if (d.size() >= Store.DOCK_MAX) {
            Toast.makeText(this, R.string.dock_full, Toast.LENGTH_SHORT).show();
        } else {
            d.add(a.key);
            store.setDock(d);
        }
    }

    // ---------- cassetto ----------

    private void openDrawer() {
        if (drawerOpen) return;
        drawerOpen = true;
        getOnBackInvokedDispatcher().registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, backCallback);
        drawer.setVisibility(View.VISIBLE);
        drawer.setTranslationY(root.getHeight());
        drawer.animate().translationY(0).setDuration(380).setInterpolator(EMPHASIZED).withEndAction(null);
    }

    private void closeDrawer() {
        if (!drawerOpen) return;
        drawerOpen = false;
        getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(backCallback);
        drawer.reset();
        drawer.animate().translationY(root.getHeight()).setDuration(260).setInterpolator(EMPHASIZED)
                .withEndAction(() -> {
                    if (!drawerOpen) drawer.setVisibility(View.GONE);
                });
    }
}
