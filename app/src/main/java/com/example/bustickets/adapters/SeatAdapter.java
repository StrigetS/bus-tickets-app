package com.example.bustickets.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bustickets.R;

import java.util.HashSet;
import java.util.Set;

public class SeatAdapter extends RecyclerView.Adapter<SeatAdapter.SeatViewHolder> {

    private boolean[] occupiedSeats = new boolean[0];
    private final Set<Integer> selectedPositions = new HashSet<>();
    private final OnSeatClickListener listener;

    public interface OnSeatClickListener {
        void onSeatClick(int position);
    }

    public SeatAdapter(OnSeatClickListener listener) {
        this.listener = listener;
    }

    public void setOccupiedSeats(boolean[] occupied) {
        this.occupiedSeats = occupied != null ? occupied : new boolean[0];
        notifyDataSetChanged();
    }

    public void setSelected(int position, boolean selected) {
        if (selected) {
            selectedPositions.add(position);
        } else {
            selectedPositions.remove(position);
        }
        notifyItemChanged(position);
    }

    public void clearSelection() {
        selectedPositions.clear();
        notifyDataSetChanged();
    }

    public int getSelectedCount() {
        return selectedPositions.size();
    }

    public boolean isSelected(int position) {
        return selectedPositions.contains(position);
    }

    @NonNull
    @Override
    public SeatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_seat, parent, false);
        return new SeatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SeatViewHolder holder, int position) {
        holder.tvSeatNumber.setText(String.valueOf(position + 1));

        boolean occupied = position < occupiedSeats.length && occupiedSeats[position];
        boolean selected = selectedPositions.contains(position);

        if (occupied) {
            holder.itemView.setBackgroundColor(Color.LTGRAY);
            holder.tvSeatNumber.setTextColor(Color.GRAY);
            holder.itemView.setEnabled(false);
        } else if (selected) {
            holder.itemView.setBackgroundColor(Color.GREEN);
            holder.tvSeatNumber.setTextColor(Color.WHITE);
            holder.itemView.setEnabled(true);
        } else {
            holder.itemView.setBackgroundColor(Color.WHITE);
            holder.tvSeatNumber.setTextColor(Color.BLACK);
            holder.itemView.setEnabled(true);
        }

        holder.itemView.setOnClickListener(v -> {
            if (!occupied && listener != null) {
                listener.onSeatClick(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return occupiedSeats.length;
    }

    static class SeatViewHolder extends RecyclerView.ViewHolder {
        TextView tvSeatNumber;

        SeatViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSeatNumber = itemView.findViewById(R.id.tvSeatNumber);
        }
    }
}