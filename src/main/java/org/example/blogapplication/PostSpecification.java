//package org.example.blogapplication;
//
//import jakarta.persistence.criteria.Predicate;
//import org.example.blogapplication.entity.Post;
//import org.springframework.data.jpa.domain.Specification;
//import org.springframework.data.domain.Page;
//import java.util.ArrayList;
//import java.util.List;
////import java.util.function.Predicate;
//
//public class PostSpecification {
//    public static Specification<Post> filter(String title,String author,String name){
//        return (root, query, cb) -> {
//            List<Predicate> predicates = new ArrayList<>();
//            String search = "%" + title.trim().toLowerCase() + "%";
//            Predicate titleMatch = cb.like(
//                    cb.lower(root.get("title")),
//                    search
//            );
//
//
//            String authorcheck = "%" + author.trim().toLowerCase() + "%";
//            Predicate authorMatch = cb.like(
//                    cb.lower(root.get("author").get("name")),
//                    authorcheck
//            );
//
//            predicates.add(
//                    cb.or(titleMatch, authorMatch)
//            );
//            return cb.and(predicates.toArray(new Predicate[0]));
//
//
//        };
//
//    }
//}


package org.example.blogapplication;

import jakarta.persistence.criteria.Predicate;

import org.example.blogapplication.entity.Post;

import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class PostSpecification {

    public static Specification<Post> filter(
            String title,
            String author) {

        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            // Only display published posts
            predicates.add(
                    cb.isTrue(root.get("published"))
            );

            // Filter by post title
            if (title != null && !title.trim().isEmpty()) {

                String search = "%"
                        + title.trim().toLowerCase()
                        + "%";

                Predicate titleMatch = cb.like(
                        cb.lower(root.get("title")),
                        search
                );

                predicates.add(titleMatch);
            }

            // Filter by author name
            if (author != null && !author.trim().isEmpty()) {

                String authorSearch = "%"
                        + author.trim().toLowerCase()
                        + "%";

                Predicate authorMatch = cb.like(
                        cb.lower(root.get("author").get("name")),
                        authorSearch
                );

                predicates.add(authorMatch);
            }

            // Combine all conditions using AND
            return cb.and(
                    predicates.toArray(new Predicate[0])
            );
        };
    }
}
