package org.example.blogapplication.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Postdto {
    private Long id;

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title cannot exceed 200 characters")
    private String title;

    @Size(max = 500, message = "Excerpt cannot exceed 500 characters")
    private String excerpt;

    @NotBlank(message = "Content is required")
    private String content;

    private LocalDateTime publishedAt;

    private boolean published = true;

    private List<Long> tagIds = new ArrayList<>();

    private Long authorId;
}
