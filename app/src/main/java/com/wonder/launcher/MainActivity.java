package com.wonder.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.WallpaperManager;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int ink = Color.rgb(24, 28, 42);
    private final int muted = Color.rgb(112, 119, 139);
    private final int blue = Color.rgb(90, 145, 255);
    private final int[] iconColors = {
        Color.rgb(255, 120, 125), Color.rgb(88, 160, 255),
        Color.rgb(67, 190, 145), Color.rgb(160, 125, 245),
        Color.rgb(255, 170, 75), Color.rgb(65, 190, 210)
    };
    private LinearLayout root;
    private LinearLayout content;
    private List<ApplicationInfo> apps = new ArrayList<>();
    private boolean drawerOpen = false;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.rgb(17, 22, 38));
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        loadApps();
        showHome();
    }

    private void loadApps() {
        PackageManager pm = getPackageManager();
        apps = pm.getInstalledApplications(PackageManager.GET_META_DATA);
        final String own = getPackageName();
        List<ApplicationInfo> launchable = new ArrayList<>();
        for (ApplicationInfo info : apps) {
            if (!info.packageName.equals(own) && pm.getLaunchIntentForPackage(info.packageName) != null) {
                launchable.add(info);
            }
        }
        apps = launchable;
        Collections.sort(apps, (a, b) -> pm.getApplicationLabel(a).toString()
            .compareToIgnoreCase(pm.getApplicationLabel(b).toString()));
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private GradientDrawable glass(int color, int radius) {
        GradientDrawable d = shape(color, radius);
        d.setStroke(dp(1), Color.argb(65, 255, 255, 255));
        return d;
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private LinearLayout column() {
        LinearLayout v = new LinearLayout(this);
        v.setOrientation(LinearLayout.VERTICAL);
        return v;
    }

    private LinearLayout row() {
        LinearLayout v = new LinearLayout(this);
        v.setOrientation(LinearLayout.HORIZONTAL);
        v.setGravity(Gravity.CENTER_VERTICAL);
        return v;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private void pad(View v, int all) {
        v.setPadding(dp(all), dp(all), dp(all), dp(all));
    }

    private LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w < 0 ? w : dp(w), h < 0 ? h : dp(h));
    }

    private void showHome() {
        drawerOpen = false;
        root = column();
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(31, 48, 82), Color.rgb(93, 105, 150), Color.rgb(32, 39, 68)}));
        setContentView(root);

        LinearLayout top = row();
        top.setPadding(dp(22), dp(36), dp(22), dp(12));
        TextView date = text(new SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(new Date()),
            14, Color.WHITE, true);
        top.addView(date, new LinearLayout.LayoutParams(0, dp(36), 1));
        Button cc = smallButton("☷");
        cc.setOnClickListener(v -> showControlCentre());
        top.addView(cc, lp(46, 42));
        root.addView(top);

        LinearLayout island = row();
        island.setGravity(Gravity.CENTER);
        TextView pill = text("●   WONDER", 11, Color.WHITE, true);
        pill.setGravity(Gravity.CENTER);
        pill.setBackground(shape(Color.rgb(8, 10, 17), 30));
        pill.setPadding(dp(22), dp(9), dp(22), dp(9));
        island.addView(pill);
        root.addView(island, lp(-1, 46));

        content = column();
        content.setPadding(dp(20), dp(12), dp(20), dp(8));
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout widgets = row();
        widgets.setGravity(Gravity.CENTER);
        LinearLayout clock = column();
        clock.setBackground(glass(Color.argb(90, 255, 255, 255), 24));
        pad(clock, 16);
        TextView time = text(new SimpleDateFormat("h:mm", Locale.getDefault()).format(new Date()),
            34, Color.WHITE, false);
        clock.addView(time);
        clock.addView(text(new SimpleDateFormat("EEEE", Locale.getDefault()).format(new Date()),
            13, Color.WHITE, true));
        LinearLayout weather = column();
        weather.setBackground(glass(Color.argb(65, 255, 255, 255), 24));
        pad(weather, 16);
        weather.addView(text("☀", 30, Color.WHITE, false));
        weather.addView(text("Weather", 14, Color.WHITE, true));
        weather.addView(text("Add a weather app", 10, Color.WHITE, false));
        widgets.addView(clock, new LinearLayout.LayoutParams(0, dp(126), 1));
        View gap = new View(this);
        widgets.addView(gap, lp(10, 1));
        widgets.addView(weather, new LinearLayout.LayoutParams(0, dp(126), 1));
        content.addView(widgets);

        TextView label = text("Favourites", 18, Color.WHITE, true);
        label.setPadding(0, dp(20), 0, dp(10));
        content.addView(label);
        GridLayout fav = new GridLayout(this);
        fav.setColumnCount(4);
        String[] names = {"Phone", "Messages", "Camera", "Photos", "Chrome", "Maps", "Music", "Settings"};
        String[] packages = {
            "com.android.dialer", "com.google.android.apps.messaging", "com.android.camera2",
            "com.google.android.apps.photos", "com.android.chrome", "com.google.android.apps.maps",
            "com.google.android.music", "com.android.settings"
        };
        for (int i = 0; i < names.length; i++) {
            final String pkg = packages[i];
            View tile = favourite(names[i], i, () -> launchPackage(pkg));
            fav.addView(tile, new GridLayout.LayoutParams());
        }
        content.addView(fav);

        Button all = wideButton("Open App Library   ›");
        all.setOnClickListener(v -> showDrawer(""));
        content.addView(all, lp(-1, 48));

        LinearLayout dock = row();
        dock.setGravity(Gravity.CENTER);
        dock.setBackground(glass(Color.argb(105, 245, 247, 255), 30));
        dock.setPadding(dp(12), dp(10), dp(12), dp(10));
        String[] dockNames = {"☎", "✉", "◎", "◉"};
        String[] dockPackages = {"com.android.dialer", "com.google.android.apps.messaging",
            "com.android.chrome", "com.android.camera2"};
        for (int i = 0; i < dockNames.length; i++) {
            final String pkg = dockPackages[i];
            TextView item = text(dockNames[i], 25, ink, true);
            item.setGravity(Gravity.CENTER);
            item.setBackground(shape(Color.argb(190, 255, 255, 255), 18));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(48), 1);
            p.setMargins(dp(5), 0, dp(5), 0);
            dock.addView(item, p);
            item.setOnClickListener(v -> launchPackage(pkg));
        }
        LinearLayout dockWrap = column();
        dockWrap.setPadding(dp(22), dp(4), dp(22), dp(16));
        dockWrap.addView(dock);
        root.addView(dockWrap);
    }

    private View favourite(String name, int index, Runnable action) {
        LinearLayout item = column();
        item.setGravity(Gravity.CENTER);
        item.setPadding(dp(3), dp(7), dp(3), dp(9));
        TextView icon = text(name.equals("Settings") ? "⚙" : name.substring(0, 1), 23, Color.WHITE, true);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(shape(iconColors[index % iconColors.length], 17));
        item.addView(icon, lp(52, 52));
        TextView title = text(name, 10, Color.WHITE, false);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(5), 0, 0);
        item.addView(title);
        item.setOnClickListener(v -> action.run());
        return item;
    }

    private Button smallButton(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setTextSize(20);
        b.setAllCaps(false);
        b.setBackground(glass(Color.argb(80, 255, 255, 255), 22));
        return b;
    }

    private Button wideButton(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setTextSize(14);
        b.setAllCaps(false);
        b.setBackground(glass(Color.argb(75, 255, 255, 255), 18));
        LinearLayout.LayoutParams p = lp(-1, 48);
        p.setMargins(0, dp(12), 0, dp(12));
        b.setLayoutParams(p);
        return b;
    }

    private void showDrawer(String query) {
        drawerOpen = true;
        root.removeAllViews();
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(29, 40, 68), Color.rgb(57, 65, 101), Color.rgb(20, 25, 45)}));
        LinearLayout page = column();
        page.setPadding(dp(20), dp(40), dp(20), dp(16));
        TextView title = text("App Library", 27, Color.WHITE, true);
        page.addView(title);
        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setTextColor(Color.WHITE);
        search.setHintTextColor(Color.argb(180, 255, 255, 255));
        search.setHint("Search apps");
        search.setText(query);
        search.setBackground(glass(Color.argb(80, 255, 255, 255), 18));
        search.setPadding(dp(15), 0, dp(15), 0);
        LinearLayout.LayoutParams sp = lp(-1, 48);
        sp.setMargins(0, dp(14), 0, dp(12));
        page.addView(search, sp);
        ScrollView scroll = new ScrollView(this);
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(4);
        scroll.addView(grid);
        page.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        Button back = wideButton("‹  Home");
        back.setOnClickListener(v -> showHome());
        page.addView(back);
        root.addView(page);
        populateApps(grid, query);
        search.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            public void onTextChanged(CharSequence s, int st, int before, int count) {
                grid.removeAllViews();
                populateApps(grid, s.toString());
            }
            public void afterTextChanged(android.text.Editable e) {}
        });
    }

    private void populateApps(GridLayout grid, String filter) {
        PackageManager pm = getPackageManager();
        for (ApplicationInfo info : apps) {
            String name = pm.getApplicationLabel(info).toString();
            if (!name.toLowerCase(Locale.ROOT).contains(filter.toLowerCase(Locale.ROOT))) continue;
            LinearLayout item = column();
            item.setGravity(Gravity.CENTER);
            item.setPadding(dp(2), dp(6), dp(2), dp(9));
            ImageView icon = new ImageView(this);
            try { icon.setImageDrawable(pm.getApplicationIcon(info)); }
            catch (Exception ignored) {}
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            item.addView(icon, lp(48, 48));
            TextView label = text(name, 10, Color.WHITE, false);
            label.setGravity(Gravity.CENTER);
            label.setMaxLines(2);
            item.addView(label);
            item.setOnClickListener(v -> {
                Intent launch = pm.getLaunchIntentForPackage(info.packageName);
                if (launch != null) startActivity(launch);
            });
            grid.addView(item, new GridLayout.LayoutParams());
        }
    }

    private void showControlCentre() {
        LinearLayout panel = column();
        panel.setPadding(dp(22), dp(22), dp(22), dp(20));
        panel.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(60, 72, 103), Color.rgb(25, 31, 52)}));
        TextView heading = text("Control Centre", 24, Color.WHITE, true);
        panel.addView(heading);
        String[][] toggles = {{"Wi-Fi", "Internet"}, {"Bluetooth", "Bluetooth settings"},
            {"Airplane mode", "Network settings"}, {"Battery", "Battery settings"}};
        for (String[] item : toggles) {
            Button b = wideButton("◉   " + item[0]);
            b.setOnClickListener(v -> {
                if (item[0].equals("Bluetooth")) startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS));
                else if (item[0].equals("Wi-Fi")) startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));
                else if (item[0].equals("Battery")) startActivity(new Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS));
                else startActivity(new Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS));
            });
            panel.addView(b);
        }
        panel.addView(text("Brightness", 14, Color.WHITE, true));
        SeekBar brightness = new SeekBar(this);
        brightness.setMax(100);
        brightness.setProgress(70);
        panel.addView(brightness);
        panel.addView(text("Volume", 14, Color.WHITE, true));
        SeekBar volume = new SeekBar(this);
        AudioManager audio = (AudioManager) getSystemService(AUDIO_SERVICE);
        int max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        volume.setMax(max);
        volume.setProgress(audio.getStreamVolume(AudioManager.STREAM_MUSIC));
        volume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean user) {
                if (user) audio.setStreamVolume(AudioManager.STREAM_MUSIC, p, 0);
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        panel.addView(volume);
        Button settings = wideButton("Open Android Settings");
        settings.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_SETTINGS)));
        panel.addView(settings);
        new AlertDialog.Builder(this).setView(panel).setPositiveButton("Done", (d, w) -> {}).show();
    }

    private void launchPackage(String pkg) {
        PackageManager pm = getPackageManager();
        Intent intent = pm.getLaunchIntentForPackage(pkg);
        if (intent != null) startActivity(intent);
        else if (pkg.equals("com.android.settings")) startActivity(new Intent(Settings.ACTION_SETTINGS));
        else Toast.makeText(this, "App not installed — find it in App Library.", Toast.LENGTH_SHORT).show();
    }

    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            AudioManager audio = (AudioManager) getSystemService(AUDIO_SERVICE);
            audio.adjustStreamVolume(AudioManager.STREAM_MUSIC,
                keyCode == KeyEvent.KEYCODE_VOLUME_UP ? AudioManager.ADJUST_RAISE : AudioManager.ADJUST_LOWER, 0);
            Toast.makeText(this, "Volume " + audio.getStreamVolume(AudioManager.STREAM_MUSIC)
                + " / " + audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC), Toast.LENGTH_SHORT).show();
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_BACK && drawerOpen) {
            showHome();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override protected void onResume() {
        super.onResume();
        if (root != null && !drawerOpen) {
            // Refresh the app inventory when returning from Android settings or an installed app.
            loadApps();
        }
    }
}
