package com.rixus.spamblocker;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lightweight, zero-dependency GitHub Release update checker and in-app APK downloader.
 * Uses strictly HTTPS to the official repo Releases API with ETag caching (304 Not Modified)
 * and SHA-256 integrity verification before launching Android's package installer.
 */
public class UpdateChecker {

    public static final String API_LATEST_RELEASE =
            "https://api.github.com/repos/RixusDev/escudo-spam/releases/latest";
    public static final String FALLBACK_RELEASES_URL =
            "https://github.com/RixusDev/escudo-spam/releases/latest";
    private static final String ALLOWED_REPO_PREFIX =
            "https://github.com/RixusDev/escudo-spam/";
    private static final Pattern SHA256_PATTERN =
            Pattern.compile("(?i)sha-?256[^0-9a-f]{0,16}([0-9a-f]{64})");

    public static class UpdateResult {
        public final boolean success;
        public final boolean updateAvailable;
        public final String latestTag;
        public final String releaseNotes;
        public final String downloadUrl;
        public final String expectedSha256;

        public UpdateResult(boolean success, boolean updateAvailable, String latestTag,
                            String releaseNotes, String downloadUrl, String expectedSha256) {
            this.success = success;
            this.updateAvailable = updateAvailable;
            this.latestTag = latestTag;
            this.releaseNotes = releaseNotes;
            this.downloadUrl = downloadUrl;
            this.expectedSha256 = expectedSha256 == null ? "" : expectedSha256;
        }
    }

    public interface Callback {
        void onResult(UpdateResult result);
    }

    public interface DownloadCallback {
        void onProgress(int percent, boolean verifying);
        void onComplete(boolean success, boolean hashMismatch);
    }

    public static File getUpdateApkFile(Context context) {
        File dir = new File(context.getCacheDir(), "update");
        return new File(dir, "escudo-spam.apk");
    }

    public static void cleanupStaleUpdateApk(Context context) {
        try {
            File apk = getUpdateApkFile(context);
            if (apk.exists()) {
                //noinspection ResultOfMethodCallIgnored
                apk.delete();
            }
        } catch (Exception ignored) {
        }
    }

    public static String extractSha256FromNotes(String notes) {
        if (notes == null || notes.isEmpty()) return "";
        Matcher m = SHA256_PATTERN.matcher(notes);
        if (m.find()) {
            return m.group(1).toLowerCase(Locale.US);
        }
        return "";
    }

    private static boolean isAllowedDownloadUrl(String url) {
        if (url == null || !url.startsWith("https://")) return false;
        return url.startsWith(ALLOWED_REPO_PREFIX)
                || url.startsWith("https://objects.githubusercontent.com/")
                || url.startsWith("https://release-assets.githubusercontent.com/");
    }

    public static void checkAsync(Context context, String currentVersion, boolean force, Callback callback) {
        Context appCtx = context.getApplicationContext();
        SpamPrefs prefs = new SpamPrefs(appCtx);

        if (!force) {
            if (!prefs.isAutoUpdateCheckEnabled()) {
                return;
            }
            long elapsed = System.currentTimeMillis() - prefs.getLastUpdateCheckMs();
            if (elapsed < SpamPrefs.UPDATE_CHECK_INTERVAL_MS && !prefs.getCachedLatestTag().isEmpty()) {
                String cachedTag = prefs.getCachedLatestTag();
                String cachedNotes = prefs.getCachedLatestNotes();
                boolean newer = SpamRulesEngine.compareVersions(cachedTag, currentVersion) > 0;
                postResult(callback, new UpdateResult(
                        true, newer, cachedTag, cachedNotes, prefs.getCachedLatestUrl(),
                        extractSha256FromNotes(cachedNotes)));
                return;
            }
        }

        Thread t = new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(API_LATEST_RELEASE);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);
                conn.setRequestProperty("Accept", "application/vnd.github+json");
                conn.setRequestProperty("User-Agent", "EscudoSpam-Android/" + currentVersion);
                String savedEtag = prefs.getUpdateEtag();
                if (!savedEtag.isEmpty()) {
                    conn.setRequestProperty("If-None-Match", savedEtag);
                }

                int code = conn.getResponseCode();
                prefs.setLastUpdateCheckMs(System.currentTimeMillis());

                if (code == HttpURLConnection.HTTP_NOT_MODIFIED) {
                    String cachedTag = prefs.getCachedLatestTag();
                    String cachedNotes = prefs.getCachedLatestNotes();
                    boolean newer = !cachedTag.isEmpty()
                            && SpamRulesEngine.compareVersions(cachedTag, currentVersion) > 0;
                    postResult(callback, new UpdateResult(
                            true, newer, cachedTag, cachedNotes, prefs.getCachedLatestUrl(),
                            extractSha256FromNotes(cachedNotes)));
                    return;
                }

                if (code != HttpURLConnection.HTTP_OK) {
                    postResult(callback, new UpdateResult(false, false, "", "", FALLBACK_RELEASES_URL, ""));
                    return;
                }

                String newEtag = conn.getHeaderField("ETag");
                if (newEtag != null && !newEtag.isEmpty()) {
                    prefs.setUpdateEtag(newEtag);
                }

                StringBuilder sb = new StringBuilder();
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        sb.append(line).append('\n');
                    }
                }

                JSONObject obj = new JSONObject(sb.toString());
                if (obj.optBoolean("draft", false) || obj.optBoolean("prerelease", false)) {
                    postResult(callback, new UpdateResult(true, false, currentVersion, "", FALLBACK_RELEASES_URL, ""));
                    return;
                }

                String tag = obj.optString("tag_name", "").trim();
                String body = obj.optString("body", "").trim();
                String dlUrl = FALLBACK_RELEASES_URL;
                String shaAssetUrl = "";

                JSONArray assets = obj.optJSONArray("assets");
                if (assets != null) {
                    for (int i = 0; i < assets.length(); i++) {
                        JSONObject a = assets.optJSONObject(i);
                        if (a == null) continue;
                        String name = a.optString("name", "");
                        String candidate = a.optString("browser_download_url", "");
                        if (name.endsWith(".apk") && candidate.startsWith(ALLOWED_REPO_PREFIX)) {
                            dlUrl = candidate;
                        } else if (name.endsWith(".sha256") && candidate.startsWith(ALLOWED_REPO_PREFIX)) {
                            shaAssetUrl = candidate;
                        }
                    }
                }
                if (FALLBACK_RELEASES_URL.equals(dlUrl)) {
                    String htmlUrl = obj.optString("html_url", "");
                    if (htmlUrl.startsWith(ALLOWED_REPO_PREFIX)) {
                        dlUrl = htmlUrl;
                    }
                }

                String expectedSha = extractSha256FromNotes(body);
                if (expectedSha.isEmpty() && !shaAssetUrl.isEmpty()) {
                    expectedSha = fetchSha256Asset(shaAssetUrl, currentVersion);
                }

                prefs.setCachedUpdateInfo(tag, body, dlUrl);
                boolean newer = !tag.isEmpty() && SpamRulesEngine.compareVersions(tag, currentVersion) > 0;
                postResult(callback, new UpdateResult(true, newer, tag, body, dlUrl, expectedSha));
            } catch (Exception e) {
                postResult(callback, new UpdateResult(false, false, "", "", FALLBACK_RELEASES_URL, ""));
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        }, "EscudoUpdateCheck");
        t.setDaemon(true);
        t.start();
    }

    private static String fetchSha256Asset(String shaUrl, String version) {
        HttpURLConnection conn = null;
        try {
            conn = openAllowedHttpsConnection(shaUrl, version);
            if (conn == null || conn.getResponseCode() != HttpURLConnection.HTTP_OK) return "";
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                String line = br.readLine();
                if (line != null) {
                    String token = line.trim().split("\\s+")[0].toLowerCase(Locale.US);
                    if (token.matches("[0-9a-f]{64}")) {
                        return token;
                    }
                }
            }
        } catch (Exception ignored) {
        } finally {
            if (conn != null) conn.disconnect();
        }
        return "";
    }

    private static HttpURLConnection openAllowedHttpsConnection(String urlStr, String version) throws Exception {
        String current = urlStr;
        for (int hops = 0; hops < 5; hops++) {
            if (!isAllowedDownloadUrl(current)) {
                return null;
            }
            HttpURLConnection conn = (HttpURLConnection) new URL(current).openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(15000);
            conn.setRequestProperty("User-Agent", "EscudoSpam-Android/" + version);
            int code = conn.getResponseCode();
            if (code == HttpURLConnection.HTTP_MOVED_TEMP
                    || code == HttpURLConnection.HTTP_MOVED_PERM
                    || code == HttpURLConnection.HTTP_SEE_OTHER
                    || code == 307 || code == 308) {
                String loc = conn.getHeaderField("Location");
                conn.disconnect();
                if (loc == null || loc.isEmpty()) return null;
                current = loc;
                continue;
            }
            return conn;
        }
        return null;
    }

    public static void downloadAndVerifyApkAsync(
            Context context,
            String downloadUrl,
            String expectedSha256,
            String currentVersion,
            DownloadCallback callback
    ) {
        Context appCtx = context.getApplicationContext();
        Handler main = new Handler(Looper.getMainLooper());

        Thread t = new Thread(() -> {
            HttpURLConnection conn = null;
            File outFile = getUpdateApkFile(appCtx);
            try {
                if (outFile.getParentFile() != null && !outFile.getParentFile().exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    outFile.getParentFile().mkdirs();
                }
                if (outFile.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    outFile.delete();
                }

                conn = openAllowedHttpsConnection(downloadUrl, currentVersion);
                if (conn == null || conn.getResponseCode() != HttpURLConnection.HTTP_OK) {
                    main.post(() -> callback.onComplete(false, false));
                    return;
                }

                long total = conn.getContentLengthLong();
                MessageDigest digest = MessageDigest.getInstance("SHA-256");

                try (InputStream is = conn.getInputStream();
                     FileOutputStream fos = new FileOutputStream(outFile)) {
                    byte[] buf = new byte[8192];
                    long downloaded = 0;
                    int lastPct = -1;
                    int n;
                    while ((n = is.read(buf)) != -1) {
                        fos.write(buf, 0, n);
                        digest.update(buf, 0, n);
                        downloaded += n;
                        if (total > 0) {
                            int pct = (int) Math.min(100, (downloaded * 100) / total);
                            if (pct != lastPct) {
                                lastPct = pct;
                                final int p = pct;
                                main.post(() -> callback.onProgress(p, false));
                            }
                        }
                    }
                    fos.flush();
                }

                main.post(() -> callback.onProgress(100, true));

                if (expectedSha256 != null && !expectedSha256.isEmpty()) {
                    String actual = toHex(digest.digest());
                    if (!expectedSha256.equalsIgnoreCase(actual)) {
                        //noinspection ResultOfMethodCallIgnored
                        outFile.delete();
                        main.post(() -> callback.onComplete(false, true));
                        return;
                    }
                }

                main.post(() -> callback.onComplete(true, false));
            } catch (Exception e) {
                if (outFile.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    outFile.delete();
                }
                main.post(() -> callback.onComplete(false, false));
            } finally {
                if (conn != null) conn.disconnect();
            }
        }, "EscudoApkDownload");
        t.setDaemon(true);
        t.start();
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format(Locale.US, "%02x", b & 0xff));
        }
        return sb.toString();
    }

    private static void postResult(Callback callback, UpdateResult result) {
        if (callback == null) return;
        new Handler(Looper.getMainLooper()).post(() -> callback.onResult(result));
    }
}
