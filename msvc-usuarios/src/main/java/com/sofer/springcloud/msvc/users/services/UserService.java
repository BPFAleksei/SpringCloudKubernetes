package com.sofer.springcloud.msvc.users.services;

import com.sofer.springcloud.msvc.users.models.entities.User;

import java.util.List;
import java.util.Optional;

public interface UserService {
    List<User> findAll();
    Optional<User> findById(Long id);
    User save(User user);
    void deleteById(Long id);
    List<User> listByIds(Iterable<Long> ids);
    Optional<User> findByEmail(String email);
    Optional<User> update(Long id, User userParam);
}
