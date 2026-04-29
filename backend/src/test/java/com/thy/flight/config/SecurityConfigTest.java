package com.thy.flight.config;

import com.thy.flight.security.JwtTokenProvider;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class SecurityConfigTest {

    private final SecurityConfig securityConfig;

    SecurityConfigTest() {
        JwtTokenProvider mockProvider = mock(JwtTokenProvider.class);
        securityConfig = new SecurityConfig(mockProvider);
        ReflectionTestUtils.setField(securityConfig, "adminUsername", "admin");
        ReflectionTestUtils.setField(securityConfig, "adminPassword", "admin-pass");
        ReflectionTestUtils.setField(securityConfig, "agencyUsername", "agency");
        ReflectionTestUtils.setField(securityConfig, "agencyPassword", "agency-pass");
    }

    @Test
    void passwordEncoder_returnsBCrypt() {
        PasswordEncoder encoder = securityConfig.passwordEncoder();

        assertThat(encoder).isInstanceOf(BCryptPasswordEncoder.class);
    }

    @Test
    void passwordEncoder_encodesAndMatches() {
        PasswordEncoder encoder = securityConfig.passwordEncoder();
        String encoded = encoder.encode("test-password");

        assertThat(encoder.matches("test-password", encoded)).isTrue();
        assertThat(encoder.matches("wrong-password", encoded)).isFalse();
    }

    @Test
    void userDetailsService_containsAdminUser() {
        PasswordEncoder encoder = securityConfig.passwordEncoder();
        InMemoryUserDetailsManager manager = securityConfig.userDetailsService(encoder);

        UserDetails admin = manager.loadUserByUsername("admin");

        assertThat(admin).isNotNull();
        assertThat(admin.getUsername()).isEqualTo("admin");
        assertThat(admin.getAuthorities()).extracting("authority")
                .containsExactly("ROLE_ADMIN");
        assertThat(encoder.matches("admin-pass", admin.getPassword())).isTrue();
    }

    @Test
    void userDetailsService_containsAgencyUser() {
        PasswordEncoder encoder = securityConfig.passwordEncoder();
        InMemoryUserDetailsManager manager = securityConfig.userDetailsService(encoder);

        UserDetails agency = manager.loadUserByUsername("agency");

        assertThat(agency).isNotNull();
        assertThat(agency.getUsername()).isEqualTo("agency");
        assertThat(agency.getAuthorities()).extracting("authority")
                .containsExactly("ROLE_AGENCY");
        assertThat(encoder.matches("agency-pass", agency.getPassword())).isTrue();
    }

    @Test
    void userDetailsService_adminAndAgencyHaveDifferentRoles() {
        PasswordEncoder encoder = securityConfig.passwordEncoder();
        InMemoryUserDetailsManager manager = securityConfig.userDetailsService(encoder);

        UserDetails admin = manager.loadUserByUsername("admin");
        UserDetails agency = manager.loadUserByUsername("agency");

        assertThat(admin.getAuthorities()).isNotEqualTo(agency.getAuthorities());
    }

    @Test
    void corsConfigurationSource_isNotNull() {
        assertThat(securityConfig.corsConfigurationSource()).isNotNull();
    }
}
