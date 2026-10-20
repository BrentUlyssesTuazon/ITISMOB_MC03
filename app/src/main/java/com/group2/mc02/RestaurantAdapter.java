package com.group2.mc02;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class RestaurantAdapter extends RecyclerView.Adapter<RestaurantViewHolder> {

    private List<Restaurant> restaurantList;
    private final RestaurantViewHolder.OnRestaurantClickListener listener;

    public RestaurantAdapter(List<Restaurant> restaurantList, RestaurantViewHolder.OnRestaurantClickListener listener) {
        this.restaurantList = restaurantList != null ? restaurantList : new ArrayList<>();
        this.listener = listener;
    }

    @NonNull
    @Override
    public RestaurantViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_restaurant, parent, false);
        return new RestaurantViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RestaurantViewHolder holder, int position) {
        holder.bindData(restaurantList.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return restaurantList.size();
    }

    public void updateData(List<Restaurant> newList) {
        this.restaurantList = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }
}
