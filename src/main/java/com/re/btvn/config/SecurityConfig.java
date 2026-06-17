package com.re.btvn.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Vô hiệu hóa CSRF cho REST API không trạng thái (stateless)
                .csrf(csrf -> csrf.disable())
                
                .authorizeHttpRequests(authorize -> authorize
                        // Cho phép truy cập công khai tới /api/auth/register và /api/auth/login
                        .requestMatchers("/api/auth/register", "/api/auth/login").permitAll()
                        
                        // Yêu cầu xác thực đối với tất cả các đường dẫn API khác bắt đầu bằng /api/**
                        .requestMatchers("/api/**").authenticated()
                        
                        // Các cấu hình bổ sung khác cho ứng dụng (từ bài 1)
                        .requestMatchers("/", "/public/**").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        
                        // Yêu cầu xác thực đối với tất cả các request khác
                        .anyRequest().authenticated()
                )
                
                // Vô hiệu hóa form login mặc định
                .formLogin(form -> form.disable())
                
                // Sử dụng HTTP Basic authentication để phục vụ kiểm thử API không trạng thái
                .httpBasic(httpBasic -> {});

        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        UserDetails user = User.withUsername("user")
                .password(passwordEncoder.encode("password"))
                .roles("USER")
                .build();

        UserDetails admin = User.withUsername("admin")
                .password(passwordEncoder.encode("password"))
                .roles("ADMIN")
                .build();

        return new InMemoryUserDetailsManager(user, admin);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

