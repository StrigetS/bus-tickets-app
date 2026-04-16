package com.example.bustickets.models;

import com.google.gson.annotations.SerializedName;

public class Ticket {

    @SerializedName("id")
    private Long id;

    @SerializedName("user_id")
    private String userId;

    @SerializedName("trip_id")
    private long tripId;

    @SerializedName("seat_number")
    private Integer seatNumber;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("passenger_last_name")
    private String passengerLastName;

    @SerializedName("passenger_first_name")
    private String passengerFirstName;

    @SerializedName("passenger_middle_name")
    private String passengerMiddleName;

    @SerializedName("passenger_passport")
    private String passengerPassport;

    @SerializedName("trips")
    private Trip trip;

    public Ticket() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public long getTripId() {
        return tripId;
    }

    public void setTripId(long tripId) {
        this.tripId = tripId;
    }

    public Integer getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(Integer seatNumber) {
        this.seatNumber = seatNumber;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getPassengerLastName() {
        return passengerLastName;
    }

    public void setPassengerLastName(String passengerLastName) {
        this.passengerLastName = passengerLastName;
    }

    public String getPassengerFirstName() {
        return passengerFirstName;
    }

    public void setPassengerFirstName(String passengerFirstName) {
        this.passengerFirstName = passengerFirstName;
    }

    public String getPassengerMiddleName() {
        return passengerMiddleName;
    }

    public void setPassengerMiddleName(String passengerMiddleName) {
        this.passengerMiddleName = passengerMiddleName;
    }

    public String getPassengerPassport() {
        return passengerPassport;
    }

    public void setPassengerPassport(String passengerPassport) {
        this.passengerPassport = passengerPassport;
    }

    public Trip getTrip() {
        return trip;
    }

    public void setTrip(Trip trip) {
        this.trip = trip;
    }

    public String getPassengerFullName() {
        StringBuilder sb = new StringBuilder();
        if (passengerLastName != null && !passengerLastName.isEmpty()) {
            sb.append(passengerLastName);
        }
        if (passengerFirstName != null && !passengerFirstName.isEmpty()) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(passengerFirstName);
        }
        if (passengerMiddleName != null && !passengerMiddleName.isEmpty()) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(passengerMiddleName);
        }
        return sb.toString();
    }
}