package com.campusconnect.servlet;

import com.campusconnect.dao.StudentDAO;
import com.campusconnect.model.Student;
import com.campusconnect.util.JsonUtil;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jakarta.servlet.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/api/students/*")
public class StudentServlet extends HttpServlet {

    private final StudentDAO dao = new StudentDAO();

    private PrintWriter jsonWriter(HttpServletResponse res) throws IOException {
        res.setContentType("application/json;charset=UTF-8");
        res.setHeader("Access-Control-Allow-Origin", "*");
        return res.getWriter();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws IOException {

        String pathInfo = req.getPathInfo();
        PrintWriter out = jsonWriter(res);

        try {
            if ("/stats".equals(pathInfo)) {
                int[] stats = dao.getStats();
                out.print("{\"total\":" + stats[0]
                        + ",\"courses\":" + stats[1]
                        + ",\"today\":" + stats[2] + "}");
                return;
            }

            if (pathInfo != null && pathInfo.length() > 1) {
                int id = Integer.parseInt(pathInfo.substring(1));
                Student s = dao.getStudentById(id);
                if (s == null) {
                    res.setStatus(404);
                    out.print("{\"message\":\"Student not found\"}");
                } else {
                    out.print(JsonUtil.toJson(s));
                }
                return;
            }

            String search = req.getParameter("search");
            String course = req.getParameter("course");
            String yearP  = req.getParameter("year");

            List<Student> list;
            if (search != null && !search.isEmpty()) {
                list = dao.searchStudents(search);
            } else if ((course != null && !course.isEmpty()) || yearP != null) {
                Integer year = (yearP != null) ? Integer.parseInt(yearP) : null;
                list = dao.filterStudents(course, year);
            } else {
                list = dao.getAllStudents();
            }

            out.print(JsonUtil.toJsonArray(list));

        } catch (SQLException e) {
            res.setStatus(500);
            out.print("{\"message\":\"Database error: " + e.getMessage() + "\"}");
        } catch (NumberFormatException e) {
            res.setStatus(400);
            out.print("{\"message\":\"Invalid ID format\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws IOException {

        PrintWriter out = jsonWriter(res);

        try {
            Student student = JsonUtil.fromJson(req.getReader(), Student.class);

            if (!student.isValid()) {
                res.setStatus(400);
                out.print("{\"message\":\"Invalid student data. Name, email, course and year are required.\"}");
                return;
            }

            int generatedId = dao.addStudent(student);
            if (generatedId > 0) {
                res.setStatus(201);
                out.print("{\"message\":\"Student added\",\"id\":" + generatedId + "}");
            } else {
                res.setStatus(500);
                out.print("{\"message\":\"Failed to insert student\"}");
            }

        } catch (SQLException e) {
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
                res.setStatus(409);
                out.print("{\"message\":\"Email already exists\"}");
            } else {
                res.setStatus(500);
                out.print("{\"message\":\"Database error: " + e.getMessage() + "\"}");
            }
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse res)
            throws IOException {

        String pathInfo = req.getPathInfo();
        PrintWriter out = jsonWriter(res);

        if (pathInfo == null || pathInfo.length() <= 1) {
            res.setStatus(400);
            out.print("{\"message\":\"Student ID required in URL\"}");
            return;
        }

        try {
            int id = Integer.parseInt(pathInfo.substring(1));
            Student student = JsonUtil.fromJson(req.getReader(), Student.class);
            student.setId(id);

            if (!student.isValid()) {
                res.setStatus(400);
                out.print("{\"message\":\"Invalid student data\"}");
                return;
            }

            int rows = dao.updateStudent(student);
            if (rows > 0) {
                out.print("{\"message\":\"Student updated successfully\"}");
            } else {
                res.setStatus(404);
                out.print("{\"message\":\"Student not found\"}");
            }

        } catch (SQLException e) {
            res.setStatus(500);
            out.print("{\"message\":\"Database error: " + e.getMessage() + "\"}");
        } catch (NumberFormatException e) {
            res.setStatus(400);
            out.print("{\"message\":\"Invalid ID format\"}");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse res)
            throws IOException {

        String pathInfo = req.getPathInfo();
        PrintWriter out = jsonWriter(res);

        if (pathInfo == null || pathInfo.length() <= 1) {
            res.setStatus(400);
            out.print("{\"message\":\"Student ID required in URL\"}");
            return;
        }

        try {
            int id   = Integer.parseInt(pathInfo.substring(1));
            int rows = dao.deleteStudent(id);

            if (rows > 0) {
                out.print("{\"message\":\"Student deleted successfully\"}");
            } else {
                res.setStatus(404);
                out.print("{\"message\":\"Student not found\"}");
            }

        } catch (SQLException e) {
            res.setStatus(500);
            out.print("{\"message\":\"Database error: " + e.getMessage() + "\"}");
        } catch (NumberFormatException e) {
            res.setStatus(400);
            out.print("{\"message\":\"Invalid ID format\"}");
        }
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse res) {
        res.setHeader("Access-Control-Allow-Origin",  "*");
        res.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        res.setHeader("Access-Control-Allow-Headers", "Content-Type");
        res.setStatus(200);
    }
}