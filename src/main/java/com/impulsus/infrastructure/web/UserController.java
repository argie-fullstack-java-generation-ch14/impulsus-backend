package com.impulsus.infrastructure.web;

import com.impulsus.application.port.in.UserUseCase;
import com.impulsus.infrastructure.web.dto.UserResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserUseCase userUseCase;

    public UserController(UserUseCase userUseCase) {
        this.userUseCase = userUseCase;
    }

    @GetMapping
    public List<UserResponse> list() {
        return userUseCase.findAll().stream().map(UserResponse::from).toList();
    }
}
