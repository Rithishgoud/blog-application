package org.example.blogapplication.repository;

import org.example.blogapplication.entity.Post;
import org.example.blogapplication.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface PostRepository extends JpaRepository<Post,Long>,
        JpaSpecificationExecutor<Post> {

    Optional<Post>findByIdAndAuthor(Long id, User author);
    List<Post> findByAuthor(User author);

//    List<Post> findByAuthorId(Long authorId);

    List<Post> findByAuthorEmail(String email);

    List<Post> findAllByOrderByPublishedAtDesc();

}
