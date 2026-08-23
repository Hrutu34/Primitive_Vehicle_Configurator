package com.primitive.configurator.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.primitive.configurator.dto.ConfigurationRequest;
import com.primitive.configurator.dto.ConfigurationResponse;
import com.primitive.configurator.domain.SavedConfiguration;
import com.primitive.configurator.domain.Vehicle;
import com.primitive.configurator.repository.SavedConfigurationRepository;
import com.primitive.configurator.repository.VehicleRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.lang.Nullable;

@Service
public class ConfigurationService {

    private final VehicleRepository vehicleRepository;
    private final SavedConfigurationRepository savedConfigurationRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ConfigurationService(VehicleRepository vehicleRepository, SavedConfigurationRepository savedConfigurationRepository) {
        this.vehicleRepository = vehicleRepository;
        this.savedConfigurationRepository = savedConfigurationRepository;
    }

    public ConfigurationResponse priceConfiguration(ConfigurationRequest req) {
        ConfigurationResponse resp = new ConfigurationResponse();
        Optional<Vehicle> optV = vehicleRepository.findById(req.getVehicleId());
        Vehicle v = optV.orElse(null);
        BigDecimal base = (v != null && v.getBasePrice() != null) ? v.getBasePrice() : BigDecimal.ZERO;
        resp.setBasePrice(base);
        Map<String, BigDecimal> breakdown = new HashMap<>();
        breakdown.put("base", base);

        final JsonNode metadata;
        if (v != null && v.getMetadata() != null) {
            JsonNode tmp = null;
            try { tmp = objectMapper.readTree(v.getMetadata()); } catch (Exception ignored) {}
            metadata = tmp;
        } else {
            metadata = null;
        }

        if (req.getSelections() != null) {
            req.getSelections().forEach((k, val) -> {
                BigDecimal add = BigDecimal.ZERO;
                // try metadata lookup: metadata.options.{k}.{val} -> numeric price
                try {
                    if (metadata != null) {
                        JsonNode opt = metadata.path("options").path(k).path(val);
                        if (opt.isNumber()) add = new BigDecimal(opt.asDouble());
                    }
                } catch (Exception ignored) {}

                // fallback heuristic if metadata missing
                if (add.compareTo(BigDecimal.ZERO) == 0) {
                    add = BigDecimal.valueOf(val != null ? val.length() * 10 : 0);
                }
                breakdown.put(k, add);
            });
        }

        BigDecimal total = breakdown.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        resp.setBreakdown(breakdown);
        resp.setTotalPrice(total);
        return resp;
    }

    @Transactional
    public ConfigurationResponse saveConfiguration(ConfigurationRequest req, User currentUser) {
        Vehicle vehicle = vehicleRepository.findById(req.getVehicleId())
            .orElseThrow(() -> new EntityNotFoundException("Vehicle not found with ID: " + req.getVehicleId()));

        SavedConfiguration config = new SavedConfiguration();
        config.setUser(currentUser);
        config.setVehicle(vehicle);
        config.setColor(req.getColor());
        config.setWheels(req.getWheels());
        config.setInterior(req.getInterior());
        config.setPackageOption(req.getPackageOption());
        config.setTotalPrice(calculatePrice(vehicle, req));
        config.setCreatedAt(LocalDateTime.now());

        SavedConfiguration saved = savedConfigurationRepository.save(config);
        return mapToDto(saved);
    }

    @Nullable
    public SavedConfiguration findSaved(String id) {
        return savedConfigurationRepository.findById(id).orElse(null);
    }

    @Nullable
    public String getVehicleMetadata(String vehicleId) {
        Optional<Vehicle> opt = vehicleRepository.findById(vehicleId);
        return opt.map(Vehicle::getMetadata).orElse(null);
    }
}
