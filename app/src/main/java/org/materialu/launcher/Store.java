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

/** Scelte dell'utente, salvate solo sul telefono: dock, sezioni, cartelle, app nascoste, impostazioni. */
final class Store {
    /** Cartella dentro una sezione del cassetto. */
    static final class Folder {
        String id, name, section;
        List<String> keys = new ArrayList<>();
    }

    private static final String APP_ID = "material-u-launcher";
    private static final String[] BOOLS = {"themed", "contacts"};
    private static final String[] INTS = {"cols", "sort"};
    private static final String[] STRINGS = {"overrides", "hidden", "secNames", "secOrder", "folders", "counts"};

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

    // ---------- opzioni ----------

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

    /** 0 = alfabetico, 1 = più usate (contate dal launcher, senza permessi). */
    int sort() {
        return p.getInt("sort", 0);
    }

    void setSort(int v) {
        commit(p.edit().putInt("sort", v));
    }

    boolean searchContacts() {
        return p.getBoolean("contacts", false);
    }

    void setSearchContacts(boolean v) {
        commit(p.edit().putBoolean("contacts", v));
    }

    // ---------- widget della Home (ids assegnati dal sistema: non entrano nel backup) ----------

    List<Integer> widgetIds() {
        List<Integer> out = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(p.getString("widgets", "[]"));
            for (int i = 0; i < a.length(); i++) out.add(a.getInt(i));
        } catch (Exception ignored) {
        }
        return out;
    }

    void addWidget(int id) {
        List<Integer> l = widgetIds();
        l.add(id);
        saveWidgets(l);
    }

    void removeWidget(int id) {
        List<Integer> l = widgetIds();
        l.remove(Integer.valueOf(id));
        saveWidgets(l);
    }

    private void saveWidgets(List<Integer> l) {
        p.edit().putString("widgets", new JSONArray(l).toString()).apply();
    }

    // ---------- JSON di base ----------

    private List<String> list(String name) {
        List<String> out = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(p.getString(name, "[]"));
            for (int i = 0; i < a.length(); i++) out.add(a.getString(i));
        } catch (Exception ignored) {
        }
        return out;
    }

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

    // ---------- sezioni: scelta a mano, nomi e ordine ----------

    Map<String, String> overrides() {
        return map("overrides");
    }

    void setOverride(String key, String category) {
        Map<String, String> m = overrides();
        if (category == null) m.remove(key);
        else {
            m.put(key, category);
            removeFromFolders(key); // spostata in un'altra sezione: esce dalla cartella
        }
        putMap("overrides", m);
    }

    void clearOverrides() {
        putMap("overrides", new LinkedHashMap<>());
    }

    /** Nomi scelti dall'utente: chiave sezione -> nome. */
    Map<String, String> sectionNames() {
        return map("secNames");
    }

    void setSectionName(String key, String name) {
        Map<String, String> m = sectionNames();
        if (name == null || name.trim().isEmpty()) m.remove(key);
        else m.put(key, name.trim());
        putMap("secNames", m);
    }

    List<String> sectionOrder() {
        return list("secOrder");
    }

    void setSectionOrder(List<String> keys) {
        commit(p.edit().putString("secOrder", new JSONArray(keys).toString()));
    }

    // ---------- app nascoste (chiave -> nome) ----------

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

    // ---------- cartelle ----------

    List<Folder> folders() {
        List<Folder> out = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(p.getString("folders", "[]"));
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                Folder f = new Folder();
                f.id = o.getString("i");
                f.name = o.getString("n");
                f.section = o.getString("s");
                JSONArray k = o.getJSONArray("k");
                for (int j = 0; j < k.length(); j++) f.keys.add(k.getString(j));
                out.add(f);
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    private void saveFolders(List<Folder> list) {
        try {
            JSONArray a = new JSONArray();
            for (Folder f : list) {
                if (f.keys.isEmpty()) continue;
                JSONObject o = new JSONObject();
                o.put("i", f.id);
                o.put("n", f.name);
                o.put("s", f.section);
                o.put("k", new JSONArray(f.keys));
                a.put(o);
            }
            commit(p.edit().putString("folders", a.toString()));
        } catch (Exception ignored) {
        }
    }

    Folder folderOf(String key) {
        for (Folder f : folders()) if (f.keys.contains(key)) return f;
        return null;
    }

    void newFolder(String name, String section, String firstKey) {
        List<Folder> all = folders();
        for (Folder f : all) f.keys.remove(firstKey);
        Folder f = new Folder();
        f.id = String.valueOf(System.nanoTime());
        f.name = name;
        f.section = section;
        f.keys.add(firstKey);
        all.add(f);
        saveFolders(all);
    }

    void addToFolder(String id, String key) {
        List<Folder> all = folders();
        for (Folder f : all) f.keys.remove(key);
        for (Folder f : all) if (f.id.equals(id)) f.keys.add(key);
        saveFolders(all);
    }

    void removeFromFolders(String key) {
        List<Folder> all = folders();
        boolean any = false;
        for (Folder f : all) any |= f.keys.remove(key);
        if (any) saveFolders(all);
    }

    void renameFolder(String id, String name) {
        List<Folder> all = folders();
        for (Folder f : all) if (f.id.equals(id)) f.name = name;
        saveFolders(all);
    }

    void deleteFolder(String id) {
        List<Folder> all = folders();
        for (Iterator<Folder> it = all.iterator(); it.hasNext(); ) if (it.next().id.equals(id)) it.remove();
        saveFolders(all);
    }

    // ---------- app più usate (non cambia "rev": l'ordine si aggiorna al prossimo caricamento) ----------

    Map<String, Integer> counts() {
        Map<String, Integer> out = new LinkedHashMap<>();
        for (Map.Entry<String, String> e : map("counts").entrySet()) {
            try {
                out.put(e.getKey(), Integer.parseInt(e.getValue()));
            } catch (NumberFormatException ignored) {
            }
        }
        return out;
    }

    void countLaunch(String key) {
        Map<String, String> m = map("counts");
        int n = 0;
        try {
            n = Integer.parseInt(String.valueOf(m.get(key)));
        } catch (NumberFormatException ignored) {
        }
        m.put(key, String.valueOf(n + 1));
        p.edit().putString("counts", new JSONObject(m).toString()).apply();
    }

    // ---------- backup su file ----------

    String exportJson() throws org.json.JSONException {
        JSONObject data = new JSONObject();
        for (Map.Entry<String, ?> e : p.getAll().entrySet()) {
            if (!"rev".equals(e.getKey())) data.put(e.getKey(), e.getValue());
        }
        JSONObject o = new JSONObject();
        o.put("app", APP_ID);
        o.put("version", 1);
        o.put("data", data);
        return o.toString(2);
    }

    /** Ripristina solo le chiavi note: un file estraneo o danneggiato non cambia niente. */
    boolean importJson(String text) {
        try {
            JSONObject o = new JSONObject(text);
            if (!APP_ID.equals(o.optString("app"))) return false;
            JSONObject d = o.getJSONObject("data");
            SharedPreferences.Editor e = p.edit();
            for (String k : BOOLS) if (d.has(k)) e.putBoolean(k, d.getBoolean(k));
            for (String k : INTS) if (d.has(k)) e.putInt(k, d.getInt(k));
            for (String k : STRINGS) if (d.has(k)) e.putString(k, d.getString(k));
            commit(e);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }
}
