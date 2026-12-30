
package org.example.blogapplication.controller;

import org.example.blogapplication.Security.CustomUserDetails;
import org.example.blogapplication.entity.Role;
import org.example.blogapplication.service.UserService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    // ADMIN DASHBOARD
    @GetMapping
    public String adminDashboard(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model) {

        if (userDetails == null ||
                userDetails.getUser().getRole() != Role.ADMIN) {
            return "redirect:/posts";
        }

        model.addAttribute("admin", userDetails.getUser());
        return "admin/admin-dashboard";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id,
                             @AuthenticationPrincipal CustomUserDetails admin) {
        if (id.equals(admin.getUser().getId())) {
            return "redirect:/admin/users";
        }
        userService.deleteUser(id);
        return "redirect:/admin/users";
    }

    @GetMapping("/users")
    public String viewUsers(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        return "admin/admin-users";
    }
}
