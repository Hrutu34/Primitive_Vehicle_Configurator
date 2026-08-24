package com.primitive.configurator.service;

import com.primitive.configurator.domain.SavedConfiguration;
import com.primitive.configurator.domain.User;
import com.primitive.configurator.domain.Vehicle;
import com.primitive.configurator.dto.ConfigurationRequest;
import com.primitive.configurator.dto.ConfigurationResponse;
import com.primitive.configurator.repository.SavedConfigurationRepository;
import com.primitive.configurator.repository.VehicleRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Objects;

@Service
public class ConfigurationService {

    private final SavedConfigurationRepository savedConfigurationRepository;
    private final VehicleRepository vehicleRepository;

    public ConfigurationService(SavedConfigurationRepository savedConfigurationRepository,
                                VehicleRepository vehicleRepository) {
        this.savedConfigurationRepository = savedConfigurationRepository;
        this.vehicleRepository = vehicleRepository;
    }

    @Transactional
    public SavedConfiguration saveConfiguration(ConfigurationRequest req, User currentUser) {
        if (req.getVehicleId() == null) {
            throw new EntityNotFoundException("Vehicle ID is required");
        }
        
        String vehicleId = Objects.requireNonNull(req.getVehicleId());
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
            .orElseThrow(() -> new EntityNotFoundException("Vehicle not found"));

        SavedConfiguration config = new SavedConfiguration();
        config.setVehicleId(vehicle.getId());
        
        // Convert selections map to JSON string for storage
        if (req.getSelections() != null) {
            config.setSelections(convertSelectionsToJson(req.getSelections()));
            config.setTotalPrice(calculatePrice(vehicle.getBasePrice(), req.getSelections()));
        } else {
            config.setTotalPrice(vehicle.getBasePrice());
        }

        return savedConfigurationRepository.save(config);
    }

    public ConfigurationResponse priceConfiguration(ConfigurationRequest req) {
        if (req.getVehicleId() == null) {
            throw new EntityNotFoundException("Vehicle ID is required");
        }
        
        String vehicleId = Objects.requireNonNull(req.getVehicleId());
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
            .orElseThrow(() -> new EntityNotFoundException("Vehicle not found"));
        
        // Calculate total price based on vehicle and selections
        BigDecimal totalPrice = vehicle.getBasePrice();
        java.util.Map<String, BigDecimal> breakdown = new java.util.HashMap<>();
        
        if (req.getSelections() != null) {
            totalPrice = calculatePrice(totalPrice, req.getSelections());
            breakdown = calculateBreakdown(vehicle.getBasePrice(), req.getSelections());
        }
        
        ConfigurationResponse response = new ConfigurationResponse();
        response.setBasePrice(vehicle.getBasePrice());
        response.setTotalPrice(totalPrice);
        response.setBreakdown(breakdown);
        return response;
    }

    public SavedConfiguration findSaved(String id) {
        if (id == null) {
            return null;
        }
        return savedConfigurationRepository.findById(id).orElse(null);
    }

    public String getVehicleMetadata(String vehicleId) {
        if (vehicleId == null) {
            return null;
        }
        
        java.util.Optional<Vehicle> vehicle = vehicleRepository.findById(vehicleId);
        if (vehicle.isPresent()) {
            return vehicle.get().getMetadata();
        }
        return null;
    }

    private String convertSelectionsToJson(java.util.Map<String, String> selections) {
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            return mapper.writeValueAsString(selections);
        } catch (Exception e) {
            return "{}";
        }
    }

    private BigDecimal calculatePrice(BigDecimal basePrice, java.util.Map<String, String> selections) {
        // Add logic to calculate additional costs from selections
        BigDecimal total = basePrice;
        // For now, just return base price - implement logic as needed based on selection rules
        return total;
    }

    private java.util.Map<String, BigDecimal> calculateBreakdown(BigDecimal basePrice, java.util.Map<String, String> selections) {
        java.util.Map<String, BigDecimal> breakdown = new java.util.HashMap<>();
        breakdown.put("base", basePrice);
        // Add additional cost breakdowns here as needed
        return breakdown;
    }
}