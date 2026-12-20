package com.wonder.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.WallpaperManager;
import android.appwidget.AppWidgetHost;
import android.appwidget.AppWidgetHostView;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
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
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int HOST_ID = 73021;
    private static final int REQUEST_PICK_WIDGET = 730;
    private static final int REQUEST_BIND_WIDGET = 731;
    private static final int REQUEST_WRITE_SETTINGS = 732;

    private final int white = Color.WHITE;
    private final int ink = Color.rgb(22, 27, 42);
    private final int blue = Color.rgb(65, 145, 255);
    private int themeMode() { return prefs == null ? 0 : prefs.getInt("theme_mode", 0); }
    private boolean darkTheme() { return themeMode() == 1 || (themeMode() == 0 && (getResources().getConfiguration().uiMode & 0x30) == 0x20); }
    private String appLabel(ApplicationInfo info) { String saved = prefs.getString("label_" + info.packageName, ""); return saved.length() == 0 ? getPackageManager().getApplicationLabel(info).toString() : saved; }
    private LinearLayout root;
    private LinearLayout homeContent;
    private LinearLayout widgetShelf;
    private TextView clockText;
    private TextView widgetClockText;
    private TextView dateText;
    private TextView islandText;
    private EditText drawerSearch;
    private GridLayout drawerGrid;
    private final Handler handler = new Handler();
    private final List<ApplicationInfo> apps = new ArrayList<>();
    private boolean drawerOpen;
    private boolean settingsOpen;
    private boolean controlOpen;
    private boolean widgetListening;
    private int pendingWidgetId = -1;
    private AppWidgetHost widgetHost;
    private AppWidgetManager widgetManager;
    private SharedPreferences prefs;

    private final Runnable clockTick = new Runnable() {
        @Override public void run() {
            if (clockText != null) clockText.setText(new SimpleDateFormat("h:mm", Locale.getDefault()).format(new Date()));
            if (dateText != null) dateText.setText(new SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(new Date()));
            if (widgetClockText != null) widgetClockText.setText(new SimpleDateFormat("h:mm", Locale.getDefault()).format(new Date()));
            handler.postDelayed(this, 15000);
        }
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("wonder_launcher", MODE_PRIVATE);
        widgetManager = AppWidgetManager.getInstance(this);
        widgetHost = new AppWidgetHost(this, HOST_ID);
        startWidgetListening();
        setSystemBars();
        loadApps();
        showHome();
    }

    private void setSystemBars() {
        Window w = getWindow();
        w.setStatusBarColor(Color.TRANSPARENT);
        w.setNavigationBarColor(Color.rgb(13, 17, 30));
        w.setFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS,
            WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        w.getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private GradientDrawable glass(int alpha, int radius) {
        int style = prefs == null ? 1 : prefs.getInt("glass_style", 1);
        boolean dark = darkTheme();
        int opacity = style == 0 ? Math.max(22, alpha - 65) : style == 2 ? Math.min(225, alpha + 45) : alpha;
        int top = dark ? Color.argb(Math.min(220, opacity), 42, 48, 62) : Color.argb(Math.min(235, opacity + 24), 250, 252, 255);
        int bottom = dark ? Color.argb(Math.max(35, opacity - 30), 12, 16, 26) : Color.argb(opacity, 214, 225, 244);
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{top, bottom});
        d.setCornerRadius(dp(radius));
        d.setStroke(dp(1), Color.argb(dark ? 90 : 145, 255, 255, 255));
        return d;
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
        t.setGravity(Gravity.CENTER_VERTICAL);
        if (bold) t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return t;
    }

    private LinearLayout.LayoutParams lp(int width, int height) {
        return new LinearLayout.LayoutParams(width < 0 ? width : dp(width), height < 0 ? height : dp(height));
    }

    private void loadApps() {
        apps.clear();
        PackageManager pm = getPackageManager();
        List<ApplicationInfo> installed = pm.getInstalledApplications(PackageManager.GET_META_DATA);
        for (ApplicationInfo info : installed) {
            if (!info.packageName.equals(getPackageName()) && pm.getLaunchIntentForPackage(info.packageName) != null) {
                apps.add(info);
            }
        }
        Collections.sort(apps, (a, b) -> pm.getApplicationLabel(a).toString()
            .compareToIgnoreCase(pm.getApplicationLabel(b).toString()));
    }

    private Drawable wallpaper() {
        try { return WallpaperManager.getInstance(this).getDrawable(); }
        catch (Exception ignored) { return null; }
    }

    private void applyBackdrop(View view) {
        Drawable d = wallpaper();
        if (d == null) d = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(28, 60, 105), Color.rgb(90, 105, 150), Color.rgb(22, 30, 55)});
        int scrim = darkTheme() ? 0x44050916 : 0x160d1a32;
        view.setBackground(new LayerDrawable(new Drawable[]{d, new ColorDrawable(scrim)}));
    }

    private LinearLayout glassPanel(int alpha, int radius) {
        LinearLayout panel = column();
        panel.setBackground(glass(alpha, radius));
        panel.setElevation(dp(5));
        return panel;
    }

    private TextView sectionTitle(String value) {
        TextView t = text(value, 18, white, true);
        t.setPadding(dp(3), dp(18), 0, dp(9));
        return t;
    }

    private void showHome() {
        drawerOpen = false;
        settingsOpen = false;
        controlOpen = false;
        root = column();
        root.setClipToPadding(false);
        applyBackdrop(root);
        setContentView(root);

        LinearLayout top = row();
        top.setPadding(dp(22), dp(31), dp(20), dp(3));
        LinearLayout dateBlock = column();
        int primary = white;
        clockText = text("", 31, primary, true);
        dateText = text("", 12, primary, false);
        dateBlock.addView(clockText);
        dateBlock.addView(dateText);
        top.addView(dateBlock, new LinearLayout.LayoutParams(0, dp(52), 1));
        Button control = roundButton("☷", 42);
        top.addView(control, lp(43, 43));
        control.setOnClickListener(v -> showControlCentre());
        Button settings = roundButton("⚙", 42);
        LinearLayout.LayoutParams settingsLp = lp(43, 43);
        settingsLp.leftMargin = dp(8);
        top.addView(settings, settingsLp);
        settings.setOnClickListener(v -> showSettings());
        root.addView(top);

        LinearLayout islandWrap = row();
        islandWrap.setGravity(Gravity.CENTER);
        TextView island = text("●   Wonder", 11, white, true);
        island.setGravity(Gravity.CENTER);
        island.setPadding(dp(22), dp(7), dp(22), dp(7));
        island.setBackground(rounded(Color.rgb(3, 5, 10), 28));
        island.setElevation(dp(7));
        islandText = island;
        island.setOnClickListener(v -> showIslandPanel());
        islandWrap.addView(island, lp(132, 33));
        root.addView(islandWrap, lp(-1, 38));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        scroll.setClipToPadding(false);
        homeContent = column();
        homeContent.setPadding(dp(17), dp(5), dp(17), dp(12));
        scroll.addView(homeContent);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        buildWidgetArea();
        addFavouriteGrid();

        Button search = wideButton("⌕     Search");
        search.setTextSize(14);
        search.setGravity(Gravity.CENTER);
        search.setOnClickListener(v -> showDrawer(""));
        LinearLayout.LayoutParams searchLp = lp(-1, 42);
        searchLp.setMargins(dp(23), dp(2), dp(23), dp(7));
        root.addView(search, searchLp);

        LinearLayout dock = row();
        dock.setGravity(Gravity.CENTER);
        dock.setPadding(dp(8), dp(5), dp(8), dp(5));
        dock.setBackground(glass(118, 27));
        String[][] dockApps = {
            {"Phone", "com.google.android.dialer"},
            {"Messages", "com.google.android.apps.messaging"},
            {"Browser", "com.android.chrome"},
            {"Camera", "com.android.camera2"}
        };
        for (String[] item : dockApps) {
            LinearLayout tile = appTile(findApp(item[1]), item[0], true);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(57), 1);
            p.setMargins(dp(4), 0, dp(4), 0);
            dock.addView(tile, p);
        }
        LinearLayout dockWrap = column();
        dockWrap.setPadding(dp(18), 0, dp(18), dp(8));
        dockWrap.addView(dock);
        root.addView(dockWrap);

        handler.removeCallbacks(clockTick);
        handler.post(clockTick);
    }

    private void buildWidgetArea() {
        LinearLayout cards = row();
        cards.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout clock = glassPanel(76, 21);
        clock.setPadding(dp(13), dp(6), dp(10), dp(5));
        clock.addView(text("TIME", 8, Color.argb(210,255,255,255), true));
        widgetClockText = text("", 24, white, false);
        clock.addView(widgetClockText);
        clock.addView(text("Local time", 9, Color.argb(220,255,255,255), false));
        cards.addView(clock, new LinearLayout.LayoutParams(0, dp(77), 1));

        LinearLayout calendar = glassPanel(76, 21);
        calendar.setPadding(dp(13), dp(6), dp(10), dp(5));
        java.util.Calendar now = java.util.Calendar.getInstance();
        calendar.addView(text(new SimpleDateFormat("EEEE", Locale.getDefault()).format(now.getTime()).toUpperCase(Locale.ROOT),
            8, Color.argb(220,255,255,255), true));
        calendar.addView(text(String.valueOf(now.get(java.util.Calendar.DAY_OF_MONTH)), 24, white, false));
        calendar.addView(text(new SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(now.getTime()),
            9, Color.argb(220,255,255,255), false));
        LinearLayout.LayoutParams calLp = new LinearLayout.LayoutParams(0, dp(77), 1);
        calLp.leftMargin = dp(8);
        cards.addView(calendar, calLp);
        homeContent.addView(cards);

        widgetShelf = column();
        widgetShelf.setPadding(0, dp(4), 0, 0);
        addSavedWidgets();
        if (widgetShelf.getChildCount() > 0 &&
            !(widgetShelf.getChildCount() == 1 && widgetShelf.getChildAt(0) instanceof TextView)) {
            homeContent.addView(widgetShelf);
        }

        LinearLayout widgetActions = row();
        widgetActions.setGravity(Gravity.CENTER_VERTICAL);
        TextView label = text("Widgets", 13, white, true);
        widgetActions.addView(label, new LinearLayout.LayoutParams(0, dp(31), 1));
        TextView add = text("+", 19, white, true);
        add.setGravity(Gravity.CENTER);
        add.setBackground(glass(92, 18));
        add.setOnClickListener(v -> pickWidget());
        widgetActions.addView(add, lp(42, 28));
        homeContent.addView(widgetActions);
    }

    private void addSavedWidgets() {
        widgetShelf.removeAllViews();
        String saved = prefs.getString("widget_ids", "");
        if (saved.length() == 0) {
            TextView hint = text("Your Android widgets will appear here.", 12,
                Color.argb(220,255,255,255), false);
            hint.setPadding(dp(12), dp(8), dp(12), dp(8));
            widgetShelf.addView(hint);
            return;
        }
        String[] ids = saved.split(",");
        for (String raw : ids) {
            try {
                int id = Integer.parseInt(raw);
                AppWidgetProviderInfo info = widgetManager.getAppWidgetInfo(id);
                if (info == null) continue;
                AppWidgetHostView view = widgetHost.createView(this, id, info);
                view.setAppWidget(id, info);
                view.setBackground(glass(45, 20));
                LinearLayout.LayoutParams p = lp(-1, -2);
                p.bottomMargin = dp(10);
                widgetShelf.addView(view, p);
                view.setOnLongClickListener(v -> {
                    new AlertDialog.Builder(this).setTitle("Remove widget?")
                        .setMessage("Remove this widget from Wonder Launcher?")
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Remove", (d, w) -> removeWidget(id)).show();
                    return true;
                });
            } catch (Exception ignored) {}
        }
    }

    private void pickWidget() {
        int id = widgetHost.allocateAppWidgetId();
        Intent pick = new Intent(AppWidgetManager.ACTION_APPWIDGET_PICK);
        pick.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
        try {
            startActivityForResult(pick, REQUEST_PICK_WIDGET);
        } catch (Exception e) {
            widgetHost.deleteAppWidgetId(id);
            Toast.makeText(this, "Widget picker is unavailable on this device.", Toast.LENGTH_LONG).show();
        }
    }

    private void saveWidget(int id) {
        String old = prefs.getString("widget_ids", "");
        String value = old.length() == 0 ? String.valueOf(id) : old + "," + id;
        prefs.edit().putString("widget_ids", value).apply();
        addSavedWidgets();
    }

    private void removeWidget(int id) {
        StringBuilder next = new StringBuilder();
        for (String item : prefs.getString("widget_ids", "").split(",")) {
            if (item.length() > 0 && !item.equals(String.valueOf(id))) {
                if (next.length() > 0) next.append(",");
                next.append(item);
            }
        }
        prefs.edit().putString("widget_ids", next.toString()).apply();
        widgetHost.deleteAppWidgetId(id);
        addSavedWidgets();
    }

    private ApplicationInfo findApp(String pkg) {
        for (ApplicationInfo info : apps) if (info.packageName.equals(pkg)) return info;
        return null;
    }

    private LinearLayout appTile(ApplicationInfo info, String fallback, boolean dockTile) {
        LinearLayout tile = column();
        tile.setGravity(Gravity.CENTER);
        tile.setPadding(dp(1), dp(1), dp(1), dp(1));
        ImageView icon = new ImageView(this);
        Drawable drawable = null;
        String label = fallback;
        if (info != null) {
            try {
                drawable = getPackageManager().getApplicationIcon(info);
                label = appLabel(info);
            } catch (Exception ignored) {}
        }
        int iconSize = dockTile ? 47 : 53;
        if (drawable != null) {
            icon.setImageDrawable(drawable);
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            icon.setBackground(rounded(Color.argb(18,255,255,255), 15));
            icon.setClipToOutline(true);
            tile.addView(icon, lp(iconSize, iconSize));
        } else {
            TextView placeholder = text(fallback.substring(0,1).toUpperCase(Locale.ROOT), 22, white, true);
            placeholder.setGravity(Gravity.CENTER);
            placeholder.setBackground(rounded(Color.rgb(76, 126, 214), 16));
            tile.addView(placeholder, lp(iconSize, iconSize));
        }
        if (!dockTile) {
            TextView caption = text(label, 10, white, false);
            caption.setGravity(Gravity.CENTER);
            caption.setMaxLines(1);
            caption.setShadowLayer(2f, 0f, 1f, Color.argb(170,0,0,0));
            tile.addView(caption, lp(-1, 19));
        }
        if (info != null) {
            final String pkg = info.packageName;
            tile.setOnClickListener(v -> launch(pkg));
            tile.setOnLongClickListener(v -> {
                String current = appLabel(info);
                EditText rename = new EditText(this);
                rename.setSingleLine(true);
                rename.setText(current);
                new AlertDialog.Builder(this).setTitle("Customize app")
                    .setMessage("Change the name shown on your home screen.")
                    .setView(rename)
                    .setNegativeButton("Cancel", null)
                    .setNeutralButton("Reset", (d, w) -> {
                        prefs.edit().remove("label_" + pkg).apply();
                        showHome();
                    })
                    .setPositiveButton("Save", (d, w) -> {
                        String value = rename.getText().toString().trim();
                        if (value.length() > 0) prefs.edit().putString("label_" + pkg, value).apply();
                        showHome();
                    }).show();
                return true;
            });
        }
        return tile;
    }

    private void addFavouriteGrid() {
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(4);
        grid.setUseDefaultMargins(false);
        String[] priority = {
            "com.google.android.dialer", "com.google.android.apps.messaging",
            "com.android.camera2", "com.google.android.apps.photos",
            "com.android.chrome", "com.google.android.apps.maps",
            "com.google.android.youtube", "com.android.settings",
            "com.google.android.calendar", "com.google.android.apps.youtube.music",
            "com.google.android.gm", "com.google.android.contacts",
            "com.google.android.keep", "com.google.android.videos",
            "com.google.android.apps.docs", "com.google.android.apps.tachyon"
        };
        List<ApplicationInfo> selected = new ArrayList<>();
        for (String pkg : priority) {
            ApplicationInfo info = findApp(pkg);
            if (info != null && !selected.contains(info)) selected.add(info);
        }
        for (ApplicationInfo info : apps) {
            if (selected.size() >= 24) break;
            if (!selected.contains(info)) selected.add(info);
        }
        for (ApplicationInfo info : selected) {
            LinearLayout tile = appTile(info, appLabel(info), false);
            GridLayout.LayoutParams p = new GridLayout.LayoutParams();
            p.width = 0;
            p.height = dp(73);
            p.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            p.setMargins(dp(1), dp(1), dp(1), dp(2));
            grid.addView(tile, p);
        }
        homeContent.addView(grid);
    }

    private Button roundButton(String label, int size) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(18);
        b.setTextColor(white);
        b.setAllCaps(false);
        b.setMinWidth(0);
        b.setMinHeight(0);
        b.setPadding(0, 0, 0, 0);
        b.setBackground(glass(125, 24));
        return b;
    }

    private Button wideButton(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(13);
        b.setTextColor(white);
        b.setAllCaps(false);
        b.setMinHeight(0);
        b.setPadding(dp(12), 0, dp(12), 0);
        b.setBackground(glass(118, 22));
        return b;
    }

    private void showDrawer(String query) {
        drawerOpen = true;
        settingsOpen = false;
        root = column();
        applyBackdrop(root);
        setContentView(root);
        LinearLayout header = row();
        header.setPadding(dp(22), dp(42), dp(20), dp(12));
        header.addView(text("App Library", 27, white, true), new LinearLayout.LayoutParams(0, dp(42), 1));
        Button home = roundButton("⌂", 42);
        header.addView(home, lp(48, 42));
        home.setOnClickListener(v -> showHome());
        root.addView(header);

        drawerSearch = new EditText(this);
        drawerSearch.setSingleLine(true);
        drawerSearch.setTextColor(white);
        drawerSearch.setHintTextColor(Color.argb(190,255,255,255));
        drawerSearch.setHint("Search all apps");
        drawerSearch.setTextSize(15);
        drawerSearch.setPadding(dp(17), 0, dp(17), 0);
        drawerSearch.setBackground(glass(120, 24));
        LinearLayout.LayoutParams searchLp = lp(-1, 50);
        searchLp.setMargins(dp(20), dp(4), dp(20), dp(13));
        root.addView(drawerSearch, searchLp);

        ScrollView scroll = new ScrollView(this);
        drawerGrid = new GridLayout(this);
        drawerGrid.setColumnCount(4);
        drawerGrid.setPadding(dp(13), dp(3), dp(13), dp(15));
        scroll.addView(drawerGrid);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        populateDrawer("");
        drawerSearch.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) { populateDrawer(s.toString()); }
            public void afterTextChanged(android.text.Editable e) {}
        });
        drawerSearch.setText(query);
    }

    private void populateDrawer(String filter) {
        if (drawerGrid == null) return;
        drawerGrid.removeAllViews();
        PackageManager pm = getPackageManager();
        for (ApplicationInfo info : apps) {
            String name = appLabel(info);
            if (!name.toLowerCase(Locale.ROOT).contains(filter.toLowerCase(Locale.ROOT))) continue;
            LinearLayout tile = column();
            tile.setGravity(Gravity.CENTER);
            tile.setPadding(dp(2), dp(8), dp(2), dp(10));
            ImageView icon = new ImageView(this);
            try { icon.setImageDrawable(pm.getApplicationIcon(info)); } catch (Exception ignored) {}
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            tile.addView(icon, lp(51, 51));
            TextView label = text(name, 10, white, false);
            label.setGravity(Gravity.CENTER);
            label.setMaxLines(2);
            tile.addView(label);
            tile.setOnClickListener(v -> launch(info.packageName));
            GridLayout.LayoutParams p = new GridLayout.LayoutParams();
            p.width = 0;
            p.height = dp(83);
            p.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            drawerGrid.addView(tile, p);
        }
    }

    private void showControlCentre() {
        controlOpen = true;
        LinearLayout panel = column();
        panel.setPadding(dp(22), dp(22), dp(22), dp(20));
        panel.setBackground(glass(220, 30));
        TextView heading = text("Control Centre", 25, white, true);
        panel.addView(heading);
        panel.addView(text("Connectivity", 12, Color.argb(220,255,255,255), true));
        GridLayout toggles = new GridLayout(this);
        toggles.setColumnCount(2);
        addControlTile(toggles, "Wi-Fi", "Open network settings", () -> startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS)));
        addControlTile(toggles, "Bluetooth", "Open Bluetooth settings", () -> startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS)));
        addControlTile(toggles, "Airplane", "Airplane settings", () -> startActivity(new Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS)));
        addControlTile(toggles, "Battery", "Battery settings", () -> startActivity(new Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS)));
        panel.addView(toggles);
        panel.addView(text("Brightness", 13, white, true));
        SeekBar brightness = new SeekBar(this);
        brightness.setMax(255);
        int current = 150;
        try { current = Settings.System.getInt(getContentResolver(), Settings.System.SCREEN_BRIGHTNESS); } catch (Exception ignored) {}
        brightness.setProgress(current);
        brightness.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int value, boolean user) {
                if (!user) return;
                if (Build.VERSION.SDK_INT >= 23 && !Settings.System.canWrite(MainActivity.this)) {
                    Toast.makeText(MainActivity.this, "Allow brightness access in the next screen.", Toast.LENGTH_SHORT).show();
                    Intent i = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
                    i.setData(android.net.Uri.parse("package:" + getPackageName()));
                    startActivityForResult(i, REQUEST_WRITE_SETTINGS);
                    return;
                }
                try { Settings.System.putInt(getContentResolver(), Settings.System.SCREEN_BRIGHTNESS, value); }
                catch (Exception ignored) {}
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        panel.addView(brightness);
        panel.addView(text("Media volume", 13, white, true));
        SeekBar volume = new SeekBar(this);
        AudioManager audio = (AudioManager) getSystemService(AUDIO_SERVICE);
        volume.setMax(audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
        volume.setProgress(audio.getStreamVolume(AudioManager.STREAM_MUSIC));
        volume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int value, boolean user) {
                if (user) audio.setStreamVolume(AudioManager.STREAM_MUSIC, value, 0);
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        panel.addView(volume);
        Button wallpaperButton = wideButton("Change wallpaper");
        wallpaperButton.setOnClickListener(v -> {
            try { startActivity(new Intent(Intent.ACTION_SET_WALLPAPER)); }
            catch (Exception ignored) { Toast.makeText(this, "Wallpaper picker unavailable.", Toast.LENGTH_SHORT).show(); }
        });
        panel.addView(wallpaperButton);
        new AlertDialog.Builder(this).setView(panel).setPositiveButton("Done", (d, w) -> controlOpen = false)
            .setOnCancelListener(d -> controlOpen = false).show();
    }

    private void addControlTile(GridLayout grid, String title, String subtitle, Runnable action) {
        LinearLayout tile = glassPanel(130, 20);
        tile.setPadding(dp(13), dp(12), dp(10), dp(12));
        tile.addView(text(title, 16, white, true));
        tile.addView(text(subtitle, 9, Color.argb(215,255,255,255), false));
        tile.setOnClickListener(v -> action.run());
        GridLayout.LayoutParams p = new GridLayout.LayoutParams();
        p.width = 0;
        p.height = dp(76);
        p.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        p.setMargins(dp(4), dp(5), dp(4), dp(5));
        grid.addView(tile, p);
    }

    private void showIslandPanel() {
        LinearLayout panel = column();
        panel.setPadding(dp(22), dp(20), dp(22), dp(20));
        panel.setBackground(rounded(Color.rgb(7, 9, 15), 30));
        panel.addView(text("Wonder Island", 20, white, true));
        panel.addView(text("A compact activity surface. Live media and notification activities require additional Android permissions and are not faked in this build.",
            12, Color.LTGRAY, false));
        Button close = wideButton("Done");
        panel.addView(close, lp(-1, 44));
        AlertDialog dialog = new AlertDialog.Builder(this).setView(panel).create();
        close.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            dialog.getWindow().setLayout(getResources().getDisplayMetrics().widthPixels - dp(42), -2);
        }
    }

    private void showSettings() {
        settingsOpen = true;
        drawerOpen = false;
        root = column();
        applyBackdrop(root);
        setContentView(root);
        LinearLayout page = column();
        page.setPadding(dp(22), dp(39), dp(22), dp(14));
        page.addView(text("Settings", 30, white, true));
        page.addView(text("WONDER LAUNCHER  ·  DEV BUILD V4", 10, Color.argb(205,255,255,255), false));
        ScrollView scroll = new ScrollView(this);
        LinearLayout items = column();
        items.setPadding(0, dp(13), 0, dp(12));
        addSetting(items, "Appearance", "Light, dark and glass appearance", "◐", () -> showAppearance());
        addSetting(items, "Home Screen", "Customize app names and layout", "⌂", () -> {
            showHome();
            Toast.makeText(this, "Long-press an app icon to customize its label.", Toast.LENGTH_LONG).show();
        });
        addSetting(items, "Widgets", "Add and manage Android widgets", "▦", () -> { showHome(); pickWidget(); });
        addSetting(items, "App Library", "Search and open installed apps", "☷", () -> showDrawer(""));
        addSetting(items, "Control Centre", "Brightness, volume and shortcuts", "◉", () -> showControlCentre());
        addSetting(items, "Wallpaper", "Choose your home-screen wallpaper", "▧", () -> {
            try { startActivity(new Intent(Intent.ACTION_SET_WALLPAPER)); } catch (Exception ignored) {}
        });
        addSetting(items, "Default launcher", "Set Wonder Launcher as Home", "⌂", () -> {
            try { startActivity(new Intent(Settings.ACTION_HOME_SETTINGS)); }
            catch (Exception e) { startActivity(new Intent(Settings.ACTION_SETTINGS)); }
        });
        addSetting(items, "Android settings", "Open device settings", "⚙", () -> startActivity(new Intent(Settings.ACTION_SETTINGS)));
        scroll.addView(items);
        page.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        Button back = wideButton("‹   Home");
        back.setOnClickListener(v -> showHome());
        page.addView(back, lp(-1, 44));
        root.addView(page);
    }

    private void addSetting(LinearLayout parent, String title, String subtitle, String symbol, Runnable action) {
        LinearLayout item = row();
        item.setGravity(Gravity.CENTER_VERTICAL);
        item.setPadding(dp(13), dp(9), dp(12), dp(9));
        TextView glyph = text(symbol, 20, white, true);
        glyph.setGravity(Gravity.CENTER);
        glyph.setBackground(rounded(Color.argb(58, 105, 158, 255), 11));
        item.addView(glyph, lp(38, 38));
        LinearLayout copy = column();
        copy.setPadding(dp(12), 0, dp(5), 0);
        copy.addView(text(title, 14, white, true));
        copy.addView(text(subtitle, 10, Color.argb(210,255,255,255), false));
        item.addView(copy, new LinearLayout.LayoutParams(0, -2, 1));
        item.addView(text("›", 22, Color.argb(190,255,255,255), false));
        item.setBackground(glass(72, 15));
        LinearLayout.LayoutParams p = lp(-1, 61);
        p.bottomMargin = dp(7);
        parent.addView(item, p);
        item.setOnClickListener(v -> action.run());
    }

    private void showAppearance() {
        String[] options = {"System default", "Dark", "Light"};
        new AlertDialog.Builder(this).setTitle("Appearance")
            .setSingleChoiceItems(options, themeMode(), (d, which) -> {
                prefs.edit().putInt("theme_mode", which).apply();
                d.dismiss();
                showHome();
            }).setPositiveButton("Glass style", (d, w) -> showGlassStyle()).setNegativeButton("Cancel", null).show();
    }

    private void showGlassStyle() {
        String[] options = {"Clear", "Regular", "Tinted"};
        new AlertDialog.Builder(this).setTitle("Glass material")
            .setSingleChoiceItems(options, prefs.getInt("glass_style", 1), (d, which) -> {
                prefs.edit().putInt("glass_style", which).apply();
                d.dismiss();
                showHome();
            }).setNegativeButton("Done", null).show();
    }

    private void launch(String pkg) {
        Intent intent = getPackageManager().getLaunchIntentForPackage(pkg);
        if (intent != null) {
            try { startActivity(intent); }
            catch (Exception e) { Toast.makeText(this, "Unable to open app.", Toast.LENGTH_SHORT).show(); }
        }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == REQUEST_PICK_WIDGET) {
            if (result == RESULT_OK && data != null) {
                int id = data.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, -1);
                if (id >= 0) {
                    AppWidgetProviderInfo info = widgetManager.getAppWidgetInfo(id);
                    if (info != null && widgetManager.bindAppWidgetIdIfAllowed(id, info.provider)) {
                        saveWidget(id);
                    } else if (info != null) {
                        pendingWidgetId = id;
                        Intent bind = new Intent(AppWidgetManager.ACTION_APPWIDGET_BIND);
                        bind.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
                        bind.putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, info.provider);
                        startActivityForResult(bind, REQUEST_BIND_WIDGET);
                    } else {
                        widgetHost.deleteAppWidgetId(id);
                    }
                }
            } else {
                Toast.makeText(this, "Widget selection cancelled.", Toast.LENGTH_SHORT).show();
            }
        } else if (request == REQUEST_BIND_WIDGET) {
            if (result == RESULT_OK && pendingWidgetId >= 0) saveWidget(pendingWidgetId);
            else if (pendingWidgetId >= 0) widgetHost.deleteAppWidgetId(pendingWidgetId);
            pendingWidgetId = -1;
            showHome();
        } else if (request == REQUEST_WRITE_SETTINGS) {
            Toast.makeText(this, Settings.System.canWrite(this) ? "Brightness access enabled." : "Brightness access not enabled.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            AudioManager audio = (AudioManager) getSystemService(AUDIO_SERVICE);
            audio.adjustStreamVolume(AudioManager.STREAM_MUSIC,
                keyCode == KeyEvent.KEYCODE_VOLUME_UP ? AudioManager.ADJUST_RAISE : AudioManager.ADJUST_LOWER, 0);
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (drawerOpen || settingsOpen) { showHome(); return true; }
        }
        return super.onKeyDown(keyCode, event);
    }

    private void startWidgetListening() {
        if (widgetListening) return;
        try { widgetHost.startListening(); widgetListening = true; } catch (Exception ignored) {}
    }

    private void stopWidgetListening() {
        if (!widgetListening) return;
        try { widgetHost.stopListening(); } catch (Exception ignored) {}
        widgetListening = false;
    }

    @Override protected void onResume() {
        super.onResume();
        startWidgetListening();
        loadApps();
        if (clockText != null) { handler.removeCallbacks(clockTick); handler.post(clockTick); }
        if (widgetShelf != null && !drawerOpen && !settingsOpen) addSavedWidgets();
        if (drawerOpen && drawerGrid != null) populateDrawer(drawerSearch == null ? "" : drawerSearch.getText().toString());
    }

    @Override protected void onPause() {
        super.onPause();
        stopWidgetListening();
        handler.removeCallbacks(clockTick);
    }
}
