package com.primitive.configurator.dto;

import java.math.BigDecimal;
import java.util.Map;

public class ConfigurationResponse {
    private BigDecimal basePrice;
    private BigDecimal totalPrice;
    private Map<String, BigDecimal> breakdown;

    public BigDecimal getBasePrice() { return basePrice; }
    public void setBasePrice(BigDecimal basePrice) { this.basePrice = basePrice; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
    public Map<String, BigDecimal> getBreakdown() { return breakdown; }
    public void setBreakdown(Map<String, BigDecimal> breakdown) { this.breakdown = breakdown; }
}
