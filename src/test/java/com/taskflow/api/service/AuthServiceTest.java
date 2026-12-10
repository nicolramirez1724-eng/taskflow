package com.taskflow.api.service;

import com.taskflow.api.dto.AuthResponseDTO;
import com.taskflow.api.dto.LoginRequestDTO;
import com.taskflow.api.dto.RegisterRequestDTO;
import com.taskflow.api.exception.DuplicateResourceException;
import com.taskflow.api.model.User;
import com.taskflow.api.repository.UserRepository;
import com.taskflow.api.security.JwtProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtProvider jwtProvider;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    @Test
    void registerSavesUserWithDefaultUserRoleAndReturnsJwtResponse() {
        when(userRepository.existsByUsernameIgnoreCase("juanperez")).thenReturn(false);
        when(userRepository.existsByEmailIgnoreCase("juan@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Secret123")).thenReturn("$2a$encoded");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });
        when(jwtProvider.generateToken(anyMap(), any(UserDetails.class))).thenReturn("jwt-token-123");
        when(jwtProvider.getExpirationMs()).thenReturn(28800000L);

        AuthResponseDTO response = authService.register(new RegisterRequestDTO(
                "  Juan Pérez  ",
                "  JUAN@example.com ",
                "  juanperez  ",
                "Secret123"
        ));

        assertThat(response.token()).isEqualTo("jwt-token-123");
        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(response.username()).isEqualTo("juanperez");
        assertThat(response.name()).isEqualTo("Juan Pérez");
        assertThat(response.email()).isEqualTo("juan@example.com");
        assertThat(response.role()).isEqualTo("USER");
        assertThat(response.expiresIn()).isEqualTo(28800000L);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void registerNormalizesExplicitDevRoleAndPropagatesToUserAndToken() {
        when(userRepository.existsByUsernameIgnoreCase("devuser")).thenReturn(false);
        when(userRepository.existsByEmailIgnoreCase("dev@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Secret123")).thenReturn("$2a$encoded");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(2L);
            return saved;
        });
        when(jwtProvider.generateToken(anyMap(), any(UserDetails.class))).thenReturn("jwt-dev-789");
        when(jwtProvider.getExpirationMs()).thenReturn(28800000L);

        AuthResponseDTO response = authService.register(new RegisterRequestDTO(
                "Carlos Dev",
                "dev@example.com",
                "devuser",
                "Secret123",
                " dev "
        ));

        ArgumentCaptor<UserDetails> userDetailsCaptor = ArgumentCaptor.forClass(UserDetails.class);
        verify(jwtProvider).generateToken(argThat(map -> "DEV".equals(map.get("role"))), userDetailsCaptor.capture());

        assertThat(userDetailsCaptor.getValue().getAuthorities())
                .extracting("authority")
                .containsExactly("ROLE_DEV");
        assertThat(response.role()).isEqualTo("DEV");
        assertThat(response.token()).isEqualTo("jwt-dev-789");
    }

    @Test
    void registerRejectsDuplicateUsername() {
        when(userRepository.existsByUsernameIgnoreCase("juanperez")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(new RegisterRequestDTO(
                "Juan Pérez",
                "juan@example.com",
                "juanperez",
                "Secret123"
        ))).isInstanceOf(DuplicateResourceException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void loginAuthenticatesAndReturnsJwtResponseWithRole() {
        User existing = new User("Juan Pérez", "juan@example.com", "juanperez", "$2a$encoded", "ADMIN");
        existing.setId(1L);
        UserDetails principal = new org.springframework.security.core.userdetails.User(
                "juanperez",
                "$2a$encoded",
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );
        Authentication auth = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(auth);
        when(userRepository.findByUsernameIgnoreCase("juanperez")).thenReturn(Optional.of(existing));
        when(jwtProvider.generateToken(anyMap(), eq(principal))).thenReturn("jwt-login-456");
        when(jwtProvider.getExpirationMs()).thenReturn(28800000L);

        AuthResponseDTO response = authService.login(new LoginRequestDTO("  juanperez ", "Secret123"));

        assertThat(response.token()).isEqualTo("jwt-login-456");
        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(response.username()).isEqualTo("juanperez");
        assertThat(response.role()).isEqualTo("ADMIN");
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }
}
