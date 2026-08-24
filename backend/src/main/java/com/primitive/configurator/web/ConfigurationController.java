package com.primitive.configurator.web;

import com.primitive.configurator.dto.ConfigurationRequest;
import com.primitive.configurator.dto.ConfigurationResponse;
import com.primitive.configurator.service.ConfigurationService;
import com.primitive.configurator.domain.SavedConfiguration;
import com.primitive.configurator.domain.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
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
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return ResponseEntity.status(401).body(Map.of("error", "User not authenticated"));
        }
        SavedConfiguration s = configurationService.saveConfiguration(req, currentUser);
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

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            Object principal = authentication.getPrincipal();
            if (principal instanceof UserDetails) {
                UserDetails userDetails = (UserDetails) principal;
                // Create or fetch User entity from database using email/username
                User user = new User();
                user.setEmail(userDetails.getUsername());
                return user;
            }
        }
        return null;
    }
}
