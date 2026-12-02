package com.movil.precioclaro.auth;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionStore {
    private final SharedPreferences prefs;

    public SessionStore(Context context) {
        prefs = context.getSharedPreferences("precio_claro_session", Context.MODE_PRIVATE);
    }

    public void save(String token, long expiresAt, int userId, String email, String role) {
        long validExpiresAt = expiresAt > System.currentTimeMillis() ? expiresAt : System.currentTimeMillis() + (8 * 3600 * 1000L);
        prefs.edit()
                .putString("token", token)
                .putLong("expires_at", validExpiresAt)
                .putInt("user_id", userId)
                .putString("email", email)
                .putString("role", role)
                .apply();
    }

    public String token() {
        long expiresAt = prefs.getLong("expires_at", 0);
        if (expiresAt > 0 && expiresAt <= System.currentTimeMillis()) {
            clear();
            return null;
        }
        return prefs.getString("token", null);
    }

    public String role() { return prefs.getString("role", "staff"); }
    public String email() { return prefs.getString("email", ""); }
    public boolean isAuthenticated() { return token() != null; }
    public void clear() { prefs.edit().clear().apply(); }
}
