package org.materialu.launcher;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Map;

/** Impostazioni del launcher, con gli stessi colori Material You della Home. */
public class SettingsActivity extends Activity {
    private Store store;
    private MuColors col;
    private float dp;
    private ScrollView scroll;
    private LinearLayout body;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        store = new Store(this);
        dp = getResources().getDisplayMetrics().density;
        getWindow().setDecorFitsSystemWindows(false);
        scroll = new ScrollView(this);
        scroll.setOnApplyWindowInsetsListener((v, in) -> {
            android.graphics.Insets bars = in.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            v.setPadding(0, bars.top, 0, bars.bottom);
            return in;
        });
        setContentView(scroll);
        build();
    }

    @Override
    protected void onResume() {
        super.onResume();
        build(); // al ritorno da una schermata di sistema lo stato delle notifiche può essere cambiato
    }

    private int px(float v) {
        return Math.round(v * dp);
    }

    private void build() {
        col = new MuColors(this);
        scroll.setBackgroundColor(col.surface);
        WindowInsetsController wic = getWindow().getInsetsController();
        if (wic != null) {
            int light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            wic.setSystemBarsAppearance(col.night ? 0 : light, light);
        }
        scroll.removeAllViews();
        body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(px(20), px(24), px(20), px(32));
        scroll.addView(body);

        TextView title = text(getString(R.string.settings), 28, col.onSurface, true);
        title.setPadding(px(4), 0, 0, px(16));
        body.addView(title);

        // aspetto
        section(R.string.s_look);
        toggle(R.string.s_themed, R.string.s_themed_desc, store.themedIcons(), store::setThemedIcons);
        body.addView(columnsRow());

        // gesti
        section(R.string.s_gestures);
        toggle(R.string.s_swipe_down, R.string.s_swipe_down_desc, store.swipeDownNotifications(),
                store::setSwipeDownNotifications);

        // notifiche
        section(R.string.s_notifications);
        boolean on = isListenerEnabled();
        row(getString(R.string.s_badges), getString(on ? R.string.s_badges_on : R.string.s_badges_off), v -> {
            try {
                startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
            } catch (Exception ignored) {
            }
        });

        // organizzazione
        section(R.string.s_organize);
        row(getString(R.string.s_reset_sections), getString(R.string.s_reset_sections_desc), v -> {
            store.clearOverrides();
            Toast.makeText(this, R.string.s_reset_done, Toast.LENGTH_SHORT).show();
        });
        Map<String, String> hidden = store.hidden();
        TextView hh = text(getString(R.string.s_hidden), 14, col.onSurfaceVariant, false);
        hh.setPadding(px(4), px(12), 0, px(4));
        body.addView(hh);
        if (hidden.isEmpty()) {
            body.addView(text(getString(R.string.s_none_hidden), 14, col.onSurfaceVariant, false));
        }
        for (Map.Entry<String, String> e : hidden.entrySet()) {
            final String key = e.getKey();
            row(e.getValue(), getString(R.string.s_show), v -> {
                store.unhide(key);
                build();
            });
        }

        // informazioni
        section(R.string.s_about);
        body.addView(text(getString(R.string.s_about_text), 14, col.onSurfaceVariant, false));
    }

    private boolean isListenerEnabled() {
        String flat = Settings.Secure.getString(getContentResolver(), "enabled_notification_listeners");
        return flat != null && flat.contains(getPackageName());
    }

    // ---------- elementi ----------

    private TextView text(String s, float sp, int color, boolean medium) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (medium) t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return t;
    }

    private void section(int res) {
        TextView t = text(getString(res), 14, col.primary, true);
        t.setPadding(px(4), px(24), 0, px(8));
        body.addView(t);
    }

    private GradientDrawable card() {
        GradientDrawable g = new GradientDrawable();
        g.setColor(col.container);
        g.setCornerRadius(px(20));
        return g;
    }

    private LinearLayout cardRow() {
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(px(20), px(14), px(20), px(14));
        r.setBackground(card());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = px(8);
        r.setLayoutParams(lp);
        return r;
    }

    private LinearLayout texts(String title, String sub) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.addView(text(title, 16, col.onSurface, false));
        if (sub != null) c.addView(text(sub, 13, col.onSurfaceVariant, false));
        c.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return c;
    }

    private void row(String title, String sub, View.OnClickListener click) {
        LinearLayout r = cardRow();
        r.addView(texts(title, sub));
        r.setOnClickListener(click);
        body.addView(r);
    }

    private interface BoolSetter {
        void set(boolean v);
    }

    private void toggle(int title, int sub, boolean value, BoolSetter setter) {
        LinearLayout r = cardRow();
        r.addView(texts(getString(title), getString(sub)));
        Switch sw = new Switch(this);
        sw.setChecked(value);
        sw.setOnCheckedChangeListener((v, on) -> setter.set(on));
        r.addView(sw);
        r.setOnClickListener(v -> sw.toggle());
        body.addView(r);
    }

    private View columnsRow() {
        LinearLayout r = cardRow();
        r.addView(texts(getString(R.string.s_columns), null));
        final int[] values = {0, 4, 5, 6};
        for (int v : values) {
            TextView chip = text(v == 0 ? getString(R.string.s_auto) : String.valueOf(v), 14,
                    store.columns() == v ? col.onSecondaryContainer : col.onSurfaceVariant, false);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(px(12), 0, px(12), 0);
            GradientDrawable g = new GradientDrawable();
            g.setCornerRadius(px(12));
            if (store.columns() == v) g.setColor(col.secondaryContainer);
            else g.setStroke(px(1), MuColors.alpha(col.onSurfaceVariant, 0x66));
            chip.setBackground(g);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, px(36));
            lp.leftMargin = px(6);
            chip.setLayoutParams(lp);
            chip.setOnClickListener(x -> {
                store.setColumns(v);
                build();
            });
            r.addView(chip);
        }
        return r;
    }
}
