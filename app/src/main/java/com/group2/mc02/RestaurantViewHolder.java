package com.group2.mc02;

import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

public class RestaurantViewHolder extends RecyclerView.ViewHolder {

    private ImageView restaurantImageIv;
    private TextView restaurantNameTv;
    private TextView cuisineTv;
    private TextView locationTv;
    private TextView ratingTv;
    private TextView distanceTv;
    private TextView priceTv;
    private TextView statusTv;
    private TextView hoursTv;

    ImageButton favoriteBtn;

    public RestaurantViewHolder(@NonNull View itemView) {
        super(itemView);

        this.restaurantImageIv = itemView.findViewById(R.id.restaurantImageIv);
        this.restaurantNameTv = itemView.findViewById(R.id.restaurantNameTv);
        this.cuisineTv = itemView.findViewById(R.id.cuisineTv);
        this.locationTv = itemView.findViewById(R.id.locationTv);
        this.ratingTv = itemView.findViewById(R.id.ratingTv);
        this.distanceTv = itemView.findViewById(R.id.distanceTv);
        this.priceTv = itemView.findViewById(R.id.priceTv);
        this.statusTv = itemView.findViewById(R.id.statusTv);
        this.hoursTv = itemView.findViewById(R.id.hoursTv);
        this.favoriteBtn = itemView.findViewById(R.id.favoriteBtn);
    }

    public void bindData(Restaurant restaurant) {
        this.restaurantImageIv.setImageResource(restaurant.getImageId());
        this.restaurantNameTv.setText(restaurant.getName());
        this.cuisineTv.setText(restaurant.getCuisine());
        this.locationTv.setText(restaurant.getLocationAddress());
        this.ratingTv.setText("★ " + restaurant.getRating());
        this.distanceTv.setText(restaurant.getDistanceKm() + " km");
        this.priceTv.setText(restaurant.getPriceLevel());
        this.hoursTv.setText(restaurant.getOperatingHours());

        if (restaurant.isOpen()) {
            this.statusTv.setText("OPEN");
            this.statusTv.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.status_open));
        } else {
            this.statusTv.setText("CLOSED");
            this.statusTv.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.status_closed));
        }

        if (restaurant.isFavorite()) {
            this.favoriteBtn.setImageResource(android.R.drawable.btn_star_big_on);
        } else {
            this.favoriteBtn.setImageResource(android.R.drawable.btn_star_big_off);
        }
    }
}
