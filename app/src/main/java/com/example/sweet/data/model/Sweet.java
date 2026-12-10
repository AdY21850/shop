package com.example.sweet.data.model;

import com.google.gson.annotations.SerializedName;

public class Sweet {

    private Long id;
    private String name;
    private String category;
    private double price;
    private int quantity;

    @SerializedName("imageUrl")
    private String imageUrl;

    private String description;
    private boolean active;

    // ===== GETTERS =====

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getDescription() {
        return description;
    }

    public boolean isActive() {
        return active;
    }
}
