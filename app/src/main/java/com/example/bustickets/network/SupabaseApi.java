package com.example.bustickets.network;

import com.example.bustickets.models.Bus;
import com.example.bustickets.models.Route;
import com.example.bustickets.models.Ticket;
import com.example.bustickets.models.Trip;

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface SupabaseApi {
    @GET("routes")
    Call<List<Route>> getRoutes(
            @Query("from_city") String fromCity,
            @Query("to_city") String toCity
    );

    @GET("trips")
    Call<List<Trip>> searchTrips(
            @Query("select") String select,
            @Query("routes.from_city") String fromCityFilter,
            @Query("routes.to_city") String toCityFilter,
            @Query("trip_date") String dateFilter
    );

    @GET("trips")
    Call<List<Trip>> getTripById(
            @Query("id") String idFilter,
            @Query("select") String select
    );

    @GET("tickets")
    Call<List<Ticket>> getUserTickets(
            @Query("user_id") String userId,
            @Query("select") String select
    );

    @GET("tickets")
    Call<List<Ticket>> getBookedSeats(
            @Query("trip_id") String tripIdFilter,
            @Query("select") String select
    );

    @POST("tickets")
    Call<ResponseBody> createTicket(@Body Ticket ticket);

    @DELETE("tickets")
    Call<Void> deleteTicket(@Query("id") String idFilter);
}