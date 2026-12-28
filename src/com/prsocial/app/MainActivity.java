package com.prsocial.app;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.Color;
import android.graphics.Insets;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class MainActivity extends Activity {

    private WebView webView;
    private TextView tvUsername, tvLoginState, tvBalance, btnRefresh;
    private TextView tvTasksOpen, tvSupportUnread, tvAccountStatus;
    private boolean isFetchingBalance = false;

    private static final String UA =
        "Mozilla/5.0 (Linux; Android 15; 2410FPCC5G Build/AP3A.240905.015.A2) " +
        "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.8154.107 Mobile Safari/537.36";

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        webView = findViewById(R.id.webview);
        tvUsername = findViewById(R.id.tvUsername);
        tvLoginState = findViewById(R.id.tvLoginState);
        tvBalance = findViewById(R.id.tvBalance);
        btnRefresh = findViewById(R.id.btnRefresh);
        tvTasksOpen = findViewById(R.id.tvTasksOpen);
        tvSupportUnread = findViewById(R.id.tvSupportUnread);
        tvAccountStatus = findViewById(R.id.tvAccountStatus);

        applyEdgeToEdgeInsets();

        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setUserAgentString(UA);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);

        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        cm.setAcceptThirdPartyCookies(webView, true);

        webView.addJavascriptInterface(new Bridge(), "PRSocialBridge");
        webView.setWebChromeClient(new WebChromeClient());

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                if (url != null && url.contains("pr.social")) {
                    updateNavSelection(url);
                    fetchBalance(false);
                }
            }
        });

        btnRefresh.setOnClickListener(v -> fetchBalance(true));

        setupNavItem(R.id.navHome, "https://pr.social/");
        setupNavItem(R.id.navTasks, "https://pr.social/tasks");
        setupNavItem(R.id.navMarket, "https://pr.social/market");
        setupNavItem(R.id.navProfile, "https://pr.social/profile");

        updateNavSelection(R.id.navProfile);
        webView.loadUrl("https://pr.social/profile");
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private void applyEdgeToEdgeInsets() {
        View topBar = findViewById(R.id.topBar);
        View bottomNav = findViewById(R.id.bottomNav);
        View root = findViewById(R.id.root);

        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            getWindow().setStatusBarColor(Color.TRANSPARENT);
            getWindow().setNavigationBarColor(Color.TRANSPARENT);
            WindowInsetsController c = getWindow().getInsetsController();
            if (c != null) {
                int flags = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS |
                        WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                c.setSystemBarsAppearance(flags, flags);
            }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
                    View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                    View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION |
                    View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }

        final int topBase = dp(12);
        final int bottomBase = dp(8);

        root.setOnApplyWindowInsetsListener((v, insets) -> {
            int topInset;
            int bottomInset;
            if (Build.VERSION.SDK_INT >= 30) {
                Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                topInset = bars.top;
                bottomInset = bars.bottom;
            } else {
                topInset = insets.getSystemWindowInsetTop();
                bottomInset = insets.getSystemWindowInsetBottom();
            }
            topBar.setPadding(dp(14), topBase + topInset, dp(14), dp(12));
            bottomNav.setPadding(dp(8), dp(8), dp(8), bottomBase + bottomInset);
            return insets;
        });
        root.requestApplyInsets();
    }

    private void setupNavItem(int viewId, String url) {
        View v = findViewById(viewId);
        v.setOnClickListener(view -> {
            webView.loadUrl(url);
            updateNavSelection(viewId);
        });
    }

    private void updateNavSelection(String url) {
        if (url == null) return;
        if (url.contains("/profile")) updateNavSelection(R.id.navProfile);
        else if (url.contains("/tasks")) updateNavSelection(R.id.navTasks);
        else if (url.contains("/market")) updateNavSelection(R.id.navMarket);
        else updateNavSelection(R.id.navHome);
    }

    private void updateNavSelection(int activeId) {
        int[] ids = {R.id.navHome, R.id.navTasks, R.id.navMarket, R.id.navProfile};
        for (int id : ids) {
            LinearLayout item = findViewById(id);
            boolean active = (id == activeId);
            item.setSelected(active);
            for (int i = 0; i < item.getChildCount(); i++) {
                View c = item.getChildAt(i);
                if (c instanceof TextView) {
                    ((TextView) c).setTextColor(
                            Color.parseColor(active ? "#2563EB" : "#64748B"));
                }
            }
        }
    }

    public class Bridge {
        @JavascriptInterface
        public void onJsFetchResult(int code, String body) {
            if (code == 200) {
                handleBalanceJson(body, true);
            } else {
                finishFetchError("JS HTTP " + code);
            }
        }

        @JavascriptInterface
        public void onJsFetchError(String err) {
            finishFetchError("JS fetch: " + err);
        }
    }

    private void fetchBalance(boolean manual) {
        if (isFetchingBalance && !manual) return;
        isFetchingBalance = true;

        if (manual) {
            btnRefresh.setText("…");
            Toast.makeText(this, "Mengecek saldo...", Toast.LENGTH_SHORT).show();
        }

        CookieManager cm = CookieManager.getInstance();
        String cookies = cm.getCookie("https://pr.social");
        if (cookies == null) cookies = "";
        if (!cookies.contains("token=")) {
            String c2 = cm.getCookie("https://www.pr.social");
            if (c2 != null && !c2.isEmpty()) {
                cookies = cookies.isEmpty() ? c2 : (cookies + "; " + c2);
            }
        }

        final String finalCookies = cookies;
        if (!finalCookies.contains("token=")) {
            runJsFetchFallback(manual, "Token cookie belum terbaca, mencoba via WebView...");
            return;
        }

        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL("https://pr.social/api/cabinet/frame");
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(15000);
                conn.setInstanceFollowRedirects(true);

                conn.setRequestProperty("Cookie", finalCookies);
                conn.setRequestProperty("User-Agent", UA);
                conn.setRequestProperty("Accept", "*/*");
                conn.setRequestProperty("Referer", "https://pr.social/profile");
                conn.setRequestProperty("x-requested-with", "mark.via.gp");
                conn.setRequestProperty("pragma", "no-cache");
                conn.setRequestProperty("cache-control", "no-cache");
                conn.setRequestProperty("sec-ch-ua-platform", "\"Android\"");
                conn.setRequestProperty("sec-ch-ua-mobile", "?1");
                conn.setRequestProperty("sec-ch-ua", "\"Not/A)Brand\";v=\"8\", \"Chromium\";v=\"159\"");
                conn.setRequestProperty("sec-fetch-site", "same-origin");
                conn.setRequestProperty("sec-fetch-mode", "cors");
                conn.setRequestProperty("sec-fetch-dest", "empty");
                conn.setRequestProperty("Accept-Language", "en,id-ID;q=0.9,id;q=0.8,en-US;q=0.7");

                int code = conn.getResponseCode();
                if (code == 200) {
                    StringBuilder sb = new StringBuilder();
                    try (BufferedReader br = new BufferedReader(
                            new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                        String line;
                        while ((line = br.readLine()) != null) sb.append(line);
                    }
                    handleBalanceJson(sb.toString(), manual);
                } else {
                    runJsFetchFallback(manual, "HTTP " + code + ", fallback WebView...");
                }
            } catch (Exception e) {
                runJsFetchFallback(manual, "Native error: " + e.getMessage() + ", fallback WebView...");
            } finally {
                if (conn != null) conn.disconnect();
            }
        }).start();
    }

    private void runJsFetchFallback(boolean manual, String reason) {
        runOnUiThread(() -> {
            if (manual) tvLoginState.setText(reason);
            String js = "(function(){"
                    + "fetch('/api/cabinet/frame',{method:'GET',credentials:'include',cache:'no-store',"
                    + "headers:{'x-requested-with':'mark.via.gp','pragma':'no-cache','cache-control':'no-cache','accept':'*/*'}})"
                    + ".then(function(r){return r.text().then(function(t){return {code:r.status,body:t};});})"
                    + ".then(function(res){PRSocialBridge.onJsFetchResult(res.code,res.body);})"
                    + ".catch(function(e){PRSocialBridge.onJsFetchError(String(e));});"
                    + "})();";
            webView.evaluateJavascript(js, null);
        });
    }

    private void handleBalanceJson(String body, boolean manual) {
        try {
            JSONObject json = new JSONObject(body);
            if (!json.optBoolean("ok")) {
                finishFetchError("API ok=false");
                return;
            }
            JSONObject user = json.getJSONObject("user");
            String username = user.optString("username", "-");
            double balance = user.optDouble("balance", 0.0);
            boolean verified = user.optBoolean("email_verified", false);
            String status = user.optString("status", "active");

            JSONObject counts = json.optJSONObject("counts");
            int tasksOpen = counts != null ? counts.optInt("tasks_open", 0) : 0;
            int supportUnread = counts != null ? counts.optInt("support_unread", 0) : 0;

            runOnUiThread(() -> {
                tvUsername.setText(username);
                tvLoginState.setText((verified ? "✓ Terverifikasi" : "Belum verifikasi") + " • " + status);
                tvBalance.setText(String.format(Locale.US, "$%.4f", balance));
                tvTasksOpen.setText("📋 Tugas: " + tasksOpen);
                tvSupportUnread.setText("💬 Pesan: " + supportUnread);
                tvAccountStatus.setText("🛡️ " + status);
                btnRefresh.setText("⟳");
                isFetchingBalance = false;
                if (manual) Toast.makeText(MainActivity.this, "Saldo diperbarui", Toast.LENGTH_SHORT).show();
            });
        } catch (Exception e) {
            finishFetchError("Parse error: " + e.getMessage());
        }
    }

    private void finishFetchError(String msg) {
        runOnUiThread(() -> {
            tvLoginState.setText(msg);
            btnRefresh.setText("⟳");
            isFetchingBalance = false;
            Toast.makeText(MainActivity.this, "Cek saldo gagal: " + msg, Toast.LENGTH_LONG).show();
        });
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
