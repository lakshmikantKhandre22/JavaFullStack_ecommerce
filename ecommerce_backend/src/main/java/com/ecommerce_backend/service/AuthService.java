package com.ecommerce_backend.service;

import com.ecommerce_backend.dto.LoginRequest;
import com.ecommerce_backend.dto.LoginResponse;
import com.ecommerce_backend.dto.RegisterRequest;
import com.ecommerce_backend.dto.UserResponse;
import com.ecommerce_backend.entity.Role;
import com.ecommerce_backend.entity.User;
import com.ecommerce_backend.enums.RoleName;
import com.ecommerce_backend.exception.DuplicateResourceException;
import com.ecommerce_backend.exception.InvalidCredentialsException;
import com.ecommerce_backend.exception.ResourceNotFoundException;
import com.ecommerce_backend.repository.RoleRepository;
import com.ecommerce_backend.repository.UserRepository;
import com.ecommerce_backend.security.CustomUserDetailsService;
import com.ecommerce_backend.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class AuthService {

//    All the Required dependencies are injected into the AuthService class through its constructor.
//    These dependencies include UserRepository, RoleRepository, PasswordEncoder, AuthenticationManager, CustomUserDetailsService, and JwtService. The AuthService class is responsible for handling user registration and login functionality.


    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager,
                       CustomUserDetailsService userDetailsService, JwtService jwtService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("An account already exists with this email.");
        }

        Role customerRole = roleRepository.findByName(RoleName.ROLE_CUSTOMER)
                .orElseThrow(() -> new ResourceNotFoundException("ROLE_CUSTOMER is not configured."));

        User user = new User(
                request.firstName().trim(),
                request.lastName().trim(),
                email,
                passwordEncoder.encode(request.password()),
                customerRole
        );

        return toResponse(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, request.password())
            );
        } catch (org.springframework.security.core.AuthenticationException exception) {
            throw new InvalidCredentialsException("Invalid email or password.");
        }

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password."));

        UserDetails userDetails = userDetailsService.loadUserByUsername(email);
        String accessToken = jwtService.generateToken(userDetails);

        return new LoginResponse(accessToken, "Bearer", toResponse(user));
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getRole().getName().name()
        );
    }
}



