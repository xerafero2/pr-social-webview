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
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {

    private WebView webView;
    private View dashboardScroll, webContainer, dashboardContent, notLoggedCard, infoCard;
    private TextView tvUsername, tvUserSub, tvBalance, tvBalanceSub, tvLastUpdate, btnRefreshBalance;
    private TextView tvTasksOpen, tvSupportUnread, tvPremium, tvStatus, tvTrusted;
    private TextView tvInfoId, tvInfoEmail, tvInfoRef, tvInfoRole, tvInfoCreated;
    private LinearLayout navDashboard, navWeb;
    private ImageView ivNavDashboard, ivNavWeb;
    private TextView navDashboardLabel, navWebLabel;

    private int currentTab = 0;
    private boolean webLoaded = false;
    private boolean isFetching = false;
    private boolean manualFetch = false;
    private boolean loggedIn = false;

    private static final String UA =
        "Mozilla/5.0 (Linux; Android 15; 2410FPCC5G Build/AP3A.240905.015.A2) " +
        "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.8154.107 Mobile Safari/537.36";

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dashboardScroll = findViewById(R.id.dashboardScroll);
        webContainer = findViewById(R.id.webContainer);
        dashboardContent = findViewById(R.id.dashboardContent);
        notLoggedCard = findViewById(R.id.notLoggedCard);
        infoCard = findViewById(R.id.infoCard);

        tvUsername = findViewById(R.id.tvUsername);
        tvUserSub = findViewById(R.id.tvUserSub);
        tvBalance = findViewById(R.id.tvBalance);
        tvBalanceSub = findViewById(R.id.tvBalanceSub);
        tvLastUpdate = findViewById(R.id.tvLastUpdate);
        btnRefreshBalance = findViewById(R.id.btnRefreshBalance);

        tvTasksOpen = findViewById(R.id.tvTasksOpen);
        tvSupportUnread = findViewById(R.id.tvSupportUnread);
        tvPremium = findViewById(R.id.tvPremium);
        tvStatus = findViewById(R.id.tvStatus);
        tvTrusted = findViewById(R.id.tvTrusted);

        tvInfoId = findViewById(R.id.tvInfoId);
        tvInfoEmail = findViewById(R.id.tvInfoEmail);
        tvInfoRef = findViewById(R.id.tvInfoRef);
        tvInfoRole = findViewById(R.id.tvInfoRole);
        tvInfoCreated = findViewById(R.id.tvInfoCreated);

        navDashboard = findViewById(R.id.navDashboard);
        navWeb = findViewById(R.id.navWeb);
        ivNavDashboard = findViewById(R.id.ivNavDashboard);
        ivNavWeb = findViewById(R.id.ivNavWeb);
        navDashboardLabel = findViewById(R.id.navDashboardLabel);
        navWebLabel = findViewById(R.id.navWebLabel);

        webView = findViewById(R.id.webview);

        applyEdgeToEdgeInsets();

        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setUserAgentString(UA);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);

        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        cm.setAcceptThirdPartyCookies(webView, true);

        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                if (url != null && url.contains("pr.social")) {
                    injectBottomNavFix(view);
                    if (hasTokenCookie()) {
                        refreshDashboard(false);
                    } else if (loggedIn) {
                        runOnUiThread(() -> showNotLogged(false));
                    }
                }
            }
        });

        navDashboard.setOnClickListener(v -> switchTab(0));
        navWeb.setOnClickListener(v -> switchTab(1));
        btnRefreshBalance.setOnClickListener(v -> refreshDashboard(true));
        findViewById(R.id.btnOpenWeb).setOnClickListener(v -> switchTab(1));

        switchTab(0);
        refreshDashboard(false);
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private void applyEdgeToEdgeInsets() {
        View root = findViewById(R.id.root);
        View bottomNav = findViewById(R.id.bottomNav);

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

        root.setOnApplyWindowInsetsListener((v, insets) -> {
            int top;
            int bottom;
            if (Build.VERSION.SDK_INT >= 30) {
                Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                top = bars.top;
                bottom = bars.bottom;
            } else {
                top = insets.getSystemWindowInsetTop();
                bottom = insets.getSystemWindowInsetBottom();
            }
            dashboardContent.setPadding(dp(16), dp(16) + top, dp(16), dp(16));
            webContainer.setPadding(0, top, 0, 0);
            bottomNav.setPadding(dp(8), dp(6), dp(8), dp(6) + bottom);
            return insets;
        });
        root.requestApplyInsets();
    }

    private void switchTab(int tab) {
        currentTab = tab;
        dashboardScroll.setVisibility(tab == 0 ? View.VISIBLE : View.GONE);
        webContainer.setVisibility(tab == 1 ? View.VISIBLE : View.GONE);
        updateNavColors();
        if (tab == 1 && !webLoaded) {
            webLoaded = true;
            webView.loadUrl("https://pr.social/");
        }
        if (tab == 1) {
            webView.postDelayed(() -> injectBottomNavFix(webView), 300);
        }
        if (tab == 0) {
            refreshDashboard(false);
        }
    }

    private void updateNavColors() {
        boolean dashActive = currentTab == 0;
        navDashboard.setSelected(dashActive);
        navWeb.setSelected(!dashActive);
        int active = Color.parseColor("#2563EB");
        int inactive = Color.parseColor("#64748B");
        ivNavDashboard.setColorFilter(dashActive ? active : inactive);
        ivNavWeb.setColorFilter(!dashActive ? active : inactive);
        navDashboardLabel.setTextColor(dashActive ? active : inactive);
        navWebLabel.setTextColor(!dashActive ? active : inactive);
    }

    private void injectBottomNavFix(WebView view) {
        String js =
            "(function(){"
            + "function dock(){"
            + "try{"
            + "var w=window.innerWidth;"
            + "var els=document.querySelectorAll('nav,div,ul,footer');"
            + "var best=null;"
            + "for(var i=0;i<els.length;i++){"
            + "var el=els[i];"
            + "var t=(el.innerText||'');"
            + "if(t.indexOf('Beranda')>=0&&t.indexOf('Tugas')>=0&&(t.indexOf('Dompet')>=0||t.indexOf('Lainnya')>=0)){"
            + "var r=el.getBoundingClientRect();"
            + "if(r.width>w*0.8&&r.height>30&&r.height<180){best=el;break;}"
            + "}"
            + "}"
            + "if(best){"
            + "best.style.setProperty('position','fixed','important');"
            + "best.style.setProperty('bottom','0px','important');"
            + "best.style.setProperty('left','0px','important');"
            + "best.style.setProperty('right','0px','important');"
            + "best.style.setProperty('z-index','2147483000','important');"
            + "var p=best.parentElement;"
            + "while(p){"
            + "var cs=getComputedStyle(p);"
            + "if(cs.transform&&cs.transform!=='none'){p.style.setProperty('transform','none','important');}"
            + "if(cs.filter&&cs.filter!=='none'){p.style.setProperty('filter','none','important');}"
            + "if(cs.perspective&&cs.perspective!=='none'){p.style.setProperty('perspective','none','important');}"
            + "if(p===document.body)break;"
            + "p=p.parentElement;"
            + "}"
            + "}"
            + "document.body.style.setProperty('padding-bottom','0px','important');"
            + "document.documentElement.style.setProperty('padding-bottom','0px','important');"
            + "}catch(e){}"
            + "}"
            + "dock();setTimeout(dock,500);setTimeout(dock,1500);setTimeout(dock,3000);"
            + "window.addEventListener('resize',dock);"
            + "})();";
        view.evaluateJavascript(js, null);
    }

    private String getCookies() {
        CookieManager cm = CookieManager.getInstance();
        String cookies = cm.getCookie("https://pr.social");
        if (cookies == null) cookies = "";
        if (!cookies.contains("token=")) {
            String c2 = cm.getCookie("https://www.pr.social");
            if (c2 != null && !c2.isEmpty()) {
                cookies = cookies.isEmpty() ? c2 : (cookies + "; " + c2);
            }
        }
        return cookies;
    }

    private boolean hasTokenCookie() {
        return getCookies().contains("token=");
    }

    private void refreshDashboard(boolean manual) {
        manualFetch = manual;

        if (!hasTokenCookie()) {
            showNotLogged(manual);
            return;
        }

        if (isFetching && !manual) return;
        isFetching = true;

        if (manual) {
            btnRefreshBalance.setText("Memuat...");
        }

        final String cookies = getCookies();

        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL("https://pr.social/api/cabinet/frame");
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(15000);
                conn.setInstanceFollowRedirects(true);

                conn.setRequestProperty("Cookie", cookies);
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
                } else if (code == 401) {
                    runOnUiThread(() -> showNotLogged(manual));
                } else {
                    runOnUiThread(() -> showError("HTTP " + code, manual));
                }
            } catch (Exception e) {
                runOnUiThread(() -> showError("Gagal terhubung", manual));
            } finally {
                if (conn != null) conn.disconnect();
            }
        }).start();
    }

    private void handleBalanceJson(String body, boolean manual) {
        try {
            JSONObject json = new JSONObject(body);
            if (!json.optBoolean("ok")) {
                runOnUiThread(() -> showError("Respon tidak valid", manual));
                return;
            }
            JSONObject user = json.optJSONObject("user");
            if (user == null) {
                runOnUiThread(() -> showError("Data akun tidak ada", manual));
                return;
            }

            final String username = user.optString("username", "-");
            final double balance = user.optDouble("balance", 0.0);
            final boolean verified = user.optBoolean("email_verified", false);
            final boolean trusted = user.optBoolean("trusted", false);
            final String status = user.optString("status", "-");
            final int userId = user.optInt("id", 0);
            final String email = user.optString("email", "-");
            final String refCode = user.optString("ref_code", "-");
            final String role = user.optString("role", "-");
            String created = user.optString("created_at", "-");
            if (created.length() >= 16) {
                created = created.substring(0, 16).replace("T", " ");
            }
            final String createdFinal = created;

            JSONObject counts = json.optJSONObject("counts");
            final int tasksOpen = counts != null ? counts.optInt("tasks_open", 0) : 0;
            final int supportUnread = counts != null ? counts.optInt("support_unread", 0) : 0;
            final int premiumOpen = counts != null ? counts.optInt("premium_open", 0) : 0;

            final String timeNow = new SimpleDateFormat("HH:mm", Locale.US).format(new Date());

            runOnUiThread(() -> {
                loggedIn = true;

                tvUsername.setText(username);
                tvUserSub.setText((verified ? "Terverifikasi" : "Belum verifikasi") + " • " + status);
                tvBalance.setText(String.format(Locale.US, "$%.4f", balance));
                tvBalanceSub.setText("ID " + userId + " • " + role);
                tvLastUpdate.setText("Diperbarui " + timeNow);

                tvTasksOpen.setText(String.valueOf(tasksOpen));
                tvSupportUnread.setText(String.valueOf(supportUnread));
                tvPremium.setText(String.valueOf(premiumOpen));
                tvStatus.setText(status);
                tvTrusted.setText(trusted ? "Akun terpercaya" : "Belum trusted");

                tvInfoId.setText(String.valueOf(userId));
                tvInfoEmail.setText(email);
                tvInfoRef.setText(refCode);
                tvInfoRole.setText(role);
                tvInfoCreated.setText(createdFinal);

                notLoggedCard.setVisibility(View.GONE);
                infoCard.setVisibility(View.VISIBLE);

                btnRefreshBalance.setText("Refresh");
                isFetching = false;
                manualFetch = false;

                if (manual) {
                    Toast.makeText(MainActivity.this, "Saldo diperbarui", Toast.LENGTH_SHORT).show();
                }
            });
        } catch (Exception e) {
            runOnUiThread(() -> showError("Gagal membaca data", manual));
        }
    }

    private void showNotLogged(boolean manual) {
        loggedIn = false;
        isFetching = false;
        manualFetch = false;

        tvUsername.setText("Belum Login");
        tvUserSub.setText("Masuk melalui tab PR.Social");
        tvBalance.setText("$0.0000");
        tvBalanceSub.setText(manual ? "Silakan login terlebih dahulu" : "");
        tvLastUpdate.setText("");

        tvTasksOpen.setText("-");
        tvSupportUnread.setText("-");
        tvPremium.setText("-");
        tvStatus.setText("-");
        tvTrusted.setText("");

        notLoggedCard.setVisibility(View.VISIBLE);
        infoCard.setVisibility(View.GONE);

        btnRefreshBalance.setText("Refresh");

        if (manual) {
            Toast.makeText(this, "Anda belum login. Silakan login di tab PR.Social.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void showError(String msg, boolean manual) {
        isFetching = false;
        manualFetch = false;
        btnRefreshBalance.setText("Refresh");
        if (manual) {
            Toast.makeText(this, "Gagal memuat: " + msg, Toast.LENGTH_LONG).show();
            if (!loggedIn) tvBalanceSub.setText(msg);
        }
    }

    @Override
    public void onBackPressed() {
        if (currentTab == 1) {
            if (webView != null && webView.canGoBack()) {
                webView.goBack();
            } else {
                switchTab(0);
            }
        } else {
            super.onBackPressed();
        }
    }
}
