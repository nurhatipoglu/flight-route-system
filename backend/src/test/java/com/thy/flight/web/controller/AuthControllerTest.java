package com.thy.flight.web.controller;

import com.thy.flight.security.JwtTokenProvider;
import com.thy.flight.web.dto.AuthResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private UserDetailsService userDetailsService;

    @InjectMocks
    private AuthController authController;

    @Test
    void login_validAdmin_returnsTokenWithAdminRole() {
        UserDetails userDetails = new User("admin", "password",
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities()));
        when(userDetailsService.loadUserByUsername("admin")).thenReturn(userDetails);
        when(jwtTokenProvider.generateToken(userDetails)).thenReturn("mock-jwt-token");

        ResponseEntity<AuthResponse> response = authController.login(
                new com.thy.flight.web.dto.AuthRequest("admin", "password"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().token()).isEqualTo("mock-jwt-token");
        assertThat(response.getBody().username()).isEqualTo("admin");
        assertThat(response.getBody().role()).isEqualTo("ROLE_ADMIN");
    }

    @Test
    void login_validAgency_returnsTokenWithAgencyRole() {
        UserDetails userDetails = new User("agency", "password",
                List.of(new SimpleGrantedAuthority("ROLE_AGENCY")));

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities()));
        when(userDetailsService.loadUserByUsername("agency")).thenReturn(userDetails);
        when(jwtTokenProvider.generateToken(userDetails)).thenReturn("agency-jwt-token");

        ResponseEntity<AuthResponse> response = authController.login(
                new com.thy.flight.web.dto.AuthRequest("agency", "password"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().token()).isEqualTo("agency-jwt-token");
        assertThat(response.getBody().username()).isEqualTo("agency");
        assertThat(response.getBody().role()).isEqualTo("ROLE_AGENCY");
    }

    @Test
    void login_invalidCredentials_throwsBadCredentials() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThatThrownBy(() -> authController.login(
                new com.thy.flight.web.dto.AuthRequest("admin", "wrongpassword")))
                .isInstanceOf(BadCredentialsException.class);
    }
}
