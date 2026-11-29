package org.materialu.launcher;

import android.content.pm.ApplicationInfo;

import java.util.Locale;

/**
 * Smista un'app in una categoria: prima per parole nel pacchetto o nel nome (più preciso),
 * poi per la categoria che l'app dichiara ad Android. Logica pura, provata nei test.
 */
final class Categorizer {
    static final String WORK = "work";
    static final String MISC = "misc";

    /** Il primo elemento di ogni riga è la chiave della categoria, gli altri sono le parole. */
    private static final String[][] RULES = {
            {"fin", "bank", "banca", "paypal", "revolut", "satispay", "wallet", "crypto", "coinbase", "binance",
                    "trading", "finanz", "finance", "postepay", "amex", "klarna", "n26", "money", "soldi", "invest"},
            {"com", "whatsapp", "telegram", "signal", "messenger", "gmail", "mail", "contacts", "contatti",
                    "dialer", "telefono", "messag", "sms", "mms", "teams", "zoom", "skype", "meet", "viber",
                    "threema", "element", "phone", "outlook", "thunderbird", "chat"},
            {"edu", "duolingo", "classroom", "school", "scuola", "learn", "quiz", "dizionario", "dictionary",
                    "anki", "khan", "coursera", "udemy", "moodle", "universit", "study", "babbel"},
            {"games", "minecraft", "steam", "xbox", "playstation", "roblox", "epicgames", "supercell", "games."},
            {"web", "browser", "chrome", "firefox", "brave", "opera", "duckduckgo", "vivaldi", "maps", "booking",
                    "airbnb", "translate", "traduttore", "vpn", "github", "uber", "ebay", "shopping", "amazon"},
            {"fun", "youtube", "netflix", "primevideo", "disney", "twitch", "tiktok", "instagram", "reddit",
                    "discord", "facebook", "twitter", "video", "cinema", "plex", "pinterest", "tumblr", "bluesky",
                    "mastodon", "snapchat", "crunchyroll"},
            {"media", "camera", "fotocamera", "gallery", "galleria", "photo", "foto", "music", "musica",
                    "recorder", "registrat", "spotify", "image", "audio", "podcast", "soundcloud", "deezer"},
            {"tools", "settings", "impostazioni", "calcul", "calcol", "clock", "orologio", "files", "weather",
                    "meteo", "notes", "calendar", "calendario", "keep", "drive", "docs", "office", "scanner",
                    "torch", "torcia", "compass", "bussola", "backup", "security", "authenticator", "password",
                    "bitwarden", "nextcloud", "vending", "termux", "manager"},
    };

    private Categorizer() {
    }

    static String categorize(String pkg, String label, int systemCategory, boolean otherProfile) {
        if (otherProfile) return WORK;
        String hay = ((pkg == null ? "" : pkg) + " " + (label == null ? "" : label)).toLowerCase(Locale.ROOT);
        for (String[] rule : RULES) {
            for (int i = 1; i < rule.length; i++) {
                if (hay.contains(rule[i])) return rule[0];
            }
        }
        switch (systemCategory) {
            case ApplicationInfo.CATEGORY_GAME: return "games";
            case ApplicationInfo.CATEGORY_AUDIO:
            case ApplicationInfo.CATEGORY_IMAGE: return "media";
            case ApplicationInfo.CATEGORY_VIDEO:
            case ApplicationInfo.CATEGORY_SOCIAL: return "fun";
            case ApplicationInfo.CATEGORY_NEWS:
            case ApplicationInfo.CATEGORY_MAPS: return "web";
            case ApplicationInfo.CATEGORY_PRODUCTIVITY:
            case ApplicationInfo.CATEGORY_ACCESSIBILITY: return "tools";
            default: return MISC;
        }
    }
}
