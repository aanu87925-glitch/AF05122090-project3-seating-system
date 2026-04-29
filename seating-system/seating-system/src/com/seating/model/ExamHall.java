package com.seating.model;

public class ExamHall {
    private int    hallId;
    private String hallName;
    private String location;
    private int    capacity;

    public ExamHall() { }

    public ExamHall(String hallName, String location, int capacity) {
        this.hallName = hallName;
        this.location = location;
        this.capacity = capacity;
    }

    public int    getHallId()   { return hallId; }
    public String getHallName() { return hallName; }
    public String getLocation() { return location; }
    public int    getCapacity() { return capacity; }

    public void setHallId(int hallId)        { this.hallId = hallId; }
    public void setHallName(String hallName) { this.hallName = hallName; }
    public void setLocation(String location) { this.location = location; }
    public void setCapacity(int capacity)    { this.capacity = capacity; }

    @Override
    public String toString() {
        return String.format("ID:%-3d | %-15s | %-25s | Capacity:%d",
                hallId, hallName, location == null ? "-" : location, capacity);
    }
}
