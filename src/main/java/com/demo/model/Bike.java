package com.demo.model;

public class Bike {
    private int id;
    private String code;
    private String name;
    private double hourlyRate;
    private int batteryLevel;
    private String station;

    public Bike() {
    }

    public Bike(int id, String code, String name, double hourlyRate, int batteryLevel, String station) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.hourlyRate = hourlyRate;
        this.batteryLevel = batteryLevel;
        this.station = station;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(double hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public int getBatteryLevel() {
        return batteryLevel;
    }

    public void setBatteryLevel(int batteryLevel) {
        this.batteryLevel = batteryLevel;
    }

    public String getStation() {
        return station;
    }

    public void setStation(String station) {
        this.station = station;
    }
}
