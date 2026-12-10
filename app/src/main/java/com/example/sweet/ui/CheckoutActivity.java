
package com.example.sweet.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sweet.R;
import com.example.sweet.network.ApiClient;
import com.example.sweet.network.OrderApi;
import com.example.sweet.network.PaymentIntentResponse;
import com.stripe.android.paymentsheet.PaymentSheet;
import com.stripe.android.paymentsheet.PaymentSheetResult;

import org.json.JSONObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CheckoutActivity extends AppCompatActivity {

    private TextView subtotalPrice, deliveryFee, discountAmount, totalPrice;
    private Button placeOrderButton;
    private ImageView backIcon;
    private TextView backText;

    private PaymentSheet paymentSheet;

    private String currentClientSecret;

    // Prevent duplicate API requests and completed orders.
    private boolean orderPlaced = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        // Initialize Stripe PaymentSheet.
        paymentSheet = new PaymentSheet(
                this,
                this::onPaymentSheetResult
        );

        bindViews();
        setupBack();
        populateOrderSummary();
        setupPlaceOrder();
    }

    private void bindViews() {

        subtotalPrice = findViewById(R.id.subtotalPrice);
        deliveryFee = findViewById(R.id.deliveryFee);
        discountAmount = findViewById(R.id.discountAmount);
        totalPrice = findViewById(R.id.totalPrice);

        placeOrderButton = findViewById(R.id.placeOrderButton);

        backIcon = findViewById(R.id.backIcon);
        backText = findViewById(R.id.backText);
    }

    private void setupBack() {
        backIcon.setOnClickListener(v -> finish());
        backText.setOnClickListener(v -> finish());
    }

    private void populateOrderSummary() {

        double subtotal = getIntent().getDoubleExtra("subtotal", 0.0);
        double delivery = getIntent().getDoubleExtra("delivery_fee", 0.0);
        double discount = getIntent().getDoubleExtra("discount", 0.0);
        double total = getIntent().getDoubleExtra("total", 0.0);

        subtotalPrice.setText("₹" + subtotal);
        deliveryFee.setText("₹" + delivery);
        discountAmount.setText("-₹" + discount);
        totalPrice.setText("₹" + total);
    }

    private void setupPlaceOrder() {

        placeOrderButton.setOnClickListener(v -> {

            if (orderPlaced) {
                return;
            }

            // If a PaymentIntent already exists, reuse it.
            if (currentClientSecret != null) {
                orderPlaced = true;
                showPaymentSheet();
                return;
            }

            createPaymentIntent();
        });
    }

    private void createPaymentIntent() {

        orderPlaced = true;

        placeOrderButton.setEnabled(false);
        placeOrderButton.setText("Creating Payment...");

        OrderApi api = ApiClient
                .getClient(this)
                .create(OrderApi.class);

        api.placeOrder().enqueue(
                new Callback<PaymentIntentResponse>() {

                    @Override
                    public void onResponse(
                            Call<PaymentIntentResponse> call,
                            Response<PaymentIntentResponse> response
                    ) {

                        if (!response.isSuccessful()) {

                            String errorMessage =
                                    getErrorMessage(response);

                            resetButton();

                            Toast.makeText(
                                    CheckoutActivity.this,
                                    errorMessage,
                                    Toast.LENGTH_LONG
                            ).show();

                            return;
                        }

                        PaymentIntentResponse paymentResponse =
                                response.body();

                        if (paymentResponse == null ||
                                paymentResponse.getClientSecret() == null ||
                                paymentResponse.getClientSecret().isEmpty()) {

                            resetButton();

                            Toast.makeText(
                                    CheckoutActivity.this,
                                    "Invalid payment response from server",
                                    Toast.LENGTH_LONG
                            ).show();

                            return;
                        }

                        currentClientSecret =
                                paymentResponse.getClientSecret();

                        showPaymentSheet();
                    }

                    @Override
                    public void onFailure(
                            Call<PaymentIntentResponse> call,
                            Throwable t
                    ) {

                        resetButton();

                        Toast.makeText(
                                CheckoutActivity.this,
                                "Network error: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    private String getErrorMessage(
            Response<PaymentIntentResponse> response
    ) {

        String errorMessage = "Failed to create payment";

        try {

            if (response.errorBody() != null) {

                String errorJson = response.errorBody().string();

                JSONObject jsonObject = new JSONObject(errorJson);

                errorMessage = jsonObject.optString(
                        "message",
                        errorMessage
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return errorMessage;
    }

    private void showPaymentSheet() {

        placeOrderButton.setEnabled(false);
        placeOrderButton.setText("Complete Payment");

        PaymentSheet.Configuration configuration =
                new PaymentSheet.Configuration.Builder("Sweet")
                        .build();

        paymentSheet.presentWithPaymentIntent(
                currentClientSecret,
                configuration
        );
    }

    private void onPaymentSheetResult(
            PaymentSheetResult result
    ) {

        if (result instanceof PaymentSheetResult.Completed) {

            orderPlaced = true;

            placeOrderButton.setEnabled(false);
            placeOrderButton.setText("Payment Successful");

            Toast.makeText(
                    this,
                    "Payment submitted! Confirming your order...",
                    Toast.LENGTH_LONG
            ).show();

            finish();

        } else if (result instanceof PaymentSheetResult.Canceled) {

            resetButton();

            Toast.makeText(
                    this,
                    "Payment canceled. You can try again.",
                    Toast.LENGTH_SHORT
            ).show();

        } else if (result instanceof PaymentSheetResult.Failed) {

            PaymentSheetResult.Failed failedResult =
                    (PaymentSheetResult.Failed) result;

            resetButton();

            String message = failedResult.getError().getLocalizedMessage();

            Toast.makeText(
                    this,
                    message != null ? message : "Payment failed. Try again.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void resetButton() {

        orderPlaced = false;

        placeOrderButton.setEnabled(true);

        if (currentClientSecret != null) {
            placeOrderButton.setText("Retry Payment");
        } else {
            placeOrderButton.setText("Place Order");
        }
    }
}
