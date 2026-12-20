package com.foodiehub.model;

import java.io.Serializable;
import java.sql.Timestamp;

public class Address implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int customerId;
    private String label;
    private String recipientName;
    private String phone;
    private String streetAddress;
    private String landmark;
    private String city;
    private String state;
    private String postalCode;
    private boolean defaultAddress;
    private Timestamp createdAt;

    public Address() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public String getRecipientName() { return recipientName; }
    public void setRecipientName(String recipientName) { this.recipientName = recipientName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getStreetAddress() { return streetAddress; }
    public void setStreetAddress(String streetAddress) { this.streetAddress = streetAddress; }

    public String getLandmark() { return landmark; }
    public void setLandmark(String landmark) { this.landmark = landmark; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }

    public boolean isDefaultAddress() { return defaultAddress; }
    public void setDefaultAddress(boolean defaultAddress) { this.defaultAddress = defaultAddress; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public String getFormattedAddress() {
        StringBuilder sb = new StringBuilder();
        sb.append(streetAddress);
        if (landmark != null && !landmark.trim().isEmpty()) {
            sb.append(", ").append(landmark.trim());
        }
        sb.append(", ").append(city).append(", ").append(state).append(" - ").append(postalCode);
        return sb.toString();
    }
}
