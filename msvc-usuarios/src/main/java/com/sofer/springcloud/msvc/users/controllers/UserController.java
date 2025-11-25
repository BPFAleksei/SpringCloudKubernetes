package com.sofer.springcloud.msvc.users.controllers;

import com.sofer.springcloud.msvc.users.dto.ApiError;
import com.sofer.springcloud.msvc.users.models.entities.User;
import com.sofer.springcloud.msvc.users.services.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
public class UserController {
    @Autowired
    private UserService userService;

    @GetMapping
    public List<User> getAllUsers(){
        return userService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable(name = "id") Long id){
        Optional<User> userOptional = userService.findById(id);
        if(userOptional.isPresent()){
            return ResponseEntity.ok().body(userOptional.get());
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<?> create(@Valid @RequestBody User user, BindingResult result){
        if(result.hasErrors()){
            return validate(result);
        }
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(userService.save(user));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ApiError.fromMessage(ex.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> editUser(@PathVariable Long id, @Valid @RequestBody User userParam, BindingResult result){
        if(result.hasErrors()){
            return validate(result);
        }

        try {
            Optional<User> updated = userService.update(id, userParam);
            return updated
                    .map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ApiError.fromMessage(ex.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete (@PathVariable Long id){
        Optional<User> user = userService.findById(id);
        if (user.isPresent()){
            userService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/users-by-course")
    public ResponseEntity<List<User>> getUsersByCourse(@RequestParam List<Long> ids){
        return ResponseEntity.ok(userService.listByIds(ids));
    }

    private static ResponseEntity<ApiError> validate(BindingResult result) {
        return ResponseEntity.badRequest().body(ApiError.fromBindingResult(result));
    }
}
