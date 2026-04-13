package com.vehiclerental.config;

import com.vehiclerental.model.User;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.repository.UserRepository;
import com.vehiclerental.repository.VehicleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           VehicleRepository vehicleRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.vehicleRepository = vehicleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedAdmin();
        seedVehicles();
    }

    private void seedAdmin() {
        if (userRepository.findByEmail("admin@driveease.pk").isEmpty()) {
            User admin = new User();
            admin.setFirstName("Super");
            admin.setLastName("Admin");
            admin.setEmail("admin@driveease.pk");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setPhone("03001234567");
            admin.setRole(User.Role.ADMIN);
            admin.setStatus(User.AccountStatus.ACTIVE);
            admin.setVerified(true);
            admin.setMembershipType(User.MembershipType.PLATINUM);
            admin.setDateOfBirth(LocalDate.of(1990, 1, 1));
            userRepository.save(admin);
            log.info("Admin seeded: admin@driveease.pk / admin123");
        }

        if (userRepository.findByEmail("customer@driveease.pk").isEmpty()) {
            User customer = new User();
            customer.setFirstName("Ahmed");
            customer.setLastName("Khan");
            customer.setEmail("customer@driveease.pk");
            customer.setPassword(passwordEncoder.encode("customer123"));
            customer.setPhone("03111234567");
            customer.setRole(User.Role.CUSTOMER);
            customer.setStatus(User.AccountStatus.ACTIVE);
            customer.setVerified(true);
            customer.setMembershipType(User.MembershipType.GOLD);
            customer.setDateOfBirth(LocalDate.of(1995, 6, 15));
            customer.setAddress("Gulberg III, Lahore");
            customer.setDrivingLicense("LHR-123456");
            customer.setNationalId("35201-1234567-1");
            userRepository.save(customer);
            log.info("Demo customer seeded: customer@driveease.pk / customer123");
        }
    }

    private void seedVehicles() {
        if (vehicleRepository.count() > 0) {
            return;
        }

        saveVehicle("Toyota Corolla GLi",
                Vehicle.VehicleCategory.CAR, "Toyota", "Corolla GLi", 2022,
                "Pearl White", 5, Vehicle.FuelType.PETROL,
                Vehicle.TransmissionType.AUTOMATIC, new BigDecimal("5000"),
                "The most popular family sedan in Pakistan.",
                "AC,Power Steering,Central Locking,ABS,FM Radio");

        saveVehicle("Honda Civic 2023",
                Vehicle.VehicleCategory.CAR, "Honda", "Civic", 2023,
                "Lunar Silver", 5, Vehicle.FuelType.PETROL,
                Vehicle.TransmissionType.AUTOMATIC, new BigDecimal("7000"),
                "Premium sedan with turbo engine and advanced features.",
                "Sunroof,Leather Seats,Touchscreen,Apple CarPlay,Cruise Control");

        saveVehicle("Toyota Land Cruiser",
                Vehicle.VehicleCategory.SUV, "Toyota", "Land Cruiser", 2021,
                "Midnight Black", 7, Vehicle.FuelType.DIESEL,
                Vehicle.TransmissionType.AUTOMATIC, new BigDecimal("18000"),
                "Pakistan's iconic full-size SUV for any terrain.",
                "4WD,Leather Seats,Sunroof,Rear AC,Third Row,Parking Sensors");

        saveVehicle("Honda BRV",
                Vehicle.VehicleCategory.SUV, "Honda", "BRV", 2022,
                "Modern Steel", 7, Vehicle.FuelType.PETROL,
                Vehicle.TransmissionType.AUTOMATIC, new BigDecimal("9000"),
                "7-seater crossover perfect for family trips.",
                "7 Seats,AC,Touchscreen,Reverse Camera");

        saveVehicle("Hino Dutro Mini Bus",
                Vehicle.VehicleCategory.BUS, "Hino", "Dutro", 2020,
                "White", 25, Vehicle.FuelType.DIESEL,
                Vehicle.TransmissionType.MANUAL, new BigDecimal("15000"),
                "Reliable 25-seater bus for school trips and group tours.",
                "AC,Reclining Seats,Luggage Space,Safety Belts");

        saveVehicle("Yutong ZK6122 Coach",
                Vehicle.VehicleCategory.BUS, "Yutong", "ZK6122", 2021,
                "White/Blue", 45, Vehicle.FuelType.DIESEL,
                Vehicle.TransmissionType.AUTOMATIC, new BigDecimal("25000"),
                "Full-size luxury coach for long-distance travel.",
                "Full AC,Reclining Seats,Entertainment,WiFi,Toilet");

        saveVehicle("Isuzu NPR Truck",
                Vehicle.VehicleCategory.TRUCK, "Isuzu", "NPR", 2020,
                "White", 2, Vehicle.FuelType.DIESEL,
                Vehicle.TransmissionType.MANUAL, new BigDecimal("12000"),
                "Medium-duty truck, 3.5-ton payload capacity.",
                "AC,GPS Tracking,Cargo Cover");

        saveVehicle("Shehzore Mini Truck",
                Vehicle.VehicleCategory.TRUCK, "Master", "Shehzore", 2021,
                "Blue", 2, Vehicle.FuelType.PETROL,
                Vehicle.TransmissionType.MANUAL, new BigDecimal("6000"),
                "Compact pickup for small cargo delivery within city.",
                "AC,FM Radio");

        saveVehicle("Toyota HiAce Van",
                Vehicle.VehicleCategory.VAN, "Toyota", "HiAce", 2022,
                "Silver", 12, Vehicle.FuelType.DIESEL,
                Vehicle.TransmissionType.MANUAL, new BigDecimal("10000"),
                "Pakistan's most popular 12-seater van.",
                "AC,Comfortable Seating,Luggage Rack");

        saveVehicle("Honda CD 125",
                Vehicle.VehicleCategory.MOTORCYCLE, "Honda", "CD 125", 2023,
                "Red/Black", 2, Vehicle.FuelType.PETROL,
                Vehicle.TransmissionType.MANUAL, new BigDecimal("800"),
                "Reliable city commuter motorcycle.",
                "Disc Brake,Self Start");

        saveVehicle("Yamaha Saluto 125",
                Vehicle.VehicleCategory.MOTORCYCLE, "Yamaha", "Saluto 125", 2023,
                "Blue", 2, Vehicle.FuelType.PETROL,
                Vehicle.TransmissionType.MANUAL, new BigDecimal("900"),
                "Sporty commuter with digital meter and LED lighting.",
                "Digital Meter,LED Lights,Self Start");

        saveVehicle("Phoenix City Bicycle",
                Vehicle.VehicleCategory.BICYCLE, "Phoenix", "City Rider", 2023,
                "Red", 1, null, null, new BigDecimal("300"),
                "Lightweight city bicycle for eco-friendly commuting.",
                "Basket,Lights,Bell,Lock");

        saveVehicle("Suzuki Mehran Wagon",
                Vehicle.VehicleCategory.WAGON, "Suzuki", "Mehran VX", 2019,
                "Beige", 4, Vehicle.FuelType.PETROL,
                Vehicle.TransmissionType.MANUAL, new BigDecimal("3000"),
                "Pakistan's classic budget wagon.",
                "AC,FM Radio,Power Steering");

        log.info("Seeded {} demo vehicles", vehicleRepository.count());
    }

    private void saveVehicle(String name, Vehicle.VehicleCategory category,
                              String make, String model, int year, String color,
                              int seats, Vehicle.FuelType fuel,
                              Vehicle.TransmissionType transmission,
                              BigDecimal dailyRate, String description,
                              String features) {
        try {
            Vehicle v = new Vehicle();
            v.setName(name);
            v.setCategory(category);
            v.setMake(make);
            v.setModel(model);
            v.setYear(year);
            v.setColor(color);
            v.setSeatCapacity(seats);
            v.setFuelType(fuel);
            v.setTransmission(transmission);
            v.setDailyRate(dailyRate);
            v.setDescription(description);
            v.setFeatures(features);
            v.setStatus(Vehicle.VehicleStatus.AVAILABLE);
            v.setLocation("Lahore, Punjab");
            vehicleRepository.save(v);
        } catch (Exception e) {
            log.warn("Could not seed vehicle '{}': {}", name, e.getMessage());
        }
    }
}
