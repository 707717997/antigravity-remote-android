package com.antigravity.remote;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.browser.customtabs.CustomTabColorSchemeParams;
import androidx.browser.customtabs.CustomTabsIntent;
import androidx.webkit.ScriptHandler;
import androidx.webkit.WebViewCompat;
import androidx.webkit.WebViewFeature;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends Activity {

    private static final String PREFS_NAME = "antigravity_remote_prefs";
    private static final String KEY_URL = "remote_url";
    private static final String KEY_UPDATE_URL = "update_feed_url";
    private static final String KEY_AUTO_CHECK_UPDATE = "auto_check_update";
    private static final String KEY_ZH_ENABLED = "zh_enabled";
    private static final String KEY_LIGHT_PREF = "light_pref";
    private static final String DEFAULT_URL = "https://antigravity.google.com";
    private static final String DEFAULT_UPDATE_URL = "https://api.github.com/repos/707717997/antigravity-remote-android/releases/latest";
    private static final int FILE_CHOOSER_REQUEST = 1001;

    private static final String SHADOW_HOOK_JS =
            "(function(){" +
            "  if(window.__agShadowHooked) return;" +
            "  window.__agShadowHooked = true;" +
            "  window.__agClosedShadows = [];" +
            "  try {" +
            "    var orig = Element.prototype.attachShadow;" +
            "    if(orig) {" +
            "      Element.prototype.attachShadow = function(init){" +
            "        var r = orig.call(this, init);" +
            "        try { window.__agClosedShadows.push(r); } catch(e){}" +
            "        return r;" +
            "      };" +
            "    }" +
            "  } catch(e){}" +
            "})();";

    private static final String CHROME_MOBILE_UA =
            "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36";

    private SharedPreferences prefs;
    private WebView webView;
    private ProgressBar progressBar;
    private ScrollView settingsPanel;
    private EditText urlInput;
    private EditText updateUrlInput;
    private Button zhToggleBtn;
    private TextView titleView;
    private String zhPatchScript = "";
    private ScriptHandler zhScriptHandler;
    private ValueCallback<Uri[]> filePathCallback;
    private ConnectivityManager.NetworkCallback networkCallback;
    private long lastNetworkReconnectMs = 0L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        zhPatchScript = loadAssetText("zh_patch.js");

        setupLightSystemBars();
        setContentView(buildUi());
        registerNetworkMonitor();
        loadTargetUrl(getSavedUrl());

        if (isAutoCheckUpdateEnabled()) {
            String feed = getSavedUpdateUrl();
            if (!feed.isEmpty()) {
                AppUpdater.checkForUpdate(this, feed, true);
            }
        }
    }

    private void setupLightSystemBars() {
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.WHITE);
        window.setNavigationBarColor(Color.WHITE);
        View decor = window.getDecorView();
        decor.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
    }

    @SuppressLint("SetJavaScriptEnabled")
    private View buildUi() {
        int bgLight = Color.parseColor("#F8FAFC");
        int surfaceWhite = Color.WHITE;
        int borderLight = Color.parseColor("#E2E8F0");
        int accentBlue = Color.parseColor("#2563EB");
        int accentSoft = Color.parseColor("#EFF6FF");
        int textPrimary = Color.parseColor("#0F172A");
        int textSecondary = Color.parseColor("#64748B");

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bgLight);

        // Top Light Toolbar
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setBackgroundColor(surfaceWhite);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(dp(12), dp(8), dp(12), dp(8));

        titleView = new TextView(this);
        titleView.setText("反重力远程");
        titleView.setTextColor(textPrimary);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        topBar.addView(titleView, titleParams);

        zhToggleBtn = makeToolbarPill(isZhEnabled() ? "汉化:开" : "汉化:关", accentBlue, accentSoft);
        zhToggleBtn.setOnClickListener(v -> {
            boolean next = !isZhEnabled();
            prefs.edit().putBoolean(KEY_ZH_ENABLED, next).apply();
            zhToggleBtn.setText(next ? "汉化:开" : "汉化:关");
            syncDocumentStartScript();
            if (next) {
                webView.evaluateJavascript("if(window.__agBroadcastZh)window.__agBroadcastZh(true);if(window.__agApplyZh)window.__agApplyZh();", null);
                Toast.makeText(this, "已开启全框架菜单汉化", Toast.LENGTH_SHORT).show();
            } else {
                webView.evaluateJavascript("window.__agZhEnabled=false;if(window.__agBroadcastZh)window.__agBroadcastZh(false);", null);
                webView.reload();
                Toast.makeText(this, "已关闭汉化，正在刷新原版页面", Toast.LENGTH_SHORT).show();
            }
        });
        zhToggleBtn.setOnLongClickListener(v -> {
            injectPatches(true);
            return true;
        });
        topBar.addView(zhToggleBtn, makeToolbarMargin());

        Button refreshBtn = makeToolbarPill("刷新", textPrimary, bgLight);
        refreshBtn.setOnClickListener(v -> {
            settingsPanel.setVisibility(View.GONE);
            webView.reload();
        });
        topBar.addView(refreshBtn, makeToolbarMargin());

        Button settingsBtn = makeToolbarPill("设置", textPrimary, bgLight);
        settingsBtn.setOnClickListener(v -> {
            boolean showing = settingsPanel.getVisibility() == View.VISIBLE;
            settingsPanel.setVisibility(showing ? View.GONE : View.VISIBLE);
            if (!showing) {
                urlInput.setText(getSavedUrl());
                updateUrlInput.setText(getSavedUpdateUrl());
            }
        });
        topBar.addView(settingsBtn, makeToolbarMargin());

        root.addView(topBar, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        // Subtle divider
        View divider = new View(this);
        divider.setBackgroundColor(borderLight);
        root.addView(divider, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(1)));

        // Progress bar
        progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setVisibility(View.GONE);
        root.addView(progressBar, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(3)));

        // Content container (WebView + Settings overlay)
        FrameLayout contentFrame = new FrameLayout(this);

        webView = new WebView(this);
        webView.setBackgroundColor(surfaceWhite);
        configureWebView(webView);
        contentFrame.addView(webView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        settingsPanel = buildSettingsPanel(bgLight, surfaceWhite, borderLight, accentBlue, textPrimary, textSecondary);
        settingsPanel.setVisibility(View.GONE);
        contentFrame.addView(settingsPanel, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        root.addView(contentFrame, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        return root;
    }

    private Button makeToolbarPill(String text, int textColor, int bgColor) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextColor(textColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        btn.setAllCaps(false);
        btn.setMinWidth(0);
        btn.setMinimumWidth(0);
        btn.setMinHeight(0);
        btn.setMinimumHeight(0);
        btn.setPadding(dp(10), dp(6), dp(10), dp(6));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(8));
        btn.setBackground(bg);
        return btn;
    }

    private LinearLayout.LayoutParams makeToolbarMargin() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(6);
        return lp;
    }

    private ScrollView buildSettingsPanel(
            int bgLight, int surfaceWhite, int borderLight,
            int accentBlue, int textPrimary, int textSecondary) {

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(bgLight);
        scroll.setFillViewport(true);

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(20), dp(20), dp(20), dp(28));
        scroll.addView(container);

        // Card 1: Remote settings
        LinearLayout card = makeCard(surfaceWhite, borderLight);

        TextView heading = new TextView(this);
        heading.setText("远程控制台设置");
        heading.setTextColor(textPrimary);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(heading);

        TextView urlLabel = new TextView(this);
        urlLabel.setText("远程地址");
        urlLabel.setTextColor(textSecondary);
        urlLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        LinearLayout.LayoutParams lblLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lblLp.topMargin = dp(14);
        card.addView(urlLabel, lblLp);

        urlInput = makeInput(getSavedUrl(), DEFAULT_URL, bgLight, borderLight, textPrimary, textSecondary);
        LinearLayout.LayoutParams inLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        inLp.topMargin = dp(6);
        inLp.bottomMargin = dp(14);
        card.addView(urlInput, inLp);

        // Light preference switch
        LinearLayout lightRow = new LinearLayout(this);
        lightRow.setOrientation(LinearLayout.HORIZONTAL);
        lightRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView lightLabel = new TextView(this);
        lightLabel.setText("强制网页浅色偏好（Light）");
        lightLabel.setTextColor(textPrimary);
        lightLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        lightRow.addView(lightLabel, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Switch lightSwitch = new Switch(this);
        lightSwitch.setChecked(isLightPrefEnabled());
        lightSwitch.setOnCheckedChangeListener((b, checked) -> {
            prefs.edit().putBoolean(KEY_LIGHT_PREF, checked).apply();
            if (checked) injectLightPreference();
        });
        lightRow.addView(lightSwitch);
        card.addView(lightRow);

        Button saveBtn = makeSolidButton("保存并打开远程控制台", Color.WHITE, accentBlue);
        saveBtn.setOnClickListener(v -> {
            String url = saveCurrentUrl();
            saveCurrentUpdateUrl();
            settingsPanel.setVisibility(View.GONE);
            loadTargetUrl(url);
        });
        card.addView(saveBtn, makeTopMargin(16));

        Button chromeBtn = makeSolidButton("用 Chrome 浅色标签打开（登录受限时备用）", accentBlue, Color.parseColor("#EFF6FF"));
        chromeBtn.setOnClickListener(v -> openInLightChromeTab(saveCurrentUrl()));
        card.addView(chromeBtn, makeTopMargin(10));

        Button resetBtn = makeOutlineButton("恢复官方默认地址", textSecondary, borderLight);
        resetBtn.setOnClickListener(v -> {
            urlInput.setText(DEFAULT_URL);
            prefs.edit().putString(KEY_URL, DEFAULT_URL).apply();
            Toast.makeText(this, "已恢复为 " + DEFAULT_URL, Toast.LENGTH_SHORT).show();
        });
        card.addView(resetBtn, makeTopMargin(10));

        Button batteryBtn = makeOutlineButton("关闭系统省电限制（防止切后台断连）", accentBlue, borderLight);
        batteryBtn.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
            } catch (Exception e) {
                Toast.makeText(this, "请在手机系统设置中将本应用电池策略设为「无限制」", Toast.LENGTH_LONG).show();
            }
        });
        card.addView(batteryBtn, makeTopMargin(10));

        container.addView(card, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        // Card 2: Auto-Update settings
        LinearLayout updateCard = makeCard(surfaceWhite, borderLight);

        TextView updateHeading = new TextView(this);
        updateHeading.setText("应用自动升级");
        updateHeading.setTextColor(textPrimary);
        updateHeading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        updateHeading.setTypeface(Typeface.DEFAULT_BOLD);
        updateCard.addView(updateHeading);

        TextView verText = new TextView(this);
        verText.setText("当前版本：v" + AppUpdater.getCurrentVersionName(this)
                + " (build " + AppUpdater.getCurrentVersionCode(this) + ")");
        verText.setTextColor(textSecondary);
        verText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        updateCard.addView(verText, makeTopMargin(4));

        TextView feedLabel = new TextView(this);
        feedLabel.setText("更新源地址（支持 update.json 或 GitHub Releases API）");
        feedLabel.setTextColor(textSecondary);
        feedLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        updateCard.addView(feedLabel, makeTopMargin(12));

        updateUrlInput = makeInput(
                getSavedUpdateUrl(),
                "例如 http://电脑IP:8765/update.json",
                bgLight, borderLight, textPrimary, textSecondary);
        updateCard.addView(updateUrlInput, makeTopMargin(6));

        LinearLayout autoRow = new LinearLayout(this);
        autoRow.setOrientation(LinearLayout.HORIZONTAL);
        autoRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView autoLabel = new TextView(this);
        autoLabel.setText("启动时自动检查更新");
        autoLabel.setTextColor(textPrimary);
        autoLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        autoRow.addView(autoLabel, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Switch autoSwitch = new Switch(this);
        autoSwitch.setChecked(isAutoCheckUpdateEnabled());
        autoSwitch.setOnCheckedChangeListener((b, checked) ->
                prefs.edit().putBoolean(KEY_AUTO_CHECK_UPDATE, checked).apply());
        autoRow.addView(autoSwitch);
        updateCard.addView(autoRow, makeTopMargin(12));

        Button checkUpdateBtn = makeSolidButton("立即检查更新", Color.WHITE, Color.parseColor("#0F766E"));
        checkUpdateBtn.setOnClickListener(v -> {
            String feed = saveCurrentUpdateUrl();
            AppUpdater.checkForUpdate(this, feed, false);
        });
        updateCard.addView(checkUpdateBtn, makeTopMargin(14));

        container.addView(updateCard, makeTopMargin(14));

        // Close button
        Button closeBtn = makeSolidButton("返回页面", textPrimary, surfaceWhite);
        closeBtn.setOnClickListener(v -> {
            saveCurrentUpdateUrl();
            settingsPanel.setVisibility(View.GONE);
        });
        container.addView(closeBtn, makeTopMargin(14));

        TextView tips = new TextView(this);
        tips.setText("更新源配置说明：\n• 局域网/Tailscale 更新：在电脑端运行 serve_update.ps1，把显示的 http://IP:8765/update.json 填入上方即可一键升级。\n• GitHub 自动更新：也可直接填 https://api.github.com/repos/用户名/仓库名/releases/latest。");
        tips.setTextColor(textSecondary);
        tips.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tips.setLineSpacing(dp(4), 1f);
        container.addView(tips, makeTopMargin(14));

        return scroll;
    }

    private LinearLayout makeCard(int surfaceWhite, int borderLight) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(18), dp(18), dp(18));
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(surfaceWhite);
        cardBg.setCornerRadius(dp(16));
        cardBg.setStroke(dp(1), borderLight);
        card.setBackground(cardBg);
        return card;
    }

    private EditText makeInput(String text, String hint, int bgColor, int borderColor, int textColor, int hintColor) {
        EditText et = new EditText(this);
        et.setText(text);
        et.setHint(hint);
        et.setTextColor(textColor);
        et.setHintTextColor(hintColor);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        et.setSingleLine(true);
        et.setPadding(dp(12), dp(11), dp(12), dp(11));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(10));
        bg.setStroke(dp(1), borderColor);
        et.setBackground(bg);
        return et;
    }

    private Button makeSolidButton(String text, int textColor, int bgColor) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextColor(textColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setAllCaps(false);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(12));
        btn.setBackground(bg);
        btn.setPadding(dp(14), dp(11), dp(14), dp(11));
        return btn;
    }

    private Button makeOutlineButton(String text, int textColor, int borderColor) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextColor(textColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        btn.setAllCaps(false);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.TRANSPARENT);
        bg.setCornerRadius(dp(12));
        bg.setStroke(dp(1), borderColor);
        btn.setBackground(bg);
        btn.setPadding(dp(14), dp(10), dp(14), dp(10));
        return btn;
    }

    private LinearLayout.LayoutParams makeTopMargin(int dpVal) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(dpVal);
        return lp;
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void configureWebView(WebView wv) {
        WebSettings s = wv.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(true);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        s.setSupportZoom(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        s.setJavaScriptCanOpenWindowsAutomatically(true);
        s.setUserAgentString(CHROME_MOBILE_UA);

        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        cm.setAcceptThirdPartyCookies(wv, true);

        syncDocumentStartScript();

        wv.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String scheme = uri.getScheme();
                if ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme)) {
                    return false;
                }
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, uri));
                } catch (Exception ignored) {
                }
                return true;
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                progressBar.setVisibility(View.VISIBLE);
                view.evaluateJavascript(SHADOW_HOOK_JS, null);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                progressBar.setVisibility(View.GONE);
                CookieManager.getInstance().flush();
                injectPatches(false);
                view.postDelayed(() -> injectPatches(false), 1200);
                view.postDelayed(() -> injectPatches(false), 3000);
            }
        });

        wv.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progressBar.setProgress(newProgress);
                if (newProgress >= 100) {
                    progressBar.setVisibility(View.GONE);
                }
            }

            @Override
            public boolean onShowFileChooser(
                    WebView webView,
                    ValueCallback<Uri[]> filePathCallback,
                    FileChooserParams fileChooserParams) {
                if (MainActivity.this.filePathCallback != null) {
                    MainActivity.this.filePathCallback.onReceiveValue(null);
                }
                MainActivity.this.filePathCallback = filePathCallback;
                try {
                    startActivityForResult(fileChooserParams.createIntent(), FILE_CHOOSER_REQUEST);
                    return true;
                } catch (ActivityNotFoundException e) {
                    MainActivity.this.filePathCallback = null;
                    return false;
                }
            }
        });
    }

    private void loadTargetUrl(String url) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Accept-Language", "zh-CN,zh;q=0.9,en;q=0.5");
        webView.loadUrl(url, headers);
    }

    private void syncDocumentStartScript() {
        try {
            if (zhScriptHandler != null) {
                zhScriptHandler.remove();
                zhScriptHandler = null;
            }
            if (isZhEnabled()
                    && zhPatchScript != null && !zhPatchScript.isEmpty()
                    && WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
                zhScriptHandler = WebViewCompat.addDocumentStartJavaScript(
                        webView,
                        zhPatchScript,
                        Collections.singleton("*"));
            }
        } catch (Exception ignored) {
        }
    }

    private void injectPatches(boolean showToast) {
        if (isLightPrefEnabled()) {
            injectLightPreference();
        }
        if (isZhEnabled() && zhPatchScript != null && !zhPatchScript.isEmpty()) {
            String js = zhPatchScript + "\n(window.__agApplyZh ? window.__agApplyZh() : 'ready');";
            webView.evaluateJavascript(js, value -> {
                if (showToast) {
                    boolean docStart = WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT);
                    Toast.makeText(this, "全框架注入=" + docStart + " | " + value, Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) {
            webView.onResume();
            webView.resumeTimers();
            webView.evaluateJavascript("try{window.dispatchEvent(new Event('online'));}catch(e){}", null);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        CookieManager.getInstance().flush();
    }

    @Override
    protected void onStop() {
        super.onStop();
        CookieManager.getInstance().flush();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            if (networkCallback != null) {
                ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
                if (cm != null) cm.unregisterNetworkCallback(networkCallback);
            }
        } catch (Exception ignored) {
        }
    }

    private void registerNetworkMonitor() {
        try {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return;
            networkCallback = new ConnectivityManager.NetworkCallback() {
                @Override
                public void onAvailable(Network network) {
                    long now = System.currentTimeMillis();
                    if (now - lastNetworkReconnectMs < 4000) return;
                    lastNetworkReconnectMs = now;
                    runOnUiThread(() -> {
                        if (webView != null) {
                            webView.evaluateJavascript("try{window.dispatchEvent(new Event('online'));}catch(e){}", null);
                        }
                    });
                }
            };
            cm.registerDefaultNetworkCallback(networkCallback);
        } catch (Exception ignored) {
        }
    }

    private void injectLightPreference() {
        String lightJs =
                "(function(){" +
                "  try {" +
                "    document.documentElement.style.colorScheme = 'light';" +
                "    if (document.documentElement.classList.contains('dark')) {" +
                "      document.documentElement.classList.remove('dark');" +
                "      document.documentElement.classList.add('light');" +
                "    }" +
                "    if (document.documentElement.getAttribute('data-theme') === 'dark') {" +
                "      document.documentElement.setAttribute('data-theme', 'light');" +
                "    }" +
                "  } catch(e) {}" +
                "})();";
        webView.evaluateJavascript(lightJs, null);
    }

    private void openInLightChromeTab(String url) {
        try {
            CustomTabColorSchemeParams lightParams = new CustomTabColorSchemeParams.Builder()
                    .setToolbarColor(Color.WHITE)
                    .setNavigationBarColor(Color.WHITE)
                    .build();

            CustomTabsIntent customTabsIntent = new CustomTabsIntent.Builder()
                    .setDefaultColorSchemeParams(lightParams)
                    .setColorScheme(CustomTabsIntent.COLOR_SCHEME_LIGHT)
                    .setShowTitle(true)
                    .setUrlBarHidingEnabled(true)
                    .build();

            customTabsIntent.launchUrl(this, Uri.parse(url));
        } catch (ActivityNotFoundException e) {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == FILE_CHOOSER_REQUEST && filePathCallback != null) {
            Uri[] results = WebChromeClient.FileChooserParams.parseResult(resultCode, data);
            filePathCallback.onReceiveValue(results);
            filePathCallback = null;
        }
    }

    @Override
    public void onBackPressed() {
        if (settingsPanel.getVisibility() == View.VISIBLE) {
            settingsPanel.setVisibility(View.GONE);
            return;
        }
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
            return;
        }
        super.onBackPressed();
    }

    private String getSavedUrl() {
        String saved = prefs.getString(KEY_URL, DEFAULT_URL);
        return (saved == null || saved.trim().isEmpty()) ? DEFAULT_URL : saved.trim();
    }

    private String saveCurrentUrl() {
        String raw = urlInput.getText().toString().trim();
        if (raw.isEmpty()) {
            raw = DEFAULT_URL;
        } else if (!raw.startsWith("http://") && !raw.startsWith("https://")) {
            raw = "https://" + raw;
        }
        urlInput.setText(raw);
        prefs.edit().putString(KEY_URL, raw).apply();
        return raw;
    }

    private String getSavedUpdateUrl() {
        String saved = prefs.getString(KEY_UPDATE_URL, DEFAULT_UPDATE_URL);
        return (saved == null || saved.trim().isEmpty()) ? DEFAULT_UPDATE_URL : saved.trim();
    }

    private String saveCurrentUpdateUrl() {
        String raw = updateUrlInput.getText().toString().trim();
        prefs.edit().putString(KEY_UPDATE_URL, raw).apply();
        return raw;
    }

    private boolean isZhEnabled() {
        return prefs.getBoolean(KEY_ZH_ENABLED, true);
    }

    private boolean isLightPrefEnabled() {
        return prefs.getBoolean(KEY_LIGHT_PREF, true);
    }

    private boolean isAutoCheckUpdateEnabled() {
        return prefs.getBoolean(KEY_AUTO_CHECK_UPDATE, true);
    }

    private String loadAssetText(String name) {
        StringBuilder sb = new StringBuilder();
        try (InputStream is = getAssets().open(name);
             BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append('\n');
            }
        } catch (Exception ignored) {
        }
        return sb.toString();
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
    }
}
