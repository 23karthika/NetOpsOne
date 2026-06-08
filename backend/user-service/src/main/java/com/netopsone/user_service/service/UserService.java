package com.netopsone.user_service.service;

import java.util.List;

import com.netopsone.user_service.dto.request.ChangePasswordDto;
import com.netopsone.user_service.dto.request.UpdateUserDto;
import com.netopsone.user_service.dto.request.UserRequestDto;
import com.netopsone.user_service.dto.response.UserResponseDto;

public interface UserService {
    
    String signUp(UserRequestDto userRequestDto);

    UserResponseDto signIn(String email, String password);

    String changePassword(ChangePasswordDto changePasswordDto);

    String updateProfile(UpdateUserDto updateUserDto, String email);

    List<UserResponseDto> getAllUsers();

    String updateRole(Integer userId, String role);

    String blockUser(Integer userId);

    String approveUser(Integer userId);

    List<UserResponseDto> getPendingUsers();

    UserResponseDto getUserByEmail(String email);

    String deleteUser(Integer userId);

    String unblockUser(Integer userId);

}