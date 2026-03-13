package com.campusconnect.dao;

import com.campusconnect.config.DBConnection;
import com.campusconnect.model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * StudentDAO — Data Access Object.
 *
 * Responsibility: All SQL DML and DQL against the students table.
 * Demonstrates:
 *   • OOP — encapsulation of all DB logic in one class
 *   • JDBC — PreparedStatement to prevent SQL injection
 *   • SQL DML — INSERT, UPDATE, DELETE
 *   • SQL DQL — SELECT with WHERE, ORDER BY, LIKE
 */
public class StudentDAO {

    // ──────────────────────────────────────────
    //  CREATE — INSERT INTO students
    // ──────────────────────────────────────────

    /**
     * INSERT a new student record.
     * SQL DML: INSERT with RETURNING id
     *
     * @param student Student object to persist
     * @return generated id, or -1 on failure
     */
    public int addStudent(Student student) throws SQLException {
        // DML: INSERT
        String sql = "INSERT INTO students (name, email, phone, course, year, address) "
                + "VALUES (?, ?, ?, ?, ?, ?) RETURNING id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, student.getName());
            ps.setString(2, student.getEmail());
            ps.setString(3, student.getPhone());
            ps.setString(4, student.getCourse());
            ps.setInt   (5, student.getYear());
            ps.setString(6, student.getAddress());

            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("id");
        }
        return -1;
    }

    // ──────────────────────────────────────────
    //  READ — SELECT queries
    // ──────────────────────────────────────────

    /**
     * Fetch ALL students.
     * SQL DQL: SELECT * FROM students ORDER BY id
     */
    public List<Student> getAllStudents() throws SQLException {
        // DQL: SELECT all
        String sql = "SELECT * FROM students ORDER BY id DESC";
        List<Student> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             Statement  stmt = conn.createStatement();
             ResultSet  rs   = stmt.executeQuery(sql)) {

            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /**
     * Fetch a single student by primary key.
     * SQL DQL: SELECT with WHERE clause
     */
    public Student getStudentById(int id) throws SQLException {
        // DQL: SELECT with WHERE
        String sql = "SELECT * FROM students WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        }
        return null;
    }

    /**
     * Search students by name or email (case-insensitive).
     * SQL DQL: SELECT with ILIKE (PostgreSQL pattern match)
     */
    public List<Student> searchStudents(String query) throws SQLException {
        // DQL: SELECT with ILIKE for pattern search
        String sql = "SELECT * FROM students "
                + "WHERE name ILIKE ? OR email ILIKE ? "
                + "ORDER BY name";
        String pattern = "%" + query + "%";
        List<Student> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /**
     * Filter students by course and/or year.
     * SQL DQL: Dynamic WHERE with optional conditions
     */
    public List<Student> filterStudents(String course, Integer year) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM students WHERE 1=1");
        List<Object>  params = new ArrayList<>();

        if (course != null && !course.isEmpty()) {
            sql.append(" AND course = ?");
            params.add(course);
        }
        if (year != null && year > 0) {
            sql.append(" AND year = ?");
            params.add(year);
        }
        sql.append(" ORDER BY name");

        List<Student> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /**
     * Count stats for the dashboard.
     * SQL DQL: Aggregate functions COUNT, DISTINCT
     */
    public int[] getStats() throws SQLException {
        // Aggregate: COUNT all, COUNT DISTINCT courses, COUNT today
        String sql = "SELECT "
                + "  COUNT(*)                                          AS total, "
                + "  COUNT(DISTINCT course)                            AS courses, "
                + "  COUNT(*) FILTER (WHERE created_at::date = CURRENT_DATE) AS today "
                + "FROM students";

        try (Connection conn = DBConnection.getConnection();
             Statement  stmt = conn.createStatement();
             ResultSet  rs   = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return new int[]{
                        rs.getInt("total"),
                        rs.getInt("courses"),
                        rs.getInt("today")
                };
            }
        }
        return new int[]{0, 0, 0};
    }

    // ──────────────────────────────────────────
    //  UPDATE — UPDATE students
    // ──────────────────────────────────────────

    /**
     * Update an existing student record.
     * SQL DML: UPDATE with WHERE clause (safe: uses PreparedStatement)
     *
     * @return rows affected (1 = success, 0 = not found)
     */
    public int updateStudent(Student student) throws SQLException {
        // DML: UPDATE
        String sql = "UPDATE students "
                + "SET name = ?, email = ?, phone = ?, course = ?, year = ?, address = ? "
                + "WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, student.getName());
            ps.setString(2, student.getEmail());
            ps.setString(3, student.getPhone());
            ps.setString(4, student.getCourse());
            ps.setInt   (5, student.getYear());
            ps.setString(6, student.getAddress());
            ps.setInt   (7, student.getId());

            return ps.executeUpdate();
        }
    }

    // ──────────────────────────────────────────
    //  DELETE — DELETE FROM students
    // ──────────────────────────────────────────

    /**
     * Delete a student by ID.
     * SQL DML: DELETE with WHERE clause
     *
     * @return rows affected (1 = success, 0 = not found)
     */
    public int deleteStudent(int id) throws SQLException {
        // DML: DELETE
        String sql = "DELETE FROM students WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    // ──────────────────────────────────────────
    //  HELPER — map ResultSet row → Student
    // ──────────────────────────────────────────

    private Student mapRow(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt   ("id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("course"),
                rs.getInt   ("year"),
                rs.getString("address")
        );
    }
}
