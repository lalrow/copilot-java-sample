package com.example.ordermgmt.user;

import com.example.ordermgmt.common.exception.ConflictException;
import com.example.ordermgmt.common.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User existingUser;

    @BeforeEach
    void setUp() {
        existingUser = new User("ada@example.com", "Ada Lovelace");
    }

    @Nested
    @DisplayName("createUser")
    class CreateUser {

        @Test
        @DisplayName("should persist user and return DTO when email is unique")
        void shouldPersistUserWhenEmailIsUnique() {
            // given
            var request = new CreateUserRequest("ada@example.com", "Ada Lovelace");
            when(userRepository.existsByEmail("ada@example.com")).thenReturn(false);
            when(userRepository.save(any(User.class))).thenReturn(existingUser);

            // when
            UserDTO result = userService.createUser(request);

            // then
            assertThat(result).isNotNull();
            assertThat(result.email()).isEqualTo("ada@example.com");
            assertThat(result.fullName()).isEqualTo("Ada Lovelace");
            assertThat(result.status()).isEqualTo(UserStatus.ACTIVE);
            verify(userRepository).save(any(User.class));
        }

        @Test
        @DisplayName("should throw ConflictException when email already exists")
        void shouldThrowWhenEmailAlreadyExists() {
            // given
            var request = new CreateUserRequest("ada@example.com", "Ada Lovelace");
            when(userRepository.existsByEmail("ada@example.com")).thenReturn(true);

            // when / then
            assertThatThrownBy(() -> userService.createUser(request))
                    .isInstanceOf(ConflictException.class)
                    .hasMessageContaining("already exists");
            verify(userRepository, never()).save(any(User.class));
        }

        @Test
        @DisplayName("should throw NullPointerException when request is null")
        void shouldThrowWhenRequestIsNull() {
            // when / then
            assertThatNullPointerException()
                    .isThrownBy(() -> userService.createUser(null))
                    .withMessageContaining("request");
        }
    }

    @Nested
    @DisplayName("getUser")
    class GetUser {

        @Test
        @DisplayName("should return user when found")
        void shouldReturnUserWhenFound() {
            // given
            when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));

            // when
            UserDTO result = userService.getUser(1L);

            // then
            assertThat(result).isNotNull();
            assertThat(result.email()).isEqualTo("ada@example.com");
        }

        @Test
        @DisplayName("should throw ResourceNotFoundException when user does not exist")
        void shouldThrowWhenUserNotFound() {
            // given
            when(userRepository.findById(99L)).thenReturn(Optional.empty());

            // when / then
            assertThatThrownBy(() -> userService.getUser(99L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("User")
                    .hasMessageContaining("99");
        }

        @Test
        @DisplayName("should throw NullPointerException when userId is null")
        void shouldThrowWhenUserIdIsNull() {
            // when / then
            assertThatNullPointerException()
                    .isThrownBy(() -> userService.getUser(null))
                    .withMessageContaining("userId");
        }
    }

    @Nested
    @DisplayName("listUsers")
    class ListUsers {

        @Test
        @DisplayName("should return all users mapped to DTOs")
        void shouldReturnAllUsers() {
            // given
            when(userRepository.findAll()).thenReturn(List.of(existingUser));

            // when
            List<UserDTO> result = userService.listUsers();

            // then
            assertThat(result).hasSize(1);
            assertThat(result.get(0).email()).isEqualTo("ada@example.com");
        }

        @Test
        @DisplayName("should return empty list when no users exist")
        void shouldReturnEmptyListWhenNoUsers() {
            // given
            when(userRepository.findAll()).thenReturn(List.of());

            // when
            List<UserDTO> result = userService.listUsers();

            // then
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("deactivateUser")
    class DeactivateUser {

        @Test
        @DisplayName("should mark user DEACTIVATED when user exists")
        void shouldMarkDeactivated() {
            // given
            when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));

            // when
            userService.deactivateUser(1L);

            // then
            assertThat(existingUser.getStatus()).isEqualTo(UserStatus.DEACTIVATED);
        }

        @Test
        @DisplayName("should throw ResourceNotFoundException when user does not exist")
        void shouldThrowWhenUserNotFound() {
            // given
            when(userRepository.findById(99L)).thenReturn(Optional.empty());

            // when / then
            assertThatThrownBy(() -> userService.deactivateUser(99L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }
}
