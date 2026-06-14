package com.primitive.configurator.dto;

import java.util.Map;

public class ConfigurationRequest {
    private String vehicleId;
    private Map<String, String> selections; // e.g., { "color":"color-1", "wheels":"wheel-2" }

    public String getVehicleId() { return vehicleId; }
    public void setVehicleId(String vehicleId) { this.vehicleId = vehicleId; }
    public Map<String, String> getSelections() { return selections; }
    public void setSelections(Map<String, String> selections) { this.selections = selections; }
}
