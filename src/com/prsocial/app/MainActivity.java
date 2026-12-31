package com.prsocial.app;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;
import java.util.zip.InflaterInputStream;

public class MainActivity extends Activity {

    private static final int MAX_REDIRECT_HOPS = 8;
    private static final Pattern TOKEN_COOKIE_PATTERN = Pattern.compile("(^|;\\s*)token=");

    private WebView webView;
    private EditText etUrl;
    private TextView btnGoUrl;
    private View dashboardScroll, webContainer, notLoggedCard, infoCard, accountsCard;
    private TextView tvUsername, tvUserSub, tvBalance, tvBalanceIdr, tvBalanceSub, tvLastUpdate, btnRefreshBalance;
    private TextView tvInfoId, tvInfoEmail, tvInfoRef, tvInfoRole, tvInfoStatus, tvInfoCreated;
    private TextView tvAccountsSub;
    private LinearLayout llAccountsList;
    private TextView tvSpoofProfile, btnSelectProfile;
    private LinearLayout navDashboard, navWeb;
    private ImageView ivNavDashboard, ivNavWeb;
    private TextView navDashboardLabel, navWebLabel;

    private int currentTab = 0;
    private boolean webLoaded = false;
    private boolean isFetching = false;
    private boolean manualFetch = false;
    private boolean loggedIn = false;

    private double usdIdrRate = 0;
    private double currentBalanceUsd = 0;

    private int spoofIndex = 0;
    private int spoofSeed = 1337;
    private DeviceProfile spoofProfile = DeviceSpoof.get(0);

    private String realChromeFull = "152.0.7977.54";
    private int realChromeMajor = 152;
    private String spoofUa = "";

    private String lastAutoRefreshCookie = null;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setupWindowSystemBars();
        try { new java.io.File(getExternalFilesDir(null), "prweb.log").delete(); } catch (Exception ignored) {}

        dashboardScroll = findViewById(R.id.dashboardScroll);
        webContainer = findViewById(R.id.webContainer);
        notLoggedCard = findViewById(R.id.notLoggedCard);
        infoCard = findViewById(R.id.infoCard);
        accountsCard = findViewById(R.id.accountsCard);

        tvUsername = findViewById(R.id.tvUsername);
        tvUserSub = findViewById(R.id.tvUserSub);
        tvBalance = findViewById(R.id.tvBalance);
        tvBalanceIdr = findViewById(R.id.tvBalanceIdr);
        tvBalanceSub = findViewById(R.id.tvBalanceSub);
        tvLastUpdate = findViewById(R.id.tvLastUpdate);
        btnRefreshBalance = findViewById(R.id.btnRefreshBalance);

        tvInfoId = findViewById(R.id.tvInfoId);
        tvInfoEmail = findViewById(R.id.tvInfoEmail);
        tvInfoRef = findViewById(R.id.tvInfoRef);
        tvInfoRole = findViewById(R.id.tvInfoRole);
        tvInfoStatus = findViewById(R.id.tvInfoStatus);
        tvInfoCreated = findViewById(R.id.tvInfoCreated);

        tvAccountsSub = findViewById(R.id.tvAccountsSub);
        llAccountsList = findViewById(R.id.llAccountsList);

        tvSpoofProfile = findViewById(R.id.tvSpoofProfile);
        btnSelectProfile = findViewById(R.id.btnSelectProfile);

        etUrl = findViewById(R.id.etUrl);
        btnGoUrl = findViewById(R.id.btnGoUrl);

        navDashboard = findViewById(R.id.navDashboard);
        navWeb = findViewById(R.id.navWeb);
        ivNavDashboard = findViewById(R.id.ivNavDashboard);
        ivNavWeb = findViewById(R.id.ivNavWeb);
        navDashboardLabel = findViewById(R.id.navDashboardLabel);
        navWebLabel = findViewById(R.id.navWebLabel);

        webView = findViewById(R.id.webview);
        webView.setBackgroundColor(Color.WHITE);

        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        s.setSupportMultipleWindows(false);

        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        cm.setAcceptThirdPartyCookies(webView, true);

        spoofIndex = getSavedProfileIndex();
        if (spoofIndex < 0 || spoofIndex >= DeviceSpoof.size()) spoofIndex = 0;
        spoofProfile = DeviceSpoof.get(spoofIndex);

