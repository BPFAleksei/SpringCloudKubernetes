package com.sofer.springcloud.msvc.usuarios.controllers;

import com.sofer.springcloud.msvc.usuarios.models.entities.User;
import com.sofer.springcloud.msvc.usuarios.services.UserService;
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
    private List<User> getAllUsers(){
        return userService.findAll();
    }

    @GetMapping("/{id}")
    private ResponseEntity<?> getUserById(@PathVariable(name = "id") Long id){
        Optional<User> userOptional = userService.findById(id);
        if(userOptional.isPresent()){
            return ResponseEntity.ok().body(userOptional.get());
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    private ResponseEntity<?> create(@Valid @RequestBody User user, BindingResult result){
        if(!user.getEmail().isEmpty() && userService.findByEmail(user.getEmail()).isPresent()){
            return ResponseEntity.badRequest().body(Collections.singletonMap("mensaje","Ya existe un usuario con ese correo"));
        }
        if(result.hasErrors()){
            return validate(result);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.save(user));
    }

    @PutMapping("/{id}")
    private ResponseEntity<?> editUser(@RequestBody User userParam, BindingResult result, @PathVariable Long id){
        if(result.hasErrors()){
            return validate(result);
        }

        Optional<User> user = userService.findById(id);
        if (user.isPresent()){
            User userDb = user.get();
            if(!userParam.getEmail().equalsIgnoreCase(userDb.getEmail()) && userService.findByEmail(userParam.getEmail()).isPresent()){
                return ResponseEntity.badRequest().body(Collections.singletonMap("mensaje","Ya existe un usuario con ese correo"));
            }
            userDb.setName(userParam.getName());
            userDb.setEmail(userParam.getEmail());
            userDb.setPassword(userParam.getPassword());
            return ResponseEntity.status(HttpStatus.CREATED).body(userService.save(userDb));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    private ResponseEntity<?> delete (@PathVariable Long id){
        Optional<User> user = userService.findById(id);
        if (user.isPresent()){
            userService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    private static ResponseEntity<Map<String, String>> validate(BindingResult result) {
        Map<String, String> errors = new HashMap<>();
        result.getFieldErrors().forEach(err ->{
            errors.put(err.getField(),"Campo " + err.getField() + " - " + err.getDefaultMessage());
        });
        return ResponseEntity.badRequest().body(errors);
    }
}
