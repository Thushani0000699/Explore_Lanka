package com.explorelanka.backend.service;
import com.explorelanka.backend.dto.*;
import com.explorelanka.backend.entity.*;
import com.explorelanka.backend.repository.*;
import com.explorelanka.backend.security.JwtUtil;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service
@Transactional
public class UserService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder encoder;
    private final AuthenticationManager auth;
    private final JwtUtil jwt;
    public UserService(UserRepository users, RoleRepository roles, PasswordEncoder encoder, AuthenticationManager auth,
            JwtUtil jwt) {
        this.users = users;
        this.roles = roles;
        this.encoder = encoder;
        this.auth = auth;
        this.jwt = jwt;
    }
    public AuthResponse register(UserDTO dto) {
        String email = dto.email().trim().toLowerCase(Locale.ROOT);
        if (users.findByEmail(email).isPresent())
            throw new IllegalArgumentException("Email already in use");
        User u = new User();
        u.setName(dto.name().trim());
        u.setEmail(email);
        u.setPassword(encoder.encode(dto.password()));
        u.setRoles(new HashSet<>(Set.of(roles.findByName("TOURIST").orElseThrow())));
        users.save(u);
        return new AuthResponse(jwt.generateToken(email));
    }
    public AuthResponse authenticate(AuthRequest dto) {
        String email = dto.email().trim().toLowerCase(Locale.ROOT);
        auth.authenticate(new UsernamePasswordAuthenticationToken(email, dto.password()));
        return new AuthResponse(jwt.generateToken(email));
    }
    public User current(String email) {
        return users.findByEmail(email).orElseThrow();
    }
    public User update(String email, ProfileDTO dto) {
        User u = current(email);
        u.setName(dto.name().trim());
        return users.save(u);
    }
}
