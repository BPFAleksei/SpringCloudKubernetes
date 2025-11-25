package com.sofer.springcloud.msvc.cursos.services;

import com.sofer.springcloud.msvc.cursos.model.User;
import com.sofer.springcloud.msvc.cursos.model.entities.Course;

import java.util.List;
import java.util.Optional;

public interface CourseService {
    List<Course> findAll();
    Optional<Course> findById(Long id);
    Course save(Course course);
    void delete(Long id);
    Optional<Course> findUsersByCourseId(Long id);
    void deleteCourseUserById(Long id);
    Optional<User> enrollUser(User user, Long courseId);
    Optional<User> createUser(User user, Long courseId);
    Optional<User> deleteUser(User user, Long courseId);
    Optional<Course> update(Long id, Course course);
}
