package com.tourmanagement.service;

import com.tourmanagement.model.User;
import com.tourmanagement.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Service
public class AdminService {
    private static final Logger logger = LoggerFactory.getLogger(AdminService.class);
    private final JdbcTemplate jdbcTemplate;

    public AdminService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<User> getUsers(String search, int page, int size) {
        logger.info("Fetching users with search: {}", search);
        String sql = "SELECT * FROM Users WHERE Username LIKE ? OR Email LIKE ? ORDER BY UserID OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        String searchPattern = "%" + (search != null ? search : "") + "%";
        return jdbcTemplate.query(sql, new Object[]{searchPattern, searchPattern, (page - 1) * size, size}, (rs, rowNum) -> {
            User user = new User();
            user.setUserId(rs.getInt("UserID"));
            user.setUsername(rs.getString("Username"));
            user.setRole(rs.getString("Role"));
            user.setEmail(rs.getString("Email"));
            user.setCreatedAt(rs.getString("CreatedAt"));
            return user;
        });
    }

    public void createUser(User user) {
        logger.info("Creating user: {}", user.getUsername());
        String sql = "INSERT INTO Users (Username, PasswordHash, Role, Email) VALUES (?, ?, ?, ?)";
        jdbcTemplate.update(sql, user.getUsername(), user.getPasswordHash(), user.getRole(), user.getEmail());
    }

    public void updateUser(int id, User user) {
        logger.info("Updating user ID: {}", id);
        String sql = "UPDATE Users SET Username = ?, Role = ?, Email = ? WHERE UserID = ?";
        int rows = jdbcTemplate.update(sql, user.getUsername(), user.getRole(), user.getEmail(), id);
        if (rows == 0) throw new ResourceNotFoundException("User not found: " + id);
    }

    public void deleteUser(int id) {
        logger.info("Deleting user ID: {}", id);
        String sql = "DELETE FROM Users WHERE UserID = ?";
        int rows = jdbcTemplate.update(sql, id);
        if (rows == 0) throw new ResourceNotFoundException("User not found: " + id);
    }

    public String backupDatabase() {
        logger.info("Initiating database backup");
        // Simplified: Export as CSV (real-world: use SQL dump)
        StringBuilder backup = new StringBuilder();
        List<String> tables = List.of("Users", "TourPackages", "Bookings", "Payments", "SupportTickets", "TicketMessages", "Reviews", "Discounts");
        for (String table : tables) {
            jdbcTemplate.query("SELECT * FROM " + table, rs -> {
                backup.append(table).append("\n");
                ResultSetMetaData meta = rs.getMetaData();
                int colCount = meta.getColumnCount();
                for (int i = 1; i <= colCount; i++) {
                    backup.append(meta.getColumnName(i)).append(",");
                }
                backup.append("\n");
                while (rs.next()) {
                    for (int i = 1; i <= colCount; i++) {
                        backup.append(rs.getString(i)).append(",");
                    }
                    backup.append("\n");
                }
                backup.append("\n");
            });
        }
        String filePath = "backup_" + System.currentTimeMillis() + ".csv";
//        Files.write(new File(filePath).toPath(), backup.toString().getBytes());
        try {
            Files.write(new File(filePath).toPath(), backup.toString().getBytes());
        } catch (IOException e) {
            logger.error("Failed to write audit log: {}",backup.toString().getBytes() , e);
        }
        return filePath;
    }

    public void restoreDatabase(String sqlContent) {
        logger.info("Restoring database");
        // Simplified: Execute SQL statements (real-world: parse SQL dump)
        try (Connection conn = jdbcTemplate.getDataSource().getConnection()) {
            conn.createStatement().execute(sqlContent);
        } catch (SQLException e) {
            logger.error("Restore failed: {}", e.getMessage());
            throw new RuntimeException("Restore failed: " + e.getMessage());
        }
    }

    public String getLogFile(String component) throws Exception {
        logger.info("Fetching log file: {}", component);
        String filePath = "logs/" + component.toLowerCase() + ".log";
        File file = new File(filePath);
        if (!file.exists()) throw new ResourceNotFoundException("Log file not found: " + component);
        return Files.readString(file.toPath());
    }
}