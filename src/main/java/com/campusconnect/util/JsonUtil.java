package com.campusconnect.util;

import com.campusconnect.model.Student;

import java.io.BufferedReader;
import java.io.Reader;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * JsonUtil — Simple JSON serializer/deserializer for Student.
 *
 * Avoids adding Gson/Jackson dependency for a clean Core Java demo.
 * In a real project, use: new Gson().toJson(student)
 *
 * Demonstrates: String manipulation, StringBuilder, regex — Core Java skills.
 */
public class JsonUtil {

    /** Serialize Student → JSON string */
    public static String toJson(Student s) {
        return "{" +
                "\"id\":"      + s.getId()                      + "," +
                "\"name\":"    + quote(s.getName())              + "," +
                "\"email\":"   + quote(s.getEmail())             + "," +
                "\"phone\":"   + quote(s.getPhone())             + "," +
                "\"course\":"  + quote(s.getCourse())            + "," +
                "\"year\":"    + s.getYear()                     + "," +
                "\"address\":" + quote(s.getAddress())           +
                "}";
    }

    /** Serialize List<Student> → JSON array */
    public static String toJsonArray(List<Student> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            sb.append(toJson(list.get(i)));
            if (i < list.size() - 1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }

    /**
     * Deserialize JSON body → Student.
     * Reads raw JSON string and extracts fields with regex.
     * (Use Gson/Jackson in production for robustness.)
     */
    public static Student fromJson(Reader reader, Class<Student> clazz) throws java.io.IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(reader)) {
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
        }
        String json = sb.toString();

        Student s = new Student();
        s.setName   (extractString(json, "name"));
        s.setEmail  (extractString(json, "email"));
        s.setPhone  (extractString(json, "phone"));
        s.setCourse (extractString(json, "course"));
        s.setAddress(extractString(json, "address"));

        String yearStr = extractString(json, "year");
        if (yearStr != null && !yearStr.isEmpty()) {
            try { s.setYear(Integer.parseInt(yearStr)); } catch (NumberFormatException ignored) {}
        }
        return s;
    }

    // ---- Helpers ----

    private static String quote(String val) {
        if (val == null) return "null";
        return "\"" + val.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r") + "\"";
    }

    private static String extractString(String json, String key) {
        // Match "key": "value"  OR  "key": 123
        Pattern p = Pattern.compile("\"" + key + "\"\\s*:\\s*(?:\"([^\"]*)\"|([\\d]+))");
        Matcher m = p.matcher(json);
        if (m.find()) {
            return m.group(1) != null ? m.group(1) : m.group(2);
        }
        return "";
    }
}
