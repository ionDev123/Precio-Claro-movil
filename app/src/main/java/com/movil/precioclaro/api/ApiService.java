package com.movil.precioclaro.api;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface ApiService {
    @POST("api/auth/mobile/login") Call<ApiDtos.LoginResponse> login(@Body ApiDtos.LoginRequest request);
    @POST("api/auth/mobile/logout") Call<Object> logout();
    @GET("api/auth/mobile/session") Call<ApiDtos.SessionResponse> session();
    @POST("api/auth/mobile/forgot-password") Call<Object> forgotPasswordMobile(@Body Map<String, Object> request);
    @POST("api/auth/forgot-password") Call<Object> forgotPassword(@Body Map<String, Object> request);
    @POST("api/auth/mobile/reset-password") Call<Object> resetPasswordWithTokenMobile(@Body Map<String, Object> request);
    @POST("api/auth/reset-password") Call<Object> resetPasswordWithToken(@Body Map<String, Object> request);
    @GET("api/data") Call<com.google.gson.JsonElement> snapshot();

    @GET("api/inventory/movements") Call<List<ApiDtos.MovementDto>> movements();
    @POST("api/inventory/movements") Call<Object> movement(@Body Map<String, Object> request);
    @POST("api/inventory/purchases") Call<ApiDtos.PurchaseResult> purchase(@Body Map<String, Object> request);

    @POST("api/inventory/products") Call<ApiDtos.ProductDto> createProduct(@Body Map<String, Object> request);
    @POST("api/inventory/products/{id}") Call<ApiDtos.ProductDto> updateProduct(@Path("id") int id, @Body Map<String, Object> request);
    @POST("api/inventory/products/{id}/archive") Call<Object> archiveProduct(@Path("id") int id);
    @POST("api/inventory/products/{id}/restore") Call<Object> restoreProduct(@Path("id") int id);
    @PATCH("api/inventory/products/{id}/promotion") Call<ApiDtos.ProductDto> promotion(@Path("id") int id, @Body Map<String, Object> request);

    @GET("api/suppliers") Call<List<ApiDtos.SupplierDto>> suppliers();
    @POST("api/suppliers") Call<ApiDtos.SupplierDto> createSupplier(@Body Map<String, Object> request);
    @PATCH("api/suppliers/{id}") Call<ApiDtos.SupplierDto> updateSupplier(@Path("id") int id, @Body Map<String, Object> request);
    @DELETE("api/suppliers/{id}") Call<Object> deleteSupplier(@Path("id") int id);

    @GET("api/categories") Call<List<ApiDtos.CategoryDto>> categories();
    @POST("api/categories") Call<ApiDtos.CategoryDto> createCategory(@Body Map<String, Object> request);
    @PATCH("api/categories/{id}") Call<ApiDtos.CategoryDto> updateCategory(@Path("id") int id, @Body Map<String, Object> request);
    @DELETE("api/categories/{id}") Call<Object> deleteCategory(@Path("id") int id);

    @GET("api/audit/events") Call<List<Map<String, Object>>> audit();
    @GET("api/users") Call<List<Map<String, Object>>> users();
    @POST("api/users/invite") Call<Map<String, Object>> inviteUser(@Body Map<String, Object> request);
    @POST("api/users/{id}/resend") Call<Object> resendInvite(@Path("id") int id);
    @POST("api/users/{id}/reset-password") Call<Object> resetPassword(@Path("id") int id);
    @PATCH("api/users/{id}/status") Call<Object> setUserStatus(@Path("id") int id, @Body Map<String, Object> request);
    @DELETE("api/users/{id}/invite") Call<Object> cancelInvite(@Path("id") int id);
}
