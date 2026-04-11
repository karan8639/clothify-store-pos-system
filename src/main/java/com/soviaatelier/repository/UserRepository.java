package com.soviaatelier.repository;

import com.soviaatelier.db.DatabaseConnection;
import com.soviaatelier.model.User;

import java.sql.*;
import java.util.Optional;

public class UserRepository {

    public Optional<User> findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ? AND active = 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    public Optional<User> findById(String id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    public boolean save(User user) {
        String sql = """
            INSERT INTO users (id, username, password_hash, role, full_name, active)
            VALUES (?, ?, ?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE
                username      = VALUES(username),
                password_hash = VALUES(password_hash),
                role          = VALUES(role),
                full_name     = VALUES(full_name),
                active        = VALUES(active)
        """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getId());
            ps.setString(2, user.getUsername());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getRole());
            ps.setString(5, user.getFullName());
            ps.setInt   (6, user.isActive() ? 1 : 0);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId           (rs.getString("id"));
        u.setUsername     (rs.getString("username"));
        u.setPasswordHash (rs.getString("password_hash"));
        u.setRole         (rs.getString("role"));
        u.setFullName     (rs.getString("full_name"));
        u.setActive       (rs.getInt("active") == 1);
        u.setCreatedAt    (rs.getString("created_at"));
        return u;
    }
}
