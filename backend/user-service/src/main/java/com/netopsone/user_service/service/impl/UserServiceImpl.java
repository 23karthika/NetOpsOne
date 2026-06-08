package com.netopsone.user_service.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.netopsone.user_service.dto.request.ChangePasswordDto;
import com.netopsone.user_service.dto.request.UpdateUserDto;
import com.netopsone.user_service.dto.request.UserRequestDto;
import com.netopsone.user_service.dto.response.UserResponseDto;
import com.netopsone.user_service.exception.AccountNotActiveException;
import com.netopsone.user_service.exception.AccountSuspendedException;
import com.netopsone.user_service.exception.InvalidCredentialsException;
import com.netopsone.user_service.exception.RoleNotFoundException;
import com.netopsone.user_service.exception.UserAlreadyExistsException;
import com.netopsone.user_service.exception.UserNotFoundException;
import com.netopsone.user_service.mapper.UserMapper;
import com.netopsone.user_service.model.User;
import com.netopsone.user_service.model.User.Role;
import com.netopsone.user_service.model.User.Status;
import com.netopsone.user_service.repository.UserRepo;
import com.netopsone.user_service.service.UserService;

@Service
public class UserServiceImpl implements UserService {

    @Autowired private UserRepo userRepo;
    @Autowired private PasswordEncoder encoder;

    @Override
    public String signUp(UserRequestDto dto) {
        if (userRepo.findByEmail(dto.getEmail().trim()) != null)
            throw new UserAlreadyExistsException("Email already registered: " + dto.getEmail());
        User user = UserMapper.mapToEntity(dto);
        user.setEmail(dto.getEmail().trim());
        user.setPassword(encoder.encode(dto.getPassword()));
        user.setPhone(dto.getPhone());
        try { user.setRole(Role.valueOf(dto.getRole().toUpperCase())); }
        catch (Exception e) {
            throw new RoleNotFoundException("Invalid role: " + dto.getRole()
                + ". Valid roles: ADMIN, MANAGER, NETWORK_ENGINEER, FIELD_ENGINEER, AUDITOR");
        }
        user.setStatus(Status.INACTIVE);
        userRepo.save(user);
        return "User registered successfully. Waiting for admin approval.";
    }

    @Override
    public UserResponseDto signIn(String email, String password) {
        User user = userRepo.findByEmail(email);
        if (user == null || !encoder.matches(password, user.getPassword()))
            throw new InvalidCredentialsException("Invalid email or password");
        if (user.getStatus() == Status.INACTIVE)
            throw new AccountNotActiveException("Account pending admin approval.");
        if (user.getStatus() == Status.SUSPENDED)
            throw new AccountSuspendedException("Account has been suspended. Contact admin.");
        return UserMapper.mapToDto(user);
    }

    @Override
    public String changePassword(ChangePasswordDto dto) {
        User user = userRepo.findByEmail(dto.getEmail());
        if (user == null)
            throw new UserNotFoundException("User not found with email: " + dto.getEmail());
        // Forgot password — no old password check needed
        user.setPassword(encoder.encode(dto.getNewPassword()));
        userRepo.save(user);
        return "Password updated successfully";
    }

    @Override
    public String updateProfile(UpdateUserDto dto, String email) {
        User user = userRepo.findByEmail(email);
        if (user == null)
            throw new UserNotFoundException("User not found with email: " + email);
        user.setName(dto.getName());
        user.setPhone(dto.getPhone());
        userRepo.save(user);
        return "Profile updated successfully";
    }

    @Override
    public List<UserResponseDto> getAllUsers() {
        return userRepo.findAll().stream().map(UserMapper::mapToDto).toList();
    }

    @Override
    public String updateRole(Integer userId, String role) {
        User user = userRepo.findById(userId)
            .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        try { user.setRole(Role.valueOf(role.toUpperCase())); }
        catch (Exception e) {
            throw new RoleNotFoundException("Invalid role: " + role
                + ". Valid roles: MANAGER, NETWORK_ENGINEER, FIELD_ENGINEER, AUDITOR");
        }
        user.setStatus(Status.ACTIVE);
        userRepo.save(user);
        return "User role updated by an admin";
    }

    @Override
    public String blockUser(Integer userId) {
        User user = userRepo.findById(userId)
            .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        if (user.getStatus() == Status.SUSPENDED)
            throw new AccountSuspendedException("User is already suspended");
        user.setStatus(Status.SUSPENDED);
        userRepo.save(user);
        return "User blocked successfully";
    }

    @Override
    public String approveUser(Integer userId) {
        User user = userRepo.findById(userId)
            .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        if (user.getStatus() == Status.ACTIVE)
            throw new UserAlreadyExistsException("User is already active");
        user.setStatus(Status.ACTIVE);
        userRepo.save(user);
        return "User approved successfully";
    }

    @Override
    public List<UserResponseDto> getPendingUsers() {
        return userRepo.findByStatus(Status.INACTIVE).stream().map(UserMapper::mapToDto).toList();
    }

    @Override
    public UserResponseDto getUserByEmail(String email) {
        User user = userRepo.findByEmail(email);
        if (user == null)
            throw new UserNotFoundException("User not found with email: " + email);
        return UserMapper.mapToDto(user);
    }

    @Override
    public String deleteUser(Integer userId) {
        User user = userRepo.findById(userId)
            .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        userRepo.delete(user);
        return "User deleted successfully";
    }

    @Override
    public String unblockUser(Integer userId) {
        User user = userRepo.findById(userId)
            .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        user.setStatus(Status.ACTIVE);
        userRepo.save(user);
        return "User unblocked successfully";
    }
}