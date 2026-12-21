
package org.example.blogapplication.controller;

import org.example.blogapplication.entity.User;
import org.example.blogapplication.service.UserService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.validation.Valid;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    // SHOW REGISTRATION PAGE
    @GetMapping("/register")
    public String showRegisterForm(Model model) {

        model.addAttribute("user", new User());

        return "register";
    }

    // REGISTER USER
    @PostMapping("/register")
    public String registerUser(
            @Valid @ModelAttribute("user") User user,
            BindingResult result,
            Model model) {

        // Check validation errors
        if (result.hasErrors()) {
            return "register";
        }

        // Normalize email
        user.setEmail(user.getEmail().trim().toLowerCase());

        // Check duplicate email
        if (userService.findByEmail(user.getEmail()).isPresent()) {

            model.addAttribute(
                    "error",
                    "Email already registered"
            );

            return "register";
        }

        // Register user
        try {

            userService.registerUser(user);

        } catch (IllegalArgumentException ex) {

            model.addAttribute("error", ex.getMessage());

            return "register";
        }

        return "redirect:/login?registered";
    }

    // SHOW LOGIN PAGE
    @GetMapping("/login")
    public String showLoginForm() {

        return "login";
    }
}
