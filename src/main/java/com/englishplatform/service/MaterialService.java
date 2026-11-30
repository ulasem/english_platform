package com.englishplatform.service;

import com.englishplatform.model.Material;
import com.englishplatform.model.User;
import com.englishplatform.repository.MaterialRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class MaterialService {
    private final MaterialRepository repository;

    public MaterialService(MaterialRepository repository) {
        this.repository = repository;
    }

    public Material add(User teacher, String title, String level, String fileUrl, String imageUrl) {
        return repository.save(new Material(null, teacher, title, level, fileUrl, imageUrl));
    }

    public Material getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No material with id " + id));
    }

    public Material update(Long id, String title, String level, String fileUrl, String imageUrl) {
        Material material = getById(id);
        material.setTitle(title);
        material.setLevel(level);
        material.setFileUrl(fileUrl);
        material.setImageUrl(imageUrl);
        repository.update(material);
        return material;
    }

    public void remove(Long id) {
        if (repository.delete(id) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No material with id " + id);
        }
    }

    public List<Material> getAll() {
        return repository.findAll();
    }

    public List<Material> findByLevel(String level) {
        return repository.findByLevel(level.toUpperCase());
    }
}
