package com.example.sweet;

import android.app.Application;
import android.content.Context;
import com.stripe.android.PaymentConfiguration;
public class SweetApplication extends Application {

    private static SweetApplication instance;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        PaymentConfiguration.init(
                getApplicationContext(),
                getString(R.string.stripe_publishable_key)
        );
    }

    public static Context getAppContext() {
        return instance.getApplicationContext();
    }
}
