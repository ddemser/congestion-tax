package com.congestiontax.model;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalTime;

public class TaxTimeSlot {

    @JsonFormat(pattern = "HH:mm")
    private LocalTime startTime;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime endTime;

    private int fee;

    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }

    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }

    public int getFee() { return fee; }
    public void setFee(int fee) { this.fee = fee; }

    public boolean covers(LocalTime time) {
        return !time.isBefore(startTime) && time.isBefore(endTime);
    }
}
