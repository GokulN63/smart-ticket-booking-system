package com.smartticket.auth_service.security;

import com.smartticket.auth_service.entity.User;
import com.smartticket.auth_service.enums.Role;
import com.smartticket.auth_service.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService userDetailsService;

    @Test
    void loadsExistingUserWithAdminRole() {

        User user = new User();
        user.setEmail("admin@example.com");
        user.setPassword("encoded-password");
        user.setRole(Role.ADMIN);
        when(userRepository.findByEmail("admin@example.com"))
                .thenReturn(Optional.of(user));

        UserDetails details =
                userDetailsService.loadUserByUsername("admin@example.com");

        assertEquals("admin@example.com", details.getUsername());
        assertEquals("encoded-password", details.getPassword());
        assertEquals(
                new SimpleGrantedAuthority("ROLE_ADMIN"),
                details.getAuthorities().iterator().next()
        );
    }

    @Test
    void mapsCustomerRoleToSpringSecurityAuthority() {

        User user = new User();
        user.setEmail("customer@example.com");
        user.setPassword("encoded-password");
        user.setRole(Role.CUSTOMER);
        when(userRepository.findByEmail("customer@example.com"))
                .thenReturn(Optional.of(user));

        UserDetails details =
                userDetailsService.loadUserByUsername(
                        "customer@example.com"
                );

        assertEquals(
                new SimpleGrantedAuthority("ROLE_CUSTOMER"),
                details.getAuthorities().iterator().next()
        );
    }

    @Test
    void throwsWhenUserDoesNotExist() {

        when(userRepository.findByEmail("missing@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername(
                        "missing@example.com"
                )
        );
        verify(userRepository).findByEmail("missing@example.com");
    }
}
