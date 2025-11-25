package com.sofer.springcloud.msvc.cursos.services;

import com.sofer.springcloud.msvc.cursos.clients.UserClientRest;
import com.sofer.springcloud.msvc.cursos.model.User;
import com.sofer.springcloud.msvc.cursos.model.entities.Course;
import com.sofer.springcloud.msvc.cursos.model.entities.CourseUser;
import com.sofer.springcloud.msvc.cursos.repositories.CourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CourseServiceImpl implements CourseService{
    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private UserClientRest userClientRest;

    @Override
    @Transactional(readOnly = true)
    public List<Course> findAll() {
        return (List<Course>) courseRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Course> findById(Long id) {
        return courseRepository.findById(id);
    }

    @Override
    @Transactional
    public Course save(Course course) {
        return courseRepository.save(course);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        courseRepository.deleteById(id);
    }

    @Override
    @Transactional
    public Optional<User> enrollUser(User user, Long courseId) {
        Optional<Course> optionalCourse = courseRepository.findById(courseId);
        if (optionalCourse.isEmpty()) {
            return Optional.empty();
        }

        // Obtiene usuario desde el microservicio de usuarios
        User remoteUser = userClientRest.userDetail(user.getId());

        Course course = optionalCourse.get();

        CourseUser courseUserLink = new CourseUser();
        courseUserLink.setUserId(remoteUser.getId());
        course.addCourseUser(courseUserLink);
        courseRepository.save(course);

        return Optional.of(remoteUser);
    }

    @Override
    @Transactional
    public Optional<User> createUser(User user, Long courseId) {
        Optional<Course> courseDb = courseRepository.findById(courseId);
        if(courseDb.isPresent()){
            User newUser = userClientRest.createUser(user);
            Course course = courseDb.get();
            CourseUser courseUser = new CourseUser();
            courseUser.setUserId(newUser.getId());
            course.addCourseUser(courseUser);
            courseRepository.save(course);
            return Optional.of(newUser);
        }
        return Optional.empty();
    }

    @Override
    @Transactional
    public Optional<User> deleteUser(User user, Long courseId) {
        Optional<Course> optionalCourse = courseRepository.findById(courseId);
        if (optionalCourse.isEmpty()) {
            return Optional.empty();
        }

        // Obtiene usuario desde el microservicio de usuarios
        User remoteUser = userClientRest.userDetail(user.getId());

        Course course = optionalCourse.get();

        // Eliminar CourseUser por userId en lugar de depender de equals() en entidades transient
        boolean removed = course.getCourseUserList().removeIf(cu -> cu.getUserId() != null && cu.getUserId().equals(remoteUser.getId()));
        if (removed) {
            courseRepository.save(course);
            return Optional.of(remoteUser);
        }

        return Optional.empty();
    }

    @Override
    @Transactional
    public Optional<Course> update(Long id, Course course) {
        Optional<Course> optionalCourse = courseRepository.findById(id);
        if (optionalCourse.isEmpty()) {
            return Optional.empty();
        }

        Course courseDb = optionalCourse.get();
        courseDb.setName(course.getName());
        Course saved = courseRepository.save(courseDb);
        return Optional.of(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Course> findUsersByCourseId(Long id) {
        Optional<Course> optionalCourse = courseRepository.findById(id);
        if (optionalCourse.isPresent()) {
            Course course = optionalCourse.get();
            if (!course.getCourseUserList().isEmpty()) {
                List<Long> userIds = course.getCourseUserList().stream()
                        .map(CourseUser::getUserId)
                        .toList();
                List<User> users = userClientRest.getUsersByCourse(userIds);
                course.setUsers(users);
            }
            return Optional.of(course);
        }
        return Optional.empty();
    }

    @Override
    @Transactional
    public void deleteCourseUserById(Long id) {
        courseRepository.deleteCourseUserById(id);
    }
}
