package com.englishplatform.controllers;

import com.englishplatform.model.User;
import com.englishplatform.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public List<User> getAll() {
        return userService.getAll();
    }

    @GetMapping("/{id}")
    public User getById(@PathVariable Long id) {
        return userService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public User create(@RequestBody UserRequest request) {
        validate(request);
        return userService.add(request.getName().trim(), request.getEmail().trim(), request.getPassword(),
                request.getRole(), request.getImageUrl());
    }

    @PutMapping("/{id}")
    public User update(@PathVariable Long id, @RequestBody UserRequest request) {
        validate(request);
        return userService.update(id, request.getName().trim(), request.getEmail().trim(), request.getPassword(),
                request.getRole(), request.getImageUrl());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        userService.remove(id);
    }

    private void validate(UserRequest request) {
        if (isBlank(request.getName()) || isBlank(request.getEmail()) || isBlank(request.getPassword())
                || request.getRole() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name, email, password and role are required");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
