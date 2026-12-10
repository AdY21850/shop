package com.example.sweet.network;

import com.example.sweet.data.dto.AddSweetRequest;
import com.example.sweet.data.model.Sweet;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface SweetApi {

    // ================= HOME =================

    // ✅ Popular sweets (Home screen)
    @GET("/api/sweets/popular")
    Call<List<Sweet>> getPopularSweets(
            @Query("limit") int limit
    );

    // ================= ADMIN =================

    // ✅ Get all sweets (Admin panel)
    @GET("api/sweets")
    Call<List<Sweet>> getAllSweets();

    // ✅ Search sweets
    @GET("/api/sweets/search")
    Call<List<Sweet>> searchSweets(
            @Query("name") String name
    );

    // ✅ Add sweet
    @POST("/api/sweets")
    Call<Void> addSweet(@Body AddSweetRequest request);

    // ✅ Update sweet
    @PUT("/api/sweets/{id}")
    Call<Void> updateSweet(
            @Path("id") long id,
            @Body AddSweetRequest request
    );

    // ✅ Delete sweet
    @DELETE("/api/sweets/{id}")
    Call<Void> deleteSweet(@Path("id") long id);

    @GET("/api/sweets/by-category")
    Call<List<Sweet>> getSweetsByCategory(
            @Query("category") String category
    );
}