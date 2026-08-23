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
import java.time.OffsetDateTime;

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
    public ConfigurationResponse saveConfiguration(ConfigurationRequest req, User currentUser) {
        Vehicle vehicle = vehicleRepository.findById(req.vehicleId()) // or req.getVehicleId() if using getters
            .orElseThrow(() -> new EntityNotFoundException("Vehicle not found"));

        SavedConfiguration config = new SavedConfiguration();
        config.setUser(currentUser);
        config.setVehicle(vehicle);
        
        // Use OffsetDateTime instead of LocalDateTime
        config.setCreatedAt(OffsetDateTime.now());

        // Map whatever fields are in your ConfigurationRequest record/class
        // e.g. if using a raw configuration string/JSON or individual options:
        if (req.configurationData() != null) {
            config.setConfigurationData(req.configurationData());
        }

        SavedConfiguration saved = savedConfigurationRepository.save(config);
        return mapToDto(saved);
    }

    private ConfigurationResponse mapToDto(SavedConfiguration entity) {
        return new ConfigurationResponse(
            entity.getId(),
            entity.getVehicle().getId(),
            entity.getCreatedAt()
        );
    }
}