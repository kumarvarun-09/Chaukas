package com.chaukas.auth;

import com.chaukas.auth.dto.LoginRequest;
import com.chaukas.auth.dto.LoginResponse;
import com.chaukas.auth.dto.RegisterRequest;
import com.chaukas.auth.dto.RegisterResponse;
import com.chaukas.auth.jwt.JwtService;
import com.chaukas.auth.model.ChaukasUserDetails;
import com.chaukas.exception.UserAlreadyExistsException;
import com.chaukas.user.UserCredentialsRepository;
import com.chaukas.user.UserRepository;
import com.chaukas.user.model.User;
import com.chaukas.user.model.UserCredentials;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthenticationService {
    private final UserRepository userRepository;
    private final UserCredentialsRepository userCredentialsRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public RegisterResponse registerUser(RegisterRequest registerRequest) {
        final String email = registerRequest.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.findByEmail(email).isPresent()) { // We have a race condition here
            log.error("User with email: {} already exists", email);

            throw new UserAlreadyExistsException(email);
        }
        final String hashedPassword = passwordEncoder.encode(registerRequest.password());
        User createdUser = userRepository.save(
                new User(registerRequest.name(),
                        email,
                        registerRequest.phone())
        );
        userCredentialsRepository.save(
                new UserCredentials(createdUser,
                        hashedPassword)
        );
        RegisterResponse response = new RegisterResponse(createdUser.getId(),
                createdUser.getName(),
                createdUser.getEmail(),
                createdUser.getPhone());
        log.info("User created: {}", registerRequest);
        return response;
    }

    public LoginResponse loginUser(LoginRequest loginRequest) {
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                loginRequest.email(),
                loginRequest.password());
        authentication = authenticationManager.authenticate(authentication);

        if (authentication.isAuthenticated()) {
            log.trace("User with email {} authenticated successfully", loginRequest.email());
            String jwt = jwtService.generateToken(
                    (ChaukasUserDetails) authentication.getPrincipal()
            );
            log.trace("Returning JWT for {}", loginRequest.email());
            return new LoginResponse(jwt);
        }
        LoginResponse response = new LoginResponse("Authentication Error");
        log.error("Error authenticating user: {}", loginRequest.email());
        return response;
    }
//    Important boundary
//    JwtService should not:
//    query the database
//    authenticate passwords
//    know about AuthenticationManager
//    know about UserRepository
//    Its job is token operations.
}
