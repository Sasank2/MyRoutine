package com.myroutine.user.service;

import com.myroutine.user.entity.User;
import com.myroutine.user.repository.UserRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }
        return userRepository.save(user);
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /** Updates non-null fields and leaves fields set to null unchanged. */
    public User updateUser(Long id, User updates) {
        User user = getUserById(id);

        if (updates.getEmail() != null && !updates.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(updates.getEmail())) {
                throw new IllegalArgumentException("Email already registered");
            }
            user.setEmail(updates.getEmail());
        }

        if (updates.getFirstName() != null) {
            user.setFirstName(updates.getFirstName());
        }
        if (updates.getLastName() != null) {
            user.setLastName(updates.getLastName());
        }
        if (updates.getDateOfBirth() != null) {
            user.setDateOfBirth(updates.getDateOfBirth());
        }
        if (updates.getGender() != null) {
            user.setGender(updates.getGender());
        }
        if (updates.getPasswordHash() != null) {
            user.changePasswordHash(updates.getPasswordHash());
        }
        if (updates.getHeightCm() != null) {
            user.setHeightCm(updates.getHeightCm());
        }
        if (updates.getWeightKg() != null) {
            user.setWeightKg(updates.getWeightKg());
        }
        if (updates.getTimeZone() != null) {
            user.setTimeZone(updates.getTimeZone());
        }

        return userRepository.save(user);
    }

    public void deleteUser(Long id) {
        userRepository.delete(getUserById(id));
    }
}
