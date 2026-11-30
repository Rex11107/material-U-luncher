package org.materialu.launcher;

import android.app.AlertDialog;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.Menu;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Cassetto delle app a sezioni per categoria: ricerca in alto, chip per saltare da una sezione all'altra,
 * poi un elenco continuo con intestazione e griglia per ogni sezione. Le sezioni si rinominano e si riordinano
 * tenendo premuta l'intestazione; le app si raggruppano in cartelle. Colori e forme seguono Material You.
 */
final class DrawerView extends LinearLayout {
    /** Una cartella con le sue app (solo quelle visibili). */
    private static final class FolderItem {
        final Store.Folder folder;
        final List<AppEntry> members;

        FolderItem(Store.Folder f, List<AppEntry> m) {
            folder = f;
            members = m;
        }
    }

    private final MuColors col;
    private final AppHost host;
    private final Store store;
    private final float dp;
    private final EditText search;
    private final HorizontalScrollView chipScroll;
    private final LinearLayout chipRow;
    private final ScrollView scroll;
    private final LinearLayout body;
    private final List<View> headers = new ArrayList<>();
    private final List<String> visibleKeys = new ArrayList<>();
    private final List<TextView> chips = new ArrayList<>();
    private final List<AppTile.Badge> badges = new ArrayList<>();
    private List<AppEntry> apps = new ArrayList<>();
    private AlertDialog folderDialog;
    private int selected = -1;

