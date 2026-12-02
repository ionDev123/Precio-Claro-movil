package com.movil.precioclaro.data.api;

import com.google.gson.annotations.SerializedName;

public final class AuthDtos {
    private AuthDtos() {}

    public static class LoginRequest {
        public String email;
        public String password;

        public LoginRequest(String email, String password) {
            this.email = email;
            this.password = password;
        }
    }

    public static class MobileLoginResponse {
        @SerializedName("accessToken") public String accessToken;
        @SerializedName("expiresAt") public long expiresAt;
        @SerializedName("user") public User user;
    }

    public static class SessionResponse {
        @SerializedName("authenticated") public boolean authenticated;
        @SerializedName("user") public User user;
    }

    public static class User {
        @SerializedName("id") public int id;
        @SerializedName("email") public String email;
        @SerializedName("role") public String role;
    }

    public static class OkResponse {
        @SerializedName("ok") public boolean ok;
    }
}
