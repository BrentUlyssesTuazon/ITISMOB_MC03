package com.group2.mc02;

import android.view.View;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class MenuViewHolder extends RecyclerView.ViewHolder {

    public interface OnTriedDishChangeListener {
        void onTriedDishChanged(MenuItem item, boolean isChecked);
    }

    private final TextView tvDishName;
    private final TextView tvDishDescription;
    private final TextView tvDishPrice;
    private final CheckBox cbTriedDish;

    public MenuViewHolder(@NonNull View itemView) {
        super(itemView);
        tvDishName = itemView.findViewById(R.id.tvDishName);
        tvDishDescription = itemView.findViewById(R.id.tvDishDescription);
        tvDishPrice = itemView.findViewById(R.id.tvDishPrice);
        cbTriedDish = itemView.findViewById(R.id.cbTriedDish);
    }

    public void bindData(MenuItem item, OnTriedDishChangeListener listener) {
        tvDishName.setText(item.getName());
        tvDishDescription.setText(item.getDescription());
        tvDishPrice.setText(item.getFormattedPrice());

        cbTriedDish.setOnCheckedChangeListener(null);
        cbTriedDish.setChecked(item.isTried());

        cbTriedDish.setOnCheckedChangeListener((buttonView, isChecked) -> {
            item.setTried(isChecked);
            if (listener != null) {
                listener.onTriedDishChanged(item, isChecked);
            }
        });
    }
}
