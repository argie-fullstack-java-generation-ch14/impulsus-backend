package com.impulsus.application.port.in;

import com.impulsus.domain.model.User;

import java.util.List;

public interface UserUseCase {

    List<User> findAll();
}
