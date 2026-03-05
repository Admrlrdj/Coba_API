package com.example.coba_api;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Query;

public interface ApiService {

    // API Regional - Cari village berdasarkan nama
    // Sesuaikan dengan URL Postman: https://use.api.co.id/regional/indonesia/villages
    @GET("regional/indonesia/villages")
    Call<VillageResponse> searchVillage(
            @Header("x-api-co-id") String apiKey,
            @Query("search") String keyword
    );

    // API Ongkir
    // Sesuaikan dengan URL Postman: https://use.api.co.id/expedition/shipping-cost
    @GET("expedition/shipping-cost")
    Call<ShippingResponse> getShippingCost(
            @Header("x-api-co-id") String apiKey,
            @Query("origin_village_code") String origin,
            @Query("destination_village_code") String destination,
            @Query("weight") int weight,
            @Query("courier") String courier
    );
}
