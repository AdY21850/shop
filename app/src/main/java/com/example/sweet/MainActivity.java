package com.example.sweet;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sweet.ui.Admin_HomeActivity;
import com.example.sweet.ui.LoginActivity;
import com.example.sweet.utils.SessionManager;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        SessionManager sessionManager = new SessionManager(this);

        String token = sessionManager.getToken();
        String role = sessionManager.getRole();

        Log.e("SPLASH_CHECK", "Token = " + token);
        Log.e("SPLASH_CHECK", "Role = " + role);

        if (token != null) {
            startActivity(new Intent(this, Admin_HomeActivity.class));
        } else {
            startActivity(new Intent(this, LoginActivity.class));
        }

        finish();
    }
}
