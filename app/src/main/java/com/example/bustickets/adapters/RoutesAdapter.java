package com.example.bustickets.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bustickets.R;
import com.example.bustickets.models.Route;

import java.util.ArrayList;
import java.util.List;

public class RoutesAdapter extends RecyclerView.Adapter<RoutesAdapter.ViewHolder> {

    private List<Route> routes = new ArrayList<>();
    private OnRouteClickListener listener;
    private Route selectedRoute;

    public interface OnRouteClickListener {
        void onRouteClick(Route route);
    }

    public RoutesAdapter(OnRouteClickListener listener) {
        this.listener = listener;
    }

    public void setRoutes(List<Route> routes) {
        this.routes = routes;
        notifyDataSetChanged();
    }

    public Route getSelectedRoute() {
        return selectedRoute;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_route, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Route route = routes.get(position);
        holder.tvFromTo.setText(route.getFromCity() + " → " + route.getToCity());
        holder.tvTime.setText(route.getDepartureTime() + " – " + route.getArrivalTime());
        holder.itemView.setOnClickListener(v -> {
            selectedRoute = route;
            listener.onRouteClick(route);
        });
    }

    @Override
    public int getItemCount() {
        return routes.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvFromTo, tvTime;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFromTo = itemView.findViewById(R.id.tvFromTo);
            tvTime = itemView.findViewById(R.id.tvTime);
        }
    }
}