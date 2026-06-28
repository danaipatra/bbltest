package com.example.bbltest.repositories;

import com.example.bbltest.entities.UserEntity;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class UserRepository {
    private final List<UserEntity> users = new ArrayList<UserEntity>();

    public UserRepository() {}

    public List<UserEntity> getUsers() {
        return users;
    }

    public void createUser(UserEntity user) {
        users.add(user);
    }

    public Optional<UserEntity> getUserById(Long id) {
        return users.stream()
                .filter(user -> id.equals(user.getId()))
                .findFirst();
    }

    public Optional<UserEntity> updateUser(Long id, UserEntity updatedUser) {
        return getUserById(id)
                .map(user -> {
                    user.setName(updatedUser.getName());
                    user.setUsername(updatedUser.getUsername());
                    user.setEmail(updatedUser.getEmail());
                    user.setPhone(updatedUser.getPhone());
                    user.setWebsite(updatedUser.getWebsite());
                    return user;
                });
    }

    public boolean deleteUser(Long id) {
        return users.removeIf(user -> id.equals(user.getId()));
    }
}
