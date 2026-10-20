package com.group2.mc02;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MenuAdapter extends RecyclerView.Adapter<MenuViewHolder> {

    private ArrayList<MenuItem> data;
    private int restaurantId;

    public MenuAdapter(ArrayList<MenuItem> data, int restaurantId) {
        this.data = data;
        this.restaurantId = restaurantId;
    }

    @NonNull
    @Override
    public MenuViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View view = inflater.inflate(R.layout.item_menu, parent, false);

        return new MenuViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MenuViewHolder holder, int position) {
        final MenuItem item = this.data.get(position);

        // Clear first so tick-ing the box while binding does not trigger the old row's listener
        holder.triedCb.setOnCheckedChangeListener(null);
        holder.bindData(item);

        // When the "Tried" box is ticked, remember it for this dish
        holder.triedCb.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                DataGenerator.setTriedDish(restaurantId, item.getId(), isChecked);

                if (isChecked) {
                    Toast.makeText(buttonView.getContext(),
                            "Marked " + item.getName() + " as tried",
                            Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(buttonView.getContext(),
                            "Unmarked " + item.getName(),
                            Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return this.data.size();
    }
}
