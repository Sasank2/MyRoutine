package com.myroutine.user.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.myroutine.common.exception.ConflictException;
import com.myroutine.user.dto.RegisterUserRequest;
import com.myroutine.user.entity.User;
import com.myroutine.user.repository.UserRepository;

class UserServiceTest {
    private UserRepository users;
    private PasswordEncoder encoder;
    private UserService service;

    @BeforeEach
    void setUp() {
        users = mock(UserRepository.class);
        encoder = mock(PasswordEncoder.class);
        service = new UserService(users, encoder);
    }

    @Test
    void registrationNormalizesEmailAndStoresOnlyEncodedPassword() {
        when(users.existsByEmailIgnoreCase("person@example.com")).thenReturn(false);
        when(encoder.encode("very-long-secret")).thenReturn("bcrypt-hash");
        when(users.save(any(User.class))).thenAnswer(call -> call.getArgument(0));

        User user = service.createUser(new RegisterUserRequest(" A ", " B ", " Person@Example.com ", "very-long-secret"));

        assertEquals("person@example.com", user.getEmail());
        assertEquals("A", user.getFirstName());
        assertEquals("bcrypt-hash", user.getPasswordHash());
        verify(encoder).encode("very-long-secret");
    }

    @Test
    void registrationRejectsDuplicateEmail() {
        when(users.existsByEmailIgnoreCase("person@example.com")).thenReturn(true);
        assertThrows(ConflictException.class, () -> service.createUser(
                new RegisterUserRequest("A", "B", "PERSON@example.com", "very-long-secret")));
    }

    @Test
    void registrationRejectsPasswordsThatExceedBcryptUtf8Limit() {
        String password = "é".repeat(37);
        assertThrows(IllegalArgumentException.class, () -> service.createUser(
                new RegisterUserRequest("A", "B", "person@example.com", password)));
    }

    @Test
    void passwordChangeRequiresCurrentPasswordAndStoresNewHash() {
        User account = new User("A", "B", "a@example.com", "old-hash");
        when(users.findById(3L)).thenReturn(Optional.of(account));
        when(encoder.matches("old-password", "old-hash")).thenReturn(true);
        when(encoder.encode("new-password-long")).thenReturn("new-hash");
        when(users.save(account)).thenReturn(account);

        service.changePassword(3L, "old-password", "new-password-long");

        assertEquals("new-hash", account.getPasswordHash());
        verify(users).save(account);
    }

    @Test
    void passwordChangeRejectsWrongCurrentPassword() {
        User account = new User("A", "B", "a@example.com", "old-hash");
        when(users.findById(3L)).thenReturn(Optional.of(account));
        when(encoder.matches("wrong", "old-hash")).thenReturn(false);
        assertThrows(BadCredentialsException.class, () -> service.changePassword(3L, "wrong", "new-password-long"));
    }
}
