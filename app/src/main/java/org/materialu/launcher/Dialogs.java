package org.materialu.launcher;

import android.app.AlertDialog;
import android.content.Context;
import android.text.InputType;
import android.widget.EditText;
import android.widget.FrameLayout;

import java.util.function.Consumer;

/** Finestra con una riga di testo (nomi di sezioni e cartelle). */
final class Dialogs {
    private Dialogs() {
    }

    static void prompt(Context c, int title, String initial, Consumer<String> done) {
        final float dp = c.getResources().getDisplayMetrics().density;
        EditText et = new EditText(c);
        et.setSingleLine(true);
        et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        et.setText(initial);
        et.setSelection(et.getText().length());
        FrameLayout box = new FrameLayout(c);
        int m = Math.round(24 * dp);
        box.setPadding(m, Math.round(8 * dp), m, 0);
        box.addView(et);
        new AlertDialog.Builder(c)
                .setTitle(title)
                .setView(box)
                .setPositiveButton(android.R.string.ok, (d, w) -> done.accept(et.getText().toString().trim()))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
}
