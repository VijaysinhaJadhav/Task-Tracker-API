package com.tasktracker.service;

import com.tasktracker.dto.request.UserRequest;
import com.tasktracker.dto.response.UserResponse;
import com.tasktracker.entity.User;
import com.tasktracker.exception.DuplicateResourceException;
import com.tasktracker.exception.ResourceNotFoundException;
import com.tasktracker.repository.UserRepository;
import com.tasktracker.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = User.builder()
                .id(1L)
                .name("Jane Doe")
                .email("jane@example.com")
                .role("DEVELOPER")
                .build();
    }

    @Test
    @DisplayName("createUser - success")
    void createUser_success() {
        UserRequest request = new UserRequest();
        request.setName("Jane Doe");
        request.setEmail("jane@example.com");
        request.setRole("DEVELOPER");

        when(userRepository.existsByEmail("jane@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);

        UserResponse response = userService.createUser(request);

        assertThat(response.getName()).isEqualTo("Jane Doe");
        assertThat(response.getEmail()).isEqualTo("jane@example.com");
        assertThat(response.getRole()).isEqualTo("DEVELOPER");
    }

    @Test
    @DisplayName("createUser - throws DuplicateResourceException for existing email")
    void createUser_duplicateEmail_throwsException() {
        UserRequest request = new UserRequest();
        request.setName("Jane Doe");
        request.setEmail("jane@example.com");

        when(userRepository.existsByEmail("jane@example.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.createUser(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("jane@example.com");

        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("getAllUsers - returns paginated users")
    void getAllUsers_returnsPage() {
        Page<User> userPage = new PageImpl<>(List.of(sampleUser));
        when(userRepository.findAll(any(PageRequest.class))).thenReturn(userPage);

        Page<UserResponse> result = userService.getAllUsers(PageRequest.of(0, 10));

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getEmail()).isEqualTo("jane@example.com");
    }

    @Test
    @DisplayName("getUserById - returns user when found")
    void getUserById_found() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));

        UserResponse response = userService.getUserById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getEmail()).isEqualTo("jane@example.com");
    }

    @Test
    @DisplayName("getUserById - throws ResourceNotFoundException when not found")
    void getUserById_notFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("updateUser - success")
    void updateUser_success() {
        UserRequest request = new UserRequest();
        request.setName("Jane Smith");
        request.setEmail("jane@example.com");
        request.setRole("MANAGER");

        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserResponse response = userService.updateUser(1L, request);

        assertThat(response.getName()).isEqualTo("Jane Smith");
        assertThat(response.getRole()).isEqualTo("MANAGER");
    }

    @Test
    @DisplayName("deleteUser - success")
    void deleteUser_success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));

        userService.deleteUser(1L);

        verify(userRepository).delete(sampleUser);
    }
}
