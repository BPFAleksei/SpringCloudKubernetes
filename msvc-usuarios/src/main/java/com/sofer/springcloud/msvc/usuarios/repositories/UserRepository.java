package com.sofer.springcloud.msvc.usuarios.repositories;

import com.sofer.springcloud.msvc.usuarios.models.entities.User;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface UserRepository extends CrudRepository<User,Long> {
    Optional<User> findByEmail (String email);
}
