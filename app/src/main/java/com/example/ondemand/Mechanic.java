package com.example.ondemand;

public class Mechanic {
    public int id;
    public String name, phone, specialization;
    public double latitude, longitude, distance;

    public Mechanic(int id, String name, String phone, String specialization, double latitude, double longitude, double distance) {

        this.id = id;
        this.name = name;
        this.phone = phone;
        this.specialization = specialization;
        this.latitude = latitude;
        this.longitude = longitude;
        this.distance = distance;
    }
}
