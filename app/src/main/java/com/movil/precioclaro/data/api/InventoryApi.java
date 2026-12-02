package com.movil.precioclaro.data.api;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface InventoryApi {
    @POST("api/inventory/products")
    Call<InventoryDtos.ProductResponse> createProduct(@Body InventoryDtos.CreateProductRequest request);

    @POST("api/inventory/products/{id}")
    Call<InventoryDtos.ProductResponse> updateProduct(@Path("id") int id,
                                                      @Body InventoryDtos.CreateProductRequest request);

    @POST("api/inventory/purchases")
    Call<InventoryDtos.PurchaseResponse> purchase(@Body InventoryDtos.PurchaseRequest request);

    @PATCH("api/inventory/products/{id}/promotion")
    Call<InventoryDtos.ProductResponse> setPromotion(@Path("id") int id,
                                                     @Body java.util.Map<String, Object> request);

    @POST("api/inventory/movements")
    Call<InventoryDtos.MovementResponse> move(@Body InventoryDtos.MovementRequest request);
}
