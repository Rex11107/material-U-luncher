package org.materialu.launcher;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

/** Una cella app: icona (con pallino delle notifiche) ed eventualmente il nome. Usata da cassetto e dock. */
final class AppTile {
    static final class Badge {
        final String pkg;
        final View dot;

        Badge(String pkg, View dot) {
            this.pkg = pkg;
            this.dot = dot;
        }
    }

    private AppTile() {
    }

    static void refresh(List<Badge> badges) {
        for (Badge b : badges) b.dot.setVisibility(BadgeService.has(b.pkg) ? View.VISIBLE : View.GONE);
    }

    static View create(Context c, MuColors col, AppEntry a, boolean showLabel, AppHost host, List<Badge> badges) {
        final float dp = c.getResources().getDisplayMetrics().density;
        LinearLayout t = new LinearLayout(c);
        t.setOrientation(LinearLayout.VERTICAL);
        t.setGravity(Gravity.CENTER_HORIZONTAL);
        t.setPadding(Math.round(4 * dp), Math.round(10 * dp), Math.round(4 * dp), Math.round(10 * dp));
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(0xFF000000);
        mask.setCornerRadius(20 * dp);
        t.setBackground(new RippleDrawable(ColorStateList.valueOf(MuColors.alpha(col.onSurface, 0x1F)), null, mask));

        FrameLayout box = new FrameLayout(c);
        ImageView icon = new ImageView(c);
        icon.setImageDrawable(a.icon);
        box.addView(icon, new FrameLayout.LayoutParams(Math.round(56 * dp), Math.round(56 * dp)));
        View dot = new View(c);
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(col.primary);
        g.setStroke(Math.round(2 * dp), col.surface);
        dot.setBackground(g);
        dot.setVisibility(View.GONE);
        FrameLayout.LayoutParams dl = new FrameLayout.LayoutParams(Math.round(14 * dp), Math.round(14 * dp),
                Gravity.TOP | Gravity.END);
        box.addView(dot, dl);
        t.addView(box, new LinearLayout.LayoutParams(Math.round(56 * dp), Math.round(56 * dp)));
        badges.add(new Badge(a.component.getPackageName(), dot));
        dot.setVisibility(BadgeService.has(a.component.getPackageName()) ? View.VISIBLE : View.GONE);

        if (showLabel) {
            TextView label = new TextView(c);
            label.setText(a.label);
            label.setTextSize(12);
            label.setTextColor(col.onSurface);
            label.setGravity(Gravity.CENTER);
            label.setSingleLine(true);
            label.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.topMargin = Math.round(6 * dp);
            t.addView(label, lp);
        }
        t.setContentDescription(a.label);
        t.setOnClickListener(v -> host.launch(a, v));
        t.setOnLongClickListener(v -> {
            host.longPress(a, v);
            return true;
        });
        return t;
    }
}
