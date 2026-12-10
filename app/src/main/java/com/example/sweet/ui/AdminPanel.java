package com.example.sweet.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sweet.R;
import com.example.sweet.data.model.Sweet;
import com.example.sweet.network.ApiClient;
import com.example.sweet.network.SweetApi;
import com.example.sweet.ui.adapter.AdminSweetAdapter;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminPanel extends AppCompatActivity {

    private static final String TAG = "AdminPanel";

    private RecyclerView adminSweetsRecycler;
    private Button addSweetButton;
    private ImageView adminBackBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_panel);

        adminSweetsRecycler = findViewById(R.id.adminSweetsRecycler);
        addSweetButton = findViewById(R.id.addSweetButton);
        adminBackBtn = findViewById(R.id.adminBackBtn);

        adminSweetsRecycler.setLayoutManager(
                new LinearLayoutManager(this)
        );

        adminBackBtn.setOnClickListener(v -> finish());

        addSweetButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, dialog_add_edit_sweet.class);
            intent.putExtra("MODE", "ADD");
            startActivity(intent);
        });

        loadAllSweets();
    }

    private void loadAllSweets() {

        SweetApi api = ApiClient.getClient(this).create(SweetApi.class);

        Log.d(TAG, "Calling GET /api/sweets");

        api.getAllSweets().enqueue(new Callback<List<Sweet>>() {

            @Override
            public void onResponse(Call<List<Sweet>> call, Response<List<Sweet>> response) {

                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(
                            AdminPanel.this,
                            "Failed to load sweets",
                            Toast.LENGTH_SHORT
                    ).show();
                    return;
                }

                List<Sweet> sweets = response.body();

                Log.d(TAG, "Total sweets fetched = " + sweets.size());

                adminSweetsRecycler.setAdapter(
                        new AdminSweetAdapter(
                                sweets,
                                sweet -> {
                                    Intent intent =
                                            new Intent(AdminPanel.this, dialog_add_edit_sweet.class);

                                    intent.putExtra("MODE", "EDIT");
                                    intent.putExtra("SWEET_ID", sweet.getId());
                                    intent.putExtra("NAME", sweet.getName());
                                    intent.putExtra("CATEGORY", sweet.getCategory());
                                    intent.putExtra("PRICE", sweet.getPrice());
                                    intent.putExtra("IMAGE", sweet.getImageUrl());
                                    intent.putExtra("DESCRIPTION", sweet.getDescription());

                                    startActivity(intent);
                                }
                        )
                );
            }

            @Override
            public void onFailure(Call<List<Sweet>> call, Throwable t) {
                Log.e(TAG, "API error", t);
                Toast.makeText(
                        AdminPanel.this,
                        "Server error",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }
}
