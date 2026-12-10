
package com.example.sweet.network;

import retrofit2.Call;
import retrofit2.http.POST;

public interface OrderApi {

    @POST("/api/orders/place")
    Call<PaymentIntentResponse> placeOrder();
}
