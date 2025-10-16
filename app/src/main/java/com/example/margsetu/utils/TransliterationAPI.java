package com.example.margsetu.utils;

import com.margsetu.app.models.TransliterationRequest;
import com.margsetu.app.models.TransliterationResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface TransliterationAPI {

    @GET("health")
    Call<HealthResponse> healthCheck();

    @POST("transliterate")
    Call<TransliterationResponse> transliterate(@Body TransliterationRequest request);

    // Health response model
    class HealthResponse {
        public String status;
        public String message;
    }
}