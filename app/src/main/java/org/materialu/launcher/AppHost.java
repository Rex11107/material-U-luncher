package org.materialu.launcher;

import android.view.View;

/** Cosa fa la Home quando si tocca o si tiene premuta un'app. */
interface AppHost {
    void launch(AppEntry app, View source);

    void longPress(AppEntry app, View source);

    /** Il cassetto ha salvato una modifica da solo (nome sezione, ordine, cartella): la Home non deve ricostruirsi. */
    void storeChanged();

    /** Apre le impostazioni del launcher. */
    void openSettings();
}
