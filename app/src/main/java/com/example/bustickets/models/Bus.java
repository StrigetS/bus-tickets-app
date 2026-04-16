package com.example.bustickets.models;

import com.google.gson.annotations.SerializedName;

public class Bus {
    @SerializedName("id")
    private long id;

    @SerializedName("bus_number")
    private String busNumber;

    @SerializedName("capacity")
    private int capacity;

    @SerializedName("model")
    private String model;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getBusNumber() {
        return busNumber;
    }

    public void setBusNumber(String busNumber) {
        this.busNumber = busNumber;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }
}