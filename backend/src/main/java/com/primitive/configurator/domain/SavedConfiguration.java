package com.primitive.configurator.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "saved_configurations")
public class SavedConfiguration {
    @Id
    @Column(columnDefinition = "uuid")
    private String id;

    @Column(name = "vehicle_id")
    private String vehicleId;

    @Lob
    private String selections; // JSON string

    @Column(name = "total_price")
    private BigDecimal totalPrice;

    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    public SavedConfiguration() { this.id = UUID.randomUUID().toString(); this.createdAt = OffsetDateTime.now(); }

    // getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getVehicleId() { return vehicleId; }
    public void setVehicleId(String vehicleId) { this.vehicleId = vehicleId; }
    public String getSelections() { return selections; }
    public void setSelections(String selections) { this.selections = selections; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
