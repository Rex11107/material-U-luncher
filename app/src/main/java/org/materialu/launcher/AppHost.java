package org.materialu.launcher;

import android.view.View;

/** Cosa fa la Home quando si tocca o si tiene premuta un'app. */
interface AppHost {
    void launch(AppEntry app, View source);

    void longPress(AppEntry app, View source);
}
