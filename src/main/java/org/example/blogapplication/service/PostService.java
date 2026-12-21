
package org.example.blogapplication.service;

import org.example.blogapplication.PostSpecification;
import org.example.blogapplication.entity.Post;
import org.example.blogapplication.entity.Role;
import org.example.blogapplication.entity.Tag;
import org.example.blogapplication.entity.User;
import org.example.blogapplication.repository.PostRepository;
import org.example.blogapplication.repository.TagRepository;
import org.example.blogapplication.repository.UserRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final TagRepository tagRepository;

    public PostService(PostRepository postRepository,
                       UserRepository userRepository,
                       TagRepository tagRepository) {

        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.tagRepository = tagRepository;
    }

    // CREATE POST
    @Transactional
    public Post createPost(Post post, Long authorId, List<Long> tagIds) {

        User author = userRepository.findById(authorId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        post.setAuthor(author);
        post.setTags(findTags(tagIds));

        return postRepository.save(post);
    }

    // GET ALL POSTS WITH FILTERING, SORTING AND PAGINATION
    public Page<Post> getAllPosts(
            String title,
            String author,
            int page,
            int size,
            String sortBy,
            String dir) {

        page = Math.max(page, 0);
        size = Math.min(Math.max(size, 1), 10);

        Set<String> allowedSortFields =
                Set.of("publishedAt", "title", "createdAt");

        if (!allowedSortFields.contains(sortBy)) {
            sortBy = "publishedAt";
        }

        Sort sort = "asc".equalsIgnoreCase(dir)
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Specification<Post> specification =
                PostSpecification.filter(title, author);

        return postRepository.findAll(specification, pageable);
    }

    // GET POST BY ID
    public Post getPostById(Long postId) {

        return postRepository.findById(postId)
                .orElseThrow(() ->
                        new RuntimeException("Post not found"));
    }

    // GET POST FOR EDITING
    @Transactional(readOnly = true)
    public Post getPostForEditing(Long postId, User currentUser) {

        if (currentUser == null) {
            throw new RuntimeException("User must be logged in");
        }

        // ADMIN can access every post
        if (currentUser.getRole() == Role.ADMIN) {

            return postRepository.findById(postId)
                    .orElseThrow(() ->
                            new RuntimeException("Post not found"));
        }

        // AUTHOR can access only their own posts
        return postRepository.findByIdAndAuthor(postId, currentUser)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Post not found or access denied"));
    }

    // UPDATE POST
    @Transactional
    public Post updatePost(
            Long postId,
            Post updatedPost,
            Long authorId,
            List<Long> tagIds,
            User currentUser) {

        Post existingPost =
                getPostForEditing(postId, currentUser);

        existingPost.setTitle(updatedPost.getTitle());
        existingPost.setExcerpt(updatedPost.getExcerpt());
        existingPost.setContent(updatedPost.getContent());
        existingPost.setPublishedAt(updatedPost.getPublishedAt());
        existingPost.setPublished(updatedPost.isPublished());
        existingPost.setTags(findTags(tagIds));

        // Only ADMIN can change the post author
        if (currentUser.getRole() == Role.ADMIN) {

            if (authorId == null) {
                throw new RuntimeException("Please select an author");
            }

            User author = userRepository.findById(authorId)
                    .orElseThrow(() ->
                            new RuntimeException("Author not found"));

            existingPost.setAuthor(author);
        }

        return existingPost;
    }

    // DELETE POST
    @Transactional
    public void deletePost(Long postId, User currentUser) {

        Post post = getPostForEditing(postId, currentUser);

        postRepository.delete(post);
    }

    // VALIDATE AND RETRIEVE TAGS
    private Set<Tag> findTags(List<Long> tagIds) {

        if (tagIds == null || tagIds.isEmpty()) {
            return new HashSet<>();
        }

        List<Long> uniqueIds = tagIds.stream()
                .distinct()
                .toList();

        List<Tag> tags = tagRepository.findAllById(uniqueIds);

        if (tags.size() != uniqueIds.size()) {
            throw new RuntimeException("Invalid tag selected");
        }

        return new HashSet<>(tags);
    }
}
