package com.sofer.springcloud.msvc.users.services;

import com.sofer.springcloud.msvc.users.clients.CourseClientRest;
import com.sofer.springcloud.msvc.users.models.entities.User;
import com.sofer.springcloud.msvc.users.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CourseClientRest courseClientRest;

    @Override
    @Transactional(readOnly=true)
    public List<User> findAll() {
        return (List<User>)userRepository.findAll();
    }

    @Override
    @Transactional(readOnly=true)
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    @Override
    @Transactional
    public User save(User user) {
        String email = user.getEmail();
        if (email != null) {
            String normalized = email.trim().toLowerCase();
            Optional<User> existing = userRepository.findByEmail(normalized);
            if (existing.isPresent()) {
                throw new IllegalArgumentException("Ya existe un usuario con ese correo");
            }
            user.setEmail(normalized);
        }
        return userRepository.save(user);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        userRepository.deleteById(id);
        courseClientRest.deleteCourseUserById(id);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public Optional<User> update(Long id, User userParam) {
        Optional<User> existingOpt = userRepository.findById(id);
        if (existingOpt.isEmpty()) {
            return Optional.empty();
        }

        User userDb = existingOpt.get();

        String newEmail = userParam.getEmail();
        if (newEmail != null) {
            String normalizedNew = newEmail.trim().toLowerCase();
            String currentEmail = userDb.getEmail() != null ? userDb.getEmail().trim().toLowerCase() : null;
            if (!normalizedNew.equals(currentEmail)) {
                Optional<User> byEmail = userRepository.findByEmail(normalizedNew);
                if (byEmail.isPresent()) {
                    throw new IllegalArgumentException("Ya existe un usuario con ese correo");
                }
                userDb.setEmail(normalizedNew);
            }
        }

        if (userParam.getName() != null) {
            userDb.setName(userParam.getName());
        }
        if (userParam.getPassword() != null) {
            userDb.setPassword(userParam.getPassword());
        }

        User saved = userRepository.save(userDb);
        return Optional.of(saved);
    }

    @Override
    public List<User> listByIds(Iterable<Long> ids) {
        return (List<User>) userRepository.findAllById(ids);
    }
}
