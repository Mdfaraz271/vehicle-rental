package com.vehiclerental.controller;

import com.vehiclerental.model.Booking;
import com.vehiclerental.model.User;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.service.BookingService;
import com.vehiclerental.service.UserService;
import com.vehiclerental.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final VehicleService vehicleService;
    private final BookingService bookingService;

    public AdminController(UserService userService,
                           VehicleService vehicleService,
                           BookingService bookingService) {
        this.userService = userService;
        this.vehicleService = vehicleService;
        this.bookingService = bookingService;
    }

    // ── Dashboard ────────────────────────────────────────────────────────────

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalVehicles",   vehicleService.countTotal());
        model.addAttribute("availableVehicles", vehicleService.countAvailable());
        model.addAttribute("bookedVehicles",  vehicleService.countBooked());
        model.addAttribute("totalCustomers",  userService.countCustomers());
        model.addAttribute("totalBookings",   bookingService.countTotal());
        model.addAttribute("activeBookings",  bookingService.countActive());
        model.addAttribute("totalRevenue",    bookingService.getTotalRevenue());
        model.addAttribute("pendingBookings", bookingService.findPending());
        model.addAttribute("recentBookings",
                bookingService.findAll().stream().limit(8).toList());
        return "admin/dashboard";
    }

    // ── Vehicles ─────────────────────────────────────────────────────────────

    @GetMapping("/vehicles")
    public String vehicleList(Model model) {
        model.addAttribute("vehicles", vehicleService.findAll());
        return "admin/vehicles";
    }

    @GetMapping("/vehicles/add")
    public String addVehicleForm(Model model) {
        model.addAttribute("vehicle", new Vehicle());
        addVehicleEnums(model);
        return "admin/vehicle-form";
    }

    @PostMapping("/vehicles/add")
    public String addVehicle(@Valid @ModelAttribute("vehicle") Vehicle vehicle,
                              BindingResult result,
                              @RequestParam(value = "imageFile", required = false)
                                  MultipartFile imageFile,
                              RedirectAttributes ra,
                              Model model) throws IOException {
        if (result.hasErrors()) {
            addVehicleEnums(model);
            return "admin/vehicle-form";
        }
        vehicleService.addVehicle(vehicle, imageFile);
        ra.addFlashAttribute("success", "Vehicle added successfully!");
        return "redirect:/admin/vehicles";
    }

    @GetMapping("/vehicles/edit/{id}")
    public String editVehicleForm(@PathVariable Long id, Model model) {
        Vehicle vehicle = vehicleService.findById(id)
                .orElseThrow(() -> new RuntimeException("Vehicle not found: " + id));
        model.addAttribute("vehicle", vehicle);
        addVehicleEnums(model);
        model.addAttribute("statuses", Vehicle.VehicleStatus.values());
        return "admin/vehicle-form";
    }

    @PostMapping("/vehicles/edit/{id}")
    public String editVehicle(@PathVariable Long id,
                               @Valid @ModelAttribute("vehicle") Vehicle vehicle,
                               BindingResult result,
                               @RequestParam(value = "imageFile", required = false)
                                   MultipartFile imageFile,
                               RedirectAttributes ra,
                               Model model) throws IOException {
        if (result.hasErrors()) {
            addVehicleEnums(model);
            model.addAttribute("statuses", Vehicle.VehicleStatus.values());
            return "admin/vehicle-form";
        }
        vehicle.setId(id);
        vehicleService.updateVehicle(vehicle, imageFile);
        ra.addFlashAttribute("success", "Vehicle updated successfully!");
        return "redirect:/admin/vehicles";
    }

    @PostMapping("/vehicles/delete/{id}")
    public String deleteVehicle(@PathVariable Long id, RedirectAttributes ra) {
        vehicleService.deleteVehicle(id);
        ra.addFlashAttribute("success", "Vehicle deleted.");
        return "redirect:/admin/vehicles";
    }

    // ── Bookings ─────────────────────────────────────────────────────────────

    @GetMapping("/bookings")
    public String bookingList(Model model) {
        model.addAttribute("bookings", bookingService.findAll());
        return "admin/bookings";
    }

    @GetMapping("/bookings/{id}")
    public String bookingDetail(@PathVariable Long id, Model model) {
        Booking booking = bookingService.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found: " + id));
        model.addAttribute("booking", booking);
        return "admin/booking-detail";
    }

    @PostMapping("/bookings/{id}/confirm")
    public String confirmBooking(@PathVariable Long id,
                                  @RequestParam(required = false) String adminNotes,
                                  RedirectAttributes ra) {
        bookingService.confirmBooking(id, adminNotes);
        ra.addFlashAttribute("success", "Booking confirmed!");
        return "redirect:/admin/bookings";
    }

    @PostMapping("/bookings/{id}/reject")
    public String rejectBooking(@PathVariable Long id,
                                 @RequestParam String reason,
                                 RedirectAttributes ra) {
        bookingService.rejectBooking(id, reason);
        ra.addFlashAttribute("warning", "Booking rejected.");
        return "redirect:/admin/bookings";
    }

    @PostMapping("/bookings/{id}/payment")
    public String updatePayment(@PathVariable Long id,
                                 @RequestParam Booking.PaymentStatus paymentStatus,
                                 RedirectAttributes ra) {
        bookingService.updatePaymentStatus(id, paymentStatus);
        ra.addFlashAttribute("success", "Payment status updated.");
        return "redirect:/admin/bookings/" + id;
    }

    // ── Customers ────────────────────────────────────────────────────────────

    @GetMapping("/customers")
    public String customerList(Model model) {
        model.addAttribute("customers", userService.findAllCustomers());
        return "admin/customers";
    }

    @GetMapping("/customers/{id}")
    public String customerDetail(@PathVariable Long id, Model model) {
        User customer = userService.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found: " + id));
        model.addAttribute("customer", customer);
        model.addAttribute("bookings", bookingService.findByCustomer(id));
        return "admin/customer-detail";
    }

    @PostMapping("/customers/{id}/verify")
    public String verifyCustomer(@PathVariable Long id, RedirectAttributes ra) {
        userService.verifyCustomer(id);
        ra.addFlashAttribute("success", "Customer verified and activated.");
        return "redirect:/admin/customers";
    }

    @PostMapping("/customers/{id}/status")
    public String updateCustomerStatus(@PathVariable Long id,
                                        @RequestParam User.AccountStatus status,
                                        RedirectAttributes ra) {
        userService.updateStatus(id, status);
        ra.addFlashAttribute("success", "Customer status updated.");
        return "redirect:/admin/customers";
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private void addVehicleEnums(Model model) {
        model.addAttribute("categories",    Vehicle.VehicleCategory.values());
        model.addAttribute("fuelTypes",     Vehicle.FuelType.values());
        model.addAttribute("transmissions", Vehicle.TransmissionType.values());
    }
}
