package org.materialu.launcher;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Cassetto delle app a sezioni per categoria: ricerca in alto, chip per saltare da una sezione all'altra,
 * poi un elenco continuo con intestazione e griglia per ogni sezione. Colori e forme seguono Material You.
 */
final class DrawerView extends LinearLayout {
    interface Host {
        void launch(AppEntry app, View source);

        void appInfo(AppEntry app);
    }

    private final MuColors col;
    private final Host host;
    private final float dp;
    private final EditText search;
    private final HorizontalScrollView chipScroll;
    private final LinearLayout chipRow;
    private final ScrollView scroll;
    private final LinearLayout body;
    private final List<View> headers = new ArrayList<>();
    private final List<TextView> chips = new ArrayList<>();
    private List<AppEntry> apps = new ArrayList<>();
    private int selected = -1;

    DrawerView(Context c, MuColors col, Host host) {
        super(c);
        this.col = col;
        this.host = host;
        dp = c.getResources().getDisplayMetrics().density;
        setOrientation(VERTICAL);
        setBackgroundColor(MuColors.alpha(col.surface, 0xF2));

        search = new EditText(c);
        search.setHint(R.string.search_hint);
        search.setSingleLine(true);
        search.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        search.setTextSize(16);
        search.setTextColor(col.onSurface);
        search.setHintTextColor(col.onSurfaceVariant);
        search.setGravity(Gravity.CENTER_VERTICAL);
        search.setPadding(px(24), 0, px(24), 0);
        search.setBackground(round(col.container, 28));
        search.setCompoundDrawablePadding(px(12));
        LayoutParams sp = new LayoutParams(LayoutParams.MATCH_PARENT, px(56));
        sp.setMargins(px(16), px(8), px(16), px(8));
        addView(search, sp);
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c2) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c2) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                rebuild();
            }
        });

        chipScroll = new HorizontalScrollView(c);
        chipScroll.setHorizontalScrollBarEnabled(false);
        chipRow = new LinearLayout(c);
        chipRow.setPadding(px(12), 0, px(12), 0);
        chipScroll.addView(chipRow);
        addView(chipScroll, new LayoutParams(LayoutParams.MATCH_PARENT, px(44)));

        scroll = new ScrollView(c);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(OVER_SCROLL_NEVER);
        body = new LinearLayout(c);
        body.setOrientation(VERTICAL);
        body.setPadding(px(8), px(4), px(8), px(24));
        scroll.addView(body);
        addView(scroll, new LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f));
        scroll.setOnScrollChangeListener((v, x, y, ox, oy) -> highlightFor(y));
    }

    private int px(float v) {
        return Math.round(v * dp);
    }

    private GradientDrawable round(int color, float radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(px(radiusDp));
        return g;
    }

    void setInsets(int top, int bottom) {
        setPadding(0, top, 0, bottom);
    }

    void setApps(List<AppEntry> list) {
        apps = list;
        rebuild();
    }

    /** Riporta il cassetto allo stato iniziale quando si chiude. */
    void reset() {
        search.setText("");
        search.clearFocus();
        InputMethodManager imm = getContext().getSystemService(InputMethodManager.class);
        if (imm != null) imm.hideSoftInputFromWindow(getWindowToken(), 0);
        scroll.scrollTo(0, 0);
    }

    // ---------- costruzione ----------

    private int columns() {
        float widthDp = getResources().getDisplayMetrics().widthPixels / dp;
        return Math.max(3, (int) (widthDp / 84f));
    }

    private void rebuild() {
        body.removeAllViews();
        chipRow.removeAllViews();
        headers.clear();
        chips.clear();
        selected = -1;
        String q = search.getText().toString().trim().toLowerCase(Locale.ROOT);
        if (!q.isEmpty()) {
            chipScroll.setVisibility(GONE);
            List<AppEntry> hits = new ArrayList<>();
            for (AppEntry a : apps) if (a.label.toLowerCase(Locale.ROOT).contains(q)) hits.add(a);
            if (hits.isEmpty()) body.addView(emptyText());
            else addGrid(hits);
            return;
        }
        chipScroll.setVisibility(VISIBLE);
        for (Categories.Cat cat : Categories.ALL) {
            List<AppEntry> list = new ArrayList<>();
            for (AppEntry a : apps) if (cat.key.equals(a.category)) list.add(a);
            if (list.isEmpty()) continue;
            View header = header(cat, list.size());
            headers.add(header);
            body.addView(header);
            addGrid(list);
            addChip(cat, headers.size() - 1);
        }
        highlightFor(scroll.getScrollY());
    }

    private TextView emptyText() {
        TextView t = new TextView(getContext());
        t.setText(R.string.no_results);
        t.setTextColor(col.onSurfaceVariant);
        t.setTextSize(16);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, px(48), 0, 0);
        return t;
    }

    private View header(Categories.Cat cat, int count) {
        Context c = getContext();
        LinearLayout row = new LinearLayout(c);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(px(12), px(20), px(12), px(8));
        ImageView icon = new ImageView(c);
        icon.setImageResource(cat.icon);
        icon.setColorFilter(col.onSecondaryContainer);
        icon.setPadding(px(8), px(8), px(8), px(8));
        icon.setBackground(round(col.secondaryContainer, 18));
        row.addView(icon, new LayoutParams(px(36), px(36)));
        TextView title = new TextView(c);
        title.setText(cat.label);
        title.setTextSize(16);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        title.setTextColor(col.onSurface);
        LayoutParams tp = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        tp.leftMargin = px(12);
        row.addView(title, tp);
        TextView n = new TextView(c);
        n.setText(String.valueOf(count));
        n.setTextSize(14);
        n.setTextColor(col.onSurfaceVariant);
        row.addView(n);
        return row;
    }

    private void addChip(Categories.Cat cat, int index) {
        TextView chip = new TextView(getContext());
        chip.setText(cat.label);
        chip.setTextSize(14);
        chip.setGravity(Gravity.CENTER);
        chip.setSingleLine(true);
        chip.setPadding(px(16), 0, px(16), 0);
        chip.setOnClickListener(v -> scroll.smoothScrollTo(0, Math.max(0, headers.get(index).getTop() - px(4))));
        LayoutParams lp = new LayoutParams(LayoutParams.WRAP_CONTENT, px(36));
        lp.setMargins(px(4), px(4), px(4), px(4));
        chipRow.addView(chip, lp);
        chips.add(chip);
        styleChip(chip, false);
    }

    private void styleChip(TextView chip, boolean on) {
        GradientDrawable g = round(on ? col.secondaryContainer : 0, 12);
        if (!on) g.setStroke(px(1), MuColors.alpha(col.onSurfaceVariant, 0x66));
        chip.setBackground(g);
        chip.setTextColor(on ? col.onSecondaryContainer : col.onSurfaceVariant);
    }

    private void highlightFor(int scrollY) {
        if (headers.isEmpty()) return;
        int now = 0;
        for (int i = 0; i < headers.size(); i++) {
            if (headers.get(i).getTop() <= scrollY + px(32)) now = i;
        }
        if (now == selected) return;
        selected = now;
        for (int i = 0; i < chips.size(); i++) styleChip(chips.get(i), i == now);
        Rect r = new Rect();
        chips.get(now).getHitRect(r);
        chipScroll.smoothScrollTo(Math.max(0, r.left - px(48)), 0);
    }

    private void addGrid(List<AppEntry> list) {
        int cols = columns();
        for (int i = 0; i < list.size(); i += cols) {
            LinearLayout row = new LinearLayout(getContext());
            for (int j = 0; j < cols; j++) {
                if (i + j < list.size()) row.addView(tile(list.get(i + j)), new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
                else row.addView(new View(getContext()), new LayoutParams(0, 1, 1f));
            }
            body.addView(row);
        }
    }

    private View tile(AppEntry a) {
        Context c = getContext();
        LinearLayout t = new LinearLayout(c);
        t.setOrientation(VERTICAL);
        t.setGravity(Gravity.CENTER_HORIZONTAL);
        t.setPadding(px(4), px(10), px(4), px(10));
        t.setBackground(new RippleDrawable(ColorStateList.valueOf(MuColors.alpha(col.onSurface, 0x1F)), null,
                round(0xFF000000, 20)));
        ImageView icon = new ImageView(c);
        icon.setImageDrawable(a.icon);
        t.addView(icon, new LayoutParams(px(56), px(56)));
        TextView label = new TextView(c);
        label.setText(a.label);
        label.setTextSize(12);
        label.setTextColor(col.onSurface);
        label.setGravity(Gravity.CENTER);
        label.setSingleLine(true);
        label.setEllipsize(TextUtils.TruncateAt.END);
        LayoutParams lp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lp.topMargin = px(6);
        t.addView(label, lp);
        t.setOnClickListener(v -> host.launch(a, v));
        t.setOnLongClickListener(v -> {
            host.appInfo(a);
            return true;
        });
        return t;
    }
}
