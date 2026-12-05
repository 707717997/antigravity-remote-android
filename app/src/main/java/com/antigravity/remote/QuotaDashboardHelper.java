package com.antigravity.remote;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class QuotaDashboardHelper {

    public interface Callbacks {
        void onClose();
        void onSwitchToEmail(String email, String name);
        void onAddGoogleAccount();
        void onOpenAccountSettings();
        String getQuotaUrl();
        boolean isDarkTheme();
    }

    private final Activity activity;
    private final Callbacks callbacks;
    private ScrollView rootScroll;
    private LinearLayout cardsContainer;
    private TextView statusSubtitle;

    public QuotaDashboardHelper(Activity activity, Callbacks callbacks) {
        this.activity = activity;
        this.callbacks = callbacks;
    }

    public ScrollView buildView() {
        boolean dark = callbacks.isDarkTheme();
        int bgMain = dark ? Color.parseColor("#0B0E14") : Color.parseColor("#F8FAFC");
        int surface = dark ? Color.parseColor("#141923") : Color.WHITE;
        int border = dark ? Color.parseColor("#252D3D") : Color.parseColor("#E2E8F0");
        int accentBlue = Color.parseColor("#2563EB");
        int accentSoft = dark ? Color.parseColor("#1E293B") : Color.parseColor("#EFF6FF");
        int textPrimary = dark ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A");
        int textSecondary = dark ? Color.parseColor("#94A3B8") : Color.parseColor("#64748B");

        rootScroll = new ScrollView(activity);
        rootScroll.setBackgroundColor(bgMain);
        rootScroll.setFillViewport(true);

        LinearLayout wrapper = new LinearLayout(activity);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.setPadding(dp(16), dp(16), dp(16), dp(28));
        rootScroll.addView(wrapper);

        // Header Row
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(activity);
        title.setText("账号与额度");
        title.setTextColor(textPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(title, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Button refreshBtn = makePill("刷新", accentBlue, accentSoft);
        refreshBtn.setOnClickListener(v -> loadQuota());
        header.addView(refreshBtn);

        Button closeBtn = makePill("返回", textPrimary, surface);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        clp.leftMargin = dp(8);
        closeBtn.setOnClickListener(v -> callbacks.onClose());
        header.addView(closeBtn, clp);

        wrapper.addView(header);

        statusSubtitle = new TextView(activity);
        statusSubtitle.setText("点击「刷新」获取各账号最新模型余量与电脑当前活跃账号");
        statusSubtitle.setTextColor(textSecondary);
        statusSubtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = dp(6);
        subLp.bottomMargin = dp(14);
        wrapper.addView(statusSubtitle, subLp);

        cardsContainer = new LinearLayout(activity);
        cardsContainer.setOrientation(LinearLayout.VERTICAL);
        wrapper.addView(cardsContainer, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        // Account Management Footer Actions
        LinearLayout footerRow = new LinearLayout(activity);
        footerRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        flp.topMargin = dp(8);

        Button addAccBtn = makePill("➕ 登录新 Google 账号", accentBlue, accentSoft);
        addAccBtn.setPadding(dp(14), dp(10), dp(14), dp(10));
        addAccBtn.setOnClickListener(v -> callbacks.onAddGoogleAccount());
        footerRow.addView(addAccBtn, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Button editAccBtn = makePill("⚙ 管理账号列表", textPrimary, surface);
        editAccBtn.setPadding(dp(14), dp(10), dp(14), dp(10));
        editAccBtn.setOnClickListener(v -> callbacks.onOpenAccountSettings());
        LinearLayout.LayoutParams ealp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        ealp.leftMargin = dp(10);
        footerRow.addView(editAccBtn, ealp);

        wrapper.addView(footerRow, flp);

        return rootScroll;
    }

    public void loadQuota() {
        String url = callbacks.getQuotaUrl();
        if (url == null || url.trim().isEmpty()) {
            statusSubtitle.setText("未配置额度同步源地址，请先在「设置 → 额度同步源地址」中填写。");
            return;
        }
        statusSubtitle.setText("正在同步最新模型额度...");
        String fetchUrl = url.trim() + (url.contains("?") ? "&" : "?") + "_t=" + System.currentTimeMillis();

        new Thread(() -> {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(fetchUrl).openConnection();
                conn.setConnectTimeout(12000);
                conn.setReadTimeout(15000);
                conn.setRequestProperty("User-Agent", "AntigravityRemote-Quota/1.6");
                conn.setRequestProperty("Cache-Control", "no-cache");
                int code = conn.getResponseCode();
                if (code < 200 || code >= 300) {
                    throw new Exception("HTTP " + code);
                }
                StringBuilder sb = new StringBuilder();
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line);
                }
                JSONObject data = new JSONObject(sb.toString());
                activity.runOnUiThread(() -> renderQuota(data));
            } catch (Exception e) {
                activity.runOnUiThread(() ->
                        statusSubtitle.setText("加载失败：" + e.getMessage() + "（请检查网络/VPN后重试）"));
            }
        }).start();
    }

    private void renderQuota(JSONObject data) {
        cardsContainer.removeAllViews();
        boolean dark = callbacks.isDarkTheme();
        int surface = dark ? Color.parseColor("#141923") : Color.WHITE;
        int subBg = dark ? Color.parseColor("#0F172A") : Color.parseColor("#F8FAFC");
        int border = dark ? Color.parseColor("#252D3D") : Color.parseColor("#E2E8F0");
        int activeBorder = Color.parseColor("#2563EB");
        int accentBlue = Color.parseColor("#2563EB");
        int accentSoft = dark ? Color.parseColor("#1E293B") : Color.parseColor("#EFF6FF");
        int greenBg = dark ? Color.parseColor("#052E16") : Color.parseColor("#DCFCE7");
        int greenText = dark ? Color.parseColor("#4ADE80") : Color.parseColor("#15803D");
        int textPrimary = dark ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A");
        int textSecondary = dark ? Color.parseColor("#94A3B8") : Color.parseColor("#64748B");

        String updatedAt = data.optString("updatedAt", "--");
        String activeEmail = data.optString("activeAccountEmail", "");
        statusSubtitle.setText("电脑同步时间：" + updatedAt + "（每 5 分钟自动更新）");

        JSONArray accounts = data.optJSONArray("accounts");
        if (accounts == null || accounts.length() == 0) {
            TextView empty = new TextView(activity);
            empty.setText("暂无账号额度数据。");
            empty.setTextColor(textSecondary);
            cardsContainer.addView(empty);
            return;
        }

        for (int i = 0; i < accounts.length(); i++) {
            JSONObject acc = accounts.optJSONObject(i);
            if (acc == null) continue;
            String email = acc.optString("email", "");
            String name = acc.optString("name", email);
            String tier = acc.optString("tierName", "");
            boolean isActive = acc.optBoolean("isActive", false)
                    || (!activeEmail.isEmpty() && activeEmail.equalsIgnoreCase(email));

            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(16), dp(14), dp(16), dp(14));
            GradientDrawable cardBg = new GradientDrawable();
            cardBg.setColor(surface);
            cardBg.setCornerRadius(dp(16));
            cardBg.setStroke(isActive ? dp(2) : dp(1), isActive ? activeBorder : border);
            card.setBackground(cardBg);

            // Top row: Name + Active tag + Switch button
            LinearLayout topRow = new LinearLayout(activity);
            topRow.setOrientation(LinearLayout.HORIZONTAL);
            topRow.setGravity(Gravity.CENTER_VERTICAL);

            TextView nameTv = new TextView(activity);
            nameTv.setText(name);
            nameTv.setTextColor(textPrimary);
            nameTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            nameTv.setTypeface(Typeface.DEFAULT_BOLD);
            topRow.addView(nameTv, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            if (isActive) {
                TextView badge = new TextView(activity);
                badge.setText("电脑当前");
                badge.setTextColor(greenText);
                badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                badge.setTypeface(Typeface.DEFAULT_BOLD);
                badge.setPadding(dp(8), dp(3), dp(8), dp(3));
                GradientDrawable bbg = new GradientDrawable();
                bbg.setColor(greenBg);
                bbg.setCornerRadius(dp(10));
                badge.setBackground(bbg);
                LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                blp.rightMargin = dp(6);
                topRow.addView(badge, blp);
            }

            Button switchBtn = makePill(isActive ? "对齐此号" : "切到此号", accentBlue, accentSoft);
            switchBtn.setOnClickListener(v -> callbacks.onSwitchToEmail(email, name));
            topRow.addView(switchBtn);
            card.addView(topRow);

            // Email & Tier line
            TextView subTv = new TextView(activity);
            subTv.setText(email + (tier.isEmpty() ? "" : "  ·  " + tier));
            subTv.setTextColor(textSecondary);
            subTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            elp.topMargin = dp(3);
            elp.bottomMargin = dp(10);
            card.addView(subTv, elp);

            // Pools
            JSONArray pools = acc.optJSONArray("pools");
            if (pools != null && pools.length() > 0) {
                for (int p = 0; p < pools.length(); p++) {
                    JSONObject pool = pools.optJSONObject(p);
                    if (pool == null) continue;
                    String pTitle = pool.optString("title", "模型池");
                    JSONArray buckets = pool.optJSONArray("buckets");
                    if (buckets == null || buckets.length() == 0) continue;

                    LinearLayout poolBox = new LinearLayout(activity);
                    poolBox.setOrientation(LinearLayout.VERTICAL);
                    poolBox.setPadding(dp(12), dp(10), dp(12), dp(10));
                    GradientDrawable pbg = new GradientDrawable();
                    pbg.setColor(subBg);
                    pbg.setCornerRadius(dp(12));
                    poolBox.setBackground(pbg);

                    TextView pt = new TextView(activity);
                    pt.setText(pTitle);
                    pt.setTextColor(textPrimary);
                    pt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                    pt.setTypeface(Typeface.DEFAULT_BOLD);
                    poolBox.addView(pt);

                    for (int b = 0; b < buckets.length(); b++) {
                        JSONObject bk = buckets.optJSONObject(b);
                        if (bk == null) continue;
                        addBucketRow(poolBox, bk, dark, textPrimary, textSecondary);
                    }

                    LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                    plp.topMargin = dp(8);
                    card.addView(poolBox, plp);
                }
            } else {
                TextView noPool = new TextView(activity);
                noPool.setText("暂未采集到该账号的模型池额度");
                noPool.setTextColor(textSecondary);
                noPool.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                card.addView(noPool);
            }

            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            cardLp.bottomMargin = dp(12);
            cardsContainer.addView(card, cardLp);
        }
    }

    private void addBucketRow(LinearLayout parent, JSONObject bk, boolean dark, int textPrimary, int textSecondary) {
        String wLabel = bk.optString("windowLabel", "限额");
        String pctText = bk.optString("percentText", "--");
        double frac = bk.isNull("remainingFraction") ? -1.0 : bk.optDouble("remainingFraction", -1.0);
        String countdown = bk.optString("countdownText", "");
        String resetTime = bk.optString("resetTimeText", "");
        boolean exhausted = bk.optBoolean("isExhausted", false);

        int barColor;
        if (exhausted || (frac >= 0 && frac < 0.2)) {
            barColor = Color.parseColor("#DC2626");
        } else if (frac >= 0 && frac < 0.5) {
            barColor = Color.parseColor("#D97706");
        } else {
            barColor = Color.parseColor("#16A34A");
        }

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp(8);

        TextView lbl = new TextView(activity);
        lbl.setText(wLabel);
        lbl.setTextColor(textSecondary);
        lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        row.addView(lbl, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView pct = new TextView(activity);
        pct.setText(exhausted ? "已耗尽 (0%)" : pctText);
        pct.setTextColor(barColor);
        pct.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        pct.setTypeface(Typeface.DEFAULT_BOLD);
        row.addView(pct);
        parent.addView(row, rlp);

        // Progress bar
        float fillWeight = frac >= 0 ? (float) Math.max(0.0, Math.min(1.0, frac)) : 0f;
        LinearLayout track = new LinearLayout(activity);
        track.setOrientation(LinearLayout.HORIZONTAL);
        GradientDrawable trackBg = new GradientDrawable();
        trackBg.setColor(dark ? Color.parseColor("#1E293B") : Color.parseColor("#E2E8F0"));
        trackBg.setCornerRadius(dp(4));
        track.setBackground(trackBg);

        if (fillWeight > 0f) {
            View fill = new View(activity);
            GradientDrawable fillBg = new GradientDrawable();
            fillBg.setColor(barColor);
            fillBg.setCornerRadius(dp(4));
            fill.setBackground(fillBg);
            track.addView(fill, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, fillWeight));
        }
        if (fillWeight < 1f) {
            View rest = new View(activity);
            track.addView(rest, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f - fillWeight));
        }
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(7));
        tlp.topMargin = dp(4);
        parent.addView(track, tlp);

        if (!countdown.isEmpty() || !resetTime.isEmpty()) {
            TextView resetTv = new TextView(activity);
            String info = "重置：" + countdown + (resetTime.isEmpty() ? "" : "（" + resetTime + "）");
            resetTv.setText(info);
            resetTv.setTextColor(textSecondary);
            resetTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            LinearLayout.LayoutParams rslp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rslp.topMargin = dp(3);
            parent.addView(resetTv, rslp);
        }
    }

    private Button makePill(String text, int textColor, int bgColor) {
        Button btn = new Button(activity);
        btn.setText(text);
        btn.setTextColor(textColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setAllCaps(false);
        btn.setMinWidth(0);
        btn.setMinimumWidth(0);
        btn.setMinHeight(0);
        btn.setMinimumHeight(0);
        btn.setPadding(dp(10), dp(5), dp(10), dp(5));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(8));
        btn.setBackground(bg);
        return btn;
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, activity.getResources().getDisplayMetrics()));
    }
}
