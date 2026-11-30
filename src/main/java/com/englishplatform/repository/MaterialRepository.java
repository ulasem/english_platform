package com.englishplatform.repository;

import com.englishplatform.model.Material;
import com.englishplatform.model.Role;
import com.englishplatform.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class MaterialRepository {
    public static final String COLUMNS = "m.id AS m_id, m.title AS m_title, m.english_level AS m_level, " +
            "m.file_url AS m_file_url, m.image_url AS m_image_url, " +
            "u.id AS u_id, u.name AS u_name, u.email AS u_email, u.password AS u_password, " +
            "u.role AS u_role, u.image_url AS u_image_url";

    private static final String SELECT = "SELECT " + COLUMNS +
            " FROM materials m JOIN users u ON u.id = m.teacher_id";

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Material> materialRowMapper = (rs, rowNum) -> mapMaterial(rs);

    public MaterialRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public static Material mapMaterial(ResultSet rs) throws SQLException {
        User teacher = new User(
                rs.getLong("u_id"),
                rs.getString("u_name"),
                rs.getString("u_email"),
                rs.getString("u_password"),
                Role.valueOf(rs.getString("u_role")),
                rs.getString("u_image_url"));
        return new Material(
                rs.getLong("m_id"),
                teacher,
                rs.getString("m_title"),
                rs.getString("m_level"),
                rs.getString("m_file_url"),
                rs.getString("m_image_url"));
    }

    public List<Material> findAll() {
        return jdbcTemplate.query(SELECT + " ORDER BY m.id", materialRowMapper);
    }

    public List<Material> findByLevel(String level) {
        return jdbcTemplate.query(SELECT + " WHERE m.english_level = ? ORDER BY m.id", materialRowMapper, level);
    }

    public Optional<Material> findById(Long id) {
        return jdbcTemplate.query(SELECT + " WHERE m.id = ?", materialRowMapper, id)
                .stream()
                .findFirst();
    }

    public Material save(Material material) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO materials (teacher_id, title, english_level, file_url, image_url) VALUES (?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, material.getTeacher().getId());
            ps.setString(2, material.getTitle());
            ps.setString(3, material.getLevel());
            ps.setString(4, material.getFileUrl());
            ps.setString(5, material.getImageUrl());
            return ps;
        }, keyHolder);
        material.setId(keyHolder.getKey().longValue());
        return material;
    }

    public int update(Material material) {
        return jdbcTemplate.update(
                "UPDATE materials SET title = ?, english_level = ?, file_url = ?, image_url = ? WHERE id = ?",
                material.getTitle(), material.getLevel(), material.getFileUrl(), material.getImageUrl(), material.getId());
    }

    public int delete(Long id) {
        return jdbcTemplate.update("DELETE FROM materials WHERE id = ?", id);
    }
}
