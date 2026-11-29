package org.materialu.launcher;

import android.content.Context;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Le sezioni del cassetto: ordine predefinito, ordine scelto dall'utente e nomi. */
final class Categories {
    static final class Cat {
        final String key;
        final int label, icon;

        Cat(String key, int label, int icon) {
            this.key = key;
            this.label = label;
            this.icon = icon;
        }
    }

    static final Cat[] ALL = {
            new Cat("com", R.string.cat_com, R.drawable.ic_cat_chat),
            new Cat("web", R.string.cat_web, R.drawable.ic_cat_web),
            new Cat("media", R.string.cat_media, R.drawable.ic_cat_media),
            new Cat("fun", R.string.cat_fun, R.drawable.ic_cat_fun),
            new Cat("games", R.string.cat_games, R.drawable.ic_cat_games),
            new Cat("edu", R.string.cat_edu, R.drawable.ic_cat_edu),
            new Cat("fin", R.string.cat_fin, R.drawable.ic_cat_fin),
            new Cat("tools", R.string.cat_tools, R.drawable.ic_cat_tools),
            new Cat("misc", R.string.cat_misc, R.drawable.ic_cat_misc),
            new Cat("work", R.string.cat_work, R.drawable.ic_cat_work),
    };

    private Categories() {
    }

    static Cat byKey(String key) {
        for (Cat c : ALL) if (c.key.equals(key)) return c;
        return null;
    }

    /** Prima le sezioni nell'ordine salvato (ignorando chiavi sconosciute o doppie), poi le altre nell'ordine predefinito. */
    static List<Cat> ordered(List<String> saved) {
        List<Cat> out = new ArrayList<>();
        for (String k : saved) {
            Cat c = byKey(k);
            if (c != null && !out.contains(c)) out.add(c);
        }
        for (Cat c : ALL) if (!out.contains(c)) out.add(c);
        return out;
    }

    static List<String> keys(List<Cat> cats) {
        List<String> out = new ArrayList<>();
        for (Cat c : cats) out.add(c.key);
        return out;
    }

    static String label(Context c, Map<String, String> names, Cat cat) {
        String n = names.get(cat.key);
        return n != null && !n.isEmpty() ? n : c.getString(cat.label);
    }
}
