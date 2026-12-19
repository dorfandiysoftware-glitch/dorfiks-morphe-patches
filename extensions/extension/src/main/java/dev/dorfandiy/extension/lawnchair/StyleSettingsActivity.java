package dev.dorfandiy.extension.lawnchair;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

/** A small screen added to the patched Lawnchair: animation style and menu blur. Built in code, no resources. */
public final class StyleSettingsActivity extends Activity {

    private static final String[][] STYLES = {
            {LauncherStyle.STYLE_DEFAULT, "Lawnchair (original)"},
            {LauncherStyle.STYLE_EXPRESSIVE, "Expressive"},
            {LauncherStyle.STYLE_HYPEROS, "HyperOS"},
            {LauncherStyle.STYLE_IOS, "iOS"},
    };

    private int dp(int v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    private TextView title(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        t.setPadding(0, dp(20), 0, dp(8));
        return t;
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        final SharedPreferences prefs = LauncherStyle.prefs(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(40), dp(20), dp(20));

        TextView header = new TextView(this);
        header.setText("Launcher style");
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
        root.addView(header);

        root.addView(title("App opening animation"));
        RadioGroup group = new RadioGroup(this);
        String current = prefs.getString(LauncherStyle.KEY_STYLE, LauncherStyle.STYLE_DEFAULT);
        for (int i = 0; i < STYLES.length; i++) {
            RadioButton b = new RadioButton(this);
            b.setId(View.generateViewId());
            b.setText(STYLES[i][1]);
            b.setTag(STYLES[i][0]);
            b.setChecked(STYLES[i][0].equals(current));
            group.addView(b);
        }
        group.setOnCheckedChangeListener((g, id) -> {
            View b = g.findViewById(id);
            if (b != null) {
                prefs.edit().putString(LauncherStyle.KEY_STYLE, (String) b.getTag()).apply();
            }
        });
        root.addView(group);

        root.addView(title("Blurred menus"));
        Switch blur = new Switch(this);
        blur.setText(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                ? "Blur the home screen behind menus"
                : "Needs Android 12 or newer");
        blur.setEnabled(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S);
        blur.setChecked(prefs.getBoolean(LauncherStyle.KEY_BLUR, true));
        blur.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                prefs.edit().putBoolean(LauncherStyle.KEY_BLUR, on).apply());
        root.addView(blur);

        final TextView radiusLabel = new TextView(this);
        int radius = prefs.getInt(LauncherStyle.KEY_BLUR_RADIUS, 24);
        radiusLabel.setText("Blur strength: " + radius);
        radiusLabel.setPadding(0, dp(12), 0, 0);
        root.addView(radiusLabel);
        SeekBar bar = new SeekBar(this);
        bar.setMax(60);
        bar.setProgress(radius);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar s, int p, boolean user) {
                int value = Math.max(2, p);
                radiusLabel.setText("Blur strength: " + value);
                prefs.edit().putInt(LauncherStyle.KEY_BLUR_RADIUS, value).apply();
            }

            @Override
            public void onStartTrackingTouch(SeekBar s) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar s) {
            }
        });
        root.addView(bar);

        TextView note = new TextView(this);
        note.setText("Changes apply the next time you open an app or a menu. "
                + "If the phone turns window blur off (battery saver, some firmware), the blur does not show.");
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        note.setPadding(0, dp(24), 0, 0);
        note.setGravity(Gravity.START);
        root.addView(note);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }
}
