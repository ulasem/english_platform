package com.englishplatform;

import com.englishplatform.model.User;
import com.englishplatform.service.MaterialService;
import com.englishplatform.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class MaterialServiceTest {
    @Autowired
    private MaterialService materialService;

    @Autowired
    private UserService userService;

    @Test
    void addAndFindByLevel() {
        User teacher = userService.getById(1L);
        int before = materialService.findByLevel("c2").size();

        materialService.add(teacher, "Proficiency Practice", "C2", "/files/c2.pdf", "/img/C2.svg");

        assertEquals(before + 1, materialService.findByLevel("c2").size());
    }

    @Test
    void savedMaterialHasGeneratedId() {
        User teacher = userService.getById(1L);

        Long id = materialService.add(teacher, "Test material", "A1", "/files/test.pdf", "/img/A1.svg").getId();

        assertNotNull(id);
        assertEquals("Test material", materialService.getById(id).getTitle());
    }
}
