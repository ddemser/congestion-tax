package com.congestiontax.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class TaxCalculationRequest {

    @NotNull(message = "vehicleType is required")
    private String vehicleType;

    @NotNull(message = "city is required")
    private String city;

    @NotEmpty(message = "timestamps must not be empty")
    private List<String> timestamps;

    public String getVehicleType() { return vehicleType; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public List<String> getTimestamps() { return timestamps; }
    public void setTimestamps(List<String> timestamps) { this.timestamps = timestamps; }
}
