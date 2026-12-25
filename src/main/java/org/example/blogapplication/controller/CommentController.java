package org.example.blogapplication.controller;

import org.example.blogapplication.Security.CustomUserDetails;
import org.example.blogapplication.entity.Comment;
import org.example.blogapplication.entity.User;
import org.example.blogapplication.service.CommentService;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    // CREATE COMMENT
    @PostMapping("/create/{postId}")
    public String createComment(
            @PathVariable Long postId,
            @RequestParam("comment") String content,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        User user = userDetails.getUser();

        Comment comment = new Comment();

        comment.setComment(content);
        comment.setUser(user);
        comment.setName(user.getName());
        comment.setEmail(user.getEmail());

        commentService.createcomment(postId, comment);

        return "redirect:/posts/" + postId;
    }

    // DISPLAY EDIT FORM
    @GetMapping("/edit/{id}")
    public String showEditForm(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model) {

        Comment comment = commentService.commentbyid(id);


        model.addAttribute("commentForm", comment);

        return "edit-comment";
    }

    // UPDATE COMMENT
    @PostMapping("/update/{id}")
    public String updateComment(
            @PathVariable Long id,
            @RequestParam("comment") String content,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        Comment comment = commentService.commentbyid(id);



        Comment updatedComment = new Comment();
        updatedComment.setComment(content);

        commentService.updatecomment(id, updatedComment);

        return "redirect:/posts/" + comment.getPost().getId();
    }

    // DELETE COMMENT
    @PostMapping("/delete/{id}")
    public String deleteComment(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        Comment comment = commentService.commentbyid(id);



        Long postId = comment.getPost().getId();

        commentService.deleteComment(id);

        return "redirect:/posts/" + postId;
    }


}