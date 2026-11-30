package org.materialu.launcher;

import android.app.Activity;
import android.app.ActivityOptions;
import android.app.AlertDialog;
import android.appwidget.AppWidgetHost;
import android.appwidget.AppWidgetHostView;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
import android.content.Intent;
import android.content.pm.LauncherApps;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Bundle;
import android.os.Process;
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
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.Toast;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Launcher Material U. La Home mostra lo sfondo di sistema e i widget scelti con pressione lunga sullo sfondo.
 * Scorrendo verso l'alto si apre il cassetto delle app a sezioni; Home o indietro lo chiudono.
 */
public class HomeActivity extends Activity implements AppHost {
    private static final int M_INFO = 1, M_HIDE = 3, M_UNINSTALL = 4, M_AUTO = 5,
            M_FOLDER_NEW = 6, M_FOLDER_OUT = 7, M_SECTION = 200, M_FOLDER_ADD = 300;
    private static final int WIDGET_HOST_ID = 1024, REQ_BIND = 20, REQ_CONFIG = 21;
    private static final PathInterpolator EMPHASIZED = new PathInterpolator(0.05f, 0.7f, 0.1f, 1f);

    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final OnBackInvokedCallback backCallback = this::closeDrawer;
    private FrameLayout root;
    private LinearLayout widgetBox;
    private MuColors col;
    private Store store;
    private DrawerView drawer;
    private LauncherApps launcherApps;
    private AppWidgetHost widgetHost;
    private AppWidgetManager widgetMgr;
    private GestureDetector gestures;
    private int lastRev, pendingWidget = -1;
    private boolean sortDirty, drawerOpen;
    private List<AppEntry> apps = new ArrayList<>();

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
        widgetMgr = AppWidgetManager.getInstance(this);
        widgetHost = new AppWidgetHost(this, WIDGET_HOST_ID);
        gestures = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDown(MotionEvent e) {
                return true;
            }

            @Override
            public boolean onFling(MotionEvent a, MotionEvent b, float vx, float vy) {
                float dp = getResources().getDisplayMetrics().density;
                if (a != null && b != null && !drawerOpen && vy < -800 && a.getY() - b.getY() > 48 * dp) {
                    openDrawer();
                    return true;
                }
                return false;
            }

