package com.movil.precioclaro.data.api;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface AuthApi {
    @POST("api/auth/mobile/login")
    Call<AuthDtos.MobileLoginResponse> mobileLogin(@Body AuthDtos.LoginRequest request);

    @GET("api/auth/mobile/session")
    Call<AuthDtos.SessionResponse> mobileSession();

    @POST("api/auth/mobile/logout")
    Call<AuthDtos.OkResponse> mobileLogout();
}
