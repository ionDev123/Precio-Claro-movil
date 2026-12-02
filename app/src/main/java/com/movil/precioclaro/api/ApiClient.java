package com.movil.precioclaro.api;

import android.content.Context;

import com.movil.precioclaro.auth.SessionStore;
import com.movil.precioclaro.config.ApiConfig;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class ApiClient {
    private static volatile ApiClient instance;
    private final ApiService service;

    private ApiClient(Context context) {
        SessionStore session = new SessionStore(context);
        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(chain -> {
                    Request.Builder builder = chain.request().newBuilder()
                            .header("Accept", "application/json")
                            .header("Content-Type", "application/json");
                    String token = session.token();
                    if (token != null) builder.header("Authorization", "Bearer " + token);
                    return chain.proceed(builder.build());
                })
                .build();
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(ApiConfig.BASE_URL + "/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        service = retrofit.create(ApiService.class);
    }

    public static ApiClient get(Context context) {
        if (instance == null) {
            synchronized (ApiClient.class) {
                if (instance == null) instance = new ApiClient(context.getApplicationContext());
            }
        }
        return instance;
    }

    public ApiService service() { return service; }
}
