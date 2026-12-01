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
    private TriedDishDAO triedDishDAO;

    public MenuAdapter(ArrayList<MenuItem> data) {
        this.data = data;
        this.triedDishDAO = new TriedDishDAO();
    }

    @NonNull
    @Override
    public MenuViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View view = inflater.inflate(R.layout.item_menu, parent, false);

        return new MenuViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull final MenuViewHolder holder, int position) {
        final MenuItem item = this.data.get(position);

        // Clear first so tick-ing the box while binding does not trigger the old row's listener
        holder.triedCb.setOnCheckedChangeListener(null);
        holder.bindData(item);

        // When the "Tried" box is ticked, remember it for this dish
        holder.triedCb.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(final CompoundButton buttonView, boolean isChecked) {
                buttonView.setEnabled(false);

                triedDishDAO.setTried(item.getId(), isChecked, new DataCallback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean isTried) {
                        item.setTried(isTried);
                        buttonView.setEnabled(true);

                        if (isTried) {
                            Toast.makeText(buttonView.getContext(),
                                    "Marked " + item.getName() + " as tried",
                                    Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(buttonView.getContext(),
                                    "Unmarked " + item.getName(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onError(String message) {
                        buttonView.setEnabled(true);
                        Toast.makeText(buttonView.getContext(), message, Toast.LENGTH_SHORT).show();

                        // Didn't save, so put the box back how it was
                        int position = holder.getBindingAdapterPosition();
                        if (position != RecyclerView.NO_POSITION) {
                            notifyItemChanged(position);
                        }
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
