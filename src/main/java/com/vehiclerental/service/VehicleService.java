package com.vehiclerental.service;

import com.vehiclerental.model.Booking;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class VehicleService {

    private final VehicleRepository vehicleRepository;

    public VehicleService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    public Vehicle addVehicle(Vehicle vehicle, MultipartFile imageFile) throws IOException {
        if (imageFile != null && !imageFile.isEmpty()) {
            vehicle.setPrimaryImage(saveImage(imageFile));
            
         // Always set AVAILABLE by default
            vehicle.setStatus(Vehicle.VehicleStatus.AVAILABLE);
        }
        return vehicleRepository.save(vehicle);
    }

    public Vehicle updateVehicle(Vehicle vehicle, MultipartFile imageFile) throws IOException {
        if (imageFile != null && !imageFile.isEmpty()) {
            vehicle.setPrimaryImage(saveImage(imageFile));
        }
        return vehicleRepository.save(vehicle);
    }

    @Transactional(readOnly = true)
    public Optional<Vehicle> findById(Long id) {
        return vehicleRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Vehicle> findAll() {
        return vehicleRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Vehicle> findAvailable() {
        return vehicleRepository.findByStatus(Vehicle.VehicleStatus.AVAILABLE);
    }

    @Transactional(readOnly = true)
    public List<Vehicle> findByCategory(Vehicle.VehicleCategory category) {
        return vehicleRepository.findByCategoryAndStatus(
                category, Vehicle.VehicleStatus.AVAILABLE);
    }

    @Transactional(readOnly = true)
    public List<Vehicle> searchAvailable(LocalDate pickupDate, LocalDate returnDate,
                                          Vehicle.VehicleCategory category) {
        // Pass enum values directly as arguments — Hibernate 6 requires this
        if (category != null) {
            return vehicleRepository.findAvailableVehiclesByCategory(
                    category,
                    pickupDate,
                    returnDate,
                    Vehicle.VehicleStatus.AVAILABLE,
                    Booking.BookingStatus.CANCELLED,
                    Booking.BookingStatus.REJECTED);
        }
        return vehicleRepository.findAvailableVehicles(
                pickupDate,
                returnDate,
                Vehicle.VehicleStatus.AVAILABLE,
                Booking.BookingStatus.CANCELLED,
                Booking.BookingStatus.REJECTED);
    }

    public Vehicle updateStatus(Long vehicleId, Vehicle.VehicleStatus status) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("Vehicle not found: " + vehicleId));
        vehicle.setStatus(status);
        return vehicleRepository.save(vehicle);
    }

    public void deleteVehicle(Long id) {
        vehicleRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public long countAvailable() {
        return vehicleRepository.countByVehicleStatus(Vehicle.VehicleStatus.AVAILABLE);
    }

    @Transactional(readOnly = true)
    public long countBooked() {
        return vehicleRepository.countByVehicleStatus(Vehicle.VehicleStatus.BOOKED);
    }

    @Transactional(readOnly = true)
    public long countTotal() {
        return vehicleRepository.count();
    }

    private String saveImage(MultipartFile file) throws IOException {
        String uploadDir = "uploads/vehicles";
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        String originalName = file.getOriginalFilename();
        String safeName = (originalName != null)
                ? originalName.replaceAll("[^a-zA-Z0-9._-]", "_")
                : "image.jpg";
        String fileName = UUID.randomUUID() + "_" + safeName;
        Files.copy(file.getInputStream(),
                uploadPath.resolve(fileName),
                StandardCopyOption.REPLACE_EXISTING);
        return "/" + uploadDir + "/" + fileName;
    }
}
