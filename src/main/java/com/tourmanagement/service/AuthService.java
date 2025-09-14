package com.tourmanagement.service;

import com.tourmanagement.dto.LoginRequest;
import com.tourmanagement.dto.LoginResponse;
import com.tourmanagement.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class AuthService implements UserDetailsService {

    private final JdbcTemplate jdbcTemplate;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(JdbcTemplate jdbcTemplate, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.jdbcTemplate = jdbcTemplate;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        String sql = "SELECT Username, PasswordHash, Role FROM Users WHERE Username = ?";
        User user = jdbcTemplate.queryForObject(sql, new Object[]{username}, (rs, rowNum) -> {
            User u = new User();
            u.setUsername(rs.getString("Username"));
            u.setPasswordHash(rs.getString("PasswordHash"));
            u.setRole(rs.getString("Role"));
            return u;
        });
        if (user == null) throw new UsernameNotFoundException("User not found: " + username);
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(), user.getPasswordHash(), Collections.singletonList(() -> "ROLE_" + user.getRole()));
    }

    public LoginResponse login(LoginRequest request) {
        UserDetails userDetails = loadUserByUsername(request.getUsername());
        if (passwordEncoder.matches(request.getPassword(), userDetails.getPassword())) {
            String token = jwtService.generateToken(userDetails);
            LoginResponse response = new LoginResponse();
            response.setToken(token);
            response.setRole(userDetails.getAuthorities().iterator().next().getAuthority().replace("ROLE_", ""));
            return response;
        }
        throw new RuntimeException("Invalid credentials");
    }

    public void register(User user) {
        String sql = "INSERT INTO Users (Username, PasswordHash, Role, Email) VALUES (?, ?, ?, ?)";
        jdbcTemplate.update(sql, user.getUsername(), passwordEncoder.encode(user.getPasswordHash()), user.getRole(), user.getEmail());
    }
}