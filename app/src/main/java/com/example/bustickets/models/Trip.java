package com.example.bustickets.models;

import com.google.gson.annotations.SerializedName;

public class Trip {
    @SerializedName("id")
    private long id;

    @SerializedName("route_id")
    private long routeId;

    @SerializedName("bus_id")
    private long busId;

    @SerializedName("trip_date")
    private String tripDate;

    @SerializedName("departure_time")
    private String departureTime;

    @SerializedName("arrival_time")
    private String arrivalTime;

    @SerializedName("price")
    private double price;

    @SerializedName("routes")
    private Route route;
    @SerializedName("buses")
    private Bus bus;

    private boolean[] occupiedSeats;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getRouteId() {
        return routeId;
    }

    public void setRouteId(long routeId) {
        this.routeId = routeId;
    }

    public long getBusId() {
        return busId;
    }

    public void setBusId(long busId) {
        this.busId = busId;
    }

    public String getTripDate() {
        return tripDate;
    }

    public void setTripDate(String tripDate) {
        this.tripDate = tripDate;
    }

    public String getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(String departureTime) {
        this.departureTime = departureTime;
    }

    public String getArrivalTime() {
        return arrivalTime;
    }

    public void setArrivalTime(String arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public Route getRoute() {
        return route;
    }

    public void setRoute(Route route) {
        this.route = route;
    }

    public Bus getBus() {
        return bus;
    }

    public void setBus(Bus bus) {
        this.bus = bus;
    }

    public boolean[] getOccupiedSeats() {
        return occupiedSeats;
    }

    public void setOccupiedSeats(boolean[] occupiedSeats) {
        this.occupiedSeats = occupiedSeats;
    }

    public int getFreeSeatsCount() {
        if (bus == null || occupiedSeats == null) return 0;
        int free = 0;
        for (boolean occupied : occupiedSeats) {
            if (!occupied) free++;
        }
        return free;
    }
}