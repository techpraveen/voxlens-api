package com.voxlens.api.dto;

import java.time.Instant;

/**
 * Payload returned by the service liveness health endpoint.
 */
public record HealthResponse(String status, String service, Instant timestamp) {}
