package com.discover.authorization.security.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.discover.authorization.security.dto.AdminCreateUserRequest;
import com.discover.authorization.security.dto.LoginRequest;
import com.discover.authorization.security.dto.LoginResponse;
import com.discover.authorization.security.dto.RegisterRequest;
import com.discover.authorization.security.dto.UserProfileResponse;
import com.discover.authorization.security.entity.AppUser;
import com.discover.authorization.security.entity.UserRole;
import com.discover.authorization.security.jwt.JwtService;
import com.discover.authorization.security.repository.AppUserRepository;

@Service
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final AppUserDetailsService userDetailsService;
    private final JwtService jwtService;

    public AuthService(AppUserRepository appUserRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       AppUserDetailsService userDetailsService,
                       JwtService jwtService) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
    }

    @Transactional
    public UserProfileResponse registerCustomer(RegisterRequest request) {
        ensureUsernameAndEmailAreAvailable(request.getUsername(), request.getEmail());

        AppUser user = new AppUser();
        user.setUsername(request.getUsername().trim());
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        // Public registration can ONLY create CUSTOMER accounts.
        user.setRole(UserRole.CUSTOMER);
        user.setEnabled(true);

        return new UserProfileResponse(appUserRepository.save(user));
    }

    public LoginResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(), request.getPassword()));
        } catch (AuthenticationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Invalid username or password");
        }

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());
        String token = jwtService.generateToken(userDetails);
        AppUser user = appUserRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        return new LoginResponse("Bearer", token, jwtService.getExpirationSeconds(),
                user.getUserId(), user.getUsername(), user.getEmail(), user.getRole().name());
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(String username) {
        AppUser user = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        return new UserProfileResponse(user);
    }

    @Transactional(readOnly = true)
    public List<UserProfileResponse> getAllUsers() {
        return appUserRepository.findAll().stream()
                .map(UserProfileResponse::new)
                .toList();
    }

    @Transactional
    public UserProfileResponse createUserByAdmin(AdminCreateUserRequest request) {
        ensureUsernameAndEmailAreAvailable(request.getUsername(), request.getEmail());

        AppUser user = new AppUser();
        user.setUsername(request.getUsername().trim());
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        user.setEnabled(true);

        return new UserProfileResponse(appUserRepository.save(user));
    }

    private void ensureUsernameAndEmailAreAvailable(String username, String email) {
        if (appUserRepository.existsByUsername(username.trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username is already registered");
        }
        if (appUserRepository.existsByEmail(email.trim().toLowerCase())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
        }
    }
}
