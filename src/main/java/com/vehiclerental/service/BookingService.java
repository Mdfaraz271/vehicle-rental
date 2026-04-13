package com.vehiclerental.service;

import com.vehiclerental.model.Booking;
import com.vehiclerental.model.User;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.repository.BookingRepository;
import com.vehiclerental.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BookingService {

    private final BookingRepository bookingRepository;
    private final VehicleRepository vehicleRepository;

    public BookingService(BookingRepository bookingRepository,
                          VehicleRepository vehicleRepository) {
        this.bookingRepository = bookingRepository;
        this.vehicleRepository = vehicleRepository;
    }

    public Booking createBooking(Booking booking, User customer, Vehicle vehicle) {
        if (booking.getPickupDate().isBefore(LocalDate.now())) {
            throw new RuntimeException("Pickup date cannot be in the past.");
        }
        if (!booking.getReturnDate().isAfter(booking.getPickupDate())) {
            throw new RuntimeException("Return date must be after pickup date.");
        }

        // Pass enum values as arguments — Hibernate 6 requirement
        List<Booking> conflicts = bookingRepository.findConflictingBookings(
                vehicle.getId(),
                booking.getPickupDate(),
                booking.getReturnDate(),
                Booking.BookingStatus.CANCELLED,
                Booking.BookingStatus.REJECTED);

        if (!conflicts.isEmpty()) {
            throw new RuntimeException(
                    "This vehicle is not available for the selected dates.");
        }

        BigDecimal discount = calculateMemberDiscount(customer, booking);
        booking.setDiscountAmount(discount);
        booking.setCustomer(customer);
        booking.setVehicle(vehicle);
        booking.setStatus(Booking.BookingStatus.PENDING);

        Booking saved = bookingRepository.save(booking);

       /* vehicle.setStatus(Vehicle.VehicleStatus.BOOKED);
        vehicleRepository.save(vehicle);*/

        return saved;
    }

    public Booking confirmBooking(Long bookingId, String adminNotes) {
        Booking booking = getById(bookingId);
        booking.setStatus(Booking.BookingStatus.CONFIRMED);
        if (adminNotes != null && !adminNotes.isBlank()) {
            booking.setAdminNotes(adminNotes);
        }
        return bookingRepository.save(booking);
    }

    public Booking rejectBooking(Long bookingId, String reason) {
        Booking booking = getById(bookingId);
        booking.setStatus(Booking.BookingStatus.REJECTED);
        booking.setAdminNotes(reason);
    
        // ❌ REMOVED vehicle release logic
        // releaseVehicle(booking);
        
        return bookingRepository.save(booking);
    }

    public Booking cancelBooking(Long bookingId, String reason) {
        Booking booking = getById(bookingId);
        if (booking.getStatus() == Booking.BookingStatus.ACTIVE
                || booking.getStatus() == Booking.BookingStatus.COMPLETED) {
            throw new RuntimeException("Cannot cancel an active or completed booking.");
        }
        booking.setStatus(Booking.BookingStatus.CANCELLED);
        booking.setCancellationReason(reason);
        
        // releaseVehicle(booking);

        return bookingRepository.save(booking);
    }

    public Booking updatePaymentStatus(Long bookingId,
                                        Booking.PaymentStatus paymentStatus) {
        Booking booking = getById(bookingId);
        booking.setPaymentStatus(paymentStatus);
        return bookingRepository.save(booking);
    }

    @Transactional(readOnly = true)
    public Optional<Booking> findById(Long id) {
        return bookingRepository.findByIdWithDetails(id);
    }

    @Transactional(readOnly = true)
    public Optional<Booking> findByRef(String ref) {
        return bookingRepository.findByBookingRef(ref);
    }

    @Transactional(readOnly = true)
    public List<Booking> findByCustomer(Long customerId) {
        return bookingRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
    }

    @Transactional(readOnly = true)
    public List<Booking> findAll() {
        return bookingRepository.findAllOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<Booking> findPending() {
        // Pass enum value as argument
        return bookingRepository.findPendingBookings(Booking.BookingStatus.PENDING);
    }

    @Transactional(readOnly = true)
    public BigDecimal getTotalRevenue() {
        BigDecimal revenue = bookingRepository.getTotalRevenue(Booking.PaymentStatus.PAID);
        return (revenue != null) ? revenue : BigDecimal.ZERO;
    }

    @Transactional(readOnly = true)
    public long countActive() {
        return bookingRepository.countActiveBookings(
                Booking.BookingStatus.CONFIRMED,
                Booking.BookingStatus.ACTIVE);
    }

    @Transactional(readOnly = true)
    public long countTotal() {
        return bookingRepository.count();
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    private Booking getById(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found: " + id));
    }
    /*
    private void releaseVehicle(Booking booking) {
        Vehicle v = booking.getVehicle();
        if (v != null) {
            v.setStatus(Vehicle.VehicleStatus.AVAILABLE);
            vehicleRepository.save(v);
        }
    }
    */

    private BigDecimal calculateMemberDiscount(User customer, Booking booking) {
        if (booking.getBaseAmount() == null) return BigDecimal.ZERO;
        if (customer.getMembershipType() == null) return BigDecimal.ZERO;
        return switch (customer.getMembershipType()) {
            case SILVER   -> booking.getBaseAmount().multiply(BigDecimal.valueOf(0.05));
            case GOLD     -> booking.getBaseAmount().multiply(BigDecimal.valueOf(0.10));
            case PLATINUM -> booking.getBaseAmount().multiply(BigDecimal.valueOf(0.15));
            default       -> BigDecimal.ZERO;
        };
    }
}
