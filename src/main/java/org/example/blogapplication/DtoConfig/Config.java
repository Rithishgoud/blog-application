package org.example.blogapplication.DtoConfig;


//import com.blog.entity.Comment;
import org.example.blogapplication.dto.CommentDTO;
import org.example.blogapplication.dto.Postdto;
import org.example.blogapplication.dto.UserResponseDto;
import org.example.blogapplication.entity.Comment;
import org.example.blogapplication.entity.Post;
import org.example.blogapplication.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface Config  {



    UserResponseDto  UsertoUserResponseDto(User user);
    Postdto toPostDTO(Post post);
    Comment toComment(CommentDTO dto);
    Post toPost(Postdto dto);
}
