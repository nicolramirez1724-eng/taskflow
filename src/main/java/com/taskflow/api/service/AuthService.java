package com.taskflow.api.service;

import com.taskflow.api.dto.AuthResponseDTO;
import com.taskflow.api.dto.LoginRequestDTO;
import com.taskflow.api.dto.RegisterRequestDTO;
import com.taskflow.api.exception.DuplicateResourceException;
import com.taskflow.api.model.User;
import com.taskflow.api.repository.UserRepository;
import com.taskflow.api.security.JwtProvider;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final AuthenticationManager authenticationManager;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtProvider jwtProvider,
            AuthenticationManager authenticationManager
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtProvider = jwtProvider;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public AuthResponseDTO register(RegisterRequestDTO requestDTO) {
        String normalizedName = requestDTO.name().trim();
        String normalizedEmail = requestDTO.email().trim().toLowerCase(Locale.ROOT);
        String normalizedUsername = requestDTO.username().trim();
        String resolvedRole = User.normalizeRole(requestDTO.role());

        if (userRepository.existsByUsernameIgnoreCase(normalizedUsername)) {
            throw new DuplicateResourceException("Ya existe un usuario registrado con el username: " + normalizedUsername);
        }
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("Ya existe un usuario registrado con el correo: " + normalizedEmail);
        }

        User user = new User(
                normalizedName,
                normalizedEmail,
                normalizedUsername,
                passwordEncoder.encode(requestDTO.password()),
                resolvedRole
        );
        User savedUser = userRepository.save(user);

        UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
                .username(savedUser.getUsername())
                .password(savedUser.getPassword())
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + savedUser.getRole())))
                .build();

        String token = jwtProvider.generateToken(
                Map.of("role", savedUser.getRole(), "email", savedUser.getEmail()),
                userDetails
        );

        return buildAuthResponse(token, savedUser);
    }

    @Transactional(readOnly = true)
    public AuthResponseDTO login(LoginRequestDTO requestDTO) {
        String normalizedUsername = requestDTO.username().trim();

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedUsername, requestDTO.password())
        );

        User user = userRepository.findByUsernameIgnoreCase(normalizedUsername)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + normalizedUsername));

        String resolvedRole = User.normalizeRole(user.getRole());
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtProvider.generateToken(
                Map.of("role", resolvedRole, "email", user.getEmail()),
                userDetails
        );

        return buildAuthResponse(token, user);
    }

    private AuthResponseDTO buildAuthResponse(String token, User user) {
        String resolvedRole = User.normalizeRole(user.getRole());
        return new AuthResponseDTO(
                token,
                "Bearer",
                user.getUsername(),
                user.getName(),
                user.getEmail(),
                resolvedRole,
                jwtProvider.getExpirationMs()
        );
    }
}
