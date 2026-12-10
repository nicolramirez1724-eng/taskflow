package com.taskflow.api.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class JwtProviderTest {

    private static final String TEST_SECRET = "ClaveSecretaSuperSeguraParaTaskFlowApi2026!";

    @Test
    void generatesAndValidatesJwtTokenWithRoleInSubjectForAdminUserAndDev() {
        JwtProvider jwtProvider = new JwtProvider(TEST_SECRET, 28800000L);

        UserDetails regularUser = new User("juanperez", "encoded", List.of(new SimpleGrantedAuthority("ROLE_USER")));
        UserDetails adminUser = new User("admin", "encoded", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        UserDetails devUser = new User("carlosdev", "encoded", List.of(new SimpleGrantedAuthority("ROLE_DEV")));

        String userToken = jwtProvider.generateToken(Map.of("role", "USER"), regularUser);
        String adminToken = jwtProvider.generateToken(Map.of("role", "ADMIN"), adminUser);
        String devToken = jwtProvider.generateToken(Map.of("role", "DEV"), devUser);

        assertThat(jwtProvider.validateToken(userToken)).isTrue();
        assertThat(jwtProvider.getSubjectFromToken(userToken)).isEqualTo("juanperez:USER");
        assertThat(jwtProvider.getUsernameFromToken(userToken)).isEqualTo("juanperez");
        assertThat(jwtProvider.getRoleFromToken(userToken)).isEqualTo("USER");
        assertThat(jwtProvider.isTokenValid(userToken, regularUser)).isTrue();

        assertThat(jwtProvider.validateToken(adminToken)).isTrue();
        assertThat(jwtProvider.getSubjectFromToken(adminToken)).isEqualTo("admin:ADMIN");
        assertThat(jwtProvider.getUsernameFromToken(adminToken)).isEqualTo("admin");
        assertThat(jwtProvider.getRoleFromToken(adminToken)).isEqualTo("ADMIN");
        assertThat(jwtProvider.isTokenValid(adminToken, adminUser)).isTrue();

        assertThat(jwtProvider.validateToken(devToken)).isTrue();
        assertThat(jwtProvider.getSubjectFromToken(devToken)).isEqualTo("carlosdev:DEV");
        assertThat(jwtProvider.getUsernameFromToken(devToken)).isEqualTo("carlosdev");
        assertThat(jwtProvider.getRoleFromToken(devToken)).isEqualTo("DEV");
        assertThat(jwtProvider.isTokenValid(devToken, devUser)).isTrue();
    }

    @Test
    void rejectsInvalidOrDifferentUserTokens() {
        JwtProvider jwtProvider = new JwtProvider(TEST_SECRET, 28800000L);
        UserDetails owner = new User("juanperez", "encoded", List.of(new SimpleGrantedAuthority("ROLE_USER")));
        UserDetails other = new User("otropedro", "encoded", List.of(new SimpleGrantedAuthority("ROLE_USER")));

        String token = jwtProvider.generateToken(owner.getUsername());

        assertThat(jwtProvider.isTokenValid(token, other)).isFalse();
        assertThat(jwtProvider.validateToken("token.invalido.firmado")).isFalse();
    }
}
