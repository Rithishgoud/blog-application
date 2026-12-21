
package org.example.blogapplication.controller;

import org.example.blogapplication.entity.Role;
import org.example.blogapplication.entity.Tag;
import org.example.blogapplication.repository.TagRepository;
import org.example.blogapplication.Security.CustomUserDetails;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/tags")
public class AdminTagController {

    private final TagRepository tagRepository;

    public AdminTagController(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    // VIEW ALL TAGS
    @GetMapping
    public String getAllTags(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model) {

        if (userDetails == null ||
                userDetails.getUser().getRole() != Role.ADMIN) {
            return "redirect:/posts";
        }

        model.addAttribute("tags", tagRepository.findAll());

        return "admin/admin-tags";
    }

    // ADD TAG
    @PostMapping("/add")
    public String addTag(
            @RequestParam String name,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        if (userDetails == null ||
                userDetails.getUser().getRole() != Role.ADMIN) {
            return "redirect:/posts";
        }

        if (name != null && !name.trim().isEmpty()
                && !tagRepository.existsByNameIgnoreCase(name.trim())) {

            Tag tag = new Tag();
            tag.setName(name.trim());

            tagRepository.save(tag);
        }

        return "redirect:/admin/tags";
    }

    // DELETE TAG
    @PostMapping("/delete/{id}")
    public String deleteTag(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        if (userDetails == null ||
                userDetails.getUser().getRole() != Role.ADMIN) {
            return "redirect:/posts";
        }

        tagRepository.deleteById(id);

        return "redirect:/admin/tags";
    }
}
