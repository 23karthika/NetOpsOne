package com.netopsone.user_service.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.netopsone.user_service.dto.request.ChangePasswordDto;
import com.netopsone.user_service.dto.request.LoginRequestDto;
import com.netopsone.user_service.dto.request.UpdateUserDto;
import com.netopsone.user_service.dto.request.UserRequestDto;
import com.netopsone.user_service.dto.response.UserResponseDto;
import com.netopsone.user_service.security.JwtUtil;
import com.netopsone.user_service.service.UserService;

import jakarta.validation.Valid;

@RestController
public class UserController {

    @Autowired private UserService userService;
    @Autowired private AuthenticationManager authenticationManager;
    @Autowired private JwtUtil jwtUtil;

    @PostMapping("/signup")
    public ResponseEntity<String> register(@Valid @RequestBody UserRequestDto userRequestDto) {
        return new ResponseEntity<>(userService.signUp(userRequestDto), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@Valid @RequestBody LoginRequestDto loginRequest) {
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
        );
        UserResponseDto user = userService.signIn(loginRequest.getEmail(), loginRequest.getPassword());
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole());
        return new ResponseEntity<>(token, HttpStatus.OK);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(@RequestBody ChangePasswordDto dto) {
        return new ResponseEntity<>(userService.changePassword(dto), HttpStatus.OK);
    }

    @PutMapping("/update-profile")
    public ResponseEntity<String> updateProfile(@RequestParam String email,
                                                @RequestBody UpdateUserDto dto) {
        return new ResponseEntity<>(userService.updateProfile(dto, email), HttpStatus.OK);
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserResponseDto>> getAllUsers() {
        return new ResponseEntity<>(userService.getAllUsers(), HttpStatus.OK);
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponseDto> getCurrentUser(
            @RequestHeader("X-User-Email") String email) {
        return new ResponseEntity<>(userService.getUserByEmail(email), HttpStatus.OK);
    }

    @PutMapping("/update-role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> updateRole(@RequestParam Integer userId,
                                             @RequestParam String role) {
        return new ResponseEntity<>(userService.updateRole(userId, role), HttpStatus.OK);
    }

    @PutMapping("/block-user")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> blockUser(@RequestParam Integer userId) {
        return new ResponseEntity<>(userService.blockUser(userId), HttpStatus.OK);
    }

    @PutMapping("/unblock-user")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> unblockUser(@RequestParam Integer userId) {
        return new ResponseEntity<>(userService.unblockUser(userId), HttpStatus.OK);
    }

    @GetMapping("/pending-users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponseDto>> getPendingUsers() {
        return new ResponseEntity<>(userService.getPendingUsers(), HttpStatus.OK);
    }

    @PutMapping("/approve-user")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> approveUser(@RequestParam Integer userId) {
        return new ResponseEntity<>(userService.approveUser(userId), HttpStatus.OK);
    }

    @DeleteMapping("/users/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteUser(@PathVariable Integer userId) {
        return new ResponseEntity<>(userService.deleteUser(userId), HttpStatus.OK);
    }
}