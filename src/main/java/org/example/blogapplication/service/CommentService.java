//package org.example.blogapplication.service;
//
//
//import com.blog.entity.Comment;
////import org.example.blogapplication.entity.Comment;
//import org.example.blogapplication.entity.Post;
//import org.example.blogapplication.repository.CommentRepository;
//import org.example.blogapplication.repository.PostRepository;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.util.List;
//import java.util.Optional;
//
//@Service
//public class CommentService {
//
//    private CommentRepository commentRepository;
//    private PostRepository postRepository;
//
//    public CommentService(CommentRepository commentRepository,PostRepository postRepository){
//        this.commentRepository=commentRepository;
//        this.postRepository=postRepository;
//    }
//
//
//    public Comment createcomment(Long postId, Comment comment) {
//
//
//        Post post = postRepository.findById(postId).
//                orElseThrow(() ->
//                        new RuntimeException("page not found"));
//
//        comment.setPost(post);
//        return commentRepository.save(comment);
//    }
//
//    public List<Comment> getallcommentsbypostId(Long postId){
//        Post post=postRepository.findById(postId).
//                orElseThrow(()->
//                        new RuntimeException("Post not found"));
//        return post.getComments();
//
//    }
//    public Comment commentbyid(Long commentId){
//        Optional<Comment>comment=commentRepository.findById(commentId);
//        if(comment.isEmpty()){
//            throw new RuntimeException("Comment Not Found");
//        }
//
//        return comment.get();
//    }
//
//
//    @Transactional
//    public Comment updatecomment(Long commentId,Comment Updatedcomment){
//
//        Comment existingcomment=commentRepository.findById(commentId).
//                orElseThrow(()->
//                        new RuntimeException("comment is unavailbale"));
//
//        existingcomment.setName(Updatedcomment.getName());
//
//        existingcomment.setComment(Updatedcomment.getComment());
//
//        return existingcomment;
//
//    }
//
//    public void deleteComment(Long commentId){
//        if (!commentRepository.existsById(commentId)) {
//            throw new IllegalArgumentException("Comment not found with ID: " + commentId);
//        }
//
//         commentRepository.deleteById(commentId);
//    }
//
//
//}






package org.example.blogapplication.service;

import org.example.blogapplication.entity.Comment;
import org.example.blogapplication.entity.Post;
import org.example.blogapplication.repository.CommentRepository;
import org.example.blogapplication.repository.PostRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;

    public CommentService(CommentRepository commentRepository,
                          PostRepository postRepository) {

        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
    }

    // CREATE COMMENT
    @Transactional
    public Comment createcomment(Long postId, Comment comment) {

        Post post = postRepository.findById(postId)
                .orElseThrow(() ->
                        new RuntimeException("Post not found"));

        comment.setPost(post);

        return commentRepository.save(comment);
    }

    // GET ALL COMMENTS BY POST ID
    public List<Comment> getallcommentsbypostId(Long postId) {

        if (!postRepository.existsById(postId)) {
            throw new RuntimeException("Post not found");
        }

        return commentRepository
                .findByPostIdOrderByCreatedAtDesc(postId);
    }

    // GET COMMENT BY ID
    public Comment commentbyid(Long commentId) {

        return commentRepository.findById(commentId)
                .orElseThrow(() ->
                        new RuntimeException("Comment not found"));
    }

    // UPDATE COMMENT
    @Transactional
    public Comment updatecomment(Long commentId,
                                 Comment Updatedcomment) {

        Comment existingcomment = commentRepository.findById(commentId)
                .orElseThrow(() ->
                        new RuntimeException("Comment is unavailable"));

        existingcomment.setName(Updatedcomment.getName());
        existingcomment.setComment(Updatedcomment.getComment());

        return existingcomment;
    }

    // DELETE COMMENT
    @Transactional
    public void deleteComment(Long commentId) {

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() ->
                        new RuntimeException("Comment not found"));

        commentRepository.delete(comment);
    }
}
