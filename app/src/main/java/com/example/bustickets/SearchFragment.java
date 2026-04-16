package com.example.bustickets;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bustickets.adapters.TripsAdapter;
import com.example.bustickets.models.Trip;
import com.example.bustickets.network.SupabaseClient;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SearchFragment extends Fragment {

    private EditText etFrom, etTo, etDate;
    private Button btnSearch;
    private RecyclerView rvTrips;
    private TripsAdapter adapter;
    private String selectedDate;
    private Trip pendingTrip;

    private static final int LOGIN_REQUEST_CODE = 100;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_search, container, false);

        etFrom = view.findViewById(R.id.etFrom);
        etTo = view.findViewById(R.id.etTo);
        etDate = view.findViewById(R.id.etDate);
        btnSearch = view.findViewById(R.id.btnSearch);
        rvTrips = view.findViewById(R.id.rvRoutes);

        adapter = new TripsAdapter(trip -> {
            if (selectedDate == null) {
                Toast.makeText(getContext(), "Выберите дату", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!SupabaseClient.getInstance(requireContext()).isLoggedIn()) {
                pendingTrip = trip;
                Intent intent = new Intent(getContext(), LoginActivity.class);
                startActivityForResult(intent, LOGIN_REQUEST_CODE);
            } else {
                openTripDetails(trip);
            }
        });

        rvTrips.setLayoutManager(new LinearLayoutManager(getContext()));
        rvTrips.setAdapter(adapter);

        etDate.setOnClickListener(v -> showDatePicker());
        btnSearch.setOnClickListener(v -> performSearch());

        return view;
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePicker = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    Calendar selected = Calendar.getInstance();
                    selected.set(year, month, dayOfMonth);
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                    selectedDate = sdf.format(selected.getTime());
                    etDate.setText(selectedDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePicker.show();
    }

    private void performSearch() {
        String from = etFrom.getText().toString().trim();
        String to = etTo.getText().toString().trim();

        if (from.isEmpty() || to.isEmpty()) {
            Toast.makeText(getContext(), "Введите города", Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedDate == null) {
            Toast.makeText(getContext(), "Выберите дату", Toast.LENGTH_SHORT).show();
            return;
        }

        SupabaseClient.getInstance(requireContext()).getApi()
                .searchTrips(
                        "*,routes(*),buses(*)",
                        "eq." + from,
                        "eq." + to,
                        "eq." + selectedDate
                )
                .enqueue(new Callback<List<Trip>>() {
                    @Override
                    public void onResponse(Call<List<Trip>> call, Response<List<Trip>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            adapter.setTrips(response.body());
                            if (response.body().isEmpty()) {
                                Toast.makeText(getContext(), "Рейсов не найдено", Toast.LENGTH_SHORT).show();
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

    private void handleErrorResponse(Response<?> response) {
        String errorMsg = "Ошибка загрузки рейсов";
        try {
            if (response.errorBody() != null) {
                String errorBody = response.errorBody().string();
                Log.e("Search", "Error: " + errorBody);
                if (errorBody.contains("JWT expired") || errorBody.contains("PGRST303")) {
                    Toast.makeText(getContext(), "Сессия истекла, войдите заново", Toast.LENGTH_LONG).show();
                    SupabaseClient.getInstance(requireContext()).clearSession();
                    Intent intent = new Intent(getContext(), LoginActivity.class);
                    startActivityForResult(intent, LOGIN_REQUEST_CODE);
                    return;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        Toast.makeText(getContext(), errorMsg, Toast.LENGTH_SHORT).show();
    }

    private void openTripDetails(Trip trip) {
        Intent intent = new Intent(getActivity(), TripDetailsActivity.class);
        intent.putExtra("trip_id", trip.getId());
        startActivity(intent);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == LOGIN_REQUEST_CODE && resultCode == requireActivity().RESULT_OK) {
            if (pendingTrip != null) {
                openTripDetails(pendingTrip);
                pendingTrip = null;
            } else {
                Toast.makeText(getContext(), "Вход выполнен", Toast.LENGTH_SHORT).show();
            }
        }
    }
}