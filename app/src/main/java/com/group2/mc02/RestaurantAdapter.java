package com.group2.mc02;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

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
            public void onClick(final View view) {
                // So a second tap doesn't fire while Firebase is still saving
                holder.favoriteBtn.setEnabled(false);

                new FavoriteDAO(view.getContext()).toggle(restaurant.getId(), new DataCallback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean isFavorite) {
                        restaurant.setFavorite(isFavorite);
                        holder.favoriteBtn.setEnabled(true);

                        // The row might be showing a different restaurant by now if the list scrolled
                        int position = holder.getBindingAdapterPosition();
                        if (position != RecyclerView.NO_POSITION) {
                            notifyItemChanged(position);
                        }

                        if (listener != null) {
                            listener.onFavoriteChanged();
                        }
                    }

                    @Override
                    public void onError(String message) {
                        holder.favoriteBtn.setEnabled(true);
                        Toast.makeText(view.getContext(), message, Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    @Override
    public int getItemCount() {
        return this.data.size();
    }
}
