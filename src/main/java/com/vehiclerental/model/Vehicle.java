package com.vehiclerental.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "vehicles")
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Vehicle name is required")
    @Column(nullable = false)
    private String name;

    @NotNull(message = "Category is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VehicleCategory category;

    @NotBlank(message = "Make is required")
    private String make;

    @NotBlank(message = "Model is required")
    private String model;

    @NotNull(message = "Year is required")
    private Integer year;

    private String color;

    @Column(name = "license_plate")
    private String licensePlate;

    @Column(name = "vin")
    private String vin;

    @Column(name = "seat_capacity")
    private Integer seatCapacity;

    @Enumerated(EnumType.STRING)
    private FuelType fuelType;

    @Enumerated(EnumType.STRING)
    private TransmissionType transmission;

    @Column(name = "daily_rate", precision = 10, scale = 2)
    @NotNull(message = "Daily rate is required")
    @DecimalMin(value = "0.01", message = "Rate must be positive")
    private BigDecimal dailyRate;

    @Column(name = "weekly_rate", precision = 10, scale = 2)
    private BigDecimal weeklyRate;

    @Column(name = "monthly_rate", precision = 10, scale = 2)
    private BigDecimal monthlyRate;

    @Enumerated(EnumType.STRING)
    private VehicleStatus status = VehicleStatus.AVAILABLE;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "primary_image")
    private String primaryImage;

    @Column(name = "mileage")
    private Integer mileage;

    @Column(name = "features")
    private String features;

    @Column(name = "location")
    private String location;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "vehicle", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Booking> bookings = new ArrayList<>();

    // ── No-arg constructor (required by JPA) ──────────────────────────────
    public Vehicle() {}

    // ── Lifecycle hooks ───────────────────────────────────────────────────
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ── Helper ────────────────────────────────────────────────────────────
    public boolean isAvailable() {
        return status == VehicleStatus.AVAILABLE;
    }

    // ── Getters ───────────────────────────────────────────────────────────
    public Long getId() { return id; }
    public String getName() { return name; }
    public VehicleCategory getCategory() { return category; }
    public String getMake() { return make; }
    public String getModel() { return model; }
    public Integer getYear() { return year; }
    public String getColor() { return color; }
    public String getLicensePlate() { return licensePlate; }
    public String getVin() { return vin; }
    public Integer getSeatCapacity() { return seatCapacity; }
    public FuelType getFuelType() { return fuelType; }
    public TransmissionType getTransmission() { return transmission; }
    public BigDecimal getDailyRate() { return dailyRate; }
    public BigDecimal getWeeklyRate() { return weeklyRate; }
    public BigDecimal getMonthlyRate() { return monthlyRate; }
    public VehicleStatus getStatus() { return status; }
    public String getDescription() { return description; }
    public String getPrimaryImage() { return primaryImage; }
    public Integer getMileage() { return mileage; }
    public String getFeatures() { return features; }
    public String getLocation() { return location; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public List<Booking> getBookings() { return bookings; }

    // ── Setters ───────────────────────────────────────────────────────────
    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setCategory(VehicleCategory category) { this.category = category; }
    public void setMake(String make) { this.make = make; }
    public void setModel(String model) { this.model = model; }
    public void setYear(Integer year) { this.year = year; }
    public void setColor(String color) { this.color = color; }
    public void setLicensePlate(String licensePlate) { this.licensePlate = licensePlate; }
    public void setVin(String vin) { this.vin = vin; }
    public void setSeatCapacity(Integer seatCapacity) { this.seatCapacity = seatCapacity; }
    public void setFuelType(FuelType fuelType) { this.fuelType = fuelType; }
    public void setTransmission(TransmissionType transmission) { this.transmission = transmission; }
    public void setDailyRate(BigDecimal dailyRate) { this.dailyRate = dailyRate; }
    public void setWeeklyRate(BigDecimal weeklyRate) { this.weeklyRate = weeklyRate; }
    public void setMonthlyRate(BigDecimal monthlyRate) { this.monthlyRate = monthlyRate; }
    public void setStatus(VehicleStatus status) { this.status = status; }
    public void setDescription(String description) { this.description = description; }
    public void setPrimaryImage(String primaryImage) { this.primaryImage = primaryImage; }
    public void setMileage(Integer mileage) { this.mileage = mileage; }
    public void setFeatures(String features) { this.features = features; }
    public void setLocation(String location) { this.location = location; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public void setBookings(List<Booking> bookings) { this.bookings = bookings; }

    // ── equals / hashCode ─────────────────────────────────────────────────
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vehicle)) return false;
        Vehicle other = (Vehicle) o;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() { return getClass().hashCode(); }

    @Override
    public String toString() {
        return "Vehicle{id=" + id + ", name='" + name + "', category=" + category + "}";
    }

    // ── Enums ─────────────────────────────────────────────────────────────
    public enum VehicleCategory {
        CAR("Car"), BUS("Bus"), TRUCK("Truck"),
        WAGON("Wagon"), BICYCLE("Bicycle"), MOTORCYCLE("Motorcycle"),
        VAN("Van"), SUV("SUV");

        private final String displayName;

        VehicleCategory(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public enum VehicleStatus {
        AVAILABLE, BOOKED, MAINTENANCE, RETIRED
    }

    public enum FuelType {
        PETROL, DIESEL, ELECTRIC, HYBRID, CNG
    }

    public enum TransmissionType {
        MANUAL, AUTOMATIC, CVT
    }
}
