
package com.example.sweet.network;

public class PaymentIntentResponse {

    private Long orderId;
    private String paymentIntentId;
    private String clientSecret;

    public Long getOrderId() {
        return orderId;
    }

    public String getPaymentIntentId() {
        return paymentIntentId;
    }

    public String getClientSecret() {
        return clientSecret;
    }
}
