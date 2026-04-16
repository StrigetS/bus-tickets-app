package com.example.bustickets.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bustickets.R;
import com.example.bustickets.models.Trip;

import java.util.ArrayList;
import java.util.List;

public class TripsAdapter extends RecyclerView.Adapter<TripsAdapter.ViewHolder> {

    private List<Trip> trips = new ArrayList<>();
    private final OnTripClickListener listener;
    private Trip selectedTrip;

    public interface OnTripClickListener {
        void onTripClick(Trip trip);
    }

    public TripsAdapter(OnTripClickListener listener) {
        this.listener = listener;
    }

    public void setTrips(List<Trip> trips) {
        this.trips = trips;
        notifyDataSetChanged();
    }

    public Trip getSelectedTrip() {
        return selectedTrip;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_trip, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Trip trip = trips.get(position);
        holder.bind(trip);

        holder.itemView.setOnClickListener(v -> {
            selectedTrip = trip;
            listener.onTripClick(trip);
        });
    }

    @Override
    public int getItemCount() {
        return trips.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvFromTo, tvDateTime, tvPrice, tvSeats;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFromTo = itemView.findViewById(R.id.tvFromTo);
            tvDateTime = itemView.findViewById(R.id.tvDateTime);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvSeats = itemView.findViewById(R.id.tvSeats);
        }

        void bind(Trip trip) {
            if (trip.getRoute() != null) {
                tvFromTo.setText(trip.getRoute().getFromCity() + " → " + trip.getRoute().getToCity());
            } else {
                tvFromTo.setText("Маршрут неизвестен");
            }

            String dateTime = trip.getTripDate() + "  " + trip.getDepartureTime() + " – " + trip.getArrivalTime();
            tvDateTime.setText(dateTime);

            tvPrice.setText(String.format("Цена: %.2f ₽", trip.getPrice()));

            if (trip.getBus() != null) {
                tvSeats.setText("Мест: " + trip.getBus().getCapacity());
            } else {
                tvSeats.setText("");
            }
        }
    }
}