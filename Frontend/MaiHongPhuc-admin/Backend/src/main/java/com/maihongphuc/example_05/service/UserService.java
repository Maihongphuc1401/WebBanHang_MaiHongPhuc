package com.maihongphuc.example_05.service;

import com.maihongphuc.example_05.payloads.UserDTO;
import com.maihongphuc.example_05.payloads.UserResponse;

public interface UserService {

    UserDTO registerUser(UserDTO userDTO);

    UserResponse getAllUsers(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);

    UserDTO getUserById(long userId);

    UserDTO updateUser(long userId, UserDTO userDTO);

    String deleteUser(long userId);
    UserDTO getUserByEmail(String email);

}