    DrawerView(Context c, MuColors col, AppHost host, Store store) {
        super(c);
        this.col = col;
        this.host = host;
        this.store = store;
        dp = c.getResources().getDisplayMetrics().density;
        setOrientation(VERTICAL);
        setBackgroundColor(col.surface);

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
        LinearLayout top = new LinearLayout(c);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(search, new LayoutParams(0, px(56), 1f));
        ImageView gear = new ImageView(c);
        gear.setImageResource(R.drawable.ic_cat_tools);
        gear.setColorFilter(col.onSurface);
        gear.setContentDescription(c.getString(R.string.settings));
        gear.setPadding(px(14), px(14), px(14), px(14));
        gear.setBackground(round(col.container, 28));
        gear.setOnClickListener(v -> host.openSettings());
        LayoutParams gp = new LayoutParams(px(56), px(56));
        gp.leftMargin = px(8);
        top.addView(gear, gp);
        LayoutParams tp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        tp.setMargins(px(16), px(8), px(16), px(8));
        addView(top, tp);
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

    void refreshBadges() {
        AppTile.refresh(badges);
    }

    void closeDialogs() {
        if (folderDialog != null) folderDialog.dismiss();
        folderDialog = null;
    }

    /** Riporta il cassetto allo stato iniziale quando si chiude. */
    void reset() {
        closeDialogs();
        // svuotare la ricerca rifa l'elenco: lo si fa solo se serve, per non scattare in chiusura
        if (search.length() > 0) search.setText("");
        search.clearFocus();
        InputMethodManager imm = getContext().getSystemService(InputMethodManager.class);
        if (imm != null) imm.hideSoftInputFromWindow(getWindowToken(), 0);
        scroll.scrollTo(0, 0);
    }

    // ---------- costruzione ----------

    private int columns() {
        if (store.columns() > 0) return store.columns();
        float widthDp = getResources().getDisplayMetrics().widthPixels / dp;
        return Math.max(3, (int) (widthDp / 84f));
    }

    private void rebuild() {
        body.removeAllViews();
        badges.clear();
        chipRow.removeAllViews();
        headers.clear();
        visibleKeys.clear();
        chips.clear();
        selected = -1;
        String q = search.getText().toString().trim().toLowerCase(Locale.ROOT);
        if (!q.isEmpty()) {
            buildSearch(q);
            return;
        }
        chipScroll.setVisibility(VISIBLE);
        Map<String, String> names = store.sectionNames();

        Map<String, AppEntry> byKey = new HashMap<>();
        for (AppEntry a : apps) byKey.put(a.key, a);
        Set<String> inFolder = new HashSet<>();
        List<FolderItem> folders = new ArrayList<>();
        for (Store.Folder f : store.folders()) {
            List<AppEntry> members = new ArrayList<>();
            for (String k : f.keys) {
                AppEntry a = byKey.get(k);
                if (a != null) {
                    members.add(a);
                    inFolder.add(k);
                }
            }
            if (!members.isEmpty()) folders.add(new FolderItem(f, members));
        }

        for (Categories.Cat cat : Categories.ordered(store.sectionOrder())) {
            List<Object> items = new ArrayList<>();
            int count = 0;
            for (FolderItem f : folders) {
                if (f.folder.section.equals(cat.key)) {
                    items.add(f);
                    count += f.members.size();
                }
            }
            for (AppEntry a : apps) {
                if (cat.key.equals(a.category) && !inFolder.contains(a.key)) {
                    items.add(a);
                    count++;
                }
            }
            if (items.isEmpty()) continue;
            String label = Categories.label(getContext(), names, cat);
            View header = header(cat, label, count);
            headers.add(header);
            visibleKeys.add(cat.key);
            body.addView(header);
            addGrid(items);
            addChip(label, headers.size() - 1);
        }
        highlightFor(scroll.getScrollY());
    }

    private void buildSearch(String q) {
        chipScroll.setVisibility(GONE);
        List<Object> hits = new ArrayList<>();
        for (AppEntry a : apps) if (a.label.toLowerCase(Locale.ROOT).contains(q)) hits.add(a);
        List<SearchExtras.Link> sets = SearchExtras.settings(getContext(), q);
        List<SearchExtras.Link> people = new ArrayList<>();
        if (store.searchContacts()
                && getContext().checkSelfPermission(android.Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
            people = SearchExtras.contacts(getContext(), q);
        }
        if (hits.isEmpty() && sets.isEmpty() && people.isEmpty()) {
            body.addView(emptyText());
            return;
        }
        if (!hits.isEmpty()) addGrid(hits);
        addLinks(R.string.search_settings, sets);
        addLinks(R.string.search_contacts, people);
    }

    private void addLinks(int title, List<SearchExtras.Link> links) {
        if (links.isEmpty()) return;
        TextView t = new TextView(getContext());
        t.setText(title);
        t.setTextSize(14);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        t.setTextColor(col.primary);
        t.setPadding(px(12), px(20), px(12), px(6));
        body.addView(t);
        for (SearchExtras.Link l : links) {
            TextView row = new TextView(getContext());
            row.setText(l.label);
            row.setTextSize(16);
            row.setTextColor(col.onSurface);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(px(20), 0, px(20), 0);
            row.setBackground(round(col.container, 16));
            row.setOnClickListener(v -> {
                try {
                    getContext().startActivity(l.intent);
                } catch (Exception ignored) {
                }
            });
            LayoutParams lp = new LayoutParams(LayoutParams.MATCH_PARENT, px(52));
            lp.setMargins(px(8), px(3), px(8), px(3));
            body.addView(row, lp);
        }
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

    private View header(Categories.Cat cat, String label, int count) {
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
        title.setText(label);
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
        row.setOnLongClickListener(v -> {
            sectionMenu(cat, label, v);
            return true;
        });
        return row;
    }

    /** Pressione lunga sull'intestazione: rinomina, sposta su/giù, nome originale. */
    private void sectionMenu(Categories.Cat cat, String label, View anchor) {
        PopupMenu pm = new PopupMenu(getContext(), anchor);
        Menu m = pm.getMenu();
        m.add(Menu.NONE, 1, Menu.NONE, R.string.rename);
        int vi = visibleKeys.indexOf(cat.key);
        if (vi > 0) m.add(Menu.NONE, 2, Menu.NONE, R.string.move_up);
        if (vi >= 0 && vi < visibleKeys.size() - 1) m.add(Menu.NONE, 3, Menu.NONE, R.string.move_down);
        if (store.sectionNames().containsKey(cat.key)) m.add(Menu.NONE, 4, Menu.NONE, R.string.reset_name);
        pm.setOnMenuItemClickListener(it -> {
            switch (it.getItemId()) {
                case 1:
                    Dialogs.prompt(getContext(), R.string.rename, label, name -> {
                        store.setSectionName(cat.key, name);
                        changed();
                    });
                    return true;
                case 2:
                    swap(cat.key, visibleKeys.get(vi - 1));
                    return true;
                case 3:
                    swap(cat.key, visibleKeys.get(vi + 1));
                    return true;
                case 4:
                    store.setSectionName(cat.key, null);
                    changed();
                    return true;
                default:
                    return false;
            }
        });
        pm.show();
    }

    private void swap(String a, String b) {
        List<String> full = Categories.keys(Categories.ordered(store.sectionOrder()));
        int i = full.indexOf(a), j = full.indexOf(b);
        if (i < 0 || j < 0) return;
        full.set(i, b);
        full.set(j, a);
        store.setSectionOrder(full);
        changed();
    }

    private void changed() {
        host.storeChanged();
        rebuild();
    }

    private void addChip(String label, int index) {
        TextView chip = new TextView(getContext());
        chip.setText(label);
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

    private void addGrid(List<?> items) {
        addGrid(body, items, columns(), badges, host);
    }

    private void addGrid(LinearLayout into, List<?> items, int cols, List<AppTile.Badge> bl, AppHost h) {
        for (int i = 0; i < items.size(); i += cols) {
            LinearLayout row = new LinearLayout(getContext());
            for (int j = 0; j < cols; j++) {
                View v;
                if (i + j >= items.size()) {
                    v = new View(getContext());
                } else {
                    Object o = items.get(i + j);
                    if (o instanceof FolderItem) {
                        FolderItem f = (FolderItem) o;
                        v = FolderTile.create(getContext(), col, f.folder.name, f.members,
                                () -> openFolder(f), tile -> folderMenu(f, tile));
                    } else {
                        v = AppTile.create(getContext(), col, (AppEntry) o, true, h, bl);
                    }
                }
                row.addView(v, new LayoutParams(0, i + j >= items.size() ? 1 : LayoutParams.WRAP_CONTENT, 1f));
            }
            into.addView(row);
        }
    }

    // ---------- cartelle ----------

    private void openFolder(FolderItem f) {
        LinearLayout grid = new LinearLayout(getContext());
        grid.setOrientation(VERTICAL);
        grid.setPadding(px(8), px(8), px(8), px(8));
        AppHost wrap = new AppHost() {
            @Override
            public void launch(AppEntry app, View source) {
                host.launch(app, source);
                closeDialogs();
            }

            @Override
            public void longPress(AppEntry app, View source) {
                host.longPress(app, source);
            }

            @Override
            public void storeChanged() {
                host.storeChanged();
            }

            @Override
            public void openSettings() {
                host.openSettings();
            }
        };
        addGrid(grid, f.members, Math.min(4, Math.max(3, columns())), new ArrayList<>(), wrap);
        closeDialogs();
        folderDialog = new AlertDialog.Builder(getContext()).setTitle(f.folder.name).setView(grid).show();
    }

    private void folderMenu(FolderItem f, View anchor) {
        PopupMenu pm = new PopupMenu(getContext(), anchor);
        pm.getMenu().add(Menu.NONE, 1, Menu.NONE, R.string.rename);
        pm.getMenu().add(Menu.NONE, 2, Menu.NONE, R.string.dissolve);
        pm.setOnMenuItemClickListener(it -> {
            if (it.getItemId() == 1) {
                Dialogs.prompt(getContext(), R.string.folder_name, f.folder.name, name -> {
                    if (!name.isEmpty()) {
                        store.renameFolder(f.folder.id, name);
                        changed();
                    }
                });
            } else {
                store.deleteFolder(f.folder.id);
                changed();
            }
            return true;
        });
        pm.show();
    }
}
