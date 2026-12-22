
package org.example.blogapplication.controller;

import org.example.blogapplication.Security.CustomUserDetails;
import org.example.blogapplication.entity.Role;
import org.example.blogapplication.service.PostService;

import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final PostService postService;

    public AdminController(PostService postService) {
        this.postService = postService;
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


}
