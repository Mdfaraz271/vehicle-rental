package com.vehiclerental.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "booking_ref", unique = true, nullable = false)
    private String bookingRef;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @NotNull(message = "Pickup date is required")
    @Column(name = "pickup_date", nullable = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate pickupDate;

    @NotNull(message = "Return date is required")
    @Column(name = "return_date", nullable = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate returnDate;

    @Column(name = "pickup_location")
    private String pickupLocation;

    @Column(name = "drop_location")
    private String dropLocation;

    @Enumerated(EnumType.STRING)
    private BookingStatus status = BookingStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method")
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status")
    private PaymentStatus paymentStatus = PaymentStatus.UNPAID;

    @Column(name = "total_days")
    private Integer totalDays;

    @Column(name = "base_amount", precision = 10, scale = 2)
    private BigDecimal baseAmount;

    @Column(name = "discount_amount", precision = 10, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "tax_amount", precision = 10, scale = 2)
    private BigDecimal taxAmount = BigDecimal.ZERO;

    @Column(name = "total_amount", precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "admin_notes", columnDefinition = "TEXT")
    private String adminNotes;

    @Column(name = "customer_notes", columnDefinition = "TEXT")
    private String customerNotes;

    @Column(name = "cancellation_reason", columnDefinition = "TEXT")
    private String cancellationReason;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ── No-arg constructor (required by JPA) ──────────────────────────────
    public Booking() {}

    // ── Lifecycle hooks ───────────────────────────────────────────────────
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (bookingRef == null) {
            bookingRef = "BK" + System.currentTimeMillis();
        }
        calculateTotals();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        calculateTotals();
    }

    // ── Business logic ────────────────────────────────────────────────────
    public void calculateTotals() {
        if (pickupDate != null && returnDate != null
                && vehicle != null && vehicle.getDailyRate() != null) {
            totalDays = (int) ChronoUnit.DAYS.between(pickupDate, returnDate);
            if (totalDays <= 0) totalDays = 1;
            baseAmount = vehicle.getDailyRate().multiply(BigDecimal.valueOf(totalDays));
            if (discountAmount == null) discountAmount = BigDecimal.ZERO;
            BigDecimal subtotal = baseAmount.subtract(discountAmount);
            taxAmount = subtotal.multiply(BigDecimal.valueOf(0.17));
            totalAmount = subtotal.add(taxAmount);
        }
    }

    // ── Getters ───────────────────────────────────────────────────────────
    public Long getId() { return id; }
    public String getBookingRef() { return bookingRef; }
    public User getCustomer() { return customer; }
    public Vehicle getVehicle() { return vehicle; }
    public LocalDate getPickupDate() { return pickupDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public String getPickupLocation() { return pickupLocation; }
    public String getDropLocation() { return dropLocation; }
    public BookingStatus getStatus() { return status; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public Integer getTotalDays() { return totalDays; }
    public BigDecimal getBaseAmount() { return baseAmount; }
    public BigDecimal getDiscountAmount() { return discountAmount; }
    public BigDecimal getTaxAmount() { return taxAmount; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public String getAdminNotes() { return adminNotes; }
    public String getCustomerNotes() { return customerNotes; }
    public String getCancellationReason() { return cancellationReason; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    // ── Setters ───────────────────────────────────────────────────────────
    public void setId(Long id) { this.id = id; }
    public void setBookingRef(String bookingRef) { this.bookingRef = bookingRef; }
    public void setCustomer(User customer) { this.customer = customer; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }
    public void setPickupDate(LocalDate pickupDate) { this.pickupDate = pickupDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }
    public void setPickupLocation(String pickupLocation) { this.pickupLocation = pickupLocation; }
    public void setDropLocation(String dropLocation) { this.dropLocation = dropLocation; }
    public void setStatus(BookingStatus status) { this.status = status; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }
    public void setPaymentStatus(PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; }
    public void setTotalDays(Integer totalDays) { this.totalDays = totalDays; }
    public void setBaseAmount(BigDecimal baseAmount) { this.baseAmount = baseAmount; }
    public void setDiscountAmount(BigDecimal discountAmount) { this.discountAmount = discountAmount; }
    public void setTaxAmount(BigDecimal taxAmount) { this.taxAmount = taxAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public void setAdminNotes(String adminNotes) { this.adminNotes = adminNotes; }
    public void setCustomerNotes(String customerNotes) { this.customerNotes = customerNotes; }
    public void setCancellationReason(String cancellationReason) { this.cancellationReason = cancellationReason; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    // ── equals / hashCode ─────────────────────────────────────────────────
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Booking)) return false;
        Booking other = (Booking) o;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() { return getClass().hashCode(); }

    @Override
    public String toString() {
        return "Booking{id=" + id + ", ref='" + bookingRef + "', status=" + status + "}";
    }

    // ── Enums ─────────────────────────────────────────────────────────────
    public enum BookingStatus {
        PENDING, CONFIRMED, ACTIVE, COMPLETED, CANCELLED, REJECTED
    }

    public enum PaymentMethod {
        CASH, ONLINE, CARD, BANK_TRANSFER
    }

    public enum PaymentStatus {
        UNPAID, PARTIAL, PAID, REFUNDED
    }
}
