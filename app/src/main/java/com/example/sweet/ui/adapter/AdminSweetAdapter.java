package com.example.sweet.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.sweet.R;
import com.example.sweet.data.model.Sweet;

import java.util.List;

public class AdminSweetAdapter extends RecyclerView.Adapter<AdminSweetAdapter.VH> {

    public interface OnEditClick {
        void onEdit(Sweet sweet);
    }

    private final List<Sweet> sweets;
    private final OnEditClick listener;

    public AdminSweetAdapter(List<Sweet> sweets, OnEditClick listener) {
        this.sweets = sweets;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_sweet, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Sweet s = sweets.get(position);

        h.name.setText(s.getName());
        h.category.setText(s.getCategory());
        h.price.setText("₹" + s.getPrice());

        // ✅ IMAGE LOADING
        if (s.getImageUrl() != null && !s.getImageUrl().isEmpty()) {
            Glide.with(h.itemView.getContext())
                    .load(s.getImageUrl())
                    .placeholder(R.drawable.cupcake1)
                    .error(R.drawable.cupcake1)
                    .into(h.image);
        } else {
            h.image.setImageResource(R.drawable.cupcake1);
        }

        h.itemView.setOnClickListener(v -> listener.onEdit(s));
    }

    @Override
    public int getItemCount() {
        return sweets.size();
    }

    static class VH extends RecyclerView.ViewHolder {

        ImageView image;
        TextView name, category, price;

        VH(View v) {
            super(v);
            image = v.findViewById(R.id.sweetImage);
            name = v.findViewById(R.id.sweetName);
            category = v.findViewById(R.id.sweetCategory);
            price = v.findViewById(R.id.sweetPrice);
        }
    }
}
