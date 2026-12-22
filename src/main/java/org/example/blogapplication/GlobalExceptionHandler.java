package org.example.blogapplication;


import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@RestControllerAdvice
public class GlobalExceptionHandler {


    @ExceptionHandler(Exception.class)
    public void allexception(Exception ex, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute(
                "error",
                ex.getMessage()
        );
    }


}
