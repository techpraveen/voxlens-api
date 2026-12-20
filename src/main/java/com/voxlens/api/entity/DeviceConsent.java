package com.voxlens.api.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "devices")
public class DeviceConsent {
    @Id
    @Column(name = "device_id", length = 64)
    private String deviceId;

    @Column(name = "consent_given", nullable = false)
    private boolean consentGiven;

    @Column(name = "consent_version", nullable = false, length = 16)
    private String consentVersion;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    public DeviceConsent() {}
    public DeviceConsent(String deviceId, boolean consentGiven, String consentVersion) {
        this.deviceId = deviceId;
        this.consentGiven = consentGiven;
        this.consentVersion = consentVersion;
        this.updatedAt = Instant.now();
    }

    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
    public boolean isConsentGiven() { return consentGiven; }
    public void setConsentGiven(boolean consentGiven) { this.consentGiven = consentGiven; }
    public String getConsentVersion() { return consentVersion; }
    public void setConsentVersion(String consentVersion) { this.consentVersion = consentVersion; }
    public Instant getUpdatedAt() { return updatedAt; }
}
