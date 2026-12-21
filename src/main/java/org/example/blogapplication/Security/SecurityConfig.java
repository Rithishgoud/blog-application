//package org.example.blogapplication.Security;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.security.authentication.AuthenticationProvider;
//import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
//import org.springframework.security.config.Customizer;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.web.SecurityFilterChain;
//
//
//@Configuration
//@EnableWebSecurity
//public class SecurityConfig {
//
//
//
//
//    @Bean
//    public PasswordEncoder passwordEncoder(){
//        return new BCryptPasswordEncoder();
//    }
//
//    public AuthenticationProvider authenticationProvider(CustomUserDetails customUserDetails,
//                                                         PasswordEncoder passwordEncoder){
//
//        DaoAuthenticationProvider provider=new DaoAuthenticationProvider(customUserDetails);
//        provider.setPasswordEncoder(passwordEncoder);
//        return provider;
//
//    }
//
//
//    @Bean
//    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
//
//
//
//        http
//                .authorizeHttpRequests(auth -> auth
//
//                        .requestMatchers(
//                             "/",
//                                "/login",
//                                "/register",
//                                "/posts/{id}",
//                                "/error"
//                        ).permitAll()
//
//
//                        .requestMatchers(
//                                "/admin/**").hasRole("ADMIN")
//
//
//                        .requestMatchers("/posts/newpost",
//                                "posts/edit/**",
//                                "/posts/delete/**").hasAnyRole("USER","ADMIN")
//
//
//                        .anyRequest().authenticated()
//                ).formLogin(Customizer.withDefaults());
//
//        return http.build();
//    }
//}
//
//
//
////
////// 3. Security Filter Chain
////@Bean
////public SecurityFilterChain securityFilterChain(
////        HttpSecurity http,
////        AuthenticationProvider authenticationProvider)
////        throws Exception {
////
////    http
////
////            .authenticationProvider(authenticationProvider)
////
////            // Authorization
////            .authorizeHttpRequests(auth -> auth
////
////                    // Public pages
////                    .requestMatchers(
////                            "/",
////                            "/register",
////                            "/login",
////                            "/posts",
////                            "/posts/{id}",
////                            "/css/**",
////                            "/js/**",
////                            "/images/**",
////                            "/error"
////                    ).permitAll()
////
////                    // Admin-only pages
////                    .requestMatchers("/admin/**")
////                    .hasRole("ADMIN")
////
////                    // Pages accessible to both logged-in roles
////                    .requestMatchers("/user/**")
////                    .hasAnyRole("USER", "ADMIN")
////
////                    // Post management: authenticated users
////                    .requestMatchers(
////                            "/posts/newpost",
////                            "/posts/edit/**",
////                            "/posts/delete/**"
////                    ).hasAnyRole("USER", "ADMIN")
////
////                    // Everything else requires authentication
////                    .anyRequest().authenticated()
////            )












package org.example.blogapplication.Security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    // Password encryption
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Authentication provider
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder());

        return provider;
    }

    // Authorization and login configuration
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .authenticationProvider(authenticationProvider())

                .authorizeHttpRequests(auth -> auth

                        // Public pages
                        .requestMatchers(
                                "/",
                                "/login",
                                "/register",
                                "/posts",
                                "/posts/*",
                                "/css/**",
                                "/js/**",
                                "/images/**"
                        ).permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")

                        // Only ADMIN can manage tags
                        .requestMatchers(
                                "/tags/new",
                                "/tags/create",
                                "/tags/delete/**"
                        ).hasRole("ADMIN")

                        // Authors and admins can create posts
                        .requestMatchers(
                                "/newpost",
                                "/create"
                        ).hasAnyRole("AUTHOR", "ADMIN")


                        // Authors and admins can edit or delete posts
                        .requestMatchers(
                                "/edit/**",
                                "/delete/**"
                        ).hasAnyRole("AUTHOR", "ADMIN")

                        // Comment operations require authentication
                        .requestMatchers("/comments/**").authenticated()

                        // All remaining requests require authentication
                        .anyRequest().authenticated()
                )

                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .defaultSuccessUrl("/posts", true)
                        .failureUrl("/login?error")
                        .permitAll()
                )

                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                );

        return http.build();
    }
}
