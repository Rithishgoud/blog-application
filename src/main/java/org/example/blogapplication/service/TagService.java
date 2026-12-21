//package org.example.blogapplication.service;
//
//
//import jakarta.transaction.Transactional;
//import org.example.blogapplication.entity.Tag;
//import org.example.blogapplication.repository.TagRepository;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//
//@Service
//public class TagService {
//
//
//    private final TagRepository tagRepository;
//
//    public TagService(TagRepository tagRepository) {
//        this.tagRepository = tagRepository;
//    }
//
//    public List<Tag> getAllTags() {
//        return tagRepository.findAll();
//    }
//
//    public Tag getTagById(Long id) {
//        return tagRepository.findById(id)
//                .orElseThrow(() ->
//                        new IllegalArgumentException("Tag not found"));
//    }
//
//    @Transactional
//    public Tag createTag(String name) {
//
//        String cleanName = name.trim();
//
//        return tagRepository.findByNameIgnoreCase(cleanName)
//                .orElseGet(() ->
//                        tagRepository.save(new Tag(cleanName)));
//    }
//
//    @Transactional
//    public void deleteTag(Long id) {
//        Tag tag = getTagById(id);
//
//        if (!tag.getPosts().isEmpty()) {
//            throw new IllegalStateException(
//                    "Remove this tag from posts before deleting it"
//            );
//        }
//
//        tagRepository.delete(tag);
//    }
//}









package org.example.blogapplication.service;

import org.example.blogapplication.entity.Tag;
import org.example.blogapplication.repository.TagRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TagService {

    private final TagRepository tagRepository;

    public TagService(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    // GET ALL TAGS
    public List<Tag> getAllTags() {
        return tagRepository.findAll();
    }

    // GET TAG BY ID
    public Tag getTagById(Long id) {

        return tagRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Tag not found"));
    }

    // CREATE TAG
    @Transactional
    public Tag createTag(String name) {

        String cleanName = name.trim();

        if (cleanName.isEmpty()) {
            throw new IllegalArgumentException("Tag name cannot be empty");
        }

        return tagRepository.findByNameIgnoreCase(cleanName)
                .orElseGet(() -> {

                    Tag tag = new Tag();
                    tag.setName(cleanName);

                    return tagRepository.save(tag);
                });
    }

    // DELETE TAG
    @Transactional
    public void deleteTag(Long id) {

        Tag tag = getTagById(id);

        if (!tag.getPosts().isEmpty()) {
            throw new IllegalStateException(
                    "Remove this tag from posts before deleting it"
            );
        }

        tagRepository.delete(tag);
    }
}

