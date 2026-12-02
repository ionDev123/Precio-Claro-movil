package com.movil.precioclaro.config;

import android.content.Context;
import android.content.SharedPreferences;

public final class ApiConfig {
    private static final String PREFS_NAME = "precio_claro_api";
    private static final String KEY_BASE_URL = "base_url";
    public static final String DEFAULT_BASE_URL = "https://precioclaro-api-tl1g.onrender.com";

    private ApiConfig() {}

    public static String getBaseUrl(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String configured = prefs.getString(KEY_BASE_URL, DEFAULT_BASE_URL);
        if (configured == null || configured.trim().isEmpty()) return DEFAULT_BASE_URL;
        String value = configured.trim();
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }

    public static void setBaseUrl(Context context, String baseUrl) {
        if (baseUrl == null) return;
        String value = baseUrl.trim();
        if (value.isEmpty()) return;
        if (!value.startsWith("https://")) throw new IllegalArgumentException("La API móvil debe usar HTTPS.");
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_BASE_URL, value.endsWith("/") ? value.substring(0, value.length() - 1) : value)
                .apply();
    }
}
