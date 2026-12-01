package com.impulsus.application.port.out;

import com.impulsus.domain.model.User;

import java.util.Optional;

public interface UserRepositoryPort {

    Optional<User> findById(Long id);
}
