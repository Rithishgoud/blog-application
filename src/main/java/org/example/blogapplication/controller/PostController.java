//package org.example.blogapplication.controller;
//
//import com.blog.entity.Comment;
////import org.example.blogapplication.Security.CustomUserDetails;
////import org.example.blogapplication.entity.Comment;
//import org.example.blogapplication.entity.Post;
//import org.example.blogapplication.repository.TagRepository;
//import org.example.blogapplication.repository.UserRepository;
//import org.example.blogapplication.service.CommentService;
//import org.example.blogapplication.service.PostService;
//import org.springframework.data.domain.Page;
//import org.springframework.security.core.annotation.AuthenticationPrincipal;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.*;
//import org.springframework.web.servlet.mvc.support.RedirectAttributes;
////import org.springframework.data.domain.Page;
////import org.springframework.data.domain.PageRequest;
////import org.springframework.data.domain.Pageable;
////import org.springframework.data.domain.Sort;
////import org.springframework.data.jpa.domain.Specification;
//
//import java.util.List;
//
//@Controller
////@RestController
//@RequestMapping
//public class Postcontroller {
//
//
//    private PostService postservice;
//    private UserRepository userRepository;
//    private TagRepository tagRepository;
//    private CommentService commentService;
//
//
//    public Postcontroller(PostService postservice, UserRepository userRepository, TagRepository tagRepository, CommentService commentService) {
//        this.postservice = postservice;
//        this.tagRepository = tagRepository;
//        this.userRepository = userRepository;
//        this.commentService = commentService;
//
//    }
//
//
//    //display pssts
//    @GetMapping("/posts")
//    public String getAllposts(
//            @RequestParam(required = false, defaultValue = "c") String title,
//            @RequestParam(required = false, defaultValue = "c") String author,
//
//            @RequestParam(required = false, defaultValue = "0") int page,
//            @RequestParam(required = false, defaultValue = "5") int size,
//            @RequestParam(required = false, defaultValue = "title") String sortBy,
//            @RequestParam(required = false, defaultValue = "asc") String dir,
//
//            Model model) {
//
//
//        Page<Post> allposts = postservice.getAllPosts(
//                title,
//                author,
//                page,
//                size,
//                sortBy,
//                dir
//
//        );
//        model.addAttribute("posts", allposts.getContent());
//        return "AllPosts";
//    }
//
//
//    @GetMapping("/posts/{id}")
//    public String getbyId(@PathVariable Long id, Model model) {
//        Post post = postservice.getPostById(id);
//        model.addAttribute("post", post);
//        model.addAttribute("comments", commentService.getallcommentsbypostId(id));
//        model.addAttribute("commentForm", new Comment());
//        return "viewpost";
//    }
//
//
//
//
//
//
//
//    //display create form;
//
//
//    @GetMapping("/newpost")
//    public String getform(Model model) {
//        model.addAttribute("post", new Post());
//        model.addAttribute("tags", tagRepository.findAll());
//        model.addAttribute("users", userRepository.findAll());
//
//        return "newpost";
//    }
//
//
//    @PostMapping("/create")
//    public String createpost(@ModelAttribute("post") Post post,
//                             @RequestParam("authorId") Long authorId,
//                             @RequestParam(value = "tagIds", required = false)
//                             List<Long> tagsIds) {
//
//        postservice.createPost(post, authorId, tagsIds == null ? List.of() : tagsIds);
//
//        return "redirect:/posts";
//    }
//
//
//
//
//    @PostMapping("/update/{id}")
//    public String editform(@PathVariable Long id, Model model,
//                           @AuthenticationPrincipal CustomUserDetails userDetails) {
//
//
//        Post post=postservice.getPostForEditing(id,userDetails.getUser());
//        model.addAttribute("post", postservice.getPostById(id));
//        model.addAttribute("users",userRepository.findAll());
//        model.addAttribute("tags",tagRepository.findAll());
//        return "edit";
//    }
//
//
//    @PostMapping("/edit/{id}")
//    public String edit(@PathVariable Long id, @ModelAttribute("post") Post post,
//     @RequestParam("authorId") Long authorId,
//                       @RequestParam(value = "tagIds", required = false)
//                       List<Long> tagIds,
//                       @AuthenticationPrincipal CustomUserDetails userDetails) {
//       postservice.updatePost(id,post,authorId,tagIds,userDetails.getUser());
//        return "redirect:/posts/index";
//    }
//
//
//
//
//
//
//
//    @PostMapping("/delete/{postId}")
//    public String deletebyId(@PathVariable Long postId, RedirectAttributes redirectAttributes,
//                             @AuthenticationPrincipal CustomUserDetails userDetails) {
//        postservice.deletePost(postId,userDetails.getUser());
//        redirectAttributes.addFlashAttribute(
//                "message", "Post deleted successfully!"
//        );
//        return "redirect:/posts/index";
//    }
//
//
//}
//
//




package org.example.blogapplication.controller;

