package com.vehiclerental.controller;

import com.vehiclerental.model.Booking;
import com.vehiclerental.model.User;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.service.BookingService;
import com.vehiclerental.service.UserService;
import com.vehiclerental.service.VehicleService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/customer")
public class CustomerController {

    private final UserService userService;
    private final VehicleService vehicleService;
    private final BookingService bookingService;

    public CustomerController(UserService userService,
                               VehicleService vehicleService,
                               BookingService bookingService) {
        this.userService = userService;
        this.vehicleService = vehicleService;
        this.bookingService = bookingService;
    }

    // ── Helper ───────────────────────────────────────────────────────────────

    private User getCurrentUser(Authentication auth) {
        return userService.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException(
                        "Logged-in user not found: " + auth.getName()));
    }

    // ── Dashboard ────────────────────────────────────────────────────────────

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        User user = getCurrentUser(auth);
        java.util.List<Booking> bookings = bookingService.findByCustomer(user.getId());
        long activeCount = bookings.stream()
                .filter(b -> b.getStatus() == Booking.BookingStatus.CONFIRMED
                          || b.getStatus() == Booking.BookingStatus.ACTIVE)
                .count();
        model.addAttribute("user",           user);
        model.addAttribute("bookings",       bookings);
        model.addAttribute("totalBookings",  bookings.size());
        model.addAttribute("activeBookings", activeCount);
        return "customer/dashboard";
    }

    // ── Vehicles ─────────────────────────────────────────────────────────────

    @GetMapping("/vehicles")
    public String browseVehicles(
            @RequestParam(required = false) Vehicle.VehicleCategory category,
            @RequestParam(required = false) String pickupDate,
            @RequestParam(required = false) String returnDate,
            Model model) {
        if (pickupDate != null && !pickupDate.isBlank()
                && returnDate != null && !returnDate.isBlank()) {
            LocalDate pickup = LocalDate.parse(pickupDate);
            LocalDate ret    = LocalDate.parse(returnDate);
            model.addAttribute("vehicles",
                    vehicleService.searchAvailable(pickup, ret, category));
            model.addAttribute("pickupDate", pickupDate);
            model.addAttribute("returnDate", returnDate);
        } else if (category != null) {
            model.addAttribute("vehicles", vehicleService.findByCategory(category));
        } else {
            model.addAttribute("vehicles", vehicleService.findAvailable());
        }
        model.addAttribute("categories",       Vehicle.VehicleCategory.values());
        model.addAttribute("selectedCategory", category);
        return "customer/vehicles";
    }

    // ── Booking form ─────────────────────────────────────────────────────────

    @GetMapping("/booking/new/{vehicleId}")
    public String newBookingForm(@PathVariable Long vehicleId,
                                  @RequestParam(required = false) String pickupDate,
                                  @RequestParam(required = false) String returnDate,
                                  Authentication auth,
                                  Model model) {
        User user = getCurrentUser(auth);
        if (!user.isVerified()) {
            model.addAttribute("error",
                    "Your account must be verified by an admin before you can make a booking.");
            java.util.List<Booking> bookings = bookingService.findByCustomer(user.getId());
            model.addAttribute("user",           user);
            model.addAttribute("bookings",       bookings);
            model.addAttribute("totalBookings",  bookings.size());
            model.addAttribute("activeBookings", 0L);
            return "customer/dashboard";
        }
        Vehicle vehicle = vehicleService.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("Vehicle not found: " + vehicleId));
        model.addAttribute("vehicle",        vehicle);
        model.addAttribute("booking",        new Booking());
        model.addAttribute("user",           user);
        model.addAttribute("paymentMethods", Booking.PaymentMethod.values());
        if (pickupDate != null) model.addAttribute("pickupDate", pickupDate);
        if (returnDate != null) model.addAttribute("returnDate", returnDate);
        return "customer/booking-form";
    }

    @PostMapping("/booking/new/{vehicleId}")
    public String submitBooking(@PathVariable Long vehicleId,
                                 @ModelAttribute Booking booking,
                                 Authentication auth,
                                 RedirectAttributes ra) {
        User user = getCurrentUser(auth);
        Vehicle vehicle = vehicleService.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("Vehicle not found: " + vehicleId));
        try {
            Booking saved = bookingService.createBooking(booking, user, vehicle);
            ra.addFlashAttribute("success",
                    "Booking submitted successfully! Reference: " + saved.getBookingRef());
            return "redirect:/customer/bookings";
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/customer/booking/new/" + vehicleId;
        }
    }

    // ── My Bookings ──────────────────────────────────────────────────────────

    @GetMapping("/bookings")
    public String myBookings(Authentication auth, Model model) {
        User user = getCurrentUser(auth);
        model.addAttribute("bookings", bookingService.findByCustomer(user.getId()));
        return "customer/bookings";
    }

    @GetMapping("/bookings/{id}")
    public String bookingDetail(@PathVariable Long id,
                                 Authentication auth,
                                 Model model) {
        Booking booking = bookingService.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found: " + id));
        User user = getCurrentUser(auth);
        // Security: customer can only see their own bookings
        if (!booking.getCustomer().getId().equals(user.getId())) {
            return "redirect:/customer/bookings";
        }
        model.addAttribute("booking", booking);
        return "customer/booking-detail";
    }

    @PostMapping("/bookings/{id}/cancel")
    public String cancelBooking(@PathVariable Long id,
                                 @RequestParam String reason,
                                 Authentication auth,
                                 RedirectAttributes ra) {
        Booking booking = bookingService.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found: " + id));
        User user = getCurrentUser(auth);
        if (!booking.getCustomer().getId().equals(user.getId())) {
            return "redirect:/customer/bookings";
        }
        try {
            bookingService.cancelBooking(id, reason);
            ra.addFlashAttribute("success", "Booking cancelled successfully.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/customer/bookings";
    }

    // ── Profile ──────────────────────────────────────────────────────────────

    @GetMapping("/profile")
    public String profile(Authentication auth, Model model) {
        User user = getCurrentUser(auth);
        model.addAttribute("user", user);
        return "customer/profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@ModelAttribute User updatedUser,
                                 Authentication auth,
                                 RedirectAttributes ra) {
        User user = getCurrentUser(auth);
        user.setFirstName(updatedUser.getFirstName());
        user.setLastName(updatedUser.getLastName());
        user.setPhone(updatedUser.getPhone());
        user.setAddress(updatedUser.getAddress());
        userService.updateProfile(user);
        ra.addFlashAttribute("success", "Profile updated successfully!");
        return "redirect:/customer/profile";
    }
}
