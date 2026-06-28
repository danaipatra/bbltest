package com.example.bbltest.services;

import com.example.bbltest.dto.CreateUserRequest;
import com.example.bbltest.entities.UserEntity;
import com.example.bbltest.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTests {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private CreateUserRequest request;

    @BeforeEach
    void setUp() {
        request = new CreateUserRequest();
        request.setName("Test User");
        request.setUsername("testuser");
        request.setEmail("test@example.com");
        request.setPhone("1234567890");
        request.setWebsite("example.com");
    }

    @Test
    void getUsersReturnsUsersFromRepository() {
        when(userRepository.getUsers()).thenReturn(List.of(createUser(1L, "Leanne Graham")));

        List<UserEntity> users = userService.getUsers();

        assertFalse(users.isEmpty());
        assertEquals("Leanne Graham", users.get(0).getName());
        verify(userRepository).getUsers();
    }

    @Test
    void createUserAddsUserToRepository() {
        UserEntity createdUser = userService.createUser(request);

        ArgumentCaptor<UserEntity> userCaptor = ArgumentCaptor.forClass(UserEntity.class);
        verify(userRepository).createUser(userCaptor.capture());

        assertNotNull(createdUser.getId());
        assertEquals("Test User", userCaptor.getValue().getName());
        assertEquals("testuser", userCaptor.getValue().getUsername());
        assertEquals("test@example.com", userCaptor.getValue().getEmail());
    }

    @Test
    void getUserByIdReturnsUserWhenFound() {
        UserEntity expectedUser = createUser(1L, "Leanne Graham");
        when(userRepository.getUserById(1L)).thenReturn(Optional.of(expectedUser));

        UserEntity user = userService.getUserById(1L);

        assertEquals(1L, user.getId());
        assertEquals("Leanne Graham", user.getName());
        verify(userRepository).getUserById(1L);
    }

    @Test
    void getUserByIdThrowsNotFoundWhenUserDoesNotExist() {
        when(userRepository.getUserById(999999L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.getUserById(999999L)
        );

        assertEquals(HttpStatus.NOT_FOUND.value(), exception.getStatusCode().value());
        assertEquals("User not found", exception.getReason());
    }

    @Test
    void updateUserReturnsUpdatedUserWhenFound() {
        UserEntity updatedUser = createUser(1L, "Test User");
        when(userRepository.updateUser(any(Long.class), any(UserEntity.class))).thenReturn(Optional.of(updatedUser));

        UserEntity user = userService.updateUser(1L, request);

        assertEquals(1L, user.getId());
        assertEquals("Test User", user.getName());
        verify(userRepository).updateUser(any(Long.class), any(UserEntity.class));
    }

    @Test
    void deleteUserThrowsNotFoundWhenUserDoesNotExist() {
        when(userRepository.deleteUser(999999L)).thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.deleteUser(999999L)
        );

        assertEquals(HttpStatus.NOT_FOUND.value(), exception.getStatusCode().value());
        assertEquals("User not found", exception.getReason());
    }

    private UserEntity createUser(Long id, String name) {
        UserEntity user = new UserEntity();
        user.setId(id);
        user.setName(name);
        user.setUsername("username");
        user.setEmail("user@example.com");
        user.setPhone("1234567890");
        user.setWebsite("example.com");
        return user;
    }
}
