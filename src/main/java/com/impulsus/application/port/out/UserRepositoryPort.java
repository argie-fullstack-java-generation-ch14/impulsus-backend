package com.impulsus.application.port.out;

import com.impulsus.domain.model.User;

import java.util.List;
import java.util.Optional;

public interface UserRepositoryPort {

    List<User> findAll();

    Optional<User> findById(Long id);
}
