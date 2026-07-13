package com.maihongphuc.example_05.controller;

import java.util.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.maihongphuc.example_05.exceptions.UserNotFoundException;
import com.maihongphuc.example_05.payloads.LoginCredentials;
import com.maihongphuc.example_05.payloads.UserDTO;
import com.maihongphuc.example_05.security.JwtUtil;
import com.maihongphuc.example_05.service.UserService;
import com.maihongphuc.example_05.service.impl.UserDetailsServiceImpl;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
    
@RestController
@RequestMapping("/api/auth")
@SecurityRequirement(name = "E-Commerce Application")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserDetailsServiceImpl userDetailsServiceImpl;

    // 🟢 API: Đăng ký tài khoản
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerHandler(
            @Valid @RequestBody UserDTO user) throws UserNotFoundException {

        UserDTO savedUser = userService.registerUser(user);
        String token = jwtUtil.generateToken(savedUser.getEmail());

        Map<String, Object> response = new HashMap<>();
        response.put("jwt-token", token);
        response.put("message", "User registered successfully!");
        response.put("email", savedUser.getEmail());

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // 🟢 API: Đăng nhập
    // @PostMapping("/login")
    // public ResponseEntity<Map<String, Object>> loginHandler(
    //         @Valid @RequestBody LoginCredentials credentials) {

    //     try {
    //         // ✅ Xác thực tài khoản
    //         Authentication auth = authenticationManager.authenticate(
    //                 new UsernamePasswordAuthenticationToken(
    //                         credentials.getEmail(), credentials.getPassword()));

    //         // ✅ Lấy thông tin user
    //         UserDetails userDetails = userDetailsServiceImpl.loadUserByUsername(credentials.getEmail());

    //         // ✅ Sinh JWT token
    //         String token = jwtUtil.generateToken(credentials.getEmail());

    //         // ✅ Lấy role đầu tiên (ví dụ ROLE_ADMIN hoặc ROLE_USER)
    //         String role = userDetails.getAuthorities()
    //                 .stream()
    //                 .map(GrantedAuthority::getAuthority)
    //                 .findFirst()
    //                 .orElse("ROLE_USER");

    //         // ✅ Trả về thông tin JSON
    //         Map<String, Object> response = new HashMap<>();
    //         response.put("jwt-token", token);
    //         response.put("message", "Login successful!");
    //         response.put("email", userDetails.getUsername());
    //         response.put("role", role); // 👈 Dòng này cực quan trọng!

    //         return ResponseEntity.ok(response);

    //     } catch (BadCredentialsException e) {
    //         return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
    //                 .body(Collections.singletonMap("message", "❌ Invalid email or password!"));
    //     } catch (Exception e) {
    //         e.printStackTrace();
    //         return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
    //                 .body(Collections.singletonMap("message", "⚠️ Login failed due to server error."));
    //     }
    // }



    @PostMapping("/login")
public ResponseEntity<Map<String, Object>> loginHandler(
        @Valid @RequestBody LoginCredentials credentials) {

    try {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        credentials.getEmail(), credentials.getPassword()));

        UserDetails userDetails = userDetailsServiceImpl.loadUserByUsername(credentials.getEmail());
        String token = jwtUtil.generateToken(credentials.getEmail());

        String role = userDetails.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse("ROLE_USER");

        // 🧠 Lấy userId từ DB
        UserDTO user = userService.getUserByEmail(credentials.getEmail());

        Map<String, Object> response = new HashMap<>();
        response.put("jwt-token", token);
        response.put("message", "Login successful!");
        response.put("email", userDetails.getUsername());
        response.put("role", role);
        response.put("userId", user.getUserId()); // ✅ Thêm dòng này

        return ResponseEntity.ok(response);

    } catch (BadCredentialsException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Collections.singletonMap("message", "❌ Invalid email or password!"));
    } catch (Exception e) {
        e.printStackTrace();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Collections.singletonMap("message", "⚠️ Login failed due to server error."));
    }
}
}
