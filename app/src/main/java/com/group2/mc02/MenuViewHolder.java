package com.group2.mc02;

import android.view.View;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class MenuViewHolder extends RecyclerView.ViewHolder {

    private TextView menuNameTv;
    private TextView menuDescTv;
    private TextView menuPriceTv;

    CheckBox triedCb;

    public MenuViewHolder(@NonNull View itemView) {
        super(itemView);

        this.menuNameTv = itemView.findViewById(R.id.menuNameTv);
        this.menuDescTv = itemView.findViewById(R.id.menuDescTv);
        this.menuPriceTv = itemView.findViewById(R.id.menuPriceTv);
        this.triedCb = itemView.findViewById(R.id.triedCb);
    }

    public void bindData(MenuItem item) {
        this.menuNameTv.setText(item.getName());
        this.menuDescTv.setText(item.getDescription());
        this.menuPriceTv.setText("₱" + item.getPrice());
        this.triedCb.setChecked(item.isTried());
    }
}
