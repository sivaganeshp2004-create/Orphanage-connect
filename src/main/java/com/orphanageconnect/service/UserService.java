package com.orphanageconnect.service;

import com.orphanageconnect.dto.UserRegistrationDto;
import com.orphanageconnect.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserService {

    User registerUser(UserRegistrationDto registrationDto);

    Optional<User> findByEmail(String email);

    List<User> getAllUsers();

    long countTotalUsers();
}
