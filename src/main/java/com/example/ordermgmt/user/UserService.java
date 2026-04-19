package com.example.ordermgmt.user;

import com.example.ordermgmt.common.exception.ConflictException;
import com.example.ordermgmt.common.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public UserDTO createUser(CreateUserRequest request) {
        Objects.requireNonNull(request, "request must not be null");
        log.info("Creating user with email={}", request.email());

        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("User already exists with email: " + request.email());
        }

        User user = new User(request.email(), request.fullName());
        User saved = userRepository.save(user);
        log.info("Created user id={} email={}", saved.getId(), saved.getEmail());
        return UserMapper.toDTO(saved);
    }

    public UserDTO getUser(Long userId) {
        Objects.requireNonNull(userId, "userId must not be null");
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId.toString()));
        return UserMapper.toDTO(user);
    }

    public UserDTO getUserByEmail(String email) {
        Objects.requireNonNull(email, "email must not be null");
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", email));
        return UserMapper.toDTO(user);
    }

    public List<UserDTO> listUsers() {
        return userRepository.findAll().stream()
                .map(UserMapper::toDTO)
                .toList();
    }

    @Transactional
    public UserDTO renameUser(Long userId, UpdateUserRequest request) {
        Objects.requireNonNull(userId, "userId must not be null");
        Objects.requireNonNull(request, "request must not be null");

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId.toString()));
        user.rename(request.fullName());
        log.info("Renamed user id={}", userId);
        return UserMapper.toDTO(user);
    }

    @Transactional
    public void deactivateUser(Long userId) {
        Objects.requireNonNull(userId, "userId must not be null");
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId.toString()));
        user.deactivate();
        log.info("Deactivated user id={}", userId);
    }
}