            @Override
            public void onLongPress(MotionEvent e) {
                if (!drawerOpen) homeMenu();
            }
        });
        build();
        reload();
    }

    @Override
    protected void onStart() {
        super.onStart();
        widgetHost.startListening();
    }

    @Override
    protected void onStop() {
        widgetHost.stopListening();
        super.onStop();
    }

    @Override
    protected void onResume() {
        super.onResume();
        BadgeService.setListener(this::refreshBadges);
        // sfondo, tema, impostazioni o sezioni cambiati: si ricostruisce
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
    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        // il tasto Home mentre il launcher è già in primo piano chiude il cassetto
        if (Intent.ACTION_MAIN.equals(i.getAction())) closeDrawer();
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
    protected void onDestroy() {
        launcherApps.unregisterCallback(packageCallback);
        io.shutdownNow();
        super.onDestroy();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        // su Android più recenti il gesto indietro passa da backCallback; qui è la strada di riserva
        if (drawerOpen) closeDrawer();
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req != REQ_BIND && req != REQ_CONFIG) return;
        if (pendingWidget < 0) return;
        AppWidgetProviderInfo info = widgetMgr.getAppWidgetInfo(pendingWidget);
        if (res != RESULT_OK || info == null) {
            widgetHost.deleteAppWidgetId(pendingWidget);
            pendingWidget = -1;
            return;
        }
        if (req == REQ_BIND && info.configure != null) {
            Intent c = new Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE)
                    .setComponent(info.configure)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pendingWidget);
            startActivityForResult(c, REQ_CONFIG);
            return;
        }
        store.addWidget(pendingWidget);
        addWidgetView(pendingWidget);
        pendingWidget = -1;
    }

    // ---------- Home: widget e menu ----------

    private void homeMenu() {
        new AlertDialog.Builder(this)
                .setItems(new String[]{getString(R.string.add_widget), getString(R.string.settings)}, (d, which) -> {
                    if (which == 0) pickWidget();
                    else openSettings();
                })
                .show();
    }

    private void pickWidget() {
        final List<AppWidgetProviderInfo> infos = widgetMgr.getInstalledProviders();
        if (infos.isEmpty()) {
            Toast.makeText(this, R.string.no_widgets, Toast.LENGTH_SHORT).show();
            return;
        }
        String[] labels = new String[infos.size()];
        for (int i = 0; i < infos.size(); i++) labels[i] = String.valueOf(infos.get(i).loadLabel(getPackageManager()));
        new AlertDialog.Builder(this)
                .setTitle(R.string.add_widget)
                .setItems(labels, (d, which) -> bindWidget(infos.get(which)))
                .show();
    }

    private void bindWidget(AppWidgetProviderInfo info) {
        int id = widgetHost.allocateAppWidgetId();
        pendingWidget = id;
        if (widgetMgr.bindAppWidgetIdIfAllowed(id, info.getProfile(), info.provider, null)) {
            onActivityResult(REQ_BIND, RESULT_OK, null);
            return;
        }
        Intent i = new Intent(AppWidgetManager.ACTION_APPWIDGET_BIND)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, info.provider)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER_PROFILE, info.getProfile());
        startActivityForResult(i, REQ_BIND);
    }

    private void addWidgetView(int id) {
        AppWidgetProviderInfo info = widgetMgr.getAppWidgetInfo(id);
        if (info == null) return;
        final float dp = getResources().getDisplayMetrics().density;
        AppWidgetHostView v = widgetHost.createView(this, id, info);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                Math.round(Math.max(info.minHeight, 60) * dp));
        lp.setMargins(Math.round(12 * dp), Math.round(6 * dp), Math.round(12 * dp), Math.round(6 * dp));
        v.setOnLongClickListener(x -> {
            removeWidget(id);
            return true;
        });
        widgetBox.addView(v, lp);
    }

    private void refreshWidgets() {
        widgetBox.removeAllViews();
        for (int id : store.widgetIds()) addWidgetView(id);
    }

    private void removeWidget(int id) {
        new AlertDialog.Builder(this)
                .setItems(new String[]{getString(R.string.remove_widget)}, (d, which) -> {
                    store.removeWidget(id);
                    widgetHost.deleteAppWidgetId(id);
                    refreshWidgets();
                })
                .show();
    }

    // ---------- interfaccia ----------

    private void build() {
        col = new MuColors(this);
        lastRev = store.rev();
        if (drawer != null) drawer.closeDialogs();
        root.removeAllViews();
        drawerOpen = false;
        getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(backCallback);

        WindowInsetsController wic = getWindow().getInsetsController();
        if (wic != null) {
            int light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            wic.setSystemBarsAppearance(col.night ? 0 : light, light);
        }

        root.setOnTouchListener((v, e) -> gestures.onTouchEvent(e));

        widgetBox = new LinearLayout(this);
        widgetBox.setOrientation(LinearLayout.VERTICAL);
        root.addView(widgetBox, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.TOP));
        refreshWidgets();

        // il cassetto resta già misurato e disegnato, invisibile: aprirlo non deve rifare il layout
        drawer = new DrawerView(this, col, this, store);
        drawer.setVisibility(View.INVISIBLE);
        root.addView(drawer, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        root.setOnApplyWindowInsetsListener((v, in) -> {
            android.graphics.Insets bars = in.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            float dp = getResources().getDisplayMetrics().density;
            widgetBox.setPadding(0, bars.top + Math.round(8 * dp), 0, 0);
            drawer.setInsets(bars.top, bars.bottom);
            return in;
        });
        root.requestApplyInsets();
        drawer.setApps(visibleApps());
    }

    private List<AppEntry> visibleApps() {
        List<AppEntry> out = new ArrayList<>();
        for (AppEntry a : apps) if (!a.hidden) out.add(a);
        return out;
    }

    private void refreshBadges() {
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
            });
        });
    }

    // ---------- cassetto ----------

    private void openDrawer() {
        if (drawerOpen) return;
        drawerOpen = true;
        getOnBackInvokedDispatcher().registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, backCallback);
        drawer.setTranslationY(root.getHeight());
        drawer.setVisibility(View.VISIBLE);
        // animazione sulla scheda grafica: niente ridisegno completo a ogni fotogramma
        drawer.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        drawer.animate().translationY(0).setDuration(320).setInterpolator(EMPHASIZED)
                .withEndAction(() -> drawer.setLayerType(View.LAYER_TYPE_NONE, null));
    }

    private void closeDrawer() {
        if (!drawerOpen) return;
        drawerOpen = false;
        getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(backCallback);
        drawer.reset();
        drawer.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        drawer.animate().translationY(root.getHeight()).setDuration(260).setInterpolator(EMPHASIZED)
                .withEndAction(() -> {
                    if (!drawerOpen) {
                        drawer.setVisibility(View.INVISIBLE);
                        drawer.setLayerType(View.LAYER_TYPE_NONE, null);
                    }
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

    @Override
    public void openSettings() {
        startActivity(new Intent(this, SettingsActivity.class));
    }

    @Override
    public void longPress(AppEntry a, View v) {
        PopupMenu pm = new PopupMenu(this, v);
        Menu m = pm.getMenu();

        m.add(Menu.NONE, M_INFO, Menu.NONE, R.string.app_info);
        SubMenu sm = m.addSubMenu(Menu.NONE, 0, Menu.NONE, R.string.move_to);
        final Map<String, String> names = store.sectionNames();
        for (int i = 0; i < Categories.ALL.length; i++) {
            Categories.Cat cat = Categories.ALL[i];
            if (!cat.key.equals(a.category)) sm.add(Menu.NONE, M_SECTION + i, Menu.NONE, Categories.label(this, names, cat));
        }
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
        if (a.user.equals(Process.myUserHandle())) m.add(Menu.NONE, M_UNINSTALL, Menu.NONE, R.string.uninstall);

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
            } else if (id == M_INFO) {
                launcherApps.startAppDetailsActivity(a.component, a.user, null, null);
                return true;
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
}
