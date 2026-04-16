package com.example.bustickets.adapters;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bustickets.R;
import com.example.bustickets.models.Ticket;

import java.util.ArrayList;
import java.util.List;

public class TicketsAdapter extends RecyclerView.Adapter<TicketsAdapter.ViewHolder> {

    private List<Ticket> tickets = new ArrayList<>();
    private final OnTicketLongClickListener longClickListener;

    public interface OnTicketLongClickListener {
        void onTicketLongClick(Ticket ticket);
    }

    public TicketsAdapter(OnTicketLongClickListener listener) {
        this.longClickListener = listener;
    }

    public void setTickets(List<Ticket> tickets) {
        this.tickets = tickets;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_ticket, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Ticket ticket = tickets.get(position);
        holder.bind(ticket);

        holder.itemView.setOnLongClickListener(v -> {
            if (longClickListener != null) {
                longClickListener.onTicketLongClick(ticket);
                return true;
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return tickets.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvFromTo, tvDateTime, tvBus, tvSeat, tvPassenger;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFromTo = itemView.findViewById(R.id.tvFromTo);
            tvDateTime = itemView.findViewById(R.id.tvDateTime);
            tvBus = itemView.findViewById(R.id.tvBus);
            tvSeat = itemView.findViewById(R.id.tvSeat);
            tvPassenger = itemView.findViewById(R.id.tvPassenger);
        }

        void bind(Ticket ticket) {
            if (ticket.getTrip() != null) {
                if (ticket.getTrip().getRoute() != null) {
                    tvFromTo.setText(ticket.getTrip().getRoute().getFromCity() + " → " + ticket.getTrip().getRoute().getToCity());
                } else {
                    tvFromTo.setText("Маршрут не найден");
                }

                String dateTime = ticket.getTrip().getTripDate() + "  " +
                        ticket.getTrip().getDepartureTime() + " – " + ticket.getTrip().getArrivalTime();
                tvDateTime.setText(dateTime);

                if (ticket.getTrip().getBus() != null) {
                    tvBus.setText("Автобус: " + ticket.getTrip().getBus().getBusNumber() + " (" + ticket.getTrip().getBus().getModel() + ")");
                } else {
                    tvBus.setText("");
                }
            } else {
                tvFromTo.setText("Данные рейса отсутствуют");
                tvDateTime.setText("");
                tvBus.setText("");
            }

            if (ticket.getSeatNumber() != null) {
                tvSeat.setText("Место: " + (ticket.getSeatNumber() + 1));
            } else {
                tvSeat.setText("Место: не указано");
            }

            if (!TextUtils.isEmpty(ticket.getPassengerLastName())) {
                String passenger = ticket.getPassengerFullName();
                tvPassenger.setText("Пассажир: " + passenger);
                tvPassenger.setVisibility(View.VISIBLE);
            } else {
                tvPassenger.setVisibility(View.GONE);
            }
        }
    }
}