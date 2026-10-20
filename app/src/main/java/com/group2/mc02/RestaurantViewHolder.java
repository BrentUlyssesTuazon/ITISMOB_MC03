package com.group2.mc02;

import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

public class RestaurantViewHolder extends RecyclerView.ViewHolder {

    public interface OnRestaurantClickListener {
        void onItemClick(Restaurant restaurant);
        void onFavoriteClick(Restaurant restaurant, int position);
    }

    private final MaterialCardView cardRestaurant;
    private final TextView tvRestaurantName;
    private final TextView tvCuisineBadge;
    private final ImageButton btnFavorite;
    private final TextView tvLocation;
    private final TextView tvRating;
    private final TextView tvDistance;
    private final TextView tvPriceLevel;
    private final TextView tvOpenStatus;
    private final TextView tvHours;

    public RestaurantViewHolder(@NonNull View itemView) {
        super(itemView);
        cardRestaurant = itemView.findViewById(R.id.cardRestaurant);
        tvRestaurantName = itemView.findViewById(R.id.tvRestaurantName);
        tvCuisineBadge = itemView.findViewById(R.id.tvCuisineBadge);
        btnFavorite = itemView.findViewById(R.id.btnFavorite);
        tvLocation = itemView.findViewById(R.id.tvLocation);
        tvRating = itemView.findViewById(R.id.tvRating);
        tvDistance = itemView.findViewById(R.id.tvDistance);
        tvPriceLevel = itemView.findViewById(R.id.tvPriceLevel);
        tvOpenStatus = itemView.findViewById(R.id.tvOpenStatus);
        tvHours = itemView.findViewById(R.id.tvHours);
    }

    public void bindData(Restaurant restaurant, OnRestaurantClickListener listener) {
        tvRestaurantName.setText(restaurant.getName());
        tvCuisineBadge.setText(restaurant.getCuisine());
        tvLocation.setText("📍 " + restaurant.getLocationAddress());
        tvRating.setText(restaurant.getFormattedRating());
        tvDistance.setText(restaurant.getFormattedDistance());
        tvPriceLevel.setText(restaurant.getPriceLevel());
        tvHours.setText(restaurant.getOperatingHours());

        if (restaurant.isOpen()) {
            tvOpenStatus.setText("OPEN");
            tvOpenStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.status_open));
        } else {
            tvOpenStatus.setText("CLOSED");
            tvOpenStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.status_closed));
        }

        if (restaurant.isFavorite()) {
            btnFavorite.setImageResource(android.R.drawable.btn_star_big_on);
        } else {
            btnFavorite.setImageResource(android.R.drawable.btn_star_big_off);
        }

        cardRestaurant.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(restaurant);
            }
        });

        btnFavorite.setOnClickListener(v -> {
            if (listener != null) {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    listener.onFavoriteClick(restaurant, pos);
                }
            }
        });
    }
}
