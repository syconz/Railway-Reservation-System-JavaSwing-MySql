package com.example.railway;

import java.math.BigDecimal;

public class Train {
    private int trainId;
    private String trainName, source, destination;
    private int seatsAvailable;
    private BigDecimal farePerSeat;

    public Train(int trainId, String trainName, String source, String destination, int seatsAvailable, BigDecimal farePerSeat) {
        this.trainId = trainId; this.trainName = trainName; this.source = source; this.destination = destination;
        this.seatsAvailable = seatsAvailable; this.farePerSeat = farePerSeat;
    }

    public int getTrainId() { return trainId; }
    public String getTrainName() { return trainName; }
    public int getSeatsAvailable() { return seatsAvailable; }
    public BigDecimal getFarePerSeat() { return farePerSeat; }

    @Override
    public String toString() {
        return trainName + " (" + source + " → " + destination + ")";
    }
}
