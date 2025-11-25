package com.sofer.springcloud.msvc.cursos.clients;

import com.sofer.springcloud.msvc.cursos.model.User;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "msvc-usuarios",url="localhost:8001")
public interface UserClientRest {
    @GetMapping("/{id}")
    User userDetail(@PathVariable Long id);

    @PostMapping("/")
    User createUser(@RequestBody User user);

    @GetMapping("/users-by-course")
    List<User> getUsersByCourse(@RequestParam List<Long> ids);
}
