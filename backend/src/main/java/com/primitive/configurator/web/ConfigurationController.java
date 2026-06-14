package com.primitive.configurator.web;

import com.primitive.configurator.dto.ConfigurationRequest;
import com.primitive.configurator.dto.ConfigurationResponse;
import com.primitive.configurator.service.ConfigurationService;
import com.primitive.configurator.domain.SavedConfiguration;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/configurations")
public class ConfigurationController {

    private final ConfigurationService configurationService;

    public ConfigurationController(ConfigurationService configurationService) {
        this.configurationService = configurationService;
    }

    @PostMapping("/price")
    public ResponseEntity<ConfigurationResponse> price(@RequestBody ConfigurationRequest req) {
        return ResponseEntity.ok(configurationService.priceConfiguration(req));
    }

    @PostMapping("")
    public ResponseEntity<?> save(@RequestBody ConfigurationRequest req) {
        SavedConfiguration s = configurationService.saveConfiguration(req);
        return ResponseEntity.ok().body(Map.of("id", s.getId(), "totalPrice", s.getTotalPrice()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getSaved(@PathVariable String id) {
        SavedConfiguration s = configurationService.findSaved(id);
        if (s == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(s);
    }

    @GetMapping("/schema/{vehicleId}")
    public ResponseEntity<?> getSchema(@PathVariable String vehicleId) {
        // returns vehicle metadata JSON if exists
        String meta = configurationService.getVehicleMetadata(vehicleId);
        if (meta == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok().body(meta);
    }
}
