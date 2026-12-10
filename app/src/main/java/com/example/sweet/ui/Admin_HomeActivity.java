package com.example.sweet.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.bumptech.glide.Glide;
import com.example.sweet.R;
import com.example.sweet.data.model.Category;
import com.example.sweet.data.model.HeroSection;
import com.example.sweet.data.model.Sweet;
import com.example.sweet.data.model.User;
import com.example.sweet.network.ApiClient;
import com.example.sweet.network.CategoriesApi;
import com.example.sweet.network.HeroApi;
import com.example.sweet.network.ProfileApi;
import com.example.sweet.network.SweetApi;
import com.example.sweet.ui.adapter.CategoryAdapter;
import com.example.sweet.ui.adapter.OfferSliderAdapter;
import com.example.sweet.ui.adapter.PopularSweetAdapter;
import com.example.sweet.utils.SessionManager;
import com.tbuonomo.viewpagerdotsindicator.DotsIndicator;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Admin_HomeActivity extends AppCompatActivity {

    private static final String TAG = "AdminHomeActivity";

    private ImageView profileImage, iconSettings, iconProfile;
    private EditText searchInput;
    private RecyclerView categoriesRecycler, popularRecycler;
    private ViewPager2 offersViewPager;
    private TextView greetingText, seeAllBtn;
    private LinearLayout navHome, navOrders, navCart, navProfile;
    private Button adminPanelBtn;

    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home_admin);

        Log.e("ACTIVITY_TRACE", "OPENED → Admin_HomeActivity");

        sessionManager = new SessionManager(this);

        bindViews();
        setupRecyclerViews();
        setupClicks();
        handleAdminVisibility();

        loadUserProfile();
        loadHeroSlider();
        loadCategories();
        loadPopularSweets();
    }

    // ===============================
    // UI BINDING
    // ===============================
    private void bindViews() {
        profileImage = findViewById(R.id.profileImage);
        iconSettings = findViewById(R.id.iconSettings);
        iconProfile = findViewById(R.id.iconProfile);
        searchInput = findViewById(R.id.searchInput);
        categoriesRecycler = findViewById(R.id.categoriesRecycler);
        popularRecycler = findViewById(R.id.popularRecycler);
        offersViewPager = findViewById(R.id.offersViewPager);
        greetingText = findViewById(R.id.greetingText);
        seeAllBtn = findViewById(R.id.seeAllBtn);
        navHome = findViewById(R.id.navHome);
        navOrders = findViewById(R.id.navOrders);
        navCart = findViewById(R.id.navCart);
        navProfile = findViewById(R.id.navProfile);
        adminPanelBtn = findViewById(R.id.button2);
    }

    // ===============================
    // ADMIN VISIBILITY LOGIC
    // ===============================
    private void handleAdminVisibility() {

        String role = sessionManager.getRole();
        Log.e("ROLE_CHECK", "Logged-in role = " + role);

        if ("ADMIN".equalsIgnoreCase(role)) {

            adminPanelBtn.setVisibility(Button.VISIBLE);

            adminPanelBtn.setOnClickListener(v -> {
                Log.e("ADMIN_ACTION", "Opening Admin Panel");
                startActivity(new Intent(this, AdminPanel.class));
            });

        } else {
            adminPanelBtn.setVisibility(Button.GONE);
        }
    }

    private void setupRecyclerViews() {
        categoriesRecycler.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        );
    }

    // ===============================
    // CLICKS
    // ===============================
    private void setupClicks() {

        profileImage.setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class))
        );

        iconProfile.setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class))
        );

        iconSettings.setOnClickListener(v ->
                Toast.makeText(this, "Settings coming soon", Toast.LENGTH_SHORT).show()
        );

        searchInput.setFocusable(false);
        searchInput.setOnClickListener(v ->
                startActivity(new Intent(this, Categories.class))
        );

        navHome.setOnClickListener(v -> {});
        navOrders.setOnClickListener(v ->
                startActivity(new Intent(this, Categories.class))
        );
        navCart.setOnClickListener(v ->
                startActivity(new Intent(this, CartActivity.class))
        );
        navProfile.setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class))
        );
    }

    // ===============================
    // PROFILE
    // ===============================
    private void loadUserProfile() {

        ProfileApi api = ApiClient.getClient(this).create(ProfileApi.class);
        api.getProfile().enqueue(new Callback<User>() {

            @Override
            public void onResponse(Call<User> call, Response<User> response) {

                if (!response.isSuccessful() || response.body() == null) {
                    greetingText.setText("Welcome 👋");
                    return;
                }

                User user = response.body();
                greetingText.setText("Welcome 👋, " + user.getFullName());

                if (user.getProfileImageUrl() != null) {
                    Glide.with(Admin_HomeActivity.this)
                            .load(user.getProfileImageUrl())
                            .placeholder(R.drawable.profile1)
                            .into(profileImage);
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                greetingText.setText("Welcome 👋");
            }
        });
    }

    // ===============================
    // HERO
    // ===============================
    private void loadHeroSlider() {

        HeroApi heroApi = ApiClient.getClient(this).create(HeroApi.class);
        heroApi.getActiveHeroes().enqueue(new Callback<List<HeroSection>>() {

            @Override
            public void onResponse(
                    Call<List<HeroSection>> call,
                    Response<List<HeroSection>> response) {

                if (!response.isSuccessful() || response.body() == null) return;

                OfferSliderAdapter adapter = new OfferSliderAdapter(response.body());
                offersViewPager.setAdapter(adapter);

                DotsIndicator dots = findViewById(R.id.offersDotsIndicator);
                dots.attachTo(offersViewPager);
            }

            @Override
            public void onFailure(Call<List<HeroSection>> call, Throwable t) {}
        });
    }

    // ===============================
    // CATEGORIES
    // ===============================
    private void loadCategories() {

        CategoriesApi api = ApiClient.getClient(this).create(CategoriesApi.class);
        api.getAllCategories().enqueue(new Callback<List<Category>>() {

            @Override
            public void onResponse(
                    Call<List<Category>> call,
                    Response<List<Category>> response) {

                if (!response.isSuccessful() || response.body() == null) return;

                categoriesRecycler.setAdapter(
                        new CategoryAdapter(
                                response.body().stream().map(Category::getName).toList()
                        )
                );
            }

            @Override
            public void onFailure(Call<List<Category>> call, Throwable t) {}
        });
    }

    // ===============================
    // POPULAR SWEETS
    // ===============================
    private void loadPopularSweets() {

        SweetApi sweetApi = ApiClient.getClient(this).create(SweetApi.class);

        sweetApi.getPopularSweets(10).enqueue(new Callback<List<Sweet>>() {

            @Override
            public void onResponse(
                    Call<List<Sweet>> call,
                    Response<List<Sweet>> response) {

                if (!response.isSuccessful() || response.body() == null) return;

                popularRecycler.setLayoutManager(
                        new GridLayoutManager(
                                Admin_HomeActivity.this,
                                2,
                                RecyclerView.VERTICAL,
                                false
                        )
                );

                popularRecycler.setAdapter(
                        new PopularSweetAdapter(response.body())
                );
            }

            @Override
            public void onFailure(Call<List<Sweet>> call, Throwable t) {}
        });
    }
}
