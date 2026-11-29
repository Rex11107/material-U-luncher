package org.materialu.launcher;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** Cella di una cartella: anteprima 2×2 delle prime app e nome. */
final class FolderTile {
    private FolderTile() {
    }

    private static final class Icon extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final List<Drawable> icons = new ArrayList<>();
        private final float dp;

        Icon(Context c, MuColors col, List<AppEntry> members) {
            super(c);
            dp = c.getResources().getDisplayMetrics().density;
            paint.setColor(col.secondaryContainer);
            // copie delle icone: non devono condividere le dimensioni con quelle della griglia
            for (int i = 0; i < Math.min(4, members.size()); i++) {
                Drawable.ConstantState cs = members.get(i).icon.getConstantState();
                if (cs != null) icons.add(cs.newDrawable().mutate());
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight();
            canvas.drawRoundRect(new RectF(0, 0, w, h), 18 * dp, 18 * dp, paint);
            float pad = 6 * dp, gap = 4 * dp;
            float size = (w - 2 * pad - gap) / 2f;
            for (int i = 0; i < icons.size(); i++) {
                float x = pad + (i % 2) * (size + gap), y = pad + (i / 2) * (size + gap);
                Drawable d = icons.get(i);
                d.setBounds(Math.round(x), Math.round(y), Math.round(x + size), Math.round(y + size));
                d.draw(canvas);
            }
        }
    }

    static View create(Context c, MuColors col, String name, List<AppEntry> members, Runnable click, java.util.function.Consumer<View> longClick) {
        final float dp = c.getResources().getDisplayMetrics().density;
        LinearLayout t = new LinearLayout(c);
        t.setOrientation(LinearLayout.VERTICAL);
        t.setGravity(Gravity.CENTER_HORIZONTAL);
        t.setPadding(Math.round(4 * dp), Math.round(10 * dp), Math.round(4 * dp), Math.round(10 * dp));
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(0xFF000000);
        mask.setCornerRadius(20 * dp);
        t.setBackground(new RippleDrawable(ColorStateList.valueOf(MuColors.alpha(col.onSurface, 0x1F)), null, mask));
        t.addView(new Icon(c, col, members), new LinearLayout.LayoutParams(Math.round(56 * dp), Math.round(56 * dp)));
        TextView label = new TextView(c);
        label.setText(name);
        label.setTextSize(12);
        label.setTextColor(col.onSurface);
        label.setGravity(Gravity.CENTER);
        label.setSingleLine(true);
        label.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Math.round(6 * dp);
        t.addView(label, lp);
        t.setContentDescription(name);
        t.setOnClickListener(v -> click.run());
        t.setOnLongClickListener(v -> {
            longClick.accept(v);
            return true;
        });
        return t;
    }
}
