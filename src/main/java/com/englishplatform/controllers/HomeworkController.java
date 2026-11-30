package com.englishplatform.controllers;

import com.englishplatform.model.MaterialHomework;
import com.englishplatform.service.MaterialHomeworkService;
import com.englishplatform.service.MaterialService;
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
@RequestMapping("/homeworks")
public class HomeworkController {
    private final MaterialHomeworkService homeworkService;
    private final MaterialService materialService;

    public HomeworkController(MaterialHomeworkService homeworkService, MaterialService materialService) {
        this.homeworkService = homeworkService;
        this.materialService = materialService;
    }

    @GetMapping
    public List<MaterialHomework> getAll() {
        return homeworkService.getAll();
    }

    @GetMapping("/{id}")
    public MaterialHomework getById(@PathVariable Long id) {
        return homeworkService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MaterialHomework create(@RequestBody HomeworkRequest request) {
        validate(request);
        return homeworkService.add(materialService.getById(request.getMaterialId()), request.getOrderNumber(),
                request.getTitle().trim(), request.getTasksDescription());
    }

    @PutMapping("/{id}")
    public MaterialHomework update(@PathVariable Long id, @RequestBody HomeworkRequest request) {
        validate(request);
        return homeworkService.update(id, materialService.getById(request.getMaterialId()), request.getOrderNumber(),
                request.getTitle().trim(), request.getTasksDescription());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        homeworkService.remove(id);
    }

    private void validate(HomeworkRequest request) {
        if (request.getMaterialId() == null || request.getTitle() == null || request.getTitle().isBlank()
                || request.getOrderNumber() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Material id, title and order number (1 or more) are required");
        }
    }
}
