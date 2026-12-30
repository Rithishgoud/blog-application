
package org.example.blogapplication.repository;

import org.example.blogapplication.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    @Modifying
    @Query("update Post p set p.author = null where p.author.id = ?1")
    void unlinkPosts(Long userId);

    @Modifying
    @Query("update Comment c set c.user = null where c.user.id = ?1")
    void unlinkComments(Long userId);
}
