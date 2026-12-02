package com.agilesh.jobapp.service.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootTest
class CustomUserDetailsServiceTest {

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void loadUserByUsername_shouldReturnSeededAdmin() {
        UserDetails user = userDetailsService.loadUserByUsername("admin");

        assertEquals("admin", user.getUsername());
        assertTrue(user.isEnabled());
        assertTrue(user.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN")));
        assertTrue(passwordEncoder.matches("admin123", user.getPassword()));
    }

    @Test
    void loadUserByUsername_withUnknownUser_shouldThrow() {
        assertThrows(UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername("missing-user"));
    }
}
