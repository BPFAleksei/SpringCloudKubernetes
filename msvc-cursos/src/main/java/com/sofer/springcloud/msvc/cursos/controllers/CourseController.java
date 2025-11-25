package com.sofer.springcloud.msvc.cursos.controllers;

import com.sofer.springcloud.msvc.cursos.dto.ApiError;
import com.sofer.springcloud.msvc.cursos.model.User;
import com.sofer.springcloud.msvc.cursos.model.entities.Course;
import com.sofer.springcloud.msvc.cursos.services.CourseService;
import feign.FeignException;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/courses")
public class CourseController {
    private static final Logger log = LoggerFactory.getLogger(CourseController.class);

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public ResponseEntity<?> findAll(){
        return ResponseEntity.ok(courseService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable Long id){
        return courseService.findUsersByCourseId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> create (@Valid @RequestBody Course course, BindingResult result){
        if(result.hasErrors()){
            return validate(result);
        }
        Course courseDb = courseService.save(course);
        log.info("Course created with id={}", courseDb.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(courseDb);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> edit (@Valid @RequestBody Course course, BindingResult result, @PathVariable Long id){
        if(result.hasErrors()){
            return validate(result);
        }

        return courseService.update(id, course)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id){
        Optional<Course> o = courseService.findById(id);
        if (o.isEmpty()){
            return ResponseEntity.notFound().build();
        }
        courseService.delete(o.get().getId());
        log.info("Course deleted id={}", id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{courseId}/users")
    public ResponseEntity<?> enrollUser (@Valid @RequestBody User user, BindingResult result, @PathVariable Long courseId){
        if(result.hasErrors()){
            return validate(result);
        }
        Optional<User> userDb;
        try{
            userDb = courseService.enrollUser(user,courseId);
        } catch (FeignException ex){
            return ResponseEntity.badRequest().body(ApiError.fromMessage(ex.getMessage()));
        }

        return userDb
                .map(u -> {
                    log.info("User enrolled id={} to courseId={}", u.getId(), courseId);
                    return ResponseEntity.ok(u);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{courseId}/users")
    public ResponseEntity<?> createCourseUser (@Valid @RequestBody User user, @PathVariable Long courseId) {
        Optional<User> userDb;
        try {
            userDb = courseService.createUser(user, courseId);
        } catch (FeignException ex) {
            return ResponseEntity.badRequest().body(ApiError.fromMessage("No se pudo crear el usuario: " + ex.getMessage()));
        }
        if(userDb.isPresent()){
            log.info("User created id={} and enrolled to courseId={}", userDb.get().getId(), courseId);
            return ResponseEntity.status(HttpStatus.CREATED).body(userDb.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    @DeleteMapping("/{courseId}/users")
    public ResponseEntity<?> deleteCourseUser (@Valid @RequestBody User user, BindingResult result, @PathVariable Long courseId){
        if(result.hasErrors()){
            return validate(result);
        }
        Optional<User> userDb;
        try{
            userDb = courseService.deleteUser(user,courseId);
        } catch (FeignException ex){
            return ResponseEntity.badRequest().body(ApiError.fromMessage(ex.getMessage()));
        }
        if(userDb.isPresent()){
            log.info("User deleted id={} from courseId={}", userDb.get().getId(), courseId);
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/course-users/{id}")
    public ResponseEntity<?> deleteCourseUserById (@PathVariable("id") Long userId){
        courseService.deleteCourseUserById(userId);
        log.info("User deleted id={} from all courses", userId);
        return ResponseEntity.noContent().build();
    }

    private static ResponseEntity<ApiError> validate(BindingResult result) {
        return ResponseEntity.badRequest().body(ApiError.fromBindingResult(result));
    }
}
