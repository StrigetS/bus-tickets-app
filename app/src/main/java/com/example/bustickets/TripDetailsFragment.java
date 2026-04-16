package com.example.bustickets;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bustickets.adapters.SeatAdapter;
import com.example.bustickets.models.Ticket;
import com.example.bustickets.models.Trip;
import com.example.bustickets.network.SupabaseClient;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TripDetailsFragment extends Fragment {

    private static final String TAG = "TripDetailsFragment";
    private static final String ARG_TRIP_ID = "trip_id";
    private static final int LOGIN_REQUEST_CODE = 200;

    private long tripId;
    private Trip trip;
    private boolean[] occupiedSeats;
    private final Set<Integer> selectedSeats = new HashSet<>();

    private TextView tvTripInfo, tvBusInfo, tvPrice, tvFreeSeats;
    private RecyclerView rvSeats;
    private SeatAdapter seatAdapter;
    private Button btnContinue;

    public static TripDetailsFragment newInstance(long tripId) {
        TripDetailsFragment fragment = new TripDetailsFragment();
        Bundle args = new Bundle();
        args.putLong(ARG_TRIP_ID, tripId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            tripId = getArguments().getLong(ARG_TRIP_ID);
        }
        setHasOptionsMenu(true);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_trip_details, container, false);

        tvTripInfo = view.findViewById(R.id.tvTripInfo);
        tvBusInfo = view.findViewById(R.id.tvBusInfo);
        tvPrice = view.findViewById(R.id.tvPrice);
        tvFreeSeats = view.findViewById(R.id.tvFreeSeats);
        rvSeats = view.findViewById(R.id.rvSeats);
        btnContinue = view.findViewById(R.id.btnBook);

        rvSeats.setLayoutManager(new GridLayoutManager(getContext(), 4));
        seatAdapter = new SeatAdapter(position -> {
            if (occupiedSeats != null && !occupiedSeats[position]) {
                if (selectedSeats.contains(position)) {
                    selectedSeats.remove(position);
                    seatAdapter.setSelected(position, false);
                } else {
                    selectedSeats.add(position);
                    seatAdapter.setSelected(position, true);
                }
                updateContinueButtonState();
            } else {
                Toast.makeText(getContext(), "Место занято", Toast.LENGTH_SHORT).show();
            }
        });
        rvSeats.setAdapter(seatAdapter);

        btnContinue.setOnClickListener(v -> {
            if (!selectedSeats.isEmpty()) {
                checkAuthAndProceed();
            } else {
                Toast.makeText(getContext(), "Выберите хотя бы одно место", Toast.LENGTH_SHORT).show();
            }
        });

        loadTripDetails();
        return view;
    }

    private void loadTripDetails() {
        SupabaseClient.getInstance(requireContext()).getApi()
                .getTripById("eq." + tripId, "*,routes(*),buses(*)")
                .enqueue(new Callback<List<Trip>>() {
                    @Override
                    public void onResponse(Call<List<Trip>> call, Response<List<Trip>> response) {
                        if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                            trip = response.body().get(0);
                            displayTripInfo();

                            if (trip.getBus() == null) {
                                tvFreeSeats.setText("Схема мест недоступна");
                                btnContinue.setEnabled(true);
                                btnContinue.setText("Продолжить (без места)");
                            } else {
                                int capacity = trip.getBus().getCapacity();
                                occupiedSeats = new boolean[capacity];
                                seatAdapter.setOccupiedSeats(occupiedSeats);
                                loadOccupiedSeats();
                                updateFreeSeatsCount();
                            }
                        } else {
                            handleErrorResponse(response);
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Trip>> call, Throwable t) {
                        Toast.makeText(getContext(), "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void displayTripInfo() {
        if (trip.getRoute() != null) {
            tvTripInfo.setText(String.format("%s → %s\n%s – %s\nДата: %s",
                    trip.getRoute().getFromCity(),
                    trip.getRoute().getToCity(),
                    trip.getDepartureTime(),
                    trip.getArrivalTime(),
                    trip.getTripDate()));
        }
        if (trip.getBus() != null) {
            tvBusInfo.setText(String.format("Автобус: %s (%s)",
                    trip.getBus().getBusNumber(),
                    trip.getBus().getModel()));
        } else {
            tvBusInfo.setText("Автобус не назначен");
        }
        tvPrice.setText(String.format("Цена: %.2f ₽", trip.getPrice()));
    }

    private void loadOccupiedSeats() {
        if (trip.getBus() == null) return;

        SupabaseClient.getInstance(requireContext()).getApi()
                .getBookedSeats("eq." + tripId, "seat_number")
                .enqueue(new Callback<List<Ticket>>() {
                    @Override
                    public void onResponse(Call<List<Ticket>> call, Response<List<Ticket>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            for (Ticket ticket : response.body()) {
                                Integer seat = ticket.getSeatNumber();
                                if (seat != null && seat >= 0 && seat < occupiedSeats.length) {
                                    occupiedSeats[seat] = true;
                                }
                            }
                        }
                        seatAdapter.setOccupiedSeats(occupiedSeats);
                        updateFreeSeatsCount();
                        updateContinueButtonState();
                    }

                    @Override
                    public void onFailure(Call<List<Ticket>> call, Throwable t) {
                        Toast.makeText(getContext(), "Ошибка загрузки занятых мест", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void updateFreeSeatsCount() {
        if (occupiedSeats != null) {
            int free = 0;
            for (boolean occ : occupiedSeats) free += occ ? 0 : 1;
            tvFreeSeats.setText("Свободных мест: " + free + " из " + occupiedSeats.length);
        }
    }

    private void updateContinueButtonState() {
        btnContinue.setEnabled(!selectedSeats.isEmpty() || (trip != null && trip.getBus() == null));
        if (trip != null && trip.getBus() == null) {
            btnContinue.setText("Продолжить (без места)");
        } else {
            btnContinue.setText("Продолжить (" + selectedSeats.size() + " мест)");
        }
    }

    private void checkAuthAndProceed() {
        if (!SupabaseClient.getInstance(requireContext()).isLoggedIn()) {
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            startActivityForResult(intent, LOGIN_REQUEST_CODE);
            return;
        }
        startPassengerDataInput();
    }

    private void startPassengerDataInput() {
        if (trip.getBus() == null) {
            bookTicket(null, null,
                    () -> requireActivity().finish(),
                    () -> Toast.makeText(getContext(), "Не удалось забронировать", Toast.LENGTH_SHORT).show());
            return;
        }

        Set<Integer> remainingSeats = new HashSet<>(selectedSeats);
        showPassengerDialogForSeat(remainingSeats);
    }

    private void showPassengerDialogForSeat(Set<Integer> remainingSeats) {
        if (remainingSeats.isEmpty()) {
            Toast.makeText(getContext(), "Все билеты оформлены!", Toast.LENGTH_SHORT).show();
            requireActivity().finish();
            return;
        }

        int seat = remainingSeats.iterator().next();
        remainingSeats.remove(seat);

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext());
        builder.setTitle("Данные пассажира (место " + (seat + 1) + ")");

        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_passenger, null);
        EditText etLastName = dialogView.findViewById(R.id.etLastName);
        EditText etFirstName = dialogView.findViewById(R.id.etFirstName);
        EditText etMiddleName = dialogView.findViewById(R.id.etMiddleName);
        EditText etPassport = dialogView.findViewById(R.id.etPassport);

        builder.setView(dialogView);
        builder.setPositiveButton("Забронировать", (dialog, which) -> {
            String lastName = etLastName.getText().toString().trim();
            String firstName = etFirstName.getText().toString().trim();
            String middleName = etMiddleName.getText().toString().trim();
            String passport = etPassport.getText().toString().trim();

            if (TextUtils.isEmpty(lastName) || TextUtils.isEmpty(firstName) || TextUtils.isEmpty(passport)) {
                Toast.makeText(getContext(), "Заполните фамилию, имя и паспорт", Toast.LENGTH_SHORT).show();
                remainingSeats.add(seat);
                showPassengerDialogForSeat(remainingSeats);
                return;
            }

            PassengerData passenger = new PassengerData(lastName, firstName, middleName, passport);
            bookTicket(seat, passenger,
                    () -> showPassengerDialogForSeat(remainingSeats),
                    () -> {
                        Toast.makeText(getContext(), "Ошибка бронирования места " + (seat + 1) + ". Попробуйте снова.", Toast.LENGTH_LONG).show();
                        remainingSeats.add(seat);
                        showPassengerDialogForSeat(remainingSeats);
                    });
        });
        builder.setNegativeButton("Отмена", (dialog, which) -> {
            selectedSeats.clear();
            seatAdapter.clearSelection();
            updateContinueButtonState();
        });
        builder.setCancelable(false);
        builder.show();
    }

    private void bookTicket(Integer seatNumber, PassengerData passengerData,
                            Runnable onSuccess, Runnable onError) {
        String userId = SupabaseClient.getInstance(requireContext()).getUserId();

        Ticket ticket = new Ticket();
        ticket.setUserId(userId);
        ticket.setTripId(tripId);
        ticket.setSeatNumber(seatNumber);
        if (passengerData != null) {
            ticket.setPassengerLastName(passengerData.lastName);
            ticket.setPassengerFirstName(passengerData.firstName);
            ticket.setPassengerMiddleName(passengerData.middleName);
            ticket.setPassengerPassport(passengerData.passport);
        }

        SupabaseClient.getInstance(requireContext()).getApi()
                .createTicket(ticket)
                .enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(getContext(),
                                    "Билет на место " + (seatNumber + 1) + " забронирован",
                                    Toast.LENGTH_SHORT).show();
                            if (onSuccess != null) onSuccess.run();
                        } else {
                            handleErrorResponse(response);
                            if (onError != null) onError.run();
                        }
                    }

                    @Override
                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                        Toast.makeText(getContext(),
                                "Ошибка сети: " + t.getMessage(),
                                Toast.LENGTH_SHORT).show();
                        if (onError != null) onError.run();
                    }
                });
    }

    private void handleErrorResponse(Response<?> response) {
        String errorMsg = "Ошибка";
        try {
            if (response.errorBody() != null) {
                String errorBody = response.errorBody().string();
                Log.e(TAG, "Error: " + errorBody);
                if (errorBody.contains("JWT expired") || errorBody.contains("PGRST303")) {
                    Toast.makeText(getContext(), "Сессия истекла, войдите заново", Toast.LENGTH_LONG).show();
                    SupabaseClient.getInstance(requireContext()).clearSession();
                    Intent intent = new Intent(getActivity(), LoginActivity.class);
                    startActivityForResult(intent, LOGIN_REQUEST_CODE);
                    return;
                }
                if (errorBody.contains("duplicate key") || errorBody.contains("23505")) {
                    errorMsg = "Это место уже занято";
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        Toast.makeText(getContext(), errorMsg, Toast.LENGTH_LONG).show();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == LOGIN_REQUEST_CODE && resultCode == getActivity().RESULT_OK) {
            startPassengerDataInput();
        }
    }

    private static class PassengerData {
        String lastName, firstName, middleName, passport;

        PassengerData(String lastName, String firstName, String middleName, String passport) {
            this.lastName = lastName;
            this.firstName = firstName;
            this.middleName = middleName;
            this.passport = passport;
        }
    }
}