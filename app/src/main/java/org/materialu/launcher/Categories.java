package org.materialu.launcher;

/** Le sezioni del cassetto, nell'ordine in cui compaiono. */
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
}
