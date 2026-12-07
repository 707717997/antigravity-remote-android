package com.antigravity.remote;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.Settings;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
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

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends Activity {

    private static final String PREFS_NAME = "antigravity_remote_prefs";
    private static final String KEY_URL = "remote_url";
    private static final String KEY_BOOKMARK_1 = "bookmark_1";
    private static final String KEY_BOOKMARK_2 = "bookmark_2";
    private static final String KEY_UPDATE_URL = "update_feed_url";
    private static final String KEY_AUTO_CHECK_UPDATE = "auto_check_update";
    private static final String KEY_ZH_ENABLED = "zh_enabled";
    private static final String KEY_THEME_MODE = "theme_mode"; // light, dark, system
    private static final String KEY_KEEP_SCREEN_ON = "keep_screen_on";
    private static final String KEY_NOTIFY_ENABLED = "notify_enabled";
    private static final String KEY_TEXT_ZOOM = "text_zoom";
    private static final String KEY_QUICK_BAR_VISIBLE = "quick_bar_visible";
    private static final String KEY_QUICK_PROMPTS = "quick_prompts";
    private static final String KEY_QUICK_AUTO_SEND = "quick_auto_send";
    private static final String KEY_ACCOUNTS = "google_accounts";
    private static final String KEY_ACTIVE_ACCOUNT_IDX = "active_account_idx";
    private static final String KEY_AUTO_FOLLOW_ACCOUNT = "auto_follow_account";
    private static final String KEY_QUOTA_URL = "quota_feed_url";

    private static final String DEFAULT_URL = "https://antigravity.google.com";
    private static final String DEFAULT_ACCOUNTS = "主号|adamsalex7799@gmail.com";
    private static final String ADD_ACCOUNT_URL =
            "https://accounts.google.com/AddSession?continue=https://antigravity.google.com/";
    private static final String DEFAULT_UPDATE_URL =
            "https://raw.githubusercontent.com/707717997/antigravity-remote-android/main/update.json";
    private static final String HOT_ZH_URL =
            "https://raw.githubusercontent.com/707717997/antigravity-remote-android/main/app/src/main/assets/zh_patch.js";
    private static final String DEFAULT_PROMPTS =
            "继续,总结当前进度,检查报错,/compact,/plan,帮我提交 Git";

    private static final String NOTIFY_CHANNEL_ID = "ag_remote_alerts";
    private static final int FILE_CHOOSER_REQUEST = 1001;
    private static final int NOTIFY_PERM_REQUEST = 1002;

    private static final String CHROME_MOBILE_UA =
            "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36";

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

    private SharedPreferences prefs;
    private LinearLayout rootLayout;
    private LinearLayout topBar;
    private View topDivider;
    private HorizontalScrollView quickBarScroll;
    private LinearLayout quickBarRow;
    private Button exitFullscreenBtn;
    private WebView webView;
    private ProgressBar progressBar;
    private ScrollView settingsPanel;
    private ScrollView quotaPanel;
    private QuotaDashboardHelper quotaHelper;
    private EditText urlInput;
    private EditText bookmark1Input;
    private EditText bookmark2Input;
    private EditText updateUrlInput;
    private EditText quotaUrlInput;
    private EditText promptsInput;
    private EditText accountsInput;
    private Button zhToggleBtn;
    private TextView titleView;

    private String zhPatchScript = "";
    private ScriptHandler zhScriptHandler;
    private ValueCallback<Uri[]> filePathCallback;
    private ConnectivityManager.NetworkCallback networkCallback;
    private long lastNetworkReconnectMs = 0L;
    private long lastNotifyMs = 0L;
    private long lastAutoFollowMs = 0L;
    private int autoFollowAttempts = 0;
    private boolean isFullscreen = false;

    private static class AccountEntry {
        final String label;
        final String authUser;
        AccountEntry(String label, String authUser) {
            this.label = label;
            this.authUser = authUser;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        if (!prefs.getBoolean("migrated_clean_v172", false)) {
            String curFeed = prefs.getString(KEY_UPDATE_URL, "");
            SharedPreferences.Editor med = prefs.edit();
            if (curFeed != null && curFeed.contains("api.github.com/repos/707717997/antigravity-remote-android")) {
                med.putString(KEY_UPDATE_URL, DEFAULT_UPDATE_URL);
            }
            med.putBoolean(KEY_AUTO_FOLLOW_ACCOUNT, false)
                    .remove(KEY_ACCOUNTS)
                    .remove(KEY_ACTIVE_ACCOUNT_IDX)
                    .putBoolean("migrated_clean_v172", true)
                    .apply();
        }
        zhPatchScript = loadBestZhScript();
        createNotificationChannel();

        applySystemBarsAndKeepAwake();
        setContentView(buildUi());
        registerNetworkMonitor();
        loadTargetUrl(getSavedUrl());

        if (isAutoCheckUpdateEnabled()) {
            String feed = getSavedUpdateUrl();
            if (!feed.isEmpty()) {
                AppUpdater.checkForUpdate(this, feed, true);
            }
        }
        hotUpdateZhScript(true);
    }

    private boolean isEffectiveDark() {
        String mode = getThemeMode();
        if ("dark".equals(mode)) return true;
        if ("light".equals(mode)) return false;
        int uiMode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return uiMode == Configuration.UI_MODE_NIGHT_YES;
    }

    private void applySystemBarsAndKeepAwake() {
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        boolean dark = isEffectiveDark();
        int barColor = dark ? Color.parseColor("#0F172A") : Color.WHITE;
        window.setStatusBarColor(barColor);
        window.setNavigationBarColor(barColor);
        View decor = window.getDecorView();
        if (dark) {
            decor.setSystemUiVisibility(0);
        } else {
            decor.setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        }
        if (isKeepScreenOn()) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private View buildUi() {
        boolean dark = isEffectiveDark();
        int bgMain = dark ? Color.parseColor("#0B0E14") : Color.parseColor("#F8FAFC");
        int surface = dark ? Color.parseColor("#141923") : Color.WHITE;
        int border = dark ? Color.parseColor("#252D3D") : Color.parseColor("#E2E8F0");
        int accentBlue = Color.parseColor("#2563EB");
        int accentSoft = dark ? Color.parseColor("#1E293B") : Color.parseColor("#EFF6FF");
        int textPrimary = dark ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A");
        int textSecondary = dark ? Color.parseColor("#94A3B8") : Color.parseColor("#64748B");

        rootLayout = new LinearLayout(this);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setBackgroundColor(bgMain);

        // Redesigned Clean Top Toolbar (5 crisp buttons, zero crowding)
        topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setBackgroundColor(surface);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(dp(12), dp(8), dp(10), dp(8));

        View brandDot = new View(this);
        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setShape(GradientDrawable.OVAL);
        dotBg.setColor(accentBlue);
        brandDot.setBackground(dotBg);
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(9), dp(9));
        dotLp.rightMargin = dp(6);
        topBar.addView(brandDot, dotLp);

        titleView = new TextView(this);
        titleView.setText("反重力");
        titleView.setSingleLine(true);
        titleView.setTextColor(textPrimary);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        topBar.addView(titleView, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Button accountQuotaBtn = makeToolbarPill("账号·额度", accentBlue, accentSoft);
        accountQuotaBtn.setTypeface(Typeface.DEFAULT_BOLD);
        accountQuotaBtn.setOnClickListener(v -> {
            boolean showing = quotaPanel.getVisibility() == View.VISIBLE;
            settingsPanel.setVisibility(View.GONE);
            if (showing) {
                quotaPanel.setVisibility(View.GONE);
            } else {
                quotaPanel.setVisibility(View.VISIBLE);
                quotaHelper.loadQuota();
            }
        });
        topBar.addView(accountQuotaBtn);

        Button quickToggleBtn = makeToolbarPill("快捷", textPrimary, bgMain);
        quickToggleBtn.setOnClickListener(v -> {
            boolean show = quickBarScroll.getVisibility() != View.VISIBLE;
            quickBarScroll.setVisibility(show ? View.VISIBLE : View.GONE);
            prefs.edit().putBoolean(KEY_QUICK_BAR_VISIBLE, show).apply();
        });
        topBar.addView(quickToggleBtn, makeToolbarMargin());

        Button fsBtn = makeToolbarPill("全屏", textPrimary, bgMain);
        fsBtn.setOnClickListener(v -> setFullscreenMode(true));
        topBar.addView(fsBtn, makeToolbarMargin());

        Button refreshBtn = makeToolbarPill("刷新", textPrimary, bgMain);
        refreshBtn.setOnClickListener(v -> {
            settingsPanel.setVisibility(View.GONE);
            quotaPanel.setVisibility(View.GONE);
            webView.reload();
        });
        topBar.addView(refreshBtn, makeToolbarMargin());

        Button settingsBtn = makeToolbarPill("设置", textPrimary, bgMain);
        settingsBtn.setOnClickListener(v -> {
            quotaPanel.setVisibility(View.GONE);
            boolean showing = settingsPanel.getVisibility() == View.VISIBLE;
            settingsPanel.setVisibility(showing ? View.GONE : View.VISIBLE);
            if (!showing) {
                urlInput.setText(getSavedUrl());
                bookmark1Input.setText(prefs.getString(KEY_BOOKMARK_1, ""));
                bookmark2Input.setText(prefs.getString(KEY_BOOKMARK_2, ""));
                updateUrlInput.setText(getSavedUpdateUrl());
                quotaUrlInput.setText(getSavedQuotaUrl());
                promptsInput.setText(getQuickPromptsRaw());
                accountsInput.setText(getAccountsRaw());
            }
        });
        topBar.addView(settingsBtn, makeToolbarMargin());

        rootLayout.addView(topBar, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        topDivider = new View(this);
        topDivider.setBackgroundColor(border);
        rootLayout.addView(topDivider, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(1)));

        // Quick Prompt Bar
        quickBarScroll = new HorizontalScrollView(this);
        quickBarScroll.setHorizontalScrollBarEnabled(false);
        quickBarScroll.setBackgroundColor(surface);
        quickBarScroll.setPadding(dp(8), dp(6), dp(8), dp(6));
        quickBarRow = new LinearLayout(this);
        quickBarRow.setOrientation(LinearLayout.HORIZONTAL);
        quickBarScroll.addView(quickBarRow);
        rebuildQuickPromptChips(textPrimary, bgMain, border);
        quickBarScroll.setVisibility(prefs.getBoolean(KEY_QUICK_BAR_VISIBLE, true) ? View.VISIBLE : View.GONE);
        rootLayout.addView(quickBarScroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        // Progress bar
        progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setVisibility(View.GONE);
        rootLayout.addView(progressBar, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(3)));

        // Content container (WebView + Floating Exit Fullscreen + Settings overlay)
        FrameLayout contentFrame = new FrameLayout(this);

        webView = new WebView(this);
        webView.setBackgroundColor(surface);
        configureWebView(webView);
        contentFrame.addView(webView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        exitFullscreenBtn = makeToolbarPill("展开顶栏", Color.WHITE, Color.parseColor("#AA2563EB"));
        exitFullscreenBtn.setVisibility(View.GONE);
        exitFullscreenBtn.setOnClickListener(v -> setFullscreenMode(false));
        FrameLayout.LayoutParams fsLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        fsLp.gravity = Gravity.TOP | Gravity.END;
        fsLp.topMargin = dp(10);
        fsLp.rightMargin = dp(10);
        contentFrame.addView(exitFullscreenBtn, fsLp);

        settingsPanel = buildSettingsPanel(bgMain, surface, border, accentBlue, accentSoft, textPrimary, textSecondary);
        settingsPanel.setVisibility(View.GONE);
        contentFrame.addView(settingsPanel, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        quotaHelper = new QuotaDashboardHelper(this, new QuotaDashboardHelper.Callbacks() {
            @Override
            public void onClose() {
                quotaPanel.setVisibility(View.GONE);
            }

            @Override
            public void onSwitchToEmail(String email, String name) {
                if (email == null || email.trim().isEmpty()) return;
                registerDetectedAccount(email.trim().toLowerCase(), name == null ? "" : name.trim());
                List<AccountEntry> list = getAccountsList();
                int idx = 0;
                for (int i = 0; i < list.size(); i++) {
                    if (email.trim().equalsIgnoreCase(list.get(i).authUser)) {
                        idx = i;
                        break;
                    }
                }
                quotaPanel.setVisibility(View.GONE);
                switchToAccount(idx, false);
            }

            @Override
            public void onAddGoogleAccount() {
                quotaPanel.setVisibility(View.GONE);
                loadTargetUrl(ADD_ACCOUNT_URL);
            }

            @Override
            public void onOpenAccountSettings() {
                quotaPanel.setVisibility(View.GONE);
                accountsInput.setText(getAccountsRaw());
                settingsPanel.setVisibility(View.VISIBLE);
            }

            @Override
            public String getQuotaUrl() {
                return getSavedQuotaUrl();
            }

            @Override
            public boolean isDarkTheme() {
                return isEffectiveDark();
            }
        });
        quotaPanel = quotaHelper.buildView();
        quotaPanel.setVisibility(View.GONE);
        contentFrame.addView(quotaPanel, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        rootLayout.addView(contentFrame, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        return rootLayout;
    }

    private void rebuildQuickPromptChips(int textColor, int bgColor, int borderColor) {
        quickBarRow.removeAllViews();

        // Built-in practical action chips
        Button approveChip = makeQuickChip("✓ 一键批准", Color.parseColor("#15803D"),
                isEffectiveDark() ? Color.parseColor("#052E16") : Color.parseColor("#DCFCE7"),
                Color.parseColor("#16A34A"));
        approveChip.setOnClickListener(v -> broadcastMessage("{\"type\":\"AG_QUICK_APPROVE\"}"));
        quickBarRow.addView(approveChip, makeChipMargin());

        Button bottomChip = makeQuickChip("↓ 滚到底部", Color.parseColor("#2563EB"),
                isEffectiveDark() ? Color.parseColor("#1E293B") : Color.parseColor("#EFF6FF"),
                Color.parseColor("#3B82F6"));
        bottomChip.setOnClickListener(v -> broadcastMessage("{\"type\":\"AG_SCROLL_BOTTOM\"}"));
        quickBarRow.addView(bottomChip, makeChipMargin());

        String[] items = getQuickPromptsRaw().split("[,，\\n]");
        for (String raw : items) {
            String p = raw.trim();
            if (p.isEmpty()) continue;
            Button chip = makeQuickChip(p, textColor, bgColor, borderColor);
            chip.setOnClickListener(v -> {
                copyToClipboard(p);
                boolean autoSend = isQuickAutoSendEnabled();
                String json = "{\"type\":\"AG_INJECT_PROMPT\",\"text\":" + JSONObject.quote(p)
                        + ",\"autoSend\":" + autoSend + "}";
                broadcastMessage(json);
            });
            quickBarRow.addView(chip, makeChipMargin());
        }
    }

    private Button makeQuickChip(String text, int textColor, int bgColor, int borderColor) {
        Button chip = new Button(this);
        chip.setText(text);
        chip.setTextColor(textColor);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        chip.setAllCaps(false);
        chip.setMinWidth(0);
        chip.setMinimumWidth(0);
        chip.setMinHeight(0);
        chip.setMinimumHeight(0);
        chip.setPadding(dp(11), dp(5), dp(11), dp(5));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(14));
        bg.setStroke(dp(1), borderColor);
        chip.setBackground(bg);
        return chip;
    }

    private LinearLayout.LayoutParams makeChipMargin() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.rightMargin = dp(6);
        return lp;
    }

    private void copyToClipboard(String text) {
        try {
            ClipboardManager cb = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cb != null) {
                cb.setPrimaryClip(ClipData.newPlainText("prompt", text));
            }
        } catch (Exception ignored) {
        }
    }

    private void setFullscreenMode(boolean fs) {
        isFullscreen = fs;
        topBar.setVisibility(fs ? View.GONE : View.VISIBLE);
        topDivider.setVisibility(fs ? View.GONE : View.VISIBLE);
        quickBarScroll.setVisibility((!fs && prefs.getBoolean(KEY_QUICK_BAR_VISIBLE, true)) ? View.VISIBLE : View.GONE);
        exitFullscreenBtn.setVisibility(fs ? View.VISIBLE : View.GONE);
    }

    private Button makeToolbarPill(String text, int textColor, int bgColor) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextColor(textColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        btn.setAllCaps(false);
        btn.setMinWidth(0);
        btn.setMinimumWidth(0);
        btn.setMinHeight(0);
        btn.setMinimumHeight(0);
        btn.setPadding(dp(8), dp(5), dp(8), dp(5));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(8));
        btn.setBackground(bg);
        return btn;
    }

    private LinearLayout.LayoutParams makeToolbarMargin() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(5);
        return lp;
    }

    private ScrollView buildSettingsPanel(
            int bgMain, int surface, int border,
            int accentBlue, int accentSoft, int textPrimary, int textSecondary) {

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(bgMain);
        scroll.setFillViewport(true);

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(18), dp(18), dp(18), dp(28));
        scroll.addView(container);

        // Card 1: Remote & Bookmarks
        LinearLayout card1 = makeCard(surface, border);
        card1.addView(makeSectionTitle("远程地址与多设备书签", textPrimary));

        LinearLayout bmRow = new LinearLayout(this);
        bmRow.setOrientation(LinearLayout.HORIZONTAL);
        Button bmOfficial = makeToolbarPill("官方 Remote", accentBlue, accentSoft);
        bmOfficial.setOnClickListener(v -> {
            urlInput.setText(DEFAULT_URL);
            prefs.edit().putString(KEY_URL, DEFAULT_URL).apply();
            settingsPanel.setVisibility(View.GONE);
            loadTargetUrl(DEFAULT_URL);
        });
        bmRow.addView(bmOfficial);

        Button bm1Btn = makeToolbarPill("书签 1", textPrimary, bgMain);
        bm1Btn.setOnClickListener(v -> {
            String u = bookmark1Input.getText().toString().trim();
            if (u.isEmpty()) {
                Toast.makeText(this, "请先在下方填写书签 1 地址", Toast.LENGTH_SHORT).show();
                return;
            }
            urlInput.setText(u);
            saveAllSettings();
            settingsPanel.setVisibility(View.GONE);
            loadTargetUrl(normalizeUrl(u));
        });
        bmRow.addView(bm1Btn, makeToolbarMargin());

        Button bm2Btn = makeToolbarPill("书签 2", textPrimary, bgMain);
        bm2Btn.setOnClickListener(v -> {
            String u = bookmark2Input.getText().toString().trim();
            if (u.isEmpty()) {
                Toast.makeText(this, "请先在下方填写书签 2 地址", Toast.LENGTH_SHORT).show();
                return;
            }
            urlInput.setText(u);
            saveAllSettings();
            settingsPanel.setVisibility(View.GONE);
            loadTargetUrl(normalizeUrl(u));
        });
        bmRow.addView(bm2Btn, makeToolbarMargin());
        card1.addView(bmRow, makeTopMargin(10));

        card1.addView(makeLabel("当前远程地址", textSecondary), makeTopMargin(12));
        urlInput = makeInput(getSavedUrl(), DEFAULT_URL, bgMain, border, textPrimary, textSecondary);
        card1.addView(urlInput, makeTopMargin(4));

        card1.addView(makeLabel("书签 1（例如局域网/自建桥接地址）", textSecondary), makeTopMargin(10));
        bookmark1Input = makeInput(prefs.getString(KEY_BOOKMARK_1, ""), "http://192.168.3.83:3000", bgMain, border, textPrimary, textSecondary);
        card1.addView(bookmark1Input, makeTopMargin(4));

        card1.addView(makeLabel("书签 2（备用远程地址）", textSecondary), makeTopMargin(10));
        bookmark2Input = makeInput(prefs.getString(KEY_BOOKMARK_2, ""), "https://...", bgMain, border, textPrimary, textSecondary);
        card1.addView(bookmark2Input, makeTopMargin(4));

        Button saveOpenBtn = makeSolidButton("保存并打开当前地址", Color.WHITE, accentBlue);
        saveOpenBtn.setOnClickListener(v -> {
            saveAllSettings();
            settingsPanel.setVisibility(View.GONE);
            loadTargetUrl(getSavedUrl());
        });
        card1.addView(saveOpenBtn, makeTopMargin(14));

        Button chromeBtn = makeSolidButton("用 Chrome 标签打开（登录受限时备用）", accentBlue, accentSoft);
        chromeBtn.setOnClickListener(v -> openInChromeTab(normalizeUrl(urlInput.getText().toString())));
        card1.addView(chromeBtn, makeTopMargin(8));

        container.addView(card1, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        // Card 1.5: Manual Multi-Account List (auto-switch disabled)
        LinearLayout accCard = makeCard(surface, border);
        accCard.addView(makeSectionTitle("手动账号列表（仅手动切换）", textPrimary));
        accCard.addView(makeLabel("已彻底关闭自动抓号与自动切号。切换账号请直接点顶部「账号·额度」手动选择，或在此维护个人列表。", textSecondary), makeTopMargin(6));

        accountsInput = makeInput(getAccountsRaw(), "主号|a@gmail.com\n副号1|b@gmail.com", bgMain, border, textPrimary, textSecondary);
        accountsInput.setSingleLine(false);
        accountsInput.setMinLines(3);
        accountsInput.setMaxLines(6);
        accountsInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        accCard.addView(accountsInput, makeTopMargin(8));

        Button saveAccBtn = makeSolidButton("保存账号列表", Color.WHITE, accentBlue);
        saveAccBtn.setOnClickListener(v -> {
            saveAllSettings();
            Toast.makeText(this, "已保存 " + getAccountsList().size() + " 个账号，可点顶部「切号」一键切换", Toast.LENGTH_SHORT).show();
        });
        accCard.addView(saveAccBtn, makeTopMargin(10));

        Button addLoginBtn = makeOutlineButton("➕ 登录新的 Google 账号到本应用", accentBlue, border);
        addLoginBtn.setOnClickListener(v -> {
            saveAllSettings();
            settingsPanel.setVisibility(View.GONE);
            loadTargetUrl(ADD_ACCOUNT_URL);
            Toast.makeText(this, "登录完成后，可在设置中把该邮箱加入账号列表", Toast.LENGTH_LONG).show();
        });
        accCard.addView(addLoginBtn, makeTopMargin(8));

        container.addView(accCard, makeTopMargin(14));

        // Card 2: Display, Alerts & Quick Prompts
        LinearLayout card2 = makeCard(surface, border);
        card2.addView(makeSectionTitle("外观、提醒与阅读优化", textPrimary));

        card2.addView(makeLabel("主题模式（切换后立即生效）", textSecondary), makeTopMargin(10));
        LinearLayout themeRow = new LinearLayout(this);
        themeRow.setOrientation(LinearLayout.HORIZONTAL);
        String curTheme = getThemeMode();
        String[][] themes = {{"light", "浅色"}, {"dark", "深色"}, {"system", "跟随系统"}};
        for (String[] t : themes) {
            boolean active = t[0].equals(curTheme);
            Button tb = makeToolbarPill(t[1], active ? Color.WHITE : textPrimary, active ? accentBlue : bgMain);
            tb.setOnClickListener(v -> {
                prefs.edit().putString(KEY_THEME_MODE, t[0]).apply();
                broadcastMessage("{\"type\":\"AG_THEME_SET\",\"mode\":\"" + t[0] + "\"}");
                Toast.makeText(this, "已切换为" + t[1] + "主题", Toast.LENGTH_SHORT).show();
                recreate();
            });
            themeRow.addView(tb, makeToolbarMargin());
        }
        card2.addView(themeRow, makeTopMargin(6));

        card2.addView(makeLabel("页面与代码字号缩放", textSecondary), makeTopMargin(12));
        LinearLayout zoomRow = new LinearLayout(this);
        zoomRow.setOrientation(LinearLayout.HORIZONTAL);
        int curZoom = getTextZoom();
        int[] zooms = {85, 95, 100, 110};
        for (int z : zooms) {
            boolean active = (z == curZoom);
            Button zb = makeToolbarPill(z + "%", active ? Color.WHITE : textPrimary, active ? accentBlue : bgMain);
            zb.setOnClickListener(v -> {
                prefs.edit().putInt(KEY_TEXT_ZOOM, z).apply();
                if (webView != null) webView.getSettings().setTextZoom(z);
                Toast.makeText(this, "字号缩放已设为 " + z + "%", Toast.LENGTH_SHORT).show();
            });
            zoomRow.addView(zb, makeToolbarMargin());
        }
        card2.addView(zoomRow, makeTopMargin(6));

        card2.addView(makeSwitchRow("网页菜单实时汉化（6200+ 中文词条）", isZhEnabled(), textPrimary, checked -> {
            prefs.edit().putBoolean(KEY_ZH_ENABLED, checked).apply();
            syncDocumentStartScript();
            if (checked) {
                broadcastMessage("{\"type\":\"AG_ZH_SET\",\"enabled\":true}");
                Toast.makeText(this, "已开启全框架中文汉化", Toast.LENGTH_SHORT).show();
            } else {
                broadcastMessage("{\"type\":\"AG_ZH_SET\",\"enabled\":false}");
                webView.reload();
                Toast.makeText(this, "已关闭汉化，正在刷新原版页面", Toast.LENGTH_SHORT).show();
            }
        }), makeTopMargin(10));

        card2.addView(makeSwitchRow("快捷指令点击后直接自动发送", isQuickAutoSendEnabled(), textPrimary, checked ->
                prefs.edit().putBoolean(KEY_QUICK_AUTO_SEND, checked).apply()), makeTopMargin(8));

        card2.addView(makeSwitchRow("任务完成 / 等待审批 通知+震动提醒", isNotifyEnabled(), textPrimary, checked -> {
            prefs.edit().putBoolean(KEY_NOTIFY_ENABLED, checked).apply();
            if (checked) requestNotificationPermissionIfNeeded();
        }), makeTopMargin(12));

        card2.addView(makeSwitchRow("挂机防息屏（屏幕常亮）", isKeepScreenOn(), textPrimary, checked -> {
            prefs.edit().putBoolean(KEY_KEEP_SCREEN_ON, checked).apply();
            applySystemBarsAndKeepAwake();
            Toast.makeText(this, checked ? "已开启屏幕常亮" : "已关闭屏幕常亮", Toast.LENGTH_SHORT).show();
        }), makeTopMargin(8));

        card2.addView(makeLabel("自定义快捷指令（用逗号分隔）", textSecondary), makeTopMargin(12));
        promptsInput = makeInput(getQuickPromptsRaw(), DEFAULT_PROMPTS, bgMain, border, textPrimary, textSecondary);
        card2.addView(promptsInput, makeTopMargin(4));

        Button savePromptsBtn = makeOutlineButton("应用快捷指令", accentBlue, border);
        savePromptsBtn.setOnClickListener(v -> {
            saveAllSettings();
            rebuildQuickPromptChips(textPrimary, bgMain, border);
            Toast.makeText(this, "快捷指令栏已更新", Toast.LENGTH_SHORT).show();
        });
        card2.addView(savePromptsBtn, makeTopMargin(8));

        Button batteryBtn = makeOutlineButton("关闭系统省电限制（防止切后台断连）", textSecondary, border);
        batteryBtn.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
            } catch (Exception e) {
                Toast.makeText(this, "请在系统设置中将本应用电池策略设为「无限制」", Toast.LENGTH_LONG).show();
            }
        });
        card2.addView(batteryBtn, makeTopMargin(8));

        container.addView(card2, makeTopMargin(14));

        // Card 3: Auto-Update & Hot Dictionary
        LinearLayout card3 = makeCard(surface, border);
        card3.addView(makeSectionTitle("自动升级与词典热更新", textPrimary));

        card3.addView(makeLabel(
                "当前版本：v" + AppUpdater.getCurrentVersionName(this)
                        + " (build " + AppUpdater.getCurrentVersionCode(this) + ")",
                textSecondary), makeTopMargin(4));

        card3.addView(makeLabel("APK 更新源地址（GitHub Releases API 或 update.json）", textSecondary), makeTopMargin(10));
        updateUrlInput = makeInput(getSavedUpdateUrl(), DEFAULT_UPDATE_URL, bgMain, border, textPrimary, textSecondary);
        card3.addView(updateUrlInput, makeTopMargin(4));

        card3.addView(makeLabel("模型额度同步源地址（Gist / JSON）", textSecondary), makeTopMargin(10));
        quotaUrlInput = makeInput(getSavedQuotaUrl(), "https://gist.githubusercontent.com/.../quota_public.json", bgMain, border, textPrimary, textSecondary);
        card3.addView(quotaUrlInput, makeTopMargin(4));

        card3.addView(makeSwitchRow("启动时自动检查 APK 更新", isAutoCheckUpdateEnabled(), textPrimary, checked ->
                prefs.edit().putBoolean(KEY_AUTO_CHECK_UPDATE, checked).apply()), makeTopMargin(10));

        Button checkUpdateBtn = makeSolidButton("立即检查 APK 更新", Color.WHITE, Color.parseColor("#0F766E"));
        checkUpdateBtn.setOnClickListener(v -> {
            saveAllSettings();
            AppUpdater.checkForUpdate(this, getSavedUpdateUrl(), false);
        });
        card3.addView(checkUpdateBtn, makeTopMargin(12));

        Button hotDictBtn = makeOutlineButton("在线热更新汉化词典（免重装 APK）", accentBlue, border);
        hotDictBtn.setOnClickListener(v -> hotUpdateZhScript(false));
        card3.addView(hotDictBtn, makeTopMargin(8));

        container.addView(card3, makeTopMargin(14));

        Button closeBtn = makeSolidButton("返回远程控制台", textPrimary, surface);
        closeBtn.setOnClickListener(v -> {
            saveAllSettings();
            settingsPanel.setVisibility(View.GONE);
        });
        container.addView(closeBtn, makeTopMargin(14));

        return scroll;
    }

    private interface BoolCallback {
        void onChange(boolean checked);
    }

    private LinearLayout makeSwitchRow(String label, boolean checked, int textColor, BoolCallback cb) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextColor(textColor);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        row.addView(tv, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        Switch sw = new Switch(this);
        sw.setChecked(checked);
        sw.setOnCheckedChangeListener((b, c) -> cb.onChange(c));
        row.addView(sw);
        return row;
    }

    private TextView makeSectionTitle(String text, int color) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(color);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    private TextView makeLabel(String text, int color) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(color);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        return tv;
    }

    private LinearLayout makeCard(int surface, int border) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(surface);
        cardBg.setCornerRadius(dp(16));
        cardBg.setStroke(dp(1), border);
        card.setBackground(cardBg);
        return card;
    }

    private EditText makeInput(String text, String hint, int bgColor, int borderColor, int textColor, int hintColor) {
        EditText et = new EditText(this);
        et.setText(text);
        et.setHint(hint);
        et.setTextColor(textColor);
        et.setHintTextColor(hintColor);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        et.setSingleLine(true);
        et.setPadding(dp(11), dp(10), dp(11), dp(10));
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
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setAllCaps(false);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(12));
        btn.setBackground(bg);
        btn.setPadding(dp(14), dp(10), dp(14), dp(10));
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
        btn.setPadding(dp(14), dp(9), dp(14), dp(9));
        return btn;
    }

    private LinearLayout.LayoutParams makeTopMargin(int dpVal) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(dpVal);
        return lp;
    }

    @SuppressLint({"SetJavaScriptEnabled", "AddJavascriptInterface"})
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
        s.setTextZoom(getTextZoom());
        s.setUserAgentString(CHROME_MOBILE_UA);

        wv.addJavascriptInterface(new AndroidBridge(), "AndroidBridge");

        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        cm.setAcceptThirdPartyCookies(wv, true);

        syncDocumentStartScript();

        wv.setDownloadListener((url, userAgent, contentDisposition, mimetype, contentLength) -> {
            if (isApkLink(url, contentDisposition, mimetype)) {
                AppUpdater.startDownloadAndInstall(MainActivity.this, url);
            } else {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "无法下载该文件", Toast.LENGTH_SHORT).show();
                }
            }
        });

        wv.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String urlStr = uri.toString();
                if (isApkLink(urlStr, null, null)) {
                    AppUpdater.startDownloadAndInstall(MainActivity.this, urlStr);
                    return true;
                }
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
                broadcastMessage("{\"type\":\"AG_THEME_SET\",\"mode\":\"" + getThemeMode() + "\"}");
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

    private boolean isApkLink(String url, String contentDisposition, String mimetype) {
        if (mimetype != null && mimetype.equalsIgnoreCase("application/vnd.android.package-archive")) {
            return true;
        }
        if (contentDisposition != null && contentDisposition.toLowerCase().contains(".apk")) {
            return true;
        }
        if (url != null) {
            String clean = url.split("\\?")[0].split("#")[0].toLowerCase();
            return clean.endsWith(".apk");
        }
        return false;
    }

    public class AndroidBridge {
        @JavascriptInterface
        public void notify(String title, String body) {
            runOnUiThread(() -> showLocalAlert(title, body));
        }

        @JavascriptInterface
        public void toast(String text) {
            runOnUiThread(() -> Toast.makeText(MainActivity.this, text, Toast.LENGTH_SHORT).show());
        }

        @JavascriptInterface
        public void installApk(String url) {
            if (url == null || url.trim().isEmpty()) return;
            runOnUiThread(() -> AppUpdater.startDownloadAndInstall(MainActivity.this, url.trim()));
        }

        @JavascriptInterface
        public void onInstanceDisconnected() {
            // Disabled: never auto-switch accounts on disconnect
        }

        @JavascriptInterface
        public void onInstanceConnected() {
            runOnUiThread(() -> autoFollowAttempts = 0);
        }

        @JavascriptInterface
        public void onAccountDetected(String email, String name) {
            // Disabled: never auto-scrape emails from DOM
        }
    }

    private void registerDetectedAccount(String email, String name) {
        List<AccountEntry> list = getAccountsList();
        for (int i = 0; i < list.size(); i++) {
            if (email.equalsIgnoreCase(list.get(i).authUser)) {
                prefs.edit().putInt(KEY_ACTIVE_ACCOUNT_IDX, i).apply();
                return;
            }
        }
        String label = !name.isEmpty() ? name : ("账号 " + (list.size() + 1));
        String curRaw = getAccountsRaw();
        String nextRaw = curRaw.isEmpty() ? (label + "|" + email) : (curRaw + "\n" + label + "|" + email);
        prefs.edit()
                .putString(KEY_ACCOUNTS, nextRaw)
                .putInt(KEY_ACTIVE_ACCOUNT_IDX, list.size())
                .apply();
        if (accountsInput != null) {
            accountsInput.setText(nextRaw);
        }
        Toast.makeText(this, "已自动收录账号：" + label + " (" + email + ")", Toast.LENGTH_LONG).show();
    }

    private void handleAutoFollowOnDisconnect() {
        if (!isAutoFollowAccountEnabled()) return;
        List<AccountEntry> list = getAccountsList();
        if (list.size() < 2) return;
        long now = System.currentTimeMillis();
        if (now - lastAutoFollowMs < 12000) return;
        if (autoFollowAttempts >= list.size() - 1) return;

        lastAutoFollowMs = now;
        autoFollowAttempts++;
        int nextIdx = (getActiveAccountIdx() + 1) % list.size();
        switchToAccount(nextIdx, true);
    }

    private void showAccountSwitcherDialog() {
        List<AccountEntry> list = getAccountsList();
        int curIdx = getActiveAccountIdx();
        String[] labels = new String[list.size() + 2];
        for (int i = 0; i < list.size(); i++) {
            AccountEntry e = list.get(i);
            String mark = (i == curIdx) ? " ✓ 当前" : "";
            labels[i] = e.label + " (" + e.authUser + ")" + mark;
        }
        labels[list.size()] = "➕ 登录新的 Google 账号";
        labels[list.size() + 1] = "⚙ 编辑多账号列表";

        int dlgTheme = isEffectiveDark()
                ? android.R.style.Theme_Material_Dialog_Alert
                : android.R.style.Theme_Material_Light_Dialog_Alert;

        new AlertDialog.Builder(this, dlgTheme)
                .setTitle("切换 Antigravity 账号")
                .setItems(labels, (d, which) -> {
                    if (which < list.size()) {
                        autoFollowAttempts = 0;
                        switchToAccount(which, false);
                    } else if (which == list.size()) {
                        settingsPanel.setVisibility(View.GONE);
                        loadTargetUrl(ADD_ACCOUNT_URL);
                    } else {
                        accountsInput.setText(getAccountsRaw());
                        settingsPanel.setVisibility(View.VISIBLE);
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void switchToAccount(int idx, boolean isAuto) {
        List<AccountEntry> list = getAccountsList();
        if (list.isEmpty()) return;
        if (idx < 0 || idx >= list.size()) idx = 0;
        prefs.edit().putInt(KEY_ACTIVE_ACCOUNT_IDX, idx).apply();
        AccountEntry acc = list.get(idx);
        String url = buildUrlForAccount(getSavedUrl(), acc.authUser);
        settingsPanel.setVisibility(View.GONE);
        loadTargetUrl(url);
        String msg = isAuto
                ? "检测到电脑端断开，自动跟切账号：" + acc.label
                : "正在切换到账号：" + acc.label;
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    private String buildCurrentLaunchUrl() {
        String base = getSavedUrl();
        List<AccountEntry> list = getAccountsList();
        if (list.size() <= 1) return base;
        int idx = getActiveAccountIdx();
        if (idx < 0 || idx >= list.size()) idx = 0;
        return buildUrlForAccount(base, list.get(idx).authUser);
    }

    private String buildUrlForAccount(String baseUrl, String authUser) {
        if (authUser == null || authUser.trim().isEmpty()) return baseUrl;
        if (baseUrl == null || !baseUrl.contains("antigravity.google.com")) return baseUrl;
        try {
            Uri uri = Uri.parse(baseUrl);
            Uri.Builder b = uri.buildUpon().clearQuery();
            for (String key : uri.getQueryParameterNames()) {
                if (!"authuser".equalsIgnoreCase(key)) {
                    b.appendQueryParameter(key, uri.getQueryParameter(key));
                }
            }
            b.appendQueryParameter("authuser", authUser.trim());
            return b.build().toString();
        } catch (Exception e) {
            return DEFAULT_URL + "/?authuser=" + Uri.encode(authUser.trim());
        }
    }

    private List<AccountEntry> getAccountsList() {
        List<AccountEntry> res = new ArrayList<>();
        String raw = getAccountsRaw();
        String[] lines = raw.split("\\r?\\n");
        int idx = 1;
        for (String line : lines) {
            String t = line.trim();
            if (t.isEmpty()) continue;
            if (t.contains("|")) {
                String[] parts = t.split("\\|", 2);
                String lbl = parts[0].trim();
                String au = parts[1].trim();
                if (!au.isEmpty()) {
                    res.add(new AccountEntry(lbl.isEmpty() ? ("账号 " + idx) : lbl, au));
                    idx++;
                }
            } else {
                res.add(new AccountEntry("账号 " + idx, t));
                idx++;
            }
        }
        return res;
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(
                    NOTIFY_CHANNEL_ID, "反重力任务与审批提醒", NotificationManager.IMPORTANCE_HIGH);
            ch.enableVibration(true);
            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) nm.createNotificationChannel(ch);
        }
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, NOTIFY_PERM_REQUEST);
            }
        }
    }

    @SuppressWarnings("deprecation")
    private void showLocalAlert(String title, String body) {
        if (!isNotifyEnabled()) return;
        long now = System.currentTimeMillis();
        if (now - lastNotifyMs < 8000) return;
        lastNotifyMs = now;

        try {
            Vibrator vib = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            if (vib != null && vib.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vib.vibrate(VibrationEffect.createOneShot(180, VibrationEffect.DEFAULT_AMPLITUDE));
                } else {
                    vib.vibrate(180);
                }
            }
        } catch (Exception ignored) {
        }

        try {
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
            PendingIntent pi = PendingIntent.getActivity(this, 0, intent, flags);

            Notification.Builder builder = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                    ? new Notification.Builder(this, NOTIFY_CHANNEL_ID)
                    : new Notification.Builder(this);
            Notification notif = builder
                    .setContentTitle(title)
                    .setContentText(body)
                    .setSmallIcon(android.R.drawable.ic_dialog_info)
                    .setAutoCancel(true)
                    .setContentIntent(pi)
                    .build();
            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) nm.notify((int) (now % 10000), notif);
        } catch (Exception ignored) {
        }
    }

    private void broadcastMessage(String jsonPayload) {
        if (webView == null) return;
        String js = "(function(){var p=" + jsonPayload + ";" +
                "try{window.postMessage(p,'*');}catch(e){}" +
                "if(window.__agBroadcast)window.__agBroadcast(p);" +
                "})();";
        webView.evaluateJavascript(js, null);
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

    private void hotUpdateZhScript(boolean silent) {
        if (!silent) {
            Toast.makeText(this, "正在从 GitHub 拉取最新汉化词典...", Toast.LENGTH_SHORT).show();
        }
        new Thread(() -> {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(HOT_ZH_URL).openConnection();
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(15000);
                conn.setRequestProperty("User-Agent", "AntigravityRemote-HotDict/1.4");
                if (conn.getResponseCode() != 200) {
                    throw new Exception("HTTP " + conn.getResponseCode());
                }
                StringBuilder sb = new StringBuilder();
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        sb.append(line).append('\n');
                    }
                }
                String script = sb.toString();
                if (script.length() < 500 || !script.contains("RAW_DICT")) {
                    throw new Exception("词典内容校验失败");
                }
                File hotFile = new File(getFilesDir(), "zh_patch_hot.js");
                try (FileOutputStream fos = new FileOutputStream(hotFile)) {
                    fos.write(script.getBytes(StandardCharsets.UTF_8));
                }
                zhPatchScript = script;
                runOnUiThread(() -> {
                    syncDocumentStartScript();
                    if (!silent) {
                        Toast.makeText(this, "汉化词典热更新成功，正在刷新页面", Toast.LENGTH_SHORT).show();
                        if (webView != null) webView.reload();
                    }
                });
            } catch (Exception e) {
                if (!silent) {
                    runOnUiThread(() ->
                            Toast.makeText(this, "词典热更新失败: " + e.getMessage(), Toast.LENGTH_LONG).show());
                }
            }
        }).start();
    }

    private String loadBestZhScript() {
        try {
            File hotFile = new File(getFilesDir(), "zh_patch_hot.js");
            if (hotFile.exists() && hotFile.length() > 500) {
                StringBuilder sb = new StringBuilder();
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(new FileInputStream(hotFile), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        sb.append(line).append('\n');
                    }
                }
                if (sb.length() > 500) return sb.toString();
            }
        } catch (Exception ignored) {
        }
        return loadAssetText("zh_patch.js");
    }

    private void openInChromeTab(String url) {
        try {
            boolean dark = isEffectiveDark();
            int color = dark ? Color.parseColor("#0F172A") : Color.WHITE;
            CustomTabColorSchemeParams params = new CustomTabColorSchemeParams.Builder()
                    .setToolbarColor(color)
                    .setNavigationBarColor(color)
                    .build();
            CustomTabsIntent customTabsIntent = new CustomTabsIntent.Builder()
                    .setDefaultColorSchemeParams(params)
                    .setColorScheme(dark ? CustomTabsIntent.COLOR_SCHEME_DARK : CustomTabsIntent.COLOR_SCHEME_LIGHT)
                    .setShowTitle(true)
                    .setUrlBarHidingEnabled(true)
                    .build();
            customTabsIntent.launchUrl(this, Uri.parse(url));
        } catch (ActivityNotFoundException e) {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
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
        if (quotaPanel != null && quotaPanel.getVisibility() == View.VISIBLE) {
            quotaPanel.setVisibility(View.GONE);
            return;
        }
        if (settingsPanel.getVisibility() == View.VISIBLE) {
            saveAllSettings();
            settingsPanel.setVisibility(View.GONE);
            return;
        }
        if (isFullscreen) {
            setFullscreenMode(false);
            return;
        }
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
            return;
        }
        super.onBackPressed();
    }

    private void saveAllSettings() {
        SharedPreferences.Editor ed = prefs.edit();
        ed.putString(KEY_URL, normalizeUrl(urlInput.getText().toString()));
        ed.putString(KEY_BOOKMARK_1, bookmark1Input.getText().toString().trim());
        ed.putString(KEY_BOOKMARK_2, bookmark2Input.getText().toString().trim());
        ed.putString(KEY_UPDATE_URL, updateUrlInput.getText().toString().trim());
        if (quotaUrlInput != null) {
            ed.putString(KEY_QUOTA_URL, quotaUrlInput.getText().toString().trim());
        }
        String pr = promptsInput.getText().toString().trim();
        ed.putString(KEY_QUICK_PROMPTS, pr.isEmpty() ? DEFAULT_PROMPTS : pr);
        if (accountsInput != null) {
            String acc = accountsInput.getText().toString().trim();
            ed.putString(KEY_ACCOUNTS, acc.isEmpty() ? DEFAULT_ACCOUNTS : acc);
        }
        ed.apply();
    }

    private String normalizeUrl(String raw) {
        String s = raw == null ? "" : raw.trim();
        if (s.isEmpty()) return DEFAULT_URL;
        if (!s.startsWith("http://") && !s.startsWith("https://")) return "https://" + s;
        return s;
    }

    private String getSavedUrl() {
        String saved = prefs.getString(KEY_URL, DEFAULT_URL);
        return (saved == null || saved.trim().isEmpty()) ? DEFAULT_URL : saved.trim();
    }

    private String getSavedUpdateUrl() {
        String saved = prefs.getString(KEY_UPDATE_URL, DEFAULT_UPDATE_URL);
        return (saved == null || saved.trim().isEmpty()) ? DEFAULT_UPDATE_URL : saved.trim();
    }

    private String getSavedQuotaUrl() {
        String saved = prefs.getString(KEY_QUOTA_URL, BuildConfig.DEFAULT_QUOTA_URL);
        return (saved == null || saved.trim().isEmpty()) ? BuildConfig.DEFAULT_QUOTA_URL : saved.trim();
    }

    private String getQuickPromptsRaw() {
        String saved = prefs.getString(KEY_QUICK_PROMPTS, DEFAULT_PROMPTS);
        return (saved == null || saved.trim().isEmpty()) ? DEFAULT_PROMPTS : saved.trim();
    }

    private String getAccountsRaw() {
        String saved = prefs.getString(KEY_ACCOUNTS, DEFAULT_ACCOUNTS);
        return (saved == null || saved.trim().isEmpty()) ? DEFAULT_ACCOUNTS : saved.trim();
    }

    private int getActiveAccountIdx() {
        return prefs.getInt(KEY_ACTIVE_ACCOUNT_IDX, 0);
    }

    private boolean isAutoFollowAccountEnabled() {
        return prefs.getBoolean(KEY_AUTO_FOLLOW_ACCOUNT, false);
    }

    private String getThemeMode() {
        return prefs.getString(KEY_THEME_MODE, "light");
    }

    private int getTextZoom() {
        return prefs.getInt(KEY_TEXT_ZOOM, 100);
    }

    private boolean isZhEnabled() {
        return prefs.getBoolean(KEY_ZH_ENABLED, true);
    }

    private boolean isQuickAutoSendEnabled() {
        return prefs.getBoolean(KEY_QUICK_AUTO_SEND, false);
    }

    private boolean isKeepScreenOn() {
        return prefs.getBoolean(KEY_KEEP_SCREEN_ON, false);
    }

    private boolean isNotifyEnabled() {
        return prefs.getBoolean(KEY_NOTIFY_ENABLED, true);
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
