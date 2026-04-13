package com.vehiclerental.repository;

import com.vehiclerental.model.Booking;
import com.vehiclerental.model.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    List<Vehicle> findByCategory(Vehicle.VehicleCategory category);

    List<Vehicle> findByStatus(Vehicle.VehicleStatus status);

    List<Vehicle> findByCategoryAndStatus(Vehicle.VehicleCategory category,
                                          Vehicle.VehicleStatus status);

    // Hibernate 6 + Spring Data JPA 3:
    // Pass enum values as named @Param — never use fully-qualified class names in JPQL
    @Query("SELECT v FROM Vehicle v " +
           "WHERE v.status = :availableStatus " +
           "AND v.id NOT IN (" +
           "  SELECT b.vehicle.id FROM Booking b " +
           "  WHERE b.status <> :cancelled " +
           "  AND b.status <> :rejected " +
           "  AND b.pickupDate <= :returnDate " +
           "  AND b.returnDate >= :pickupDate" +
           ")")
    List<Vehicle> findAvailableVehicles(
            @Param("pickupDate")      LocalDate pickupDate,
            @Param("returnDate")      LocalDate returnDate,
            @Param("availableStatus") Vehicle.VehicleStatus availableStatus,
            @Param("cancelled")       Booking.BookingStatus cancelled,
            @Param("rejected")        Booking.BookingStatus rejected);

    @Query("SELECT v FROM Vehicle v " +
           "WHERE v.status = :availableStatus " +
           "AND v.category = :category " +
           "AND v.id NOT IN (" +
           "  SELECT b.vehicle.id FROM Booking b " +
           "  WHERE b.status <> :cancelled " +
           "  AND b.status <> :rejected " +
           "  AND b.pickupDate <= :returnDate " +
           "  AND b.returnDate >= :pickupDate" +
           ")")
    List<Vehicle> findAvailableVehiclesByCategory(
            @Param("category")        Vehicle.VehicleCategory category,
            @Param("pickupDate")      LocalDate pickupDate,
            @Param("returnDate")      LocalDate returnDate,
            @Param("availableStatus") Vehicle.VehicleStatus availableStatus,
            @Param("cancelled")       Booking.BookingStatus cancelled,
            @Param("rejected")        Booking.BookingStatus rejected);

    @Query("SELECT COUNT(v) FROM Vehicle v WHERE v.status = :status")
    long countByVehicleStatus(@Param("status") Vehicle.VehicleStatus status);
}
