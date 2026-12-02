package com.army.tvlauncher;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextClock;
import android.widget.TextView;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MainActivity extends Activity {

    // ===== PERSONALIZA AQUI =====
    static final String HER_NAME = "Kira";         // su nombre
    static final String SPECIAL_TEXT = "Borahae";   // frase especial o fecha de aniversario
    // ============================

    static final String[] NAMES = {"BTS", "RM", "Jin", "SUGA", "j-hope", "Jimin", "V", "Jung Kook", "ARMY", "Arirang"};
    static final String[] KEYS = {"bts", "rm", "jin", "suga", "jhope", "jimin", "v", "jungkook", "army", "arirang"};
    static final int[] TINTS = {0xFF7B3FD1, 0xFF6A2FB8, 0xFF8E44AD, 0xFF5B3FD1, 0xFFB5489C, 0xFF7E57C2, 0xFF4A3AA8, 0xFF9B5DE5, 0xFFA66BE8, 0xFF4B2A8C};
    static final int PURPLE = 0xFFB388FF;
    static final int DARK = 0xFF0B0614;

    private float density;
    private FrameLayout root;
    private ImageView bg;
    private LinearLayout appsRow;
    private int currentBgKey = -2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        density = getResources().getDisplayMetrics().density;
        buildUi();
        showBackground(-1, false);
    }

    @Override
    protected void onResume() {
        super.onResume();
        fillApps();
        if (getCurrentFocus() == null && appsRow.getChildCount() > 0) {
            appsRow.getChildAt(0).requestFocus();
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        showBackground(-1, true);
        if (appsRow.getChildCount() > 0) appsRow.getChildAt(0).requestFocus();
    }

    @Override
    public void onBackPressed() {
        // Un launcher no se cierra con Atras.
    }

    private int dp(int v) {
        return (int) (v * density + 0.5f);
    }

    private int res(String name) {
        return getResources().getIdentifier(name, "drawable", getPackageName());
    }

    private TextView text(String s, int sp, int color, int style) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(color);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTypeface(Typeface.DEFAULT, style);
        return t;
    }

    private TextView sectionLabel(String s) {
        TextView t = text(s.toUpperCase(), 13, 0xAAFFFFFF, Typeface.BOLD);
        t.setLetterSpacing(0.15f);
        t.setPadding(dp(8), dp(10), 0, 0);
        return t;
    }

    private HorizontalScrollView hscroll() {
        HorizontalScrollView s = new HorizontalScrollView(this);
        s.setHorizontalScrollBarEnabled(false);
        s.setClipToPadding(false);
        s.setClipChildren(false);
        s.setPadding(0, dp(12), 0, dp(12));
        return s;
    }

    private void buildUi() {
        root = new FrameLayout(this);
        root.setBackgroundColor(DARK);

        bg = new ImageView(this);
        bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        root.addView(bg, new FrameLayout.LayoutParams(-1, -1));

        View shade = new View(this);
        shade.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0x440B0614, 0xCC0B0614, 0xF20B0614}));
        root.addView(shade, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(56), dp(36), dp(56), dp(24));
        root.addView(col, new FrameLayout.LayoutParams(-1, -1));

        // Cabecera: reloj a la izquierda, saludo a la derecha
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        col.addView(header, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        TextClock time = new TextClock(this);
        time.setFormat12Hour("h:mm");
        time.setFormat24Hour("H:mm");
        time.setTextColor(Color.WHITE);
        time.setTextSize(TypedValue.COMPLEX_UNIT_SP, 60);
        time.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        TextClock date = new TextClock(this);
        date.setFormat12Hour("EEEE, d MMMM");
        date.setFormat24Hour("EEEE, d MMMM");
        date.setTextColor(0xCCFFFFFF);
        date.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        left.addView(time);
        left.addView(date);
        header.addView(left, new LinearLayout.LayoutParams(0, -2, 1f));

        TextView hello = text("Hola, " + HER_NAME + " \uD83D\uDC9C", 26, Color.WHITE, Typeface.BOLD);
        hello.setPadding(0, dp(14), 0, 0);
        left.addView(hello);
        left.addView(text(SPECIAL_TEXT, 16, PURPLE, Typeface.NORMAL));

        // Espacio flexible
        col.addView(new View(this), new LinearLayout.LayoutParams(-1, 0, 1f));

        // Fila de integrantes
        col.addView(sectionLabel("BTS \u00B7 ARMY"));
        HorizontalScrollView ms = hscroll();
        LinearLayout membersRow = new LinearLayout(this);
        membersRow.setOrientation(LinearLayout.HORIZONTAL);
        membersRow.setPadding(dp(8), 0, dp(8), 0);
        ms.addView(membersRow);
        for (int i = 0; i < NAMES.length; i++) membersRow.addView(memberCard(i));
        col.addView(ms, new LinearLayout.LayoutParams(-1, -2));

        // Fila de apps
        col.addView(sectionLabel("Mis apps"));
        HorizontalScrollView as = hscroll();
        appsRow = new LinearLayout(this);
        appsRow.setOrientation(LinearLayout.HORIZONTAL);
        appsRow.setPadding(dp(8), 0, dp(8), 0);
        as.addView(appsRow);
        col.addView(as, new LinearLayout.LayoutParams(-1, -2));

        setContentView(root);
    }

    private View memberCard(final int i) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(dp(10), dp(10), dp(10), dp(8));

        View pic;
        int id = res("member_" + KEYS[i]);
        if (id != 0) {
            ImageView iv = new ImageView(this);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            iv.setImageDrawable(getDrawable(id));
            pic = iv;
        } else {
            TextView tv = text(NAMES[i].substring(0, 1), 30, Color.WHITE, Typeface.BOLD);
            tv.setGravity(Gravity.CENTER);
            GradientDrawable oval = new GradientDrawable();
            oval.setShape(GradientDrawable.OVAL);
            oval.setColor(TINTS[i]);
            tv.setBackground(oval);
            pic = tv;
        }
        pic.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setOval(0, 0, view.getWidth(), view.getHeight());
            }
        });
        pic.setClipToOutline(true);
        card.addView(pic, new LinearLayout.LayoutParams(dp(84), dp(84)));

        TextView name = text(NAMES[i], 14, Color.WHITE, Typeface.NORMAL);
        name.setPadding(0, dp(6), 0, 0);
        card.addView(name);

        styleFocusable(card, new Runnable() {
            @Override
            public void run() {
                showBackground(i, true);
            }
        });
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showBackground(i, true);
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.setMargins(dp(6), 0, dp(6), 0);
        card.setLayoutParams(lp);
        return card;
    }

    private void fillApps() {
        appsRow.removeAllViews();
        PackageManager pm = getPackageManager();
        Set<String> seen = new HashSet<>();
        String[] cats = {Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER};
        for (String c : cats) {
            Intent q = new Intent(Intent.ACTION_MAIN);
            q.addCategory(c);
            List<ResolveInfo> list = pm.queryIntentActivities(q, 0);
            for (ResolveInfo ri : list) {
                String pkg = ri.activityInfo.packageName;
                if (pkg.equals(getPackageName()) || !seen.add(pkg)) continue;
                Intent launch = pm.getLeanbackLaunchIntentForPackage(pkg);
                if (launch == null) launch = pm.getLaunchIntentForPackage(pkg);
                if (launch == null) continue;
                appsRow.addView(appCard(ri.loadLabel(pm).toString(), ri.loadIcon(pm), launch));
            }
        }
    }

    private View appCard(String label, Drawable icon, final Intent launch) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(dp(10), dp(10), dp(10), dp(8));

        ImageView iv = new ImageView(this);
        iv.setImageDrawable(icon);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        card.addView(iv, new LinearLayout.LayoutParams(dp(72), dp(72)));

        TextView t = text(label, 13, Color.WHITE, Typeface.NORMAL);
        t.setGravity(Gravity.CENTER);
        t.setSingleLine(true);
        t.setEllipsize(android.text.TextUtils.TruncateAt.END);
        t.setPadding(0, dp(6), 0, 0);
        card.addView(t, new LinearLayout.LayoutParams(dp(100), -2));

        styleFocusable(card, new Runnable() {
            @Override
            public void run() {
                showBackground(-1, true);
            }
        });
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    startActivity(launch);
                } catch (Exception ignored) {
                }
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.setMargins(dp(6), 0, dp(6), 0);
        card.setLayoutParams(lp);
        return card;
    }

    private void styleFocusable(View v, final Runnable onFocus) {
        v.setFocusable(true);
        v.setClickable(true);
        final GradientDrawable on = new GradientDrawable();
        on.setCornerRadius(dp(14));
        on.setColor(0x33FFFFFF);
        on.setStroke(dp(3), PURPLE);
        final GradientDrawable off = new GradientDrawable();
        off.setCornerRadius(dp(14));
        off.setColor(0x00000000);
        v.setBackground(off);
        v.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean has) {
                view.setBackground(has ? on : off);
                float s = has ? 1.1f : 1f;
                view.animate().scaleX(s).scaleY(s).setDuration(120).start();
                if (has && onFocus != null) onFocus.run();
            }
        });
    }

    private void showBackground(int key, boolean fade) {
        if (key == currentBgKey) return;
        currentBgKey = key;
        String name = key < 0 ? "bg_default" : "bg_" + KEYS[key];
        int id = res(name);
        Drawable next;
        if (id != 0) {
            next = getDrawable(id);
        } else {
            int tint = key < 0 ? 0xFF3A1670 : TINTS[key];
            next = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{tint, DARK});
        }
        final Drawable n = next;
        if (!fade) {
            bg.setImageDrawable(n);
            return;
        }
        bg.animate().alpha(0f).setDuration(120).withEndAction(new Runnable() {
            @Override
            public void run() {
                bg.setImageDrawable(n);
                bg.animate().alpha(1f).setDuration(220).start();
            }
        }).start();
    }
}
