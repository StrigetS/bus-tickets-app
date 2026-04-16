package com.example.bustickets;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bustickets.adapters.TicketsAdapter;
import com.example.bustickets.models.Ticket;
import com.example.bustickets.network.SupabaseClient;

import java.io.IOException;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TicketsFragment extends Fragment {

    private static final String TAG = "TicketsFragment";
    private static final int LOGIN_REQUEST_CODE = 300;

    private RecyclerView rvTickets;
    private TicketsAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tickets, container, false);
        rvTickets = view.findViewById(R.id.rvTickets);
        rvTickets.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new TicketsAdapter(this::showDeleteConfirmationDialog);
        rvTickets.setAdapter(adapter);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadTickets();
    }

    private void loadTickets() {
        if (!SupabaseClient.getInstance(requireContext()).isLoggedIn()) {
            Toast.makeText(getContext(), "Войдите в аккаунт, чтобы увидеть билеты", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            startActivityForResult(intent, LOGIN_REQUEST_CODE);
            return;
        }

        String userId = SupabaseClient.getInstance(requireContext()).getUserId();
        Log.d(TAG, "Loading tickets for userId: " + userId);

        SupabaseClient.getInstance(requireContext()).getApi()
                .getUserTickets("eq." + userId, "*, trips(*, routes(*), buses(*))")
                .enqueue(new Callback<List<Ticket>>() {
                    @Override
                    public void onResponse(Call<List<Ticket>> call, Response<List<Ticket>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Log.d(TAG, "Tickets loaded: " + response.body().size());
                            adapter.setTickets(response.body());
                            if (response.body().isEmpty()) {
                                Toast.makeText(getContext(), "У вас пока нет билетов", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            handleErrorResponse(response);
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Ticket>> call, Throwable t) {
                        Log.e(TAG, "Network failure: " + t.getMessage());
                        Toast.makeText(getContext(), "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void handleErrorResponse(Response<?> response) {
        String errorMsg = "Ошибка загрузки билетов";
        try {
            if (response.errorBody() != null) {
                String errorBody = response.errorBody().string();
                Log.e(TAG, "Error body: " + errorBody);
                if (errorBody.contains("JWT expired") || errorBody.contains("PGRST303")) {
                    Toast.makeText(getContext(), "Сессия истекла, войдите заново", Toast.LENGTH_LONG).show();
                    SupabaseClient.getInstance(requireContext()).clearSession();
                    Intent intent = new Intent(getActivity(), LoginActivity.class);
                    startActivityForResult(intent, LOGIN_REQUEST_CODE);
                    return;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        Toast.makeText(getContext(), errorMsg, Toast.LENGTH_SHORT).show();
    }

    private void showDeleteConfirmationDialog(Ticket ticket) {
        String routeInfo = "неизвестный маршрут";
        if (ticket.getTrip() != null && ticket.getTrip().getRoute() != null) {
            routeInfo = ticket.getTrip().getRoute().getFromCity() + " → " +
                    ticket.getTrip().getRoute().getToCity();
        }
        String dateInfo = (ticket.getTrip() != null) ? ticket.getTrip().getTripDate() : "";

        new AlertDialog.Builder(requireContext())
                .setTitle("Отмена бронирования")
                .setMessage("Вы уверены, что хотите отменить билет на " + routeInfo + " (" + dateInfo + ")?")
                .setPositiveButton("Отменить", (dialog, which) -> deleteTicket(ticket.getId()))
                .setNegativeButton("Назад", null)
                .show();
    }

    private void deleteTicket(long ticketId) {
        SupabaseClient.getInstance(requireContext()).getApi()
                .deleteTicket("eq." + ticketId)
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(getContext(), "Билет отменён", Toast.LENGTH_SHORT).show();
                            loadTickets();
                        } else {
                            String errorMsg = "Ошибка отмены билета";
                            try {
                                if (response.errorBody() != null) {
                                    errorMsg = response.errorBody().string();
                                }
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                            Toast.makeText(getContext(), errorMsg, Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        Toast.makeText(getContext(), "Ошибка сети: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == LOGIN_REQUEST_CODE && resultCode == getActivity().RESULT_OK) {
            loadTickets();
        }
    }
}