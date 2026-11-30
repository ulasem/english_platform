package com.englishplatform.repository;

import com.englishplatform.model.Material;
import com.englishplatform.model.MaterialHomework;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class MaterialHomeworkRepository {
    private static final String SELECT = "SELECT h.id, h.order_number, h.title, h.tasks_description, " +
            MaterialRepository.COLUMNS +
            " FROM material_homework h" +
            " JOIN materials m ON m.id = h.material_id" +
            " JOIN users u ON u.id = m.teacher_id";

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<MaterialHomework> homeworkRowMapper = (rs, rowNum) -> new MaterialHomework(
            rs.getLong("id"),
            MaterialRepository.mapMaterial(rs),
            rs.getInt("order_number"),
            rs.getString("title"),
            rs.getString("tasks_description"));

    public MaterialHomeworkRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<MaterialHomework> findAll() {
        return jdbcTemplate.query(SELECT + " ORDER BY h.id", homeworkRowMapper);
    }

    public Optional<MaterialHomework> findById(Long id) {
        return jdbcTemplate.query(SELECT + " WHERE h.id = ?", homeworkRowMapper, id)
                .stream()
                .findFirst();
    }

    public MaterialHomework save(MaterialHomework homework) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO material_homework (material_id, order_number, title, tasks_description) VALUES (?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, homework.getMaterial().getId());
            ps.setInt(2, homework.getOrderNumber());
            ps.setString(3, homework.getTitle());
            ps.setString(4, homework.getTasksDescription());
            return ps;
        }, keyHolder);
        homework.setId(keyHolder.getKey().longValue());
        return homework;
    }

    public int update(MaterialHomework homework) {
        return jdbcTemplate.update(
                "UPDATE material_homework SET material_id = ?, order_number = ?, title = ?, tasks_description = ? WHERE id = ?",
                homework.getMaterial().getId(), homework.getOrderNumber(), homework.getTitle(),
                homework.getTasksDescription(), homework.getId());
    }

    public int delete(Long id) {
        return jdbcTemplate.update("DELETE FROM material_homework WHERE id = ?", id);
    }
}
