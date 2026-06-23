package com.pharmacy.user.service;

import com.pharmacy.user.dto.UserDto;
import com.pharmacy.user.dto.UserResponseDto;

import java.util.List;

public interface UserService {
    UserResponseDto createUser(UserDto userDto);
    List<UserResponseDto> getAllUsers();
    UserResponseDto getUserById(Long id);
    void deleteUser(Long id);
}
