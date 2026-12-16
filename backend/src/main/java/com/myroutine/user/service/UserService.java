package com.myroutine.user.service;

import java.util.Locale;
import java.nio.charset.StandardCharsets;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.myroutine.common.exception.ConflictException;
import com.myroutine.common.exception.ResourceNotFoundException;
import com.myroutine.common.validation.ValidPasswordValidator;
import com.myroutine.user.dto.RegisterUserRequest;
import com.myroutine.user.dto.UpdateUserRequest;
import com.myroutine.user.entity.User;
import com.myroutine.user.repository.UserRepository;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User createUser(RegisterUserRequest request) {
        validateBcryptPasswordLength(request.password());
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("An account with this email already exists");
        }
        User user = new User(request.firstName().trim(), request.lastName().trim(), email,
                passwordEncoder.encode(request.password()));
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    /** Internal lookup used by authentication and owner-scoped services. */
    @Transactional(readOnly = true)
    public User getUserByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(normalizeEmail(email))
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public User updateUser(Long id, UpdateUserRequest request) {
        User user = getUserById(id);
        if (request.firstName() != null) user.setFirstName(request.firstName().trim());
        if (request.lastName() != null) user.setLastName(request.lastName().trim());
        return userRepository.save(user);
    }

    public User changeEmail(Long id, String email, String currentPassword) {
        User user = getUserById(id);
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new org.springframework.security.authentication.BadCredentialsException("Current password is incorrect");
        }
        changeEmail(user, email);
        return userRepository.save(user);
    }

    private void changeEmail(User user, String rawEmail) {
        String email = normalizeEmail(rawEmail);
        if (!email.equalsIgnoreCase(user.getEmail()) && userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("An account with this email already exists");
        }
        user.setEmail(email);
    }

    public void changePassword(Long id, String currentPassword, String newPassword) {
        User user = getUserById(id);
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new org.springframework.security.authentication.BadCredentialsException("Current password is incorrect");
        }
        validateBcryptPasswordLength(newPassword);
        user.changePasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    public void deleteUser(Long id) {
        userRepository.delete(getUserById(id));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private void validateBcryptPasswordLength(String password) {
        int characters = password.codePointCount(0, password.length());
        if (characters < ValidPasswordValidator.MIN_LENGTH
                || characters > ValidPasswordValidator.MAX_LENGTH) {
            throw new IllegalArgumentException("Password must be between 12 and 72 characters");
        }
        int bytes = password.getBytes(StandardCharsets.UTF_8).length;
        if (bytes > 72) {
            throw new IllegalArgumentException("BCrypt passwords must be no longer than 72 UTF-8 bytes");
        }
        if (!ValidPasswordValidator.hasValidLength(password)) {
            throw new IllegalArgumentException("Password must be between 12 and 72 UTF-8 bytes");
        }
    }
}