        detectRealChromeVersion();
        spoofSeed = getInstallSeed() + spoofIndex * 97;
        rebuildSpoofUa();
        updateSpoofLabel();

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onConsoleMessage(android.webkit.ConsoleMessage cm) {
                dlog("console: " + cm.message() + " @ " + cm.sourceId() + ":" + cm.lineNumber());
                return true;
            }
        });
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                if (request == null || !request.isForMainFrame()) return null;
                String method = request.getMethod();
                if (method != null && !method.equalsIgnoreCase("GET")) return null;
                Uri uri = request.getUrl();
                if (uri == null) return null;
                String scheme = uri.getScheme();
                if (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme)) return null;
                try {
                    dlog("main-frame GET: " + uri);
                    return interceptMainFrame(uri.toString(), request);
                } catch (Exception e) {
                    return null;
                }
            }

            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
                dlog("onPageStarted: " + url);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest req, android.webkit.WebResourceError err) {
                if (req != null && req.isForMainFrame()) {
                    dlog("ERR " + req.getUrl() + " :: " + err.getDescription());
                }
            }

            @Override
            public void onReceivedHttpError(WebView view, WebResourceRequest req, WebResourceResponse resp) {
                if (req != null && req.isForMainFrame()) {
                    dlog("HTTPERR " + req.getUrl() + " :: " + resp.getStatusCode());
                }
            }

            @Override
            public void doUpdateVisitedHistory(WebView view, String url, boolean isReload) {
                if (etUrl != null && url != null && !url.equals("about:blank")) {
                    etUrl.setText(url);
                }
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                if (etUrl != null && url != null && !url.equals("about:blank")) {
                    etUrl.setText(url);
                }
                DeviceSpoof.inject(view, spoofProfile, spoofSeed, realChromeFull, realChromeMajor);
                if (url != null && url.contains("pr.social")) {
                    injectBottomNavFix(view);
                    if (hasTokenCookie()) {
                        String cookies = getCookies();
                        if (!cookies.equals(lastAutoRefreshCookie)) {
                            lastAutoRefreshCookie = cookies;
                            refreshDashboard(false);
                        }
                    } else {
                        lastAutoRefreshCookie = null;
                        if (loggedIn) {
                            runOnUiThread(() -> showNotLogged(false));
                        }
                    }
                }
            }
        });

        navDashboard.setOnClickListener(v -> switchTab(0));
        navWeb.setOnClickListener(v -> switchTab(1));
        btnRefreshBalance.setOnClickListener(v -> refreshDashboard(true));
        findViewById(R.id.btnOpenWeb).setOnClickListener(v -> switchTab(1));
        btnSelectProfile.setOnClickListener(v -> showSelectProfileDialog());
        btnGoUrl.setOnClickListener(v -> loadFromUrlBar());
        etUrl.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_GO
                    || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                loadFromUrlBar();
                return true;
            }
            return false;
        });

        switchTab(0);
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            try {
                webView.loadUrl("about:blank");
                webView.stopLoading();
                webView.setWebChromeClient(null);
                webView.setWebViewClient(new WebViewClient());
                webView.destroy();
            } catch (Exception ignored) {}
            webView = null;
        }
        super.onDestroy();
    }

    private int getSavedProfileIndex() {
        SharedPreferences sp = getSharedPreferences("prsocial", MODE_PRIVATE);
        return sp.getInt("device_index", 0);
    }

    private void saveProfileIndex(int idx) {
        SharedPreferences sp = getSharedPreferences("prsocial", MODE_PRIVATE);
        sp.edit().putInt("device_index", idx).apply();
    }

    private void loadFromUrlBar() {
        if (etUrl == null || webView == null) return;
        String raw = etUrl.getText().toString().trim();
        if (raw.isEmpty()) return;
        String url = raw;
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://" + url;
        }
        etUrl.clearFocus();
        webView.loadUrl(url, buildClientHintHeaders());
    }

    private WebResourceResponse interceptMainFrame(String urlStr, WebResourceRequest request) {
        String currentUrl = urlStr;
        String referer = null;

        for (int hop = 0; hop < MAX_REDIRECT_HOPS; hop++) {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(currentUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(15000);
                conn.setInstanceFollowRedirects(false);

                conn.setRequestProperty("User-Agent", spoofUa);
                conn.setRequestProperty("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8");
                conn.setRequestProperty("Accept-Language", "id-ID,id;q=0.9,en-US;q=0.8,en;q=0.7");
                if (hop == 0) {
                    conn.setRequestProperty("Upgrade-Insecure-Requests", "1");
                    conn.setRequestProperty("Sec-Fetch-User", "?1");
                }
                conn.setRequestProperty("Sec-Fetch-Site", secFetchSite(referer, currentUrl));
                conn.setRequestProperty("Sec-Fetch-Mode", "navigate");
                conn.setRequestProperty("Sec-Fetch-Dest", "document");
                conn.setRequestProperty("Sec-CH-UA-Mobile", "?1");
                conn.setRequestProperty("Sec-CH-UA-Platform", "\"Android\"");
                conn.setRequestProperty("Sec-CH-UA-Platform-Version", "\"" + spoofProfile.platformVersion() + "\"");
                conn.setRequestProperty("Sec-CH-UA-Model", "\"" + spoofProfile.model + "\"");
                conn.setRequestProperty("Sec-CH-UA", "\"Not)A;Brand\";v=\"24\", \"Chromium\";v=\"" + realChromeMajor + "\", \"Google Chrome\";v=\"" + realChromeMajor + "\"");
                conn.setRequestProperty("Sec-CH-UA-Full-Version-List", "\"Not)A;Brand\";v=\"24.0.0.0\", \"Chromium\";v=\"" + realChromeFull + "\", \"Google Chrome\";v=\"" + realChromeFull + "\"");
                if (referer != null) {
                    conn.setRequestProperty("Referer", referer);
                }

                String cookies = CookieManager.getInstance().getCookie(currentUrl);
                if (cookies != null && !cookies.isEmpty()) {
                    conn.setRequestProperty("Cookie", cookies);
                }

                int code = conn.getResponseCode();
                String reason = conn.getResponseMessage();
                dlog("hop " + hop + " " + currentUrl + " => " + code + " loc=" + conn.getHeaderField("Location"));
                Map<String, List<String>> rawHeaders = conn.getHeaderFields();
                Map<String, String> respHeaders = new HashMap<>();

                if (rawHeaders != null) {
                    for (Map.Entry<String, List<String>> e : rawHeaders.entrySet()) {
                        String k = e.getKey();
                        if (k == null) continue;
                        String kl = k.toLowerCase(Locale.US);
                        if (kl.equals("set-cookie")) {
                            for (String v : e.getValue()) {
                                CookieManager.getInstance().setCookie(currentUrl, v);
                            }
                            CookieManager.getInstance().flush();
                            try { Thread.sleep(30); } catch (InterruptedException ignored) {}
                            continue;
                        }
                        if (kl.equals("content-security-policy")
                                || kl.equals("content-security-policy-report-only")
                                || kl.equals("content-length")
                                || kl.equals("content-encoding")
                                || kl.equals("transfer-encoding")) {
                            continue;
                        }
                        if (e.getValue() != null && !e.getValue().isEmpty()) {
                            respHeaders.put(k, e.getValue().get(0));
                        }
                    }
                }

                if (code >= 300 && code < 400) {
                    String loc = conn.getHeaderField("Location");
                    if (loc != null && !loc.isEmpty()) {
                        URL nextUrl = resolveUrl(currentUrl, loc);
                        conn.disconnect();
                        conn = null;
                        if (nextUrl == null) return null;
                        String nextStr = nextUrl.toString();
                        String nextScheme = nextUrl.getProtocol();
                        if (!"http".equalsIgnoreCase(nextScheme) && !"https".equalsIgnoreCase(nextScheme)) {
                            return null;
                        }
                        referer = currentUrl;
                        currentUrl = nextStr;
                        continue;
                    }
                    conn.disconnect();
                    return new WebResourceResponse("text/html", "utf-8", code,
                            reason != null ? reason : "Redirect", respHeaders,
                            new ByteArrayInputStream(new byte[0]));
                }

                byte[] body = readResponseBody(conn, code);
                String contentEncoding = conn.getContentEncoding();
                conn.disconnect();
                conn = null;

                String ctHeader = null;
                for (Map.Entry<String, String> e : respHeaders.entrySet()) {
                    if (e.getKey().equalsIgnoreCase("content-type")) {
                        ctHeader = e.getValue();
                        break;
                    }
                }
                if (ctHeader == null) ctHeader = "text/html";
                String mime = ctHeader.split(";")[0].trim();
                String charset = "utf-8";
                if (ctHeader.toLowerCase(Locale.US).contains("charset=")) {
                    String[] parts = ctHeader.split("charset=");
                    if (parts.length > 1) {
                        charset = parts[1].split(";")[0].trim();
                    }
                }

                boolean challenge = isChallengeUrl(currentUrl);
                if (challenge) {
                    dlog("challenge page (skip inject): " + currentUrl);
                }
                if (!challenge && code == 200 && mime.contains("html")) {
                    String html = new String(body, charset);

                    String spoofScript = "";
                    try {
                        String js = DeviceSpoof.buildMainSpoof(spoofProfile, spoofSeed, realChromeFull, realChromeMajor);
                        if (js != null) spoofScript = "<script>" + js + "</script>";
                    } catch (Exception ignored) {}

                    html = html.replaceAll(
                            "(?i)http-equiv\\s*=\\s*[\"']Content-Security-Policy[\"']",
                            "http-equiv=\"X-Disabled-CSP\"");
                    html = html.replaceAll(
                            "(?i)http-equiv\\s*=\\s*[\"']Content-Security-Policy-Report-Only[\"']",
                            "http-equiv=\"X-Disabled-CSP-RO\"");

                    if (!spoofScript.isEmpty()) {
                        int headIdx = html.toLowerCase(Locale.US).indexOf("<head");
                        if (headIdx >= 0) {
                            int headClose = html.indexOf('>', headIdx);
                            if (headClose >= 0) {
                                html = html.substring(0, headClose + 1)
                                        + spoofScript
                                        + html.substring(headClose + 1);
                            } else {
                                html = spoofScript + html;
                            }
                        } else {
                            int bodyIdx = html.toLowerCase(Locale.US).indexOf("<body");
                            if (bodyIdx >= 0) {
                                html = html.substring(0, bodyIdx) + spoofScript + html.substring(bodyIdx);
                            } else {
                                html = spoofScript + html;
                            }
                        }
                    }
                    body = html.getBytes(charset);
                }

                return new WebResourceResponse(mime, charset, code,
                        reason != null ? reason : "OK", respHeaders,
                        new ByteArrayInputStream(body));

            } catch (Exception e) {
                if (conn != null) conn.disconnect();
                return null;
            }
        }
        return null;
    }

    private void dlog(String msg) {
        Log.d("PRWeb", msg);
        try {
            java.io.File f = new java.io.File(getExternalFilesDir(null), "prweb.log");
            java.io.FileWriter w = new java.io.FileWriter(f, true);
            w.write(new java.text.SimpleDateFormat("HH:mm:ss", Locale.US).format(new java.util.Date())
                    + " " + msg + "\n");
            w.close();
        } catch (Exception ignored) {}
    }

    private boolean isChallengeUrl(String u) {
        if (u == null) return false;
        String l = u.toLowerCase(Locale.US);
        return l.contains("captcha") || l.contains("challenge")
                || l.contains("/cdn-cgi/") || l.contains("turnstile")
                || l.contains("recaptcha");
    }

    private String secFetchSite(String prev, String cur) {
        if (prev == null) return "none";
        try {
            String h1 = new URL(prev).getHost();
            String h2 = new URL(cur).getHost();
            return (h1 != null && h1.equalsIgnoreCase(h2)) ? "same-origin" : "cross-site";
        } catch (Exception e) {
            return "cross-site";
        }
    }

    private URL resolveUrl(String base, String location) {
        try {
            return new URL(new URL(base), location);
        } catch (Exception e) {
            return null;
        }
    }

    private byte[] readResponseBody(HttpURLConnection conn, int code) throws IOException {
        InputStream is = (code >= 200 && code < 400) ? conn.getInputStream() : conn.getErrorStream();
        if (is == null) return new byte[0];

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        try {
            while ((n = is.read(buf)) != -1) baos.write(buf, 0, n);
        } finally {
            try { is.close(); } catch (IOException ignored) {}
        }
        byte[] data = baos.toByteArray();

        String encoding = conn.getContentEncoding();
        if (encoding != null && !encoding.isEmpty()) {
            String enc = encoding.toLowerCase(Locale.US);
            try {
                if (enc.contains("gzip")) {
                    try (GZIPInputStream gz = new GZIPInputStream(new ByteArrayInputStream(data))) {
                        ByteArrayOutputStream out = new ByteArrayOutputStream();
                        while ((n = gz.read(buf)) != -1) out.write(buf, 0, n);
                        data = out.toByteArray();
                    }
                } else if (enc.contains("deflate")) {
                    try (InflaterInputStream inf = new InflaterInputStream(new ByteArrayInputStream(data))) {
                        ByteArrayOutputStream out = new ByteArrayOutputStream();
                        while ((n = inf.read(buf)) != -1) out.write(buf, 0, n);
                        data = out.toByteArray();
                    }
                }
            } catch (IOException ignored) {}
        }
        return data;
    }

    private int getInstallSeed() {
        SharedPreferences sp = getSharedPreferences("prsocial", MODE_PRIVATE);
        int v = sp.getInt("install_seed", 0);
        if (v == 0) {
            v = 1000 + new Random().nextInt(800000);
            sp.edit().putInt("install_seed", v).apply();
        }
        return v;
    }

    private void detectRealChromeVersion() {
        try {
            String ua = WebSettings.getDefaultUserAgent(this);
            Matcher m = Pattern.compile("Chrome/([0-9.]+)").matcher(ua);
            if (m.find()) {
                realChromeFull = m.group(1);
                try {
                    realChromeMajor = Integer.parseInt(realChromeFull.split("\\.")[0]);
                } catch (Exception ignored) {}
            }
        } catch (Exception ignored) {}
    }

    private void rebuildSpoofUa() {
        spoofUa = DeviceSpoof.buildUa(spoofProfile, realChromeFull);
        webView.getSettings().setUserAgentString(spoofUa);
    }

    private void updateSpoofLabel() {
        tvSpoofProfile.setText("Profil [" + (spoofIndex + 1) + "/" + DeviceSpoof.size() + "]: "
                + spoofProfile.label + " (Android " + spoofProfile.android
                + ", Chrome " + realChromeFull + ")");
    }

    private void showSelectProfileDialog() {
        final String[] items = new String[DeviceSpoof.size()];
        for (int i = 0; i < items.length; i++) {
            DeviceProfile d = DeviceSpoof.PROFILES[i];
            items[i] = d.label + " — Android " + d.android + " (" + d.screenW + "x" + d.screenH + ")";
        }
        new AlertDialog.Builder(this)
                .setTitle("Pilih Perangkat")
                .setSingleChoiceItems(items, spoofIndex, (dialog, which) -> {
                    spoofIndex = which;
                    saveProfileIndex(spoofIndex);
                    spoofProfile = DeviceSpoof.get(spoofIndex);
                    spoofSeed = getInstallSeed() + spoofIndex * 97;
                    rebuildSpoofUa();
                    DeviceSpoof.inject(webView, spoofProfile, spoofSeed, realChromeFull, realChromeMajor);
                    updateSpoofLabel();
                    Toast.makeText(this, "Profil disimpan: " + spoofProfile.label, Toast.LENGTH_SHORT).show();
                    if (currentTab == 1 && webView.getUrl() != null) {
                        webView.reload();
                    }
                    dialog.dismiss();
                })
                .setNegativeButton("Tutup", null)
                .show();
    }

    private Map<String, String> buildClientHintHeaders() {
        Map<String, String> h = new HashMap<>();
        h.put("Accept-Language", "id-ID,id;q=0.9,en-US;q=0.8,en;q=0.7");
        h.put("Sec-CH-UA-Mobile", "?1");
        h.put("Sec-CH-UA-Platform", "\"Android\"");
        h.put("Sec-CH-UA-Platform-Version", "\"" + spoofProfile.platformVersion() + "\"");
        h.put("Sec-CH-UA-Model", "\"" + spoofProfile.model + "\"");
        h.put("Sec-CH-UA", "\"Not)A;Brand\";v=\"24\", \"Chromium\";v=\"" + realChromeMajor
                + "\", \"Google Chrome\";v=\"" + realChromeMajor + "\"");
        h.put("Sec-CH-UA-Full-Version-List", "\"Not)A;Brand\";v=\"24.0.0.0\", \"Chromium\";v=\""
                + realChromeFull + "\", \"Google Chrome\";v=\"" + realChromeFull + "\"");
        return h;
    }

    private void setupWindowSystemBars() {
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(true);
        }
        getWindow().setStatusBarColor(Color.parseColor("#F8FAFC"));
        getWindow().setNavigationBarColor(Color.parseColor("#FFFFFF"));
        int flags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if (Build.VERSION.SDK_INT >= 26) {
            flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        }
        getWindow().getDecorView().setSystemUiVisibility(flags);
    }

    private void switchTab(int tab) {
        currentTab = tab;
        dashboardScroll.setVisibility(tab == 0 ? View.VISIBLE : View.GONE);
        webContainer.setVisibility(tab == 1 ? View.VISIBLE : View.GONE);
        updateNavColors();

        if (tab == 1) {
            if (!webLoaded) {
                webLoaded = true;
                if (etUrl != null) etUrl.setText("https://pr.social/");
                webView.loadUrl("https://pr.social/", buildClientHintHeaders());
            }
            webView.postDelayed(() -> injectBottomNavFix(webView), 200);
            webView.postDelayed(() -> injectBottomNavFix(webView), 800);
        } else {
            refreshDashboard(false);
        }
    }

    private void updateNavColors() {
        boolean dashActive = currentTab == 0;
        navDashboard.setSelected(dashActive);
        navWeb.setSelected(!dashActive);
        int active = Color.parseColor("#1D4ED8");
        int inactive = Color.parseColor("#64748B");
        ivNavDashboard.setColorFilter(dashActive ? active : inactive);
        ivNavWeb.setColorFilter(!dashActive ? active : inactive);
        navDashboardLabel.setTextColor(dashActive ? active : inactive);
        navWebLabel.setTextColor(!dashActive ? active : inactive);
    }

    private void injectBottomNavFix(WebView view) {
        String js =
            "(function(){"
            + "if(window.__prSocialDockInstalled){if(window.__prSocialDock)window.__prSocialDock();return;}"
            + "window.__prSocialDockInstalled=true;"
            + "function hasModalOpen(){"
            + "  try{"
            + "    var sel='[role=\"dialog\"],[aria-modal=\"true\"],[data-state=\"open\"],[data-headlessui-state=\"open\"],dialog[open]';"
            + "    var ds=document.querySelectorAll(sel);"
            + "    for(var i=0;i<ds.length;i++){var d=ds[i];var r=d.getBoundingClientRect();if(r.width>0&&r.height>window.innerHeight*0.15)return true;}"
            + "    var els=document.querySelectorAll('div,section,aside');"
            + "    for(var j=0;j<els.length;j++){"
            + "      var e=els[j];if(e.getAttribute('data-pr-docked')==='1')continue;"
            + "      var cs=getComputedStyle(e);var z=parseInt(cs.zIndex||'0',10);"
            + "      if((cs.position==='fixed'||cs.position==='absolute')&&z>=40){"
            + "        var rr=e.getBoundingClientRect();"
            + "        if(rr.width>window.innerWidth*0.75&&rr.height>120&&rr.bottom>window.innerHeight*0.55)return true;"
            + "      }"
            + "    }"
            + "  }catch(e){}"
            + "  return false;"
            + "}"
            + "function clearBlock(el){"
            + "  var p=el.parentElement;"
            + "  while(p&&p!==document.documentElement){"
            + "    var cs=getComputedStyle(p);"
            + "    if(cs.transform&&cs.transform!=='none')p.style.setProperty('transform','none','important');"
            + "    if(cs.translate&&cs.translate!=='none')p.style.setProperty('translate','none','important');"
            + "    if(cs.scale&&cs.scale!=='none')p.style.setProperty('scale','none','important');"
            + "    if(cs.rotate&&cs.rotate!=='none')p.style.setProperty('rotate','none','important');"
            + "    if(cs.perspective&&cs.perspective!=='none')p.style.setProperty('perspective','none','important');"
            + "    if(cs.filter&&cs.filter!=='none')p.style.setProperty('filter','none','important');"
            + "    p=p.parentElement;"
            + "  }"
            + "}"
            + "function dock(){"
            + "  try{"
            + "    var modal=hasModalOpen();"
            + "    var metas=document.querySelectorAll('meta[name=\"viewport\"]');"
            + "    for(var i=0;i<metas.length;i++){var c=metas[i].getAttribute('content')||'';if(c.indexOf('viewport-fit')>=0)metas[i].setAttribute('content',c.replace(/viewport-fit\\s*=\\s*[^,\\s]+/gi,''));}"
            + "    var w=window.innerWidth;var els=document.querySelectorAll('nav,div,ul,footer');var best=null,bestArea=1e18;"
            + "    for(var j=0;j<els.length;j++){"
            + "      var el=els[j];var t=(el.innerText||'');"
            + "      if(t.indexOf('Beranda')>=0&&t.indexOf('Tugas')>=0&&(t.indexOf('Dompet')>=0||t.indexOf('Lainnya')>=0)){"
            + "        var r=el.getBoundingClientRect();"
            + "        if(r.width>w*0.8&&r.height>=36&&r.height<=140){var a=r.width*r.height;if(a<bestArea){bestArea=a;best=el;}}"
            + "      }"
            + "    }"
            + "    if(!best)return;"
            + "    if(modal){if(best.getAttribute('data-pr-docked')==='1')best.style.setProperty('z-index','1','important');return;}"
            + "    if(best.getAttribute('data-pr-docked')==='1'&&best.style.position==='fixed'&&best.style.bottom==='0px'&&best.style.zIndex==='20')return;"
            + "    best.setAttribute('data-pr-docked','1');clearBlock(best);"
            + "    best.style.setProperty('position','fixed','important');"
            + "    best.style.setProperty('bottom','0px','important');"
            + "    best.style.setProperty('left','0px','important');"
            + "    best.style.setProperty('right','0px','important');"
            + "    best.style.setProperty('margin-bottom','0px','important');"
            + "    best.style.setProperty('transform','none','important');"
            + "    best.style.setProperty('z-index','20','important');"
            + "    var par=best.parentElement;"
            + "    if(par&&par!==document.body){par.style.setProperty('padding-bottom','0px','important');par.style.setProperty('margin-bottom','0px','important');}"
            + "  }catch(e){}"
            + "}"
            + "window.__prSocialDock=dock;"
            + "dock();"
            + "setTimeout(dock,100);setTimeout(dock,400);setTimeout(dock,1000);setTimeout(dock,2500);"
            + "try{var mo=new MutationObserver(function(){if(window.__dockTimer)return;window.__dockTimer=setTimeout(function(){window.__dockTimer=null;dock();},150);});mo.observe(document.body||document.documentElement,{childList:true,subtree:true});}catch(e){}"
            + "document.addEventListener('click',function(){setTimeout(dock,200);setTimeout(dock,700);},true);"
            + "window.addEventListener('popstate',function(){setTimeout(dock,200);});"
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
        return TOKEN_COOKIE_PATTERN.matcher(getCookies()).find();
    }

    private void updateIdrDisplay() {
        if (tvBalanceIdr == null) return;
        if (currentBalanceUsd <= 0 || usdIdrRate <= 0) {
            tvBalanceIdr.setVisibility(View.GONE);
            return;
        }
        double idr = currentBalanceUsd * usdIdrRate;
        String idrStr = String.format(Locale.US, "%,.0f", idr).replace(',', '.');
        String rateStr = String.format(Locale.US, "%,.0f", usdIdrRate).replace(',', '.');
        tvBalanceIdr.setVisibility(View.VISIBLE);
        tvBalanceIdr.setText("≈ Rp" + idrStr + "  •  1 USD = Rp" + rateStr);
    }

    private void refreshDashboard(boolean manual) {
        manualFetch = manual;
        if (!hasTokenCookie()) { showNotLogged(manual); return; }
        if (isFetching && !manual) return;
        isFetching = true;
        if (manual) btnRefreshBalance.setText("Memuat...");

        final String cookies = getCookies();
        final String ua = spoofUa;
        final boolean forceRate = manual;

        new Thread(() -> {
            double r = RateHelper.fetchUsdIdr(MainActivity.this, forceRate);
            if (r > 0) {
                usdIdrRate = r;
                runOnUiThread(() -> updateIdrDisplay());
            }
        }).start();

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
                conn.setRequestProperty("User-Agent", ua);
                conn.setRequestProperty("Accept", "*/*");
                conn.setRequestProperty("Referer", "https://pr.social/profile");
                conn.setRequestProperty("x-requested-with", "mark.via.gp");
                conn.setRequestProperty("pragma", "no-cache");
                conn.setRequestProperty("cache-control", "no-cache");
                conn.setRequestProperty("Sec-CH-UA-Platform", "\"Android\"");
                conn.setRequestProperty("Sec-CH-UA-Mobile", "?1");
                conn.setRequestProperty("Sec-CH-UA-Model", "\"" + spoofProfile.model + "\"");
                conn.setRequestProperty("Sec-CH-UA-Platform-Version", "\"" + spoofProfile.platformVersion() + "\"");
                conn.setRequestProperty("Sec-CH-UA", "\"Not)A;Brand\";v=\"24\", \"Chromium\";v=\"" + realChromeMajor + "\", \"Google Chrome\";v=\"" + realChromeMajor + "\"");
                conn.setRequestProperty("Sec-CH-UA-Full-Version-List", "\"Not)A;Brand\";v=\"24.0.0.0\", \"Chromium\";v=\"" + realChromeFull + "\", \"Google Chrome\";v=\"" + realChromeFull + "\"");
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

        new Thread(() -> fetchConnectedAccounts(cookies, ua)).start();
    }

    private void fetchConnectedAccounts(String cookies, String ua) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL("https://pr.social/tasks");
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(15000);
            conn.setInstanceFollowRedirects(true);

            conn.setRequestProperty("Cookie", cookies);
            conn.setRequestProperty("User-Agent", ua);
            conn.setRequestProperty("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8");
            conn.setRequestProperty("Accept-Language", "id-ID,id;q=0.9,en-US;q=0.8,en;q=0.7");
            conn.setRequestProperty("x-requested-with", "mark.via.gp");
            conn.setRequestProperty("Sec-CH-UA-Platform", "\"Android\"");
            conn.setRequestProperty("Sec-CH-UA-Mobile", "?1");
            conn.setRequestProperty("Sec-CH-UA-Model", "\"" + spoofProfile.model + "\"");
            conn.setRequestProperty("Sec-CH-UA-Platform-Version", "\"" + spoofProfile.platformVersion() + "\"");
            conn.setRequestProperty("Sec-CH-UA", "\"Not)A;Brand\";v=\"24\", \"Chromium\";v=\"" + realChromeMajor + "\", \"Google Chrome\";v=\"" + realChromeMajor + "\"");
            conn.setRequestProperty("Sec-CH-UA-Full-Version-List", "\"Not)A;Brand\";v=\"24.0.0.0\", \"Chromium\";v=\"" + realChromeFull + "\", \"Google Chrome\";v=\"" + realChromeFull + "\"");

            if (conn.getResponseCode() != 200) return;

            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
            }

            String html = sb.toString();
            Matcher m = Pattern.compile("id=[\"']cab-data[\"'][^>]*>(.*?)</script>", Pattern.DOTALL)
                    .matcher(html);
            if (!m.find()) return;

            JSONObject root = new JSONObject(m.group(1));
            JSONObject page = root.optJSONObject("page");
            if (page == null) return;

            JSONArray accounts = page.optJSONArray("accounts");
            JSONObject limits = page.optJSONObject("account_limits");

            runOnUiThread(() -> renderAccounts(accounts, limits));
        } catch (Exception ignored) {
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private String prettyPlatform(String p) {
        if (p == null) return "-";
        String pl = p.toLowerCase(Locale.US);
        if (pl.equals("twitter")) return "X (Twitter)";
        if (pl.equals("tiktok")) return "TikTok";
        if (pl.equals("youtube")) return "YouTube";
        if (pl.equals("instagram")) return "Instagram";
        if (pl.equals("facebook")) return "Facebook";
        if (pl.equals("github")) return "GitHub";
        if (pl.equals("discord")) return "Discord";
        if (pl.equals("telegram")) return "Telegram";
        if (pl.equals("linkedin")) return "LinkedIn";
        if (pl.equals("snapchat")) return "Snapchat";
        if (pl.equals("reddit")) return "Reddit";
        if (pl.equals("threads")) return "Threads";
        if (pl.equals("pinterest")) return "Pinterest";
        if (pl.equals("soundcloud")) return "SoundCloud";
        if (pl.equals("spotify")) return "Spotify";
        if (pl.equals("vkontakte")) return "VK";
        if (pl.equals("odnoklassniki")) return "OK";
        if (pl.equals("bilibili")) return "Bilibili";
        if (pl.equals("twitch")) return "Twitch";
        if (pl.equals("quora")) return "Quora";
        if (pl.equals("bluesky")) return "Bluesky";
        if (pl.equals("lemon8")) return "Lemon8";
        return pl.substring(0, 1).toUpperCase(Locale.US) + pl.substring(1);
    }

    private void renderAccounts(JSONArray accounts, JSONObject limits) {
        if (llAccountsList == null || accountsCard == null) return;
        llAccountsList.removeAllViews();
        accountsCard.setVisibility(View.VISIBLE);

        int count = accounts != null ? accounts.length() : 0;
        StringBuilder sub = new StringBuilder();
        sub.append(count).append(" akun terhubung");
        if (limits != null && limits.length() > 0) {
            sub.append(" • batas: ");
            Iterator<String> it = limits.keys();
            boolean first = true;
            while (it.hasNext()) {
                String k = it.next();
                int lim = limits.optInt(k, 0);
                if (!first) sub.append(", ");
                sub.append(prettyPlatform(k)).append(" ").append(lim);
                first = false;
            }
        }
        tvAccountsSub.setText(sub.toString());

        if (count == 0) {
            TextView empty = new TextView(this);
            empty.setText("Belum ada akun media sosial yang terhubung.");
            empty.setTextSize(12f);
            empty.setTextColor(Color.parseColor("#64748B"));
            empty.setPadding(0, dp(8), 0, 0);
            llAccountsList.addView(empty);
            return;
        }

        for (int i = 0; i < accounts.length(); i++) {
            JSONObject a = accounts.optJSONObject(i);
            if (a == null) continue;
            String platform = prettyPlatform(a.optString("platform", "-"));
            String username = a.optString("username", "-");
            String state = a.optString("state", "-");
            boolean current = a.optBoolean("current", false);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, dp(10), 0, dp(10));
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);

            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            texts.setLayoutParams(tlp);

            TextView tvName = new TextView(this);
            tvName.setText(platform + (current ? "  •  Utama" : ""));
            tvName.setTextSize(13f);
            tvName.setTypeface(Typeface.DEFAULT_BOLD);
            tvName.setTextColor(Color.parseColor("#0F172A"));
            texts.addView(tvName);

            TextView tvUser = new TextView(this);
            tvUser.setText("@" + username);
            tvUser.setTextSize(12f);
            tvUser.setTextColor(Color.parseColor("#64748B"));
            texts.addView(tvUser);

            row.addView(texts);

            TextView tvState = new TextView(this);
            String stateLabel;
            if (state.equalsIgnoreCase("ok")) stateLabel = "Aktif";
            else if (state.equalsIgnoreCase("banned")) stateLabel = "Diblokir";
            else if (state.equalsIgnoreCase("error")) stateLabel = "Error";
            else stateLabel = state;

            tvState.setText(stateLabel);
            tvState.setTextSize(11f);
            tvState.setTypeface(Typeface.DEFAULT_BOLD);
            if (state.equalsIgnoreCase("ok")) {
                tvState.setBackgroundResource(R.drawable.bg_badge_ok);
                tvState.setTextColor(Color.parseColor("#047857"));
            } else if (state.equalsIgnoreCase("banned") || state.equalsIgnoreCase("error")) {
                tvState.setBackgroundResource(R.drawable.bg_badge_bad);
                tvState.setTextColor(Color.parseColor("#B91C1C"));
            } else {
                tvState.setBackgroundResource(R.drawable.bg_badge_neutral);
                tvState.setTextColor(Color.parseColor("#475569"));
            }
            tvState.setPadding(dp(9), dp(4), dp(9), dp(4));
            row.addView(tvState);

            llAccountsList.addView(row);

            if (i < accounts.length() - 1) {
                View divider = new View(this);
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
                divider.setLayoutParams(dlp);
                divider.setBackgroundColor(Color.parseColor("#F1F5F9"));
                llAccountsList.addView(divider);
            }
        }
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private String localizeStatus(String status) {
        if (status == null) return "-";
        if (status.equalsIgnoreCase("active")) return "Aktif";
        if (status.equalsIgnoreCase("banned")) return "Diblokir";
        if (status.equalsIgnoreCase("suspended")) return "Ditangguhkan";
        if (status.equalsIgnoreCase("pending")) return "Menunggu";
        return status;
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
            final String status = localizeStatus(user.optString("status", "-"));
            final int userId = user.optInt("id", 0);
            final String email = user.optString("email", "-");
            final String refCode = user.optString("ref_code", "-");
            final String role = user.optString("role", "-");
            String created = user.optString("created_at", "-");
            if (created.length() >= 16) created = created.substring(0, 16).replace("T", " ");
            final String createdFinal = created;
            final String timeNow = new SimpleDateFormat("HH:mm", Locale.US).format(new Date());

            runOnUiThread(() -> {
                loggedIn = true;
                currentBalanceUsd = balance;
                tvUsername.setText(username);
                tvUserSub.setText((verified ? "Terverifikasi" : "Belum verifikasi") + " • " + status + (trusted ? " • Terpercaya" : ""));
                tvBalance.setText(String.format(Locale.US, "$%.4f", balance));
                tvBalanceSub.setText("ID " + userId + " • " + role);
                tvLastUpdate.setText("Diperbarui " + timeNow);
                tvInfoId.setText(String.valueOf(userId));
                tvInfoEmail.setText(email);
                tvInfoRef.setText(refCode);
                tvInfoRole.setText(role);
                tvInfoStatus.setText(status + (trusted ? " • Terpercaya" : ""));
                tvInfoCreated.setText(createdFinal);
                notLoggedCard.setVisibility(View.GONE);
                infoCard.setVisibility(View.VISIBLE);
                btnRefreshBalance.setText("Refresh");
                updateIdrDisplay();
                isFetching = false;
                manualFetch = false;
                if (manual) Toast.makeText(MainActivity.this, "Saldo diperbarui", Toast.LENGTH_SHORT).show();
            });
        } catch (Exception e) {
            runOnUiThread(() -> showError("Gagal membaca data", manual));
        }
    }

    private void showNotLogged(boolean manual) {
        loggedIn = false;
        isFetching = false;
        manualFetch = false;
        currentBalanceUsd = 0;
        tvUsername.setText("Belum Login");
        tvUserSub.setText("Masuk melalui tab PR.Social");
        tvBalance.setText("$0.0000");
        tvBalanceSub.setText(manual ? "Silakan login terlebih dahulu" : "");
        tvLastUpdate.setText("");
        notLoggedCard.setVisibility(View.VISIBLE);
        infoCard.setVisibility(View.GONE);
        accountsCard.setVisibility(View.GONE);
        btnRefreshBalance.setText("Refresh");
        updateIdrDisplay();
        if (manual) Toast.makeText(this, "Anda belum login. Silakan login di tab PR.Social.", Toast.LENGTH_SHORT).show();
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
            if (webView != null && webView.canGoBack()) webView.goBack();
            else switchTab(0);
        } else super.onBackPressed();
    }
}
