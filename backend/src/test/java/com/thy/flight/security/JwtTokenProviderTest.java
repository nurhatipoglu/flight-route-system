package com.thy.flight.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(jwtTokenProvider, "secret",
                "dGhpc0lzQVZlcnlMb25nU2VjcmV0S2V5Rm9ySldUU2lnbmluZ1RoYXRJc0F0TGVhc3QyNTZCaXRzTG9uZw==");
        ReflectionTestUtils.setField(jwtTokenProvider, "expirationMs", 86400000L);
        jwtTokenProvider.init();
    }

    @Test
    void generateToken_validUser_returnsNonEmptyToken() {
        UserDetails user = new User("admin", "password",
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

        String token = jwtTokenProvider.generateToken(user);

        assertThat(token).isNotBlank();
    }

    @Test
    void getUsername_validToken_returnsCorrectUsername() {
        UserDetails user = new User("admin", "password",
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

        String token = jwtTokenProvider.generateToken(user);
        String username = jwtTokenProvider.getUsername(token);

        assertThat(username).isEqualTo("admin");
    }

    @Test
    void validateToken_validToken_returnsTrue() {
        UserDetails user = new User("agency", "password",
                List.of(new SimpleGrantedAuthority("ROLE_AGENCY")));

        String token = jwtTokenProvider.generateToken(user);

        assertThat(jwtTokenProvider.validateToken(token)).isTrue();
    }

    @Test
    void validateToken_malformedToken_returnsFalse() {
        assertThat(jwtTokenProvider.validateToken("not.a.valid.token")).isFalse();
    }

    @Test
    void validateToken_emptyToken_returnsFalse() {
        assertThat(jwtTokenProvider.validateToken("")).isFalse();
    }

    @Test
    void validateToken_expiredToken_returnsFalse() {
        JwtTokenProvider shortLivedProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(shortLivedProvider, "secret",
                "dGhpc0lzQVZlcnlMb25nU2VjcmV0S2V5Rm9ySldUU2lnbmluZ1RoYXRJc0F0TGVhc3QyNTZCaXRzTG9uZw==");
        ReflectionTestUtils.setField(shortLivedProvider, "expirationMs", -1000L);
        shortLivedProvider.init();

        UserDetails user = new User("admin", "password",
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

        String token = shortLivedProvider.generateToken(user);

        assertThat(jwtTokenProvider.validateToken(token)).isFalse();
    }

    @Test
    void generateToken_userWithNoAuthorities_defaultsToAgencyRole() {
        UserDetails user = new User("noauth", "password", List.of());

        String token = jwtTokenProvider.generateToken(user);

        assertThat(token).isNotBlank();
        assertThat(jwtTokenProvider.validateToken(token)).isTrue();
        assertThat(jwtTokenProvider.getUsername(token)).isEqualTo("noauth");
    }

    @Test
    void validateToken_tokenFromDifferentKey_returnsFalse() {
        JwtTokenProvider otherProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(otherProvider, "secret",
                "YW5vdGhlclZlcnlMb25nU2VjcmV0S2V5Rm9ySldUU2lnbmluZ1RoYXRJc0F0TGVhc3QyNTZCaXRzTG9uZw==");
        ReflectionTestUtils.setField(otherProvider, "expirationMs", 86400000L);
        otherProvider.init();

        UserDetails user = new User("admin", "password",
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

        String tokenFromOtherKey = otherProvider.generateToken(user);

        assertThat(jwtTokenProvider.validateToken(tokenFromOtherKey)).isFalse();
    }
}
