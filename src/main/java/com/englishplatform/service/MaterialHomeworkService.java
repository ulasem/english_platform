package com.englishplatform.service;

import com.englishplatform.model.Material;
import com.englishplatform.model.MaterialHomework;
import com.englishplatform.repository.MaterialHomeworkRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class MaterialHomeworkService {
    private final MaterialHomeworkRepository repository;

    public MaterialHomeworkService(MaterialHomeworkRepository repository) {
        this.repository = repository;
    }

    public List<MaterialHomework> getAll() {
        return repository.findAll();
    }

    public MaterialHomework getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No homework with id " + id));
    }

    public MaterialHomework add(Material material, int orderNumber, String title, String tasksDescription) {
        return repository.save(new MaterialHomework(null, material, orderNumber, title, tasksDescription));
    }

    public MaterialHomework update(Long id, Material material, int orderNumber, String title, String tasksDescription) {
        MaterialHomework homework = getById(id);
        homework.setMaterial(material);
        homework.setOrderNumber(orderNumber);
        homework.setTitle(title);
        homework.setTasksDescription(tasksDescription);
        repository.update(homework);
        return homework;
    }

    public void remove(Long id) {
        if (repository.delete(id) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No homework with id " + id);
        }
    }
}
