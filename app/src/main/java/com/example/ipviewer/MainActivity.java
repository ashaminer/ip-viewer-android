package com.example.ipviewer;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private static final String URL_IPME = "https://ip.me";
    private static final String URL_IPIFY = "https://api.ipify.org";
    private static final String URL_IPINFO = "https://ipinfo.io";
    private static final String URL_ICANHAZIP = "https://icanhazip.com";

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
            if (id == R.id.nav_ipme) {
                loadPage(URL_IPME);
                return true;
            } else if (id == R.id.nav_ipify) {
                loadPage(URL_IPIFY);
                return true;
            } else if (id == R.id.nav_ipinfo) {
                loadPage(URL_IPINFO);
                return true;
            } else if (id == R.id.nav_icanhazip) {
                loadPage(URL_ICANHAZIP);
                return true;
            }
            return false;
        });

        bottomNav.setOnItemReselectedListener(item -> webView.reload());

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
        if (url.contains("api.ipify.org")) {
            selectedId = R.id.nav_ipify;
        } else if (url.contains("ipinfo.io")) {
            selectedId = R.id.nav_ipinfo;
        } else if (url.contains("icanhazip.com")) {
            selectedId = R.id.nav_icanhazip;
        }
        if (bottomNav.getSelectedItemId() != selectedId) {
            bottomNav.getMenu().findItem(selectedId).setChecked(true);
        }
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
        }
        super.onDestroy();
    }
}
