package org.example.blogapplication;

import org.example.blogapplication.Security.CustomUserDetails;
import org.example.blogapplication.Security.CustomUserDetailsService;
import org.example.blogapplication.Security.SecurityConfig;
import org.example.blogapplication.controller.AdminController;
import org.example.blogapplication.entity.Role;
import org.example.blogapplication.entity.User;
import org.example.blogapplication.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.web.csrf.CsrfToken;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.web.context.HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminController.class)
@EnableWebSecurity
@Import(SecurityConfig.class)
class AdminUsersTest {
    @Autowired MockMvc mvc;
    @MockitoBean UserService userService;
    @MockitoBean CustomUserDetailsService userDetailsService;

    private MockHttpServletRequestBuilder getAs(String path, Role role) {
        User user = new User();
        user.setId(1L);
        user.setRole(role);
        user.setEmail("viewer@example.com");
        CustomUserDetails principal = new CustomUserDetails(user);
        var auth = UsernamePasswordAuthenticationToken.authenticated(principal, null, principal.getAuthorities());
        return get(path).sessionAttr(SPRING_SECURITY_CONTEXT_KEY, new SecurityContextImpl(auth));
    }

    @Test
    void adminCanFollowDashboardLinkAndViewUsers() throws Exception {
        User author = new User();
        author.setId(42L);
        author.setName("Sam & Lee");
        author.setEmail("sam@example.com");
        author.setPassword("private-hash");
        author.setCreatedAt(LocalDateTime.of(2026, 1, 1, 12, 0));
        when(userService.getAllUsers()).thenReturn(List.of(author));

        String dashboard = mvc.perform(getAs("/admin", Role.ADMIN)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(dashboard).contains("href=\"/admin/users\"");

        String page = mvc.perform(getAs("/admin/users", Role.ADMIN)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(page).contains("42", "Sam &amp; Lee", "sam@example.com", "AUTHOR", "2026-01-01")
                .contains("action=\"/admin/users/42/delete\"", "Delete user", "_csrf")
                .doesNotContain("private-hash");
    }

    @Test
    void adminCanDeleteAnotherUserOnlyWithCsrf() throws Exception {
        var request = mvc.perform(getAs("/admin/users", Role.ADMIN)).andReturn().getRequest();
        var token = (CsrfToken) request.getAttribute("_csrf");
        String value = token.getToken();
        var session = (MockHttpSession) request.getSession();
        mvc.perform(post("/admin/users/42/delete").session(session)).andExpect(status().isForbidden());
        mvc.perform(post("/admin/users/1/delete").session(session).param("_csrf", value))
                .andExpect(redirectedUrl("/admin/users"));
        verify(userService, never()).deleteUser(1L);
        mvc.perform(post("/admin/users/42/delete").session(session).param("_csrf", value))
                .andExpect(redirectedUrl("/admin/users"));
        verify(userService).deleteUser(42L);
    }

    @Test
    void onlyAdminsCanLoadUsers() throws Exception {
        mvc.perform(get("/admin/users")).andExpect(status().is3xxRedirection());
        mvc.perform(getAs("/admin/users", Role.AUTHOR)).andExpect(status().isForbidden());
        verifyNoInteractions(userService);
    }
}
