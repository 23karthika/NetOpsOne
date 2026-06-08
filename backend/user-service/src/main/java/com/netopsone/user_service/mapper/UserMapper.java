package com.netopsone.user_service.mapper;

import com.netopsone.user_service.dto.request.UserRequestDto;
import com.netopsone.user_service.dto.response.UserResponseDto;
import com.netopsone.user_service.model.User;

public class UserMapper {

    public static UserResponseDto mapToDto(User user) {
        UserResponseDto dto = new UserResponseDto();
        dto.setUserId(user.getUserId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setRole(user.getRole().name());
        dto.setStatus(user.getStatus().name());
        return dto;
    }

    public static User mapToEntity(UserRequestDto dto) {
        User user = new User();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        return user;
    }
}