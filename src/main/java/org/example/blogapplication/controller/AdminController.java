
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

    // VIEW ALL POSTS
    @GetMapping("/posts")
    public String managePosts(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        if (userDetails == null ||
                userDetails.getUser().getRole() != Role.ADMIN) {
            return "redirect:/posts";
        }

        int size = 10;

        Page<?> posts = postService.getAllPosts(
                "", "", page, size, "createdAt", "desc");

        model.addAttribute("posts", posts);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", posts.getTotalPages());

        return "admin/admin-posts";
    }
}
