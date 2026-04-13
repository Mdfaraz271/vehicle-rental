package com.vehiclerental.controller;

import com.vehiclerental.model.Vehicle;
import com.vehiclerental.service.VehicleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    private final VehicleService vehicleService;

    public HomeController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @GetMapping({"/", "/home"})
    public String home(Model model) {
        model.addAttribute("featuredVehicles",
                vehicleService.findAvailable().stream().limit(6).toList());
        model.addAttribute("categories", Vehicle.VehicleCategory.values());
        model.addAttribute("totalVehicles", vehicleService.countTotal());
        model.addAttribute("availableVehicles", vehicleService.countAvailable());
        return "home";
    }

    @GetMapping("/vehicles")
    public String publicVehicles(
            @RequestParam(required = false) Vehicle.VehicleCategory category,
            Model model) {
        if (category != null) {
            model.addAttribute("vehicles", vehicleService.findByCategory(category));
            model.addAttribute("selectedCategory", category);
        } else {
            model.addAttribute("vehicles", vehicleService.findAvailable());
        }
        model.addAttribute("categories", Vehicle.VehicleCategory.values());
        return "vehicles";
    }

    @GetMapping("/vehicles/{id}")
    public String vehicleDetail(@PathVariable Long id, Model model) {
        Vehicle vehicle = vehicleService.findById(id)
                .orElseThrow(() -> new RuntimeException("Vehicle not found: " + id));
        model.addAttribute("vehicle", vehicle);
        return "vehicle-detail";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/contact")
    public String contact() {
        return "contact";
    }
}
