package com.myroutine.common.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import com.myroutine.user.entity.User;
import com.myroutine.user.service.UserService;

@Component
public class CurrentUserService {
    private final UserService userService;

    public CurrentUserService(UserService userService) {
        this.userService = userService;
    }

    public User require(UserDetails principal) {
        return userService.getUserByEmail(principal.getUsername());
    }
}
