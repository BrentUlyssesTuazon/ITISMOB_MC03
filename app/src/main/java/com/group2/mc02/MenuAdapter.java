package com.group2.mc02;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MenuAdapter extends RecyclerView.Adapter<MenuViewHolder> {

    private List<MenuItem> menuItemList;
    private final MenuViewHolder.OnTriedDishChangeListener listener;

    public MenuAdapter(List<MenuItem> menuItemList, MenuViewHolder.OnTriedDishChangeListener listener) {
        this.menuItemList = menuItemList != null ? menuItemList : new ArrayList<>();
        this.listener = listener;
    }

    @NonNull
    @Override
    public MenuViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_menu, parent, false);
        return new MenuViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MenuViewHolder holder, int position) {
        holder.bindData(menuItemList.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return menuItemList.size();
    }

    public void updateData(List<MenuItem> newList) {
        this.menuItemList = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }
}
