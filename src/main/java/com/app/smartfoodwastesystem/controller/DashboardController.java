package com.app.smartfoodwastesystem.controller;

import com.app.smartfoodwastesystem.model.FoodItem;
import com.app.smartfoodwastesystem.model.User;
import com.app.smartfoodwastesystem.repository.FoodRepository;
import com.app.smartfoodwastesystem.repository.UserRepository;
import com.app.smartfoodwastesystem.repository.DonationCenterRepository;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Controller
public class DashboardController {

    @Autowired
    private FoodRepository repo;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private DonationCenterRepository donationRepo;

    // ✅ DASHBOARD (User Wise)
    @GetMapping("/")
    public String dashboard(Model model, HttpSession session) {

        if (session.getAttribute("user") == null) {
            return "redirect:/login";
        }

        String username = (String) session.getAttribute("user");
        User currentUser = userRepo.findByUsername(username);

        // ✅ Only logged user food
        List<FoodItem> foods = repo.findByUser(currentUser);

        long total = foods.size();

        long expired = foods.stream()
                .filter(f -> f.getExpiryDate().isBefore(LocalDate.now()))
                .count();

        long nearExpiry = foods.stream()
                .filter(f -> !f.getExpiryDate().isBefore(LocalDate.now())
                        && f.getExpiryDate().isBefore(LocalDate.now().plusDays(3)))
                .count();

        long donated = foods.stream()
                .filter(f -> "Donated".equalsIgnoreCase(f.getStatus()))
                .count();

        long fresh = total - expired - nearExpiry - donated;

        List<FoodItem> expiredList = foods.stream()
                .filter(f -> f.getExpiryDate().isBefore(LocalDate.now()))
                .toList();

        List<FoodItem> nearExpiryList = foods.stream()
                .filter(f -> !f.getExpiryDate().isBefore(LocalDate.now())
                        && f.getExpiryDate().isBefore(LocalDate.now().plusDays(3)))
                .toList();

        double wastePercent = 0;
        if (total > 0) {
            wastePercent = ((double) expired / total) * 100;
        }

        model.addAttribute("total", total);
        model.addAttribute("expired", expired);
        model.addAttribute("nearExpiry", nearExpiry);
        model.addAttribute("donated", donated);
        model.addAttribute("fresh", fresh);

        model.addAttribute("expiredList", expiredList);
        model.addAttribute("nearExpiryList", nearExpiryList);

        model.addAttribute("wastePercent", String.format("%.1f", wastePercent));

        if (nearExpiry > 0) {
            model.addAttribute("centers", donationRepo.findAll());
        }

        return "dashboard";
    }

    // ✅ Save Food (User Wise)
    @PostMapping("/saveFood")
    public String saveFood(FoodItem food, HttpSession session) {

        if (session.getAttribute("user") == null) {
            return "redirect:/login";
        }

        String username = (String) session.getAttribute("user");
        User currentUser = userRepo.findByUsername(username);

        food.setUser(currentUser);
        food.setStatus("Fresh");

        repo.save(food);

        return "redirect:/";
    }

    // ✅ Inventory Page (User Wise)
    @GetMapping("/inventory")
    public String inventoryPage(Model model, HttpSession session) {

        if (session.getAttribute("user") == null) {
            return "redirect:/login";
        }

        String username = (String) session.getAttribute("user");
        User currentUser = userRepo.findByUsername(username);

        List<FoodItem> foods = repo.findByUser(currentUser);

        model.addAttribute("foods", foods);

        return "inventory";
    }

    // ✅ Donate Food
    @GetMapping("/donateFood/{id}")
    public String donateFood(@PathVariable int id) {

        FoodItem food = repo.findById(id).orElse(null);

        if (food != null) {
            food.setStatus("Donated");
            repo.save(food);
        }

        return "redirect:/inventory";
    }

    // ✅ Delete Food
    @GetMapping("/deleteFood/{id}")
    public String deleteFood(@PathVariable int id) {

        repo.deleteById(id);
        return "redirect:/inventory";
    }

    // ✅ Donation Centers Page
    @GetMapping("/donations")
    public String donationCenters(Model model) {

        model.addAttribute("centers", donationRepo.findAll());
        return "donation";
    }
    // ✅ Add Food Form Page Open
    @GetMapping("/addFood")
    public String addFoodPage() {
        return "add-food";
    }

}