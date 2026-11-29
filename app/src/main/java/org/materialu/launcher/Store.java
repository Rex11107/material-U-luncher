package org.materialu.launcher;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Scelte dell'utente, salvate solo sul telefono: dock, sezioni personalizzate, app nascoste, impostazioni. */
final class Store {
    private final SharedPreferences p;

    Store(Context c) {
        p = c.getSharedPreferences("materialu", Context.MODE_PRIVATE);
    }

    /** Cambia a ogni modifica: la Home lo confronta al ritorno dalle impostazioni. */
    int rev() {
        return p.getInt("rev", 0);
    }

    private void commit(SharedPreferences.Editor e) {
        e.putInt("rev", rev() + 1).apply();
    }

    boolean themedIcons() {
        return p.getBoolean("themed", true);
    }

    void setThemedIcons(boolean v) {
        commit(p.edit().putBoolean("themed", v));
    }

    /** 0 = automatico. */
    int columns() {
        return p.getInt("cols", 0);
    }

    void setColumns(int v) {
        commit(p.edit().putInt("cols", v));
    }

    boolean swipeDownNotifications() {
        return p.getBoolean("swipeDown", true);
    }

    void setSwipeDownNotifications(boolean v) {
        commit(p.edit().putBoolean("swipeDown", v));
    }

    // ---------- dock ----------

    static final int DOCK_MAX = 5;

    List<String> dock() {
        List<String> out = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(p.getString("dock", "[]"));
            for (int i = 0; i < a.length(); i++) out.add(a.getString(i));
        } catch (Exception ignored) {
        }
        return out;
    }

    void setDock(List<String> keys) {
        commit(p.edit().putString("dock", new JSONArray(keys).toString()));
    }

    // ---------- sezioni personalizzate e app nascoste (chiave app -> valore) ----------

    private Map<String, String> map(String name) {
        Map<String, String> m = new LinkedHashMap<>();
        try {
            JSONObject o = new JSONObject(p.getString(name, "{}"));
            for (Iterator<String> it = o.keys(); it.hasNext(); ) {
                String k = it.next();
                m.put(k, o.getString(k));
            }
        } catch (Exception ignored) {
        }
        return m;
    }

    private void putMap(String name, Map<String, String> m) {
        commit(p.edit().putString(name, new JSONObject(m).toString()));
    }

    /** Sezione scelta a mano per un'app. */
    Map<String, String> overrides() {
        return map("overrides");
    }

    void setOverride(String key, String category) {
        Map<String, String> m = overrides();
        if (category == null) m.remove(key);
        else m.put(key, category);
        putMap("overrides", m);
    }

    void clearOverrides() {
        putMap("overrides", new LinkedHashMap<>());
    }

    /** App nascoste: chiave -> nome (serve per mostrarle nelle impostazioni). */
    Map<String, String> hidden() {
        return map("hidden");
    }

    void hide(String key, String label) {
        Map<String, String> m = hidden();
        m.put(key, label);
        putMap("hidden", m);
    }

    void unhide(String key) {
        Map<String, String> m = hidden();
        m.remove(key);
        putMap("hidden", m);
    }
}
