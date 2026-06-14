package com.primitive.configurator.web;

import com.primitive.configurator.domain.Role;
import com.primitive.configurator.domain.User;
import com.primitive.configurator.repository.RoleRepository;
import com.primitive.configurator.repository.UserRepository;
import com.primitive.configurator.security.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public AuthController(UserRepository ur, RoleRepository rr, PasswordEncoder pe, AuthenticationManager am, JwtUtil ju) {
        this.userRepository = ur;
        this.roleRepository = rr;
        this.passwordEncoder = pe;
        this.authenticationManager = am;
        this.jwtUtil = ju;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String password = body.get("password");
        if (userRepository.findByEmail(email).isPresent()) return ResponseEntity.badRequest().body("Email exists");
        User u = new User();
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(password));
        Role r = roleRepository.findByName("USER").orElseGet(() -> roleRepository.save(new Role("USER")));
        u.getRoles().add(r);
        userRepository.save(u);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String password = body.get("password");
        Authentication auth = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));
        UserDetails ud = (UserDetails) auth.getPrincipal();
        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", ud.getAuthorities());
        String token = jwtUtil.generateToken(ud.getUsername(), claims);
        return ResponseEntity.ok(Collections.singletonMap("accessToken", token));
    }
}
