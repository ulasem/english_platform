package com.englishplatform;

import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseInitializer implements CommandLineRunner {
    private final JdbcTemplate jdbcTemplate;

    public DatabaseInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        createTables();
        Integer users = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users", Integer.class);
        if (users != null && users == 0) {
            fillTables();
        }
    }

    private void createTables() {
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS users(" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "name VARCHAR(255) NOT NULL, " +
                "email VARCHAR(255) NOT NULL UNIQUE, " +
                "password VARCHAR(255) NOT NULL, " +
                "role VARCHAR(20) NOT NULL, " +
                "image_url VARCHAR(500))");

        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS materials(" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "teacher_id BIGINT NOT NULL, " +
                "title VARCHAR(255) NOT NULL, " +
                "english_level VARCHAR(2) NOT NULL, " +
                "file_url VARCHAR(500) NOT NULL, " +
                "image_url VARCHAR(500), " +
                "FOREIGN KEY (teacher_id) REFERENCES users(id))");

        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS material_homework(" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "material_id BIGINT NOT NULL, " +
                "order_number INT NOT NULL, " +
                "title VARCHAR(255) NOT NULL, " +
                "tasks_description VARCHAR(2000), " +
                "FOREIGN KEY (material_id) REFERENCES materials(id) ON DELETE CASCADE)");
    }

    private void fillTables() {
        jdbcTemplate.update("INSERT INTO users (name, email, password, role, image_url) VALUES (?, ?, ?, ?, ?)",
                "Olena Kovalenko", "olena@school.com", "hash_1", "TEACHER", null);
        jdbcTemplate.update("INSERT INTO users (name, email, password, role, image_url) VALUES (?, ?, ?, ?, ?)",
                "Ivan Petrenko", "ivan@student.com", "hash_2", "STUDENT", null);

        String materialSql = "INSERT INTO materials (teacher_id, title, english_level, file_url, image_url) VALUES (?, ?, ?, ?, ?)";
        jdbcTemplate.update(materialSql, 1, "English File Pre-Intermediate", "A2", "/files/english-file-pre-int.pdf", "/img/A2.svg");
        jdbcTemplate.update(materialSql, 1, "Grammar in Use", "B1", "/files/grammar-in-use.pdf", "/img/B1.svg");
        jdbcTemplate.update(materialSql, 1, "Oxford Phrasal Verbs", "B2", "/files/phrasal-verbs.pdf", "/img/B2.svg");
        jdbcTemplate.update(materialSql, 1, "Headway Beginner", "A1", "/files/headway-beginner.pdf", "/img/A1.svg");
        jdbcTemplate.update(materialSql, 1, "Advanced Vocabulary", "C1", "/files/advanced-vocabulary.pdf", "/img/C1.svg");

        String homeworkSql = "INSERT INTO material_homework (material_id, order_number, title, tasks_description) VALUES (?, ?, ?, ?)";
        jdbcTemplate.update(homeworkSql, 1, 1, "Unit 1 review", "Exercises 1-5 on page 12");
        jdbcTemplate.update(homeworkSql, 2, 1, "Present Simple", "Complete the grammar test");
    }
}
