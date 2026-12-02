package com.movil.precioclaro.data.api;

import android.content.Context;

import com.movil.precioclaro.config.ApiConfig;
import com.movil.precioclaro.data.auth.SessionStore;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class ApiClient {
    private static volatile ApiClient INSTANCE;

    private final AuthApi authApi;
    private final DataApi dataApi;
    private final InventoryApi inventoryApi;

    private ApiClient(Context context) {
        Context appContext = context.getApplicationContext();
        SessionStore sessionStore = new SessionStore(appContext);

        OkHttpClient.Builder builder = new OkHttpClient.Builder();
        builder.addInterceptor(chain -> {
            String token = sessionStore.getAccessToken();
            okhttp3.Request.Builder request = chain.request().newBuilder()
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/json");
            if (token != null && !token.isEmpty()) {
                request.header("Authorization", "Bearer " + token);
            }
            return chain.proceed(request.build());
        });

        if (appContext.getApplicationInfo() != null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BASIC);
            builder.addInterceptor(logging);
        }

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(ApiConfig.getBaseUrl(appContext) + "/")
                .client(builder.build())
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        authApi = retrofit.create(AuthApi.class);
        dataApi = retrofit.create(DataApi.class);
        inventoryApi = retrofit.create(InventoryApi.class);
    }

    public static ApiClient getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (ApiClient.class) {
                if (INSTANCE == null) INSTANCE = new ApiClient(context);
            }
        }
        return INSTANCE;
    }

    public AuthApi auth() {
        return authApi;
    }

    public DataApi data() {
        return dataApi;
    }

    public InventoryApi inventory() {
        return inventoryApi;
    }
}
