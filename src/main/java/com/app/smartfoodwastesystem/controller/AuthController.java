
package com.app.smartfoodwastesystem.controller;

import com.app.smartfoodwastesystem.model.User;
import com.app.smartfoodwastesystem.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    @Autowired
    private UserRepository userRepo;

    // ✅ Login Page Open
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    // ✅ Login Submit
    @PostMapping("/login")
    public String loginUser(@RequestParam String username,
                            @RequestParam String password,
                            HttpSession session,
                            Model model) {

        User user = userRepo.findByUsernameAndPassword(username, password);

        if (user != null) {
            session.setAttribute("user", user.getUsername());
            return "redirect:/";
        }

        model.addAttribute("error", "Invalid Username or Password!");
        return "login";
    }

    // ✅ Logout
    @GetMapping("/logout")
    public String logoutUser(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    // ✅ Signup Page Open
    @GetMapping("/signup")
    public String signupPage() {
        return "signup";
    }

    // ✅ Signup Submit
    @PostMapping("/signup")
    public String signupUser(@RequestParam String username,
                             @RequestParam String password,
                             Model model) {

        // Already Exists Check
        User existing = userRepo.findByUsername(username);

        if (existing != null) {
            model.addAttribute("error", "Username already exists!");
            return "signup";
        }

        // Save New User
        User newUser = new User();
        newUser.setUsername(username);
        newUser.setPassword(password);

        userRepo.save(newUser);

        model.addAttribute("success", "Account Created Successfully! Please Login.");
        return "login";
    }
}
