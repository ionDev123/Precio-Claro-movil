package com.movil.precioclaro.data.auth;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionStore {
    private static final String PREFS_NAME = "precio_claro_session";
    private static final String KEY_TOKEN = "access_token";
    private static final String KEY_EXPIRES_AT = "expires_at";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_ROLE = "role";

    private final SharedPreferences prefs;

    public SessionStore(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void saveSession(String token, long expiresAt, int userId, String email, String role) {
        prefs.edit()
                .putString(KEY_TOKEN, token)
                .putLong(KEY_EXPIRES_AT, expiresAt)
                .putInt(KEY_USER_ID, userId)
                .putString(KEY_EMAIL, email)
                .putString(KEY_ROLE, role)
                .apply();
    }

    public String getAccessToken() {
        long expiresAt = prefs.getLong(KEY_EXPIRES_AT, 0L);
        if (expiresAt > 0L && expiresAt <= System.currentTimeMillis()) {
            clear();
            return null;
        }
        return prefs.getString(KEY_TOKEN, null);
    }

    public String getEmail() { return prefs.getString(KEY_EMAIL, ""); }
    public String getRole() { return prefs.getString(KEY_ROLE, "staff"); }
    public int getUserId() { return prefs.getInt(KEY_USER_ID, 0); }

    public boolean isAuthenticated() {
        return getAccessToken() != null;
    }

    public void clear() {
        prefs.edit().clear().apply();
    }
}
