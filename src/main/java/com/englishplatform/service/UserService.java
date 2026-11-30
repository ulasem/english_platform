package com.englishplatform.service;

import com.englishplatform.model.Role;
import com.englishplatform.model.User;
import com.englishplatform.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UserService {
    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public List<User> getAll() {
        return repository.findAll();
    }

    public User getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No user with id " + id));
    }

    public User add(String name, String email, String password, Role role, String imageUrl) {
        try {
            return repository.save(new User(null, name, email, password, role, imageUrl));
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email " + email + " is already used");
        }
    }

    public User update(Long id, String name, String email, String password, Role role, String imageUrl) {
        User user = getById(id);
        user.setName(name);
        user.setEmail(email);
        user.setPassword(password);
        user.setRole(role);
        user.setImageUrl(imageUrl);
        try {
            repository.update(user);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email " + email + " is already used");
        }
        return user;
    }

    public void remove(Long id) {
        try {
            if (repository.delete(id) == 0) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No user with id " + id);
            }
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User has materials and cannot be deleted");
        }
    }
}
