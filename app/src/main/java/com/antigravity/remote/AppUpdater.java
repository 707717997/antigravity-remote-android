package com.antigravity.remote;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.Settings;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class AppUpdater {

    public static class UpdateInfo {
        public int versionCode;
        public String versionName;
        public String apkUrl;
        public String changelog;
    }

    public static String getCurrentVersionName(Activity activity) {
        try {
            PackageInfo pi = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0);
            return pi.versionName != null ? pi.versionName : "1.0.0";
        } catch (Exception e) {
            return "1.0.0";
        }
    }

    public static int getCurrentVersionCode(Activity activity) {
        try {
            PackageInfo pi = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                return (int) pi.getLongVersionCode();
            }
            return pi.versionCode;
        } catch (Exception e) {
            return 1;
        }
    }

    public static void checkForUpdate(Activity activity, String feedUrl, boolean silent) {
        if (feedUrl == null || feedUrl.trim().isEmpty()) {
            if (!silent) {
                Toast.makeText(activity, "请先在下方填写更新源地址（update.json 或 GitHub Releases API）", Toast.LENGTH_LONG).show();
            }
            return;
        }

        String trimmedUrl = feedUrl.trim();
        if (!silent) {
            Toast.makeText(activity, "正在检查更新...", Toast.LENGTH_SHORT).show();
        }

        new Thread(() -> {
            try {
                String jsonStr;
                try {
                    jsonStr = fetchString(trimmedUrl);
                } catch (Exception firstErr) {
                    if (trimmedUrl.contains("api.github.com/repos/707717997/antigravity-remote-android")) {
                        jsonStr = fetchString("https://raw.githubusercontent.com/707717997/antigravity-remote-android/main/update.json");
                    } else {
                        throw firstErr;
                    }
                }
                UpdateInfo info = parseUpdateJson(jsonStr);
                if (info == null || info.apkUrl == null || info.apkUrl.isEmpty()) {
                    if (!silent) {
                        activity.runOnUiThread(() ->
                                Toast.makeText(activity, "更新源未包含有效的 APK 下载地址", Toast.LENGTH_LONG).show());
                    }
                    return;
                }

                int curCode = getCurrentVersionCode(activity);
                String curName = getCurrentVersionName(activity);
                boolean hasNew = (info.versionCode > 0 && info.versionCode > curCode)
                        || (info.versionName != null && compareSemVer(info.versionName, curName) > 0);

                activity.runOnUiThread(() -> {
                    if (hasNew) {
                        showUpdateDialog(activity, info, curName);
                    } else if (!silent) {
                        Toast.makeText(activity, "当前已是最新版本 (v" + curName + ")", Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (Exception e) {
                if (!silent) {
                    activity.runOnUiThread(() ->
                            Toast.makeText(activity, "检查更新失败: " + e.getMessage(), Toast.LENGTH_LONG).show());
                }
            }
        }).start();
    }

    private static UpdateInfo parseUpdateJson(String jsonStr) throws Exception {
        JSONObject obj = new JSONObject(jsonStr);
        UpdateInfo info = new UpdateInfo();

        // Format 1: GitHub Releases API (/releases/latest)
        if (obj.has("tag_name") && obj.has("assets")) {
            String tag = obj.optString("tag_name", "").trim();
            if (tag.startsWith("v") || tag.startsWith("V")) {
                tag = tag.substring(1);
            }
            info.versionName = tag;
            info.versionCode = 0;
            info.changelog = obj.optString("body", "包含体验优化与功能更新。");
            JSONArray assets = obj.optJSONArray("assets");
            if (assets != null) {
                for (int i = 0; i < assets.length(); i++) {
                    JSONObject asset = assets.optJSONObject(i);
                    if (asset == null) continue;
                    String name = asset.optString("name", "");
                    if (name.toLowerCase().endsWith(".apk")) {
                        info.apkUrl = asset.optString("browser_download_url", "");
                        break;
                    }
                }
            }
            return info;
        }

        // Format 2: Custom update.json
        info.versionCode = obj.optInt("versionCode", 0);
        String verName = obj.optString("versionName", "").trim();
        if (verName.startsWith("v") || verName.startsWith("V")) {
            verName = verName.substring(1);
        }
        info.versionName = verName;
        info.apkUrl = obj.optString("apkUrl", "").trim();
        info.changelog = obj.optString("changelog", "包含体验优化与功能更新。");
        return info;
    }

    private static void showUpdateDialog(Activity activity, UpdateInfo info, String curName) {
        String verDisplay = (info.versionName != null && !info.versionName.isEmpty())
                ? "v" + info.versionName : "build " + info.versionCode;
        String msg = "当前版本：v" + curName + "\n"
                + "最新版本：" + verDisplay + "\n\n"
                + (info.changelog != null ? info.changelog : "");

        new AlertDialog.Builder(activity, android.R.style.Theme_Material_Light_Dialog_Alert)
                .setTitle("发现新版本")
                .setMessage(msg)
                .setCancelable(true)
                .setPositiveButton("立即更新", (d, w) -> startDownloadAndInstall(activity, info.apkUrl))
                .setNegativeButton("稍后再说", null)
                .show();
    }

    @SuppressWarnings("deprecation")
    public static void startDownloadAndInstall(Activity activity, String apkUrl) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                && !activity.getPackageManager().canRequestPackageInstalls()) {
            new AlertDialog.Builder(activity, android.R.style.Theme_Material_Light_Dialog_Alert)
                    .setTitle("需要允许安装更新")
                    .setMessage("请先开启「允许安装未知应用」权限，开启后返回再点击更新即可自动安装。")
                    .setPositiveButton("去开启", (d, w) -> {
                        Intent intent = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                Uri.parse("package:" + activity.getPackageName()));
                        activity.startActivity(intent);
                    })
                    .setNegativeButton("取消", null)
                    .show();
            return;
        }

        ProgressDialog dialog = new ProgressDialog(activity, android.R.style.Theme_Material_Light_Dialog_Alert);
        dialog.setTitle("正在下载更新");
        dialog.setMessage("准备下载...");
        dialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        dialog.setMax(100);
        dialog.setCancelable(false);
        dialog.show();

        new Thread(() -> {
            try {
                File dir = activity.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
                if (dir != null && !dir.exists()) dir.mkdirs();
                File outFile = new File(dir, "AntigravityRemote-update.apk");

                HttpURLConnection conn = openFollowingRedirects(apkUrl);
                int total = conn.getContentLength();
                try (InputStream in = new BufferedInputStream(conn.getInputStream());
                     FileOutputStream out = new FileOutputStream(outFile)) {
                    byte[] buf = new byte[8192];
                    long downloaded = 0;
                    int len;
                    int lastPct = -1;
                    while ((len = in.read(buf)) != -1) {
                        out.write(buf, 0, len);
                        downloaded += len;
                        if (total > 0) {
                            int pct = (int) (downloaded * 100 / total);
                            if (pct != lastPct) {
                                lastPct = pct;
                                final int fPct = pct;
                                activity.runOnUiThread(() -> {
                                    dialog.setProgress(fPct);
                                    dialog.setMessage("已下载 " + fPct + "%");
                                });
                            }
                        }
                    }
                    out.flush();
                }

                activity.runOnUiThread(() -> {
                    dialog.dismiss();
                    installApk(activity, outFile);
                });
            } catch (Exception e) {
                activity.runOnUiThread(() -> {
                    dialog.dismiss();
                    Toast.makeText(activity, "下载更新失败: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }

    private static void installApk(Activity activity, File apkFile) {
        try {
            Uri uri = FileProvider.getUriForFile(
                    activity,
                    activity.getPackageName() + ".fileprovider",
                    apkFile);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, "application/vnd.android.package-archive");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(activity, "启动安装失败: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private static String fetchString(String urlStr) throws Exception {
        HttpURLConnection conn = openFollowingRedirects(urlStr);
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append('\n');
            }
            return sb.toString();
        }
    }

    private static HttpURLConnection openFollowingRedirects(String urlStr) throws Exception {
        String current = urlStr;
        for (int i = 0; i < 6; i++) {
            HttpURLConnection conn = (HttpURLConnection) new URL(current).openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(12000);
            conn.setReadTimeout(20000);
            conn.setRequestProperty("User-Agent", "AntigravityRemote-Updater/1.2");
            conn.setRequestProperty("Accept", "application/json, application/vnd.github+json, */*");
            int code = conn.getResponseCode();
            if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                String loc = conn.getHeaderField("Location");
                conn.disconnect();
                if (loc == null) throw new Exception("重定向地址为空");
                current = new URL(new URL(current), loc).toString();
                continue;
            }
            if (code < 200 || code >= 300) {
                conn.disconnect();
                throw new Exception("HTTP " + code);
            }
            return conn;
        }
        throw new Exception("重定向次数过多");
    }

    private static int compareSemVer(String a, String b) {
        if (a == null || b == null) return 0;
        String[] pa = a.replaceAll("[^0-9.]", "").split("\\.");
        String[] pb = b.replaceAll("[^0-9.]", "").split("\\.");
        int len = Math.max(pa.length, pb.length);
        for (int i = 0; i < len; i++) {
            int va = (i < pa.length && !pa[i].isEmpty()) ? Integer.parseInt(pa[i]) : 0;
            int vb = (i < pb.length && !pb[i].isEmpty()) ? Integer.parseInt(pb[i]) : 0;
            if (va != vb) return Integer.compare(va, vb);
        }
        return 0;
    }
}
