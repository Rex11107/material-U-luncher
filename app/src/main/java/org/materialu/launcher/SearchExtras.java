package org.materialu.launcher;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.provider.ContactsContract;
import android.provider.Settings;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Risultati extra della ricerca del cassetto: pagine delle impostazioni di sistema e contatti. */
final class SearchExtras {
    static final class Link {
        final String label;
        final Intent intent;

        Link(String label, Intent intent) {
            this.label = label;
            this.intent = intent;
        }
    }

    private static final Object[][] SETTINGS = {
            {R.string.set_settings, Settings.ACTION_SETTINGS},
            {R.string.set_wifi, Settings.ACTION_WIFI_SETTINGS},
            {R.string.set_bluetooth, Settings.ACTION_BLUETOOTH_SETTINGS},
            {R.string.set_airplane, Settings.ACTION_AIRPLANE_MODE_SETTINGS},
            {R.string.set_display, Settings.ACTION_DISPLAY_SETTINGS},
            {R.string.set_sound, Settings.ACTION_SOUND_SETTINGS},
            {R.string.set_notifications, "android.settings.NOTIFICATION_SETTINGS"},
            {R.string.set_battery, "android.intent.action.POWER_USAGE_SUMMARY"},
            {R.string.set_apps, Settings.ACTION_APPLICATION_SETTINGS},
            {R.string.set_storage, Settings.ACTION_INTERNAL_STORAGE_SETTINGS},
            {R.string.set_location, Settings.ACTION_LOCATION_SOURCE_SETTINGS},
            {R.string.set_privacy, Settings.ACTION_PRIVACY_SETTINGS},
            {R.string.set_security, Settings.ACTION_SECURITY_SETTINGS},
            {R.string.set_access, Settings.ACTION_ACCESSIBILITY_SETTINGS},
            {R.string.set_date, Settings.ACTION_DATE_SETTINGS},
            {R.string.set_language, Settings.ACTION_LOCALE_SETTINGS},
    };

    private SearchExtras() {
    }

    static List<Link> settings(Context c, String query) {
        List<Link> out = new ArrayList<>();
        String q = query.toLowerCase(Locale.ROOT);
        for (Object[] s : SETTINGS) {
            String label = c.getString((Integer) s[0]);
            if (label.toLowerCase(Locale.ROOT).contains(q)) out.add(new Link(label, new Intent((String) s[1])));
        }
        return out;
    }

    /** Al massimo 5 contatti. Chiamare solo se il permesso di lettura dei contatti è concesso. */
    static List<Link> contacts(Context c, String query) {
        List<Link> out = new ArrayList<>();
        try (Cursor cur = c.getContentResolver().query(ContactsContract.Contacts.CONTENT_URI,
                new String[]{ContactsContract.Contacts._ID, ContactsContract.Contacts.LOOKUP_KEY,
                        ContactsContract.Contacts.DISPLAY_NAME_PRIMARY},
                ContactsContract.Contacts.DISPLAY_NAME_PRIMARY + " LIKE ?", new String[]{"%" + query + "%"},
                ContactsContract.Contacts.DISPLAY_NAME_PRIMARY)) {
            while (cur != null && cur.moveToNext() && out.size() < 5) {
                Uri uri = ContactsContract.Contacts.getLookupUri(cur.getLong(0), cur.getString(1));
                out.add(new Link(cur.getString(2), new Intent(Intent.ACTION_VIEW, uri)));
            }
        } catch (Exception ignored) {
        }
        return out;
    }
}
