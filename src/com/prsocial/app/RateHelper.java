package com.prsocial.app;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class RateHelper {

    private static final String PREF = "prsocial_rate";
    private static final String KEY_RATE = "usd_idr";
    private static final String KEY_TS = "usd_idr_ts";
    private static final long TTL_MS = 6L * 60L * 60L * 1000L; // 6 jam

    public static double fetchUsdIdr(Context ctx, boolean force) {
        SharedPreferences sp = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        double cached = Double.longBitsToDouble(sp.getLong(KEY_RATE, 0));
        long ts = sp.getLong(KEY_TS, 0);

        if (!force && cached > 0 && System.currentTimeMillis() - ts < TTL_MS) {
            return cached;
        }

        double rate = tryOpenErApi();
        if (rate <= 0) rate = tryFrankfurter();
        if (rate <= 0) rate = tryExchangeRateApi();

        if (rate > 0) {
            sp.edit()
                .putLong(KEY_RATE, Double.doubleToRawLongBits(rate))
                .putLong(KEY_TS, System.currentTimeMillis())
                .apply();
            return rate;
        }
        return cached > 0 ? cached : 0;
    }

    private static double tryOpenErApi() {
        try {
            URL url = new URL("https://open.er-api.com/v6/latest/USD");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);
            conn.setRequestProperty("Accept", "application/json");
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
                JSONObject json = new JSONObject(sb.toString());
                if ("success".equalsIgnoreCase(json.optString("result", ""))) {
                    JSONObject rates = json.optJSONObject("rates");
                    if (rates != null) return rates.optDouble("IDR", 0);
                }
            } finally {
                conn.disconnect();
            }
        } catch (Exception ignored) {}
        return 0;
    }

    private static double tryFrankfurter() {
        try {
            URL url = new URL("https://api.frankfurter.app/latest?from=USD&to=IDR");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
                JSONObject json = new JSONObject(sb.toString());
                JSONObject rates = json.optJSONObject("rates");
                if (rates != null) return rates.optDouble("IDR", 0);
            } finally {
                conn.disconnect();
            }
        } catch (Exception ignored) {}
        return 0;
    }

    private static double tryExchangeRateApi() {
        try {
            URL url = new URL("https://api.exchangerate-api.com/v4/latest/USD");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
                JSONObject json = new JSONObject(sb.toString());
                JSONObject rates = json.optJSONObject("rates");
                if (rates != null) return rates.optDouble("IDR", 0);
            } finally {
                conn.disconnect();
            }
        } catch (Exception ignored) {}
        return 0;
    }
}
