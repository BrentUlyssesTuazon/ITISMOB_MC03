package com.group2.mc02;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class RestaurantAdapter extends RecyclerView.Adapter<RestaurantViewHolder> {

    // Lets the activity refresh the list when a favorite is toggled
    public interface OnFavoriteChangedListener {
        void onFavoriteChanged();
    }

    private ArrayList<Restaurant> data;
    private OnFavoriteChangedListener listener;

    public RestaurantAdapter(ArrayList<Restaurant> data, OnFavoriteChangedListener listener) {
        this.data = data;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RestaurantViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View view = inflater.inflate(R.layout.item_restaurant, parent, false);

        return new RestaurantViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RestaurantViewHolder holder, int position) {
        final Restaurant restaurant = this.data.get(position);
        holder.bindData(restaurant);

        // When a row is tapped, open the detail screen
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(view.getContext(), RestaurantDetailActivity.class);
                intent.putExtra(RestaurantDetailActivity.RESTAURANT_ID_KEY, restaurant.getId());
                view.getContext().startActivity(intent);
            }
        });

        // When the star is tapped, add or remove the restaurant from favorites
        holder.favoriteBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                DataGenerator.toggleFavorite(restaurant.getId());
                holder.bindData(restaurant);

                if (listener != null) {
                    listener.onFavoriteChanged();
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return this.data.size();
    }
}
