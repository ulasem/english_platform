package com.englishplatform.controllers;

import com.englishplatform.model.Material;
import com.englishplatform.model.User;
import com.englishplatform.service.FileStorageService;
import com.englishplatform.service.MaterialService;
import com.englishplatform.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/materials")
public class MaterialController {
    private static final Set<String> LEVELS = Set.of("A1", "A2", "B1", "B2", "C1", "C2");
    private static final Long DEFAULT_TEACHER_ID = 1L;

    private final MaterialService materialService;
    private final UserService userService;
    private final FileStorageService fileStorage;

    public MaterialController(MaterialService materialService, UserService userService,
                              FileStorageService fileStorage) {
        this.materialService = materialService;
        this.userService = userService;
        this.fileStorage = fileStorage;
    }

    @GetMapping
    public List<Material> getAll(@RequestParam(required = false) String level) {
        if (isBlank(level)) {
            return materialService.getAll();
        }
        return materialService.findByLevel(level);
    }

    @GetMapping("/{id}")
    public Material getById(@PathVariable Long id) {
        return materialService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Material create(@RequestBody MaterialRequest request) {
        String level = validate(request);
        Long teacherId = request.getTeacherId() == null ? DEFAULT_TEACHER_ID : request.getTeacherId();
        User teacher = userService.getById(teacherId);
        return materialService.add(teacher, request.getTitle().trim(), level, request.getFileUrl().trim(),
                imageOf(request, level));
    }

    @PutMapping("/{id}")
    public Material update(@PathVariable Long id, @RequestBody MaterialRequest request) {
        String level = validate(request);
        String oldFileUrl = materialService.getById(id).getFileUrl();
        Material updated = materialService.update(id, request.getTitle().trim(), level, request.getFileUrl().trim(),
                imageOf(request, level));
        removeFileIfUnused(oldFileUrl);
        return updated;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        String fileUrl = materialService.getById(id).getFileUrl();
        materialService.remove(id);
        removeFileIfUnused(fileUrl);
    }

    /** Deletes an uploaded PDF from disk when no material points to it any more. */
    private void removeFileIfUnused(String fileUrl) {
        boolean stillUsed = materialService.getAll().stream().anyMatch(m -> fileUrl.equals(m.getFileUrl()));
        if (!stillUsed) {
            fileStorage.deleteByUrl(fileUrl);
        }
    }

    private String validate(MaterialRequest request) {
        if (isBlank(request.getTitle()) || isBlank(request.getFileUrl()) || isBlank(request.getLevel())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title, level and file URL are required");
        }
        String level = request.getLevel().trim().toUpperCase();
        if (!LEVELS.contains(level)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown level " + level);
        }
        return level;
    }

    private String imageOf(MaterialRequest request, String level) {
        return isBlank(request.getImageUrl()) ? "/img/" + level + ".svg" : request.getImageUrl().trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
