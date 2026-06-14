Dynamic Configurator Engine (scaffold)

Endpoints:
- POST /api/configurations/price
  Request: { vehicleId: string, selections: { color: "color-1", wheels: "wheel-2" } }
  Response: { basePrice, totalPrice, breakdown }

Notes:
- `ConfigurationService` uses a simple demo pricing algorithm: selection string length * $10.
- Replace logic with real metadata-driven lookup using `vehicle_assets`, `vehicle_colors`, etc.

Next steps:
- Implement metadata-driven lookups (join vehicle_* tables or query JSONB `metadata`).
- Add validation and compatibility rules.
- Expose a `/api/configurations/schema/{vehicleId}` endpoint returning configurator metadata for the frontend.
