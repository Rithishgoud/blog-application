//
//package org.example.blogapplication.controller;
//
////import com.blog.entity.Comment;
//import org.example.blogapplication.entity.Comment;
//import org.example.blogapplication.service.CommentService;
//
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.*;
//
//@Controller
//@RequestMapping("/comments")
//public class CommentController {
//
//    private final CommentService commentService;
//
//    public CommentController(CommentService commentService) {
//        this.commentService = commentService;
//    }
//
//    // Create comment
//    @PostMapping("/create/{postId}")
//    public String createComment(
//            @PathVariable Long postId,
//            @ModelAttribute("commentForm") Comment comment) {
//
//        commentService.createcomment(postId, comment);
//
//        return "redirect:/posts/getpost/" + postId;
//    }
//
//    // Display edit comment form
//    @PostMapping("/edit/{id}")
//    public String showEditForm(
//            @PathVariable Long id,
//            Model model) {
//
//        Comment comment = commentService.commentbyid(id);
//
//        model.addAttribute("commentForm", comment);
//
//
//        return "edit-comment";
//    }
//
//    // Update comment
//    @PostMapping("/update/{id}")
//    public String updateComment(
//            @PathVariable Long id,
//            @ModelAttribute("commentForm") Comment updatedComment) {
//
//        Long postId = commentService.commentbyid(id).getPost().getId();
//
//        commentService.updatecomment(id, updatedComment);
//
//        return "redirect:/posts/getpost/" + postId;
//    }
//
//    // Delete comment
//    @PostMapping("/delete/{id}")
//    public String deleteComment(@PathVariable Long id) {
//
//        Long postId = commentService.commentbyid(id).getPost().getId();
//
//        commentService.deleteComment(id);
//
//        return "redirect:/posts/getpost/" + postId;
//    }
//}


package org.example.blogapplication.controller;

import org.example.blogapplication.Security.CustomUserDetails;
import org.example.blogapplication.entity.Comment;
import org.example.blogapplication.entity.User;
import org.example.blogapplication.service.CommentService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.AccessDeniedException;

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
            @ModelAttribute("commentForm") Comment comment,
            @AuthenticationPrincipal CustomUserDetails userDetails) throws AccessDeniedException{

        if (userDetails == null) {
            throw new AccessDeniedException("Login required");
        }

        User user = userDetails.getUser();

        comment.setId(null);
        comment.setUser(user);
        comment.setName(user.getName());
        comment.setEmail(user.getEmail());

        commentService.createcomment(postId, comment);

        return "redirect:/posts/" + postId;
    }

    // DISPLAY EDIT COMMENT FORM
    @GetMapping("/edit/{id}")
    public String showEditForm(
            @PathVariable Long id,
            Model model) {

        Comment comment = commentService.commentbyid(id);

        model.addAttribute("comment", comment);

        return "edit-comment";
    }

    // UPDATE COMMENT
    @PostMapping("/update/{id}")
    public String updateComment(
            @PathVariable Long id,
            @ModelAttribute("comment") Comment updatedComment,
            RedirectAttributes redirectAttributes) {

        Comment existingComment = commentService.commentbyid(id);

        Long postId = existingComment.getPost().getId();

        commentService.updatecomment(id, updatedComment);

        redirectAttributes.addFlashAttribute(
                "message",
                "Comment updated successfully!"
        );

        return "redirect:/posts/" + postId;
    }

    // DELETE COMMENT
    @PostMapping("/delete/{id}")
    public String deleteComment(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        Comment comment = commentService.commentbyid(id);

        Long postId = comment.getPost().getId();

        commentService.deleteComment(id);

        redirectAttributes.addFlashAttribute(
                "message",
                "Comment deleted successfully!"
        );

        return "redirect:/posts/" + postId;
    }
}
