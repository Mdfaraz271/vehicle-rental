package com.vehiclerental.repository;

import com.vehiclerental.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByBookingRef(String bookingRef);

    List<Booking> findByCustomerId(Long customerId);

    List<Booking> findByVehicleId(Long vehicleId);

    List<Booking> findByStatus(Booking.BookingStatus status);

    List<Booking> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    // Pass enum as @Param — Hibernate 6 handles this correctly
    @Query("SELECT b FROM Booking b WHERE b.status = :status ORDER BY b.createdAt DESC")
    List<Booking> findPendingBookings(@Param("status") Booking.BookingStatus status);

    @Query("SELECT b FROM Booking b ORDER BY b.createdAt DESC")
    List<Booking> findAllOrderByCreatedAtDesc();

    @Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM Booking b WHERE b.paymentStatus = :status")
    BigDecimal getTotalRevenue(@Param("status") Booking.PaymentStatus status);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.status = :confirmed OR b.status = :active")
    long countActiveBookings(
            @Param("confirmed") Booking.BookingStatus confirmed,
            @Param("active")    Booking.BookingStatus active);

    @Query("SELECT b FROM Booking b " +
           "WHERE b.vehicle.id = :vehicleId " +
           "AND b.status <> :cancelled " +
           "AND b.status <> :rejected " +
           "AND b.pickupDate <= :returnDate " +
           "AND b.returnDate >= :pickupDate")
    List<Booking> findConflictingBookings(
            @Param("vehicleId")  Long vehicleId,
            @Param("pickupDate") LocalDate pickupDate,
            @Param("returnDate") LocalDate returnDate,
            @Param("cancelled")  Booking.BookingStatus cancelled,
            @Param("rejected")   Booking.BookingStatus rejected);
    
    @Query("SELECT b FROM Booking b " +
    	       "JOIN FETCH b.customer " +
    	       "JOIN FETCH b.vehicle " +
    	       "WHERE b.id = :id")
    	Optional<Booking> findByIdWithDetails(@Param("id") Long id);
}
