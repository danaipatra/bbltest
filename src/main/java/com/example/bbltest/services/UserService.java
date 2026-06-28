package com.example.bbltest.services;

import com.example.bbltest.dto.CreateUserRequest;
import com.example.bbltest.entities.UserEntity;
import com.example.bbltest.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    public List<UserEntity> getUsers() {
        return userRepository.getUsers();
    }

    public UserEntity createUser(CreateUserRequest user) {
        UserEntity userEntity = buildUserEntity(System.currentTimeMillis(), user);
        userRepository.createUser(userEntity);
        return userEntity;
    }

    public UserEntity getUserById(Long id) {
        return userRepository.getUserById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    public UserEntity updateUser(Long id, CreateUserRequest user) {
        UserEntity updatedUser = buildUserEntity(id, user);

        return userRepository.updateUser(id, updatedUser)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    public void deleteUser(Long id) {
        boolean deleted = userRepository.deleteUser(id);

        if (!deleted) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
    }

    private UserEntity buildUserEntity(Long id, CreateUserRequest user) {
        UserEntity userEntity = new UserEntity();
        userEntity.setId(id);
        userEntity.setName(user.getName());
        userEntity.setUsername(user.getUsername());
        userEntity.setEmail(user.getEmail());
        userEntity.setPhone(user.getPhone());
        userEntity.setWebsite(user.getWebsite());
        return userEntity;
    }
}