import org.example.blogapplication.entity.Comment;
import org.example.blogapplication.entity.Post;
import org.example.blogapplication.entity.Role;
import org.example.blogapplication.entity.User;
import org.example.blogapplication.Security.CustomUserDetails;
import org.example.blogapplication.repository.TagRepository;
import org.example.blogapplication.repository.UserRepository;
import org.example.blogapplication.service.CommentService;
import org.example.blogapplication.service.PostService;

import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class PostController {

    private final PostService postService;
    private final UserRepository userRepository;
    private final TagRepository tagRepository;
    private final CommentService commentService;

    public PostController(PostService postService,
                          UserRepository userRepository,
                          TagRepository tagRepository,
                          CommentService commentService) {

        this.postService = postService;
        this.userRepository = userRepository;
        this.tagRepository = tagRepository;
        this.commentService = commentService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/posts";
    }
    // DISPLAY ALL POSTS WITH PAGINATION, FILTERING AND SORTING
    @GetMapping("/posts")
    public String getAllPosts(
            @RequestParam(required = false, defaultValue = "") String title,
            @RequestParam(required = false, defaultValue = "") String author,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "title") String sortBy,
            @RequestParam(defaultValue = "asc") String dir,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model) {

        Page<Post> allPosts = postService.getAllPosts(
                title, author, page, size, sortBy, dir
        );

        model.addAttribute("posts", allPosts);
        model.addAttribute("currentPage", allPosts.getNumber());
        model.addAttribute("totalPages", allPosts.getTotalPages());
        model.addAttribute("totalItems", allPosts.getTotalElements());
        model.addAttribute("pageSize", allPosts.getSize());

        model.addAttribute("title", title);
        model.addAttribute("author", author);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("dir", dir);

        // CURRENT USER DETAILS FOR EDIT AND DELETE BUTTONS
        if (userDetails != null) {
            User currentUser = userDetails.getUser();

            model.addAttribute("currentUserEmail", currentUser.getEmail());
            model.addAttribute(
                    "isAdmin",
                    currentUser.getRole() == Role.ADMIN
            );
        } else {
            model.addAttribute("currentUserEmail", null);
            model.addAttribute("isAdmin", false);
        }

        return "posts";
    }

    // DISPLAY POST DETAILS
    @GetMapping("/posts/{id}")
    public String getById(
            @PathVariable Long id,
            Model model) {

        Post post = postService.getPostById(id);

        model.addAttribute("post", post);
        model.addAttribute(
                "comments",
                commentService.getallcommentsbypostId(id)
        );
        model.addAttribute("commentForm", new Comment());

        return "viewpost";
    }

    // DISPLAY CREATE POST FORM
    @GetMapping("/newpost")
    public String getForm(
            Model model,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        User currentUser = userDetails.getUser();

        model.addAttribute("post", new Post());
        model.addAttribute("tags", tagRepository.findAll());
        model.addAttribute("currentUser", currentUser);

        if (currentUser.getRole() == Role.ADMIN) {
            model.addAttribute("users", userRepository.findAll());
        }

        return "newpost";
    }

    // CREATE POST
    @PostMapping("/create")
    public String createPost(
            @ModelAttribute("post") Post post,
            @RequestParam(value = "tagIds", required = false)
            List<Long> tagIds,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        User currentUser = userDetails.getUser();

        postService.createPost(
                post,
                currentUser.getId(),
                tagIds
        );

        redirectAttributes.addFlashAttribute(
                "message",
                "Post created successfully!"
        );

        return "redirect:/posts";
    }

    // DISPLAY EDIT POST FORM
    @GetMapping("/edit/{id}")
    public String editForm(
            @PathVariable Long id,
            Model model,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        User currentUser = userDetails.getUser();

        Post post = postService.getPostForEditing(id, currentUser);

        model.addAttribute("post", post);
        model.addAttribute("tags", tagRepository.findAll());
        model.addAttribute("currentUser", currentUser);

        if (currentUser.getRole() == Role.ADMIN) {
            model.addAttribute("users", userRepository.findAll());
        }

        return "editpost";
    }

    // UPDATE POST
    @PostMapping("/edit/{id}")
    public String editPost(
            @PathVariable Long id,
            @ModelAttribute("post") Post post,
            @RequestParam(value = "authorId", required = false)
            Long authorId,
            @RequestParam(value = "tagIds", required = false)
            List<Long> tagIds,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        User currentUser = userDetails.getUser();

        if (currentUser.getRole() != Role.ADMIN) {
            authorId = currentUser.getId();
        }

        postService.updatePost(
                id,
                post,
                authorId,
                tagIds,
                currentUser
        );

        redirectAttributes.addFlashAttribute(
                "message",
                "Post updated successfully!"
        );

        return "redirect:/posts";
    }

    // DELETE POST
    @PostMapping("/delete/{postId}")
    public String deleteById(
            @PathVariable Long postId,
            RedirectAttributes redirectAttributes,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        postService.deletePost(
                postId,
                userDetails.getUser()
        );

        redirectAttributes.addFlashAttribute(
                "message",
                "Post deleted successfully!"
        );

        return "redirect:/posts";
    }
}
