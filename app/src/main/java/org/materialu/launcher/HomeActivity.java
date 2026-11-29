package org.materialu.launcher;

import android.app.Activity;
import android.app.ActivityOptions;
import android.content.Intent;
import android.content.pm.LauncherApps;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.UserHandle;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Schermata Home: mostra lo sfondo del telefono. Scorrendo verso l'alto (o toccando il pulsante) si apre il
 * cassetto delle app a sezioni. Solo API standard di Android, nessuna regola per produttore.
 */
public class HomeActivity extends Activity {
    private static final PathInterpolator EMPHASIZED = new PathInterpolator(0.05f, 0.7f, 0.1f, 1f);

    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private FrameLayout root;
    private MuColors col;
    private DrawerView drawer;
    private int insetTop, insetBottom;
    private boolean drawerOpen;
    private List<AppEntry> apps = new ArrayList<>();
    private LauncherApps launcherApps;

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
        // lo sfondo è cambiato (o è scattato il tema scuro/chiaro): i colori si rileggono
        if (new MuColors(this).sig != col.sig) {
            build();
            reload();
        }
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

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (drawerOpen) closeDrawer();
    }

    // ---------- interfaccia ----------

    private void build() {
        col = new MuColors(this);
        root.removeAllViews();
        drawerOpen = false;

        WindowInsetsController wic = getWindow().getInsetsController();
        if (wic != null) {
            int light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            wic.setSystemBarsAppearance(col.night ? 0 : light, light);
        }

        // gesto: scorrere in su apre il cassetto, pressione lunga apre la scelta dello sfondo
        final float dp = getResources().getDisplayMetrics().density;
        final GestureDetector gd = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDown(MotionEvent e) {
                return true;
            }

            @Override
            public boolean onFling(MotionEvent a, MotionEvent b, float vx, float vy) {
                if (a != null && vy < -800 && a.getY() - b.getY() > 48 * dp) {
                    openDrawer();
                    return true;
                }
                return false;
            }

            @Override
            public void onLongPress(MotionEvent e) {
                pickWallpaper();
            }
        });
        root.setOnTouchListener((v, e) -> gd.onTouchEvent(e));

        // pulsante a pillola in basso (tonale, colore preso dallo sfondo)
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
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(Math.round(72 * dp), Math.round(56 * dp),
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        lp.bottomMargin = Math.round(24 * dp);
        root.addView(open, lp);
        root.setOnApplyWindowInsetsListener((v, in) -> {
            android.graphics.Insets bars = in.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            android.graphics.Insets ime = in.getInsets(WindowInsets.Type.ime());
            insetTop = bars.top;
            insetBottom = Math.max(bars.bottom, ime.bottom);
            lp.bottomMargin = Math.round(24 * dp) + bars.bottom;
            open.setLayoutParams(lp);
            if (drawer != null) drawer.setInsets(insetTop, insetBottom);
            return in;
        });

        drawer = new DrawerView(this, col, new DrawerView.Host() {
            @Override
            public void launch(AppEntry app, View source) {
                launchApp(app, source);
            }

            @Override
            public void appInfo(AppEntry app) {
                launcherApps.startAppDetailsActivity(app.component, app.user, null, null);
            }
        });
        drawer.setVisibility(View.GONE);
        root.addView(drawer, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        drawer.setInsets(insetTop, insetBottom);
        root.requestApplyInsets();
        drawer.setApps(apps);
    }

    private void reload() {
        final MuColors c = col;
        io.execute(() -> {
            final List<AppEntry> list = AppRepository.load(this, c);
            runOnUiThread(() -> {
                if (isDestroyed() || c != col) return;
                apps = list;
                drawer.setApps(list);
            });
        });
    }

    private void launchApp(AppEntry a, View v) {
        try {
            Rect r = new Rect();
            v.getGlobalVisibleRect(r);
            android.os.Bundle opts = ActivityOptions.makeScaleUpAnimation(v, 0, 0, v.getWidth(), v.getHeight()).toBundle();
            launcherApps.startMainActivity(a.component, a.user, r, opts);
        } catch (Exception ignored) {
            // app rimossa o non avviabile: la lista si aggiorna da sola
        }
    }

    private void pickWallpaper() {
        try {
            startActivity(Intent.createChooser(new Intent(Intent.ACTION_SET_WALLPAPER), null));
        } catch (Exception ignored) {
        }
    }

    // ---------- cassetto ----------

    private void openDrawer() {
        if (drawerOpen) return;
        drawerOpen = true;
        drawer.setVisibility(View.VISIBLE);
        drawer.setTranslationY(root.getHeight());
        drawer.animate().translationY(0).setDuration(380).setInterpolator(EMPHASIZED).setListener(null);
    }

    private void closeDrawer() {
        if (!drawerOpen) return;
        drawerOpen = false;
        drawer.reset();
        drawer.animate().translationY(root.getHeight()).setDuration(260).setInterpolator(EMPHASIZED)
                .withEndAction(() -> {
                    if (!drawerOpen) drawer.setVisibility(View.GONE);
                });
    }
}
