package com.sofer.springcloud.msvc.cursos.controllers;

import com.sofer.springcloud.msvc.cursos.model.User;
import com.sofer.springcloud.msvc.cursos.model.entities.Course;
import com.sofer.springcloud.msvc.cursos.services.CourseService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
public class CourseController {
    @Autowired
    private CourseService courseService;

    @GetMapping
    private ResponseEntity<?> findAll(){
        return ResponseEntity.ok(courseService.findAll());
    }

    @GetMapping("/{id}")
    private ResponseEntity<?> findById(@PathVariable Long id){
        Optional<Course> course = courseService.findById(id);
        if(course.isPresent()){
            return ResponseEntity.ok(course.get());
        }
        return ResponseEntity.notFound().build();
    }
    @PostMapping
    private ResponseEntity<?> create (@Valid @RequestBody Course course, BindingResult result){
        if(result.hasErrors()){
            return validate(result);
        }
        Course courseDb = courseService.save(course);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PutMapping("/{id}")
    private ResponseEntity<?> edit (@RequestBody Course course, BindingResult result, @PathVariable Long id){
        if(result.hasErrors()){
            return validate(result);
        }

        Optional<Course> o = courseService.findById(id);
        if (o.isPresent()){
            Course courseDb= o.get();
            courseDb.setName(course.getName());
            return ResponseEntity.status(HttpStatus.CREATED).body(courseService.save(courseDb));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    private ResponseEntity<?> eliminar(@PathVariable Long id){
        Optional<Course> o = courseService.findById(id);
        if (o.isPresent()){
            courseService.delete(o.get().getId());
        }
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/enrollCourseUser/{courseId}")
    private ResponseEntity<?> enrollUser (@RequestBody User user, @PathVariable Long courseId){
        Optional<User> userDb = courseService.enrollUser(user,courseId);
        return ResponseEntity.noContent().build();
    }
    private static ResponseEntity<Map<String, String>> validate(BindingResult result) {
        Map<String, String> errors = new HashMap<>();
        result.getFieldErrors().forEach(err ->{
            errors.put(err.getField(),"El campo " + err.getField() + " " + err.getDefaultMessage());
        });
        return ResponseEntity.badRequest().body(errors);
    }
}
