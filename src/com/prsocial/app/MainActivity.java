package com.prsocial.app;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private WebView webView;

    private static final String UA =
        "Mozilla/5.0 (Linux; Android 15; 2410FPCC5G Build/AP3A.240905.015.A2) " +
        "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.8154.107 Mobile Safari/537.36";

    private static final String DASHBOARD_HTML =
        "<div style='display:flex;justify-content:space-between;align-items:center;'>" +
          "<span>👤 <span id='pr-user'>-</span></span>" +
          "<span>💰 $<span id='pr-balance'>0.00</span></span>" +
        "</div>" +
        "<div style='margin-top:8px;display:flex;gap:8px;flex-wrap:wrap;'>" +
          "<button onclick='PRSocialBridge.checkBalance()'>🔄 Cek Saldo</button>" +
          "<button onclick=\"location.href='https://pr.social/profile'\">👤 Profile</button>" +
          "<button onclick=\"location.href='https://pr.social/'\">🏠 Home</button>" +
          "<button onclick=\"location.href='https://pr.social/tasks'\">📋 Tasks</button>" +
        "</div>";

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        webView = findViewById(R.id.webview);

        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setUserAgentString(UA);

        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        cm.setAcceptThirdPartyCookies(webView, true);

        webView.addJavascriptInterface(new Bridge(), "PRSocialBridge");
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                if (url != null && url.contains("pr.social")) {
                    injectDashboard(view);
                }
            }
        });
        webView.loadUrl("https://pr.social/profile");
    }

    private void injectDashboard(WebView view) {
        String js =
            "(function(){" +
              "var old=document.getElementById('pr-dashboard');" +
              "if(old) old.remove();" +
              "var d=document.createElement('div');" +
              "d.id='pr-dashboard';" +
              "d.style.cssText='position:fixed;bottom:0;left:0;right:0;z-index:99999;" +
                "background:#1a1a2e;color:#fff;padding:12px;font-family:sans-serif;" +
                "box-shadow:0 -2px 8px rgba(0,0,0,.3);';" +
              "d.innerHTML=" + JSONObject.quote(DASHBOARD_HTML) + ";" +
              "document.body.appendChild(d);" +
              "window.onBalanceResult=function(r){" +
                "if(r.ok){" +
                  "document.getElementById('pr-user').textContent=r.username;" +
                  "document.getElementById('pr-balance').textContent=" +
                    "(r.balance!=null?r.balance.toFixed(4):'0.0000');" +
                "} else { alert('Gagal: '+r.error); }" +
              "};" +
            "})();";
        view.evaluateJavascript(js, null);
    }

    public class Bridge {
        @JavascriptInterface
        public void checkBalance() {
            runOnUiThread(() -> fetchBalance());
        }
    }

    private void fetchBalance() {
        final String cookies = CookieManager.getInstance().getCookie("https://pr.social");
        if (cookies == null || !cookies.contains("token=")) {
            sendResult("{\"ok\":false,\"error\":\"Cookie token belum ada. Login dulu di WebView.\"}");
            return;
        }

        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL("https://pr.social/api/cabinet/frame");
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("Cookie", cookies);
                conn.setRequestProperty("User-Agent", UA);
                conn.setRequestProperty("Accept", "*/*");
                conn.setRequestProperty("Referer", "https://pr.social/profile");
                conn.setRequestProperty("x-requested-with", "mark.via.gp");
                conn.setRequestProperty("Accept-Language", "en,id-ID;q=0.9");

                int code = conn.getResponseCode();
                if (code != 200) {
                    sendResult("{\"ok\":false,\"error\":\"HTTP " + code + "\"}");
                    return;
                }

                StringBuilder sb = new StringBuilder();
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line);
                }

                JSONObject json = new JSONObject(sb.toString());
                if (json.optBoolean("ok")) {
                    JSONObject user = json.getJSONObject("user");
                    double balance = user.getDouble("balance");
                    String username = user.getString("username");
                    String out = "{\"ok\":true,\"username\":" +
                        JSONObject.quote(username) + ",\"balance\":" + balance + "}";
                    sendResult(out);
                } else {
                    sendResult("{\"ok\":false,\"error\":\"API ok=false\"}");
                }
            } catch (Exception e) {
                sendResult("{\"ok\":false,\"error\":" +
                    JSONObject.quote(String.valueOf(e.getMessage())) + "}");
            } finally {
                if (conn != null) conn.disconnect();
            }
        }).start();
    }

    private void sendResult(String json) {
        runOnUiThread(() -> {
            String js = "window.onBalanceResult && window.onBalanceResult(" + json + ")";
            webView.evaluateJavascript(js, null);
        });
    }
}
