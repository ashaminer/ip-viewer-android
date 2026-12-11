package com.example.ipviewer;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.SubMenu;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private static final String URL_WHATISMYIPADDRESS = "https://whatismyipaddress.com/";
    private static final String URL_WHATISMYIP = "https://www.whatismyip.com/";
    private static final String URL_IPME = "https://ip.me";

    private static final String PREFS_NAME = "ip_viewer_prefs";
    private static final String KEY_CUSTOM_APPS = "custom_apps";
    private static final int MENU_GROUP_APPS = 2000;
    private static final int MENU_ID_ADD_APP = 1001;

    private WebView webView;
    private ProgressBar progressBar;
    private TextView errorText;
    private SwipeRefreshLayout swipeRefresh;
    private BottomNavigationView bottomNav;
    private String currentUrl = URL_IPME;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        webView = findViewById(R.id.webView);
        progressBar = findViewById(R.id.progressBar);
        errorText = findViewById(R.id.errorText);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        bottomNav = findViewById(R.id.bottomNav);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setSupportZoom(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);

        swipeRefresh.setColorSchemeResources(R.color.purple_500, R.color.teal_200);
        swipeRefresh.setOnRefreshListener(() -> {
            errorText.setVisibility(View.GONE);
            webView.reload();
        });
        webView.getViewTreeObserver().addOnScrollChangedListener(() ->
                swipeRefresh.setEnabled(webView.getScrollY() == 0));

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                errorText.setVisibility(View.GONE);
                progressBar.setVisibility(View.VISIBLE);
                swipeRefresh.setRefreshing(true);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                progressBar.setVisibility(View.GONE);
                swipeRefresh.setRefreshing(false);
                currentUrl = url;
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                super.onReceivedError(view, request, error);
                if (request.isForMainFrame()) {
                    progressBar.setVisibility(View.GONE);
                    swipeRefresh.setRefreshing(false);
                    errorText.setVisibility(View.VISIBLE);
                    errorText.setText(getString(R.string.load_error));
                }
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progressBar.setProgress(newProgress);
                if (newProgress >= 100) {
                    progressBar.setVisibility(View.GONE);
                    swipeRefresh.setRefreshing(false);
                } else {
                    progressBar.setVisibility(View.VISIBLE);
                }
            }
        });

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_whatismyipaddress) {
                loadPage(URL_WHATISMYIPADDRESS);
                return true;
            } else if (id == R.id.nav_whatismyip) {
                loadPage(URL_WHATISMYIP);
                return true;
            } else if (id == R.id.nav_ipme) {
                loadPage(URL_IPME);
                return true;
            } else if (id == R.id.nav_apps) {
                View anchor = bottomNav.findViewById(R.id.nav_apps);
                showAppsMenu(anchor != null ? anchor : bottomNav);
                syncBottomNavSelection(currentUrl);
                return false;
            }
            return false;
        });

        bottomNav.setOnItemReselectedListener(item -> {
            if (item.getItemId() == R.id.nav_apps) {
                View anchor = bottomNav.findViewById(R.id.nav_apps);
                showAppsMenu(anchor != null ? anchor : bottomNav);
            } else {
                webView.reload();
            }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_ipme);
        } else {
            currentUrl = savedInstanceState.getString("current_url", URL_IPME);
            webView.restoreState(savedInstanceState);
            syncBottomNavSelection(currentUrl);
        }
    }

    private void loadPage(String url) {
        currentUrl = url;
        errorText.setVisibility(View.GONE);
        webView.loadUrl(url);
    }

    private void syncBottomNavSelection(String url) {
        if (url == null) return;
        int selectedId = R.id.nav_ipme;
        if (url.contains("whatismyipaddress.com")) {
            selectedId = R.id.nav_whatismyipaddress;
        } else if (url.contains("whatismyip.com")) {
            selectedId = R.id.nav_whatismyip;
        } else if (url.contains("ip.me")) {
            selectedId = R.id.nav_ipme;
        }
        if (bottomNav.getSelectedItemId() != selectedId) {
            bottomNav.getMenu().findItem(selectedId).setChecked(true);
        }
    }

    private void showAppsMenu(View anchor) {
        PopupMenu popupMenu = new PopupMenu(this, anchor);
        Menu menu = popupMenu.getMenu();

        menu.add(Menu.NONE, MENU_ID_ADD_APP, 0, getString(R.string.menu_add_app));

        List<SavedApp> savedApps = loadSavedApps();
        if (savedApps.isEmpty()) {
            MenuItem emptyItem = menu.add(Menu.NONE, Menu.NONE, 1, getString(R.string.menu_no_apps));
            emptyItem.setEnabled(false);
        } else {
            for (int i = 0; i < savedApps.size(); i++) {
                SavedApp app = savedApps.get(i);
                menu.add(MENU_GROUP_APPS, i, i + 1, app.label);
            }
        }

        popupMenu.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == MENU_ID_ADD_APP) {
                showInstalledAppsPicker();
                return true;
            }
            if (item.getGroupId() == MENU_GROUP_APPS) {
                List<SavedApp> apps = loadSavedApps();
                if (item.getItemId() >= 0 && item.getItemId() < apps.size()) {
                    launchSavedApp(apps.get(item.getItemId()));
                }
                return true;
            }
            return false;
        });

        popupMenu.show();
    }

    private void showInstalledAppsPicker() {
        PackageManager pm = getPackageManager();
        Intent launcherIntent = new Intent(Intent.ACTION_MAIN, null);
        launcherIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> resolveInfos = pm.queryIntentActivities(launcherIntent, 0);

        List<AppEntry> apps = new ArrayList<>();
        Set<String> seenPackages = new HashSet<>();
        for (ResolveInfo info : resolveInfos) {
            if (info.activityInfo == null || info.activityInfo.packageName == null) continue;
            String packageName = info.activityInfo.packageName;
            if (!seenPackages.add(packageName)) continue;
            CharSequence labelSeq = info.loadLabel(pm);
            String label = labelSeq != null ? labelSeq.toString() : packageName;
            apps.add(new AppEntry(label, packageName));
        }

        if (apps.isEmpty()) {
            Toast.makeText(this, R.string.no_launchable_apps, Toast.LENGTH_SHORT).show();
            return;
        }

        Collections.sort(apps, (a, b) -> a.label.compareToIgnoreCase(b.label));
        CharSequence[] labels = new CharSequence[apps.size()];
        for (int i = 0; i < apps.size(); i++) {
            labels[i] = apps.get(i).label;
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_pick_app)
                .setItems(labels, (dialog, which) -> addSavedApp(apps.get(which)))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void addSavedApp(AppEntry appEntry) {
        List<SavedApp> savedApps = loadSavedApps();
        for (SavedApp saved : savedApps) {
            if (saved.packageName.equals(appEntry.packageName)) {
                Toast.makeText(this, R.string.app_already_added, Toast.LENGTH_SHORT).show();
                return;
            }
        }
        savedApps.add(new SavedApp(appEntry.label, appEntry.packageName));
        persistSavedApps(savedApps);
        Toast.makeText(this, R.string.app_added, Toast.LENGTH_SHORT).show();
    }

    private void launchSavedApp(SavedApp app) {
        Intent launchIntent = getPackageManager().getLaunchIntentForPackage(app.packageName);
        if (launchIntent != null) {
            startActivity(launchIntent);
        } else {
            Toast.makeText(this, R.string.cannot_open_app, Toast.LENGTH_SHORT).show();
        }
    }

    private List<SavedApp> loadSavedApps() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String raw = prefs.getString(KEY_CUSTOM_APPS, "[]");
        List<SavedApp> result = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.optJSONObject(i);
                if (obj == null) continue;
                String label = obj.optString("label", "").trim();
                String pkg = obj.optString("packageName", "").trim();
                if (!label.isEmpty() && !pkg.isEmpty()) {
                    result.add(new SavedApp(label, pkg));
                }
            }
        } catch (JSONException ignored) {
            // Ignore malformed stored data and fall back to empty list.
        }
        return result;
    }

    private void persistSavedApps(List<SavedApp> apps) {
        JSONArray array = new JSONArray();
        for (SavedApp app : apps) {
            JSONObject obj = new JSONObject();
            try {
                obj.put("label", app.label);
                obj.put("packageName", app.packageName);
                array.put(obj);
            } catch (JSONException ignored) {
                // Skip invalid entry.
            }
        }
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit().putString(KEY_CUSTOM_APPS, array.toString()).apply();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("current_url", currentUrl);
        webView.saveState(outState);
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("current_url", currentUrl);
        webView.saveState(outState);
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
        }
        super.onDestroy();
    }

    private static class AppEntry {
        final String label;
        final String packageName;

        AppEntry(String label, String packageName) {
            this.label = label;
            this.packageName = packageName;
        }
    }

    private static class SavedApp {
        final String label;
        final String packageName;

        SavedApp(String label, String packageName) {
            this.label = label;
            this.packageName = packageName;
        }
    }
}

