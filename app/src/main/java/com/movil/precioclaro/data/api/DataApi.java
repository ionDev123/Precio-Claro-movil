package com.movil.precioclaro.data.api;

import retrofit2.Call;
import retrofit2.http.GET;

public interface DataApi {
    @GET("api/data")
    Call<DataDtos.SnapshotResponse> readSnapshot();
}
