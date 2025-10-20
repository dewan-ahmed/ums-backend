package com.example.ums.service;

import com.example.ums.dto.UserDto;
import com.example.ums.entity.UserEntity;
import com.example.ums.exception.DuplicateUserException;
import com.example.ums.exception.UserNotFoundException;
import com.example.ums.mapper.UserMapper;
import com.example.ums.repository.IUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@Tag("smoke")
class UserServiceImplTest {

    @Mock
    private IUserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createUser_success() {
        UserDto dto = new UserDto();
        dto.setEmail("john@example.com");
        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.empty());
        when(userRepository.save(any(UserEntity.class))).thenAnswer(inv -> inv.getArgument(0));
        assertDoesNotThrow(() -> userService.createUser(dto));
    }

    @Test
    void createUser_duplicate_throws() {
        UserDto dto = new UserDto();
        dto.setEmail("john@example.com");
        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(new UserEntity()));
        assertThrows(DuplicateUserException.class, () -> userService.createUser(dto));
    }

    @Test
    void fetchUser_success() {
        UserEntity e = new UserEntity();
        e.setEmail("a@b.com");
        when(userRepository.findByEmail("a@b.com")).thenReturn(Optional.of(e));
        assertEquals("a@b.com", userService.fetchUser("a@b.com").getEmail());
    }

    @Test
    void fetchUser_notFound_throws() {
        when(userRepository.findByEmail("x@y.com")).thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class, () -> userService.fetchUser("x@y.com"));
    }

    @Test
    void updateUser_success() {
        UserDto dto = new UserDto();
        dto.setEmail("u@v.com");
        when(userRepository.findByEmail("u@v.com")).thenReturn(Optional.of(new UserEntity()));
        when(userRepository.save(any(UserEntity.class))).thenAnswer(inv -> inv.getArgument(0));
        assertTrue(userService.updateUser(dto));
    }

    @Test
    void updateUser_notFound_throws() {
        UserDto dto = new UserDto();
        dto.setEmail("none@none.com");
        when(userRepository.findByEmail("none@none.com")).thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class, () -> userService.updateUser(dto));
    }

    @Test
    void deleteUser_success() {
        when(userRepository.findByEmail("a@b.com")).thenReturn(Optional.of(new UserEntity()));
        assertTrue(userService.deleteUser("a@b.com"));
        Mockito.verify(userRepository).delete(any(UserEntity.class));
    }

    @Test
    void deleteUser_notFound_throws() {
        when(userRepository.findByEmail("no@pe.com")).thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class, () -> userService.deleteUser("no@pe.com"));
    }

    @Test
    void fetchAllUsers_empty_ok() {
        when(userRepository.findAll()).thenReturn(List.of());
        assertTrue(userService.fetchAllUsers().isEmpty());
    }
}
