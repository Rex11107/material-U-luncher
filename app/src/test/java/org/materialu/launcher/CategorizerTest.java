package org.materialu.launcher;

import static org.junit.Assert.assertEquals;

import android.content.pm.ApplicationInfo;

import org.junit.Test;

public class CategorizerTest {
    @Test
    public void byName() {
        assertEquals("com", Categorizer.categorize("com.whatsapp", "WhatsApp", -1, false));
        assertEquals("com", Categorizer.categorize("com.google.android.gm", "Gmail", -1, false));
        assertEquals("web", Categorizer.categorize("com.android.chrome", "Chrome", -1, false));
        assertEquals("fin", Categorizer.categorize("it.example.app", "Banca Esempio", -1, false));
        assertEquals("tools", Categorizer.categorize("com.android.settings", "Settings", -1, false));
        assertEquals("media", Categorizer.categorize("com.google.android.apps.photos", "Photos", -1, false));
    }

    @Test
    public void bySystemCategory() {
        assertEquals("games", Categorizer.categorize("com.example.zzz", "Zzz", ApplicationInfo.CATEGORY_GAME, false));
        assertEquals("fun", Categorizer.categorize("com.example.zzz", "Zzz", ApplicationInfo.CATEGORY_VIDEO, false));
        assertEquals("misc", Categorizer.categorize("com.example.zzz", "Zzz", -1, false));
    }

    @Test
    public void otherProfileGoesToWork() {
        assertEquals("work", Categorizer.categorize("com.whatsapp", "WhatsApp", -1, true));
    }
}
