package com.smartship.backend.packages.domain.model;

import com.smartship.backend.packages.domain.state.PackageState;
import com.smartship.backend.packages.domain.state.PackageStateFactory;

public class Package {
    private String trackingId;
    private Double weight;
    private String dimensions;
    private String recipient;
    private PackageState state;

    public Package() {}

    public Package(String trackingId, Double weight, String dimensions, String recipient, PackageStatus status) {
        this.trackingId = trackingId;
        this.weight = weight;
        this.dimensions = dimensions;
        this.recipient = recipient;
        this.state = PackageStateFactory.fromStatus(status);
    }

    public void advanceState(PackageStatus newStatus) {
        this.state.advanceTo(this, newStatus);
    }

    // Getters and setters
    public String getTrackingId() { return trackingId; }
    public void setTrackingId(String trackingId) { this.trackingId = trackingId; }
    
    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }
    
    public String getDimensions() { return dimensions; }
    public void setDimensions(String dimensions) { this.dimensions = dimensions; }
    
    public String getRecipient() { return recipient; }
    public void setRecipient(String recipient) { this.recipient = recipient; }
    
    public PackageStatus getStatus() { return state.getStatus(); }
    public void setState(PackageState state) { this.state = state; }
}
