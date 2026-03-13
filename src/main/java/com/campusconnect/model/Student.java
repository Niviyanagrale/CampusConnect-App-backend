package com.campusconnect.model;

/**
 * Student entity — represents a student record in the database.
 * Demonstrates OOP: encapsulation via private fields + getters/setters.
 */
public class Student {

    private int    id;
    private String name;
    private String email;
    private String phone;
    private String course;
    private int    year;
    private String address;

    // ---- Constructors ----

    public Student() {}

    public Student(String name, String email, String phone,
                   String course, int year, String address) {
        this.name    = name;
        this.email   = email;
        this.phone   = phone;
        this.course  = course;
        this.year    = year;
        this.address = address;
    }

    public Student(int id, String name, String email, String phone,
                   String course, int year, String address) {
        this(name, email, phone, course, year, address);
        this.id = id;
    }

    // ---- Getters & Setters ----

    public int getId()               { return id; }
    public void setId(int id)        { this.id = id; }

    public String getName()          { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail()              { return email; }
    public void setEmail(String email)    { this.email = email; }

    public String getPhone()              { return phone; }
    public void setPhone(String phone)    { this.phone = phone; }

    public String getCourse()             { return course; }
    public void setCourse(String course)  { this.course = course; }

    public int getYear()                  { return year; }
    public void setYear(int year)         { this.year = year; }

    public String getAddress()               { return address; }
    public void setAddress(String address)   { this.address = address; }

    // ---- Validation helper ----

    /**
     * Basic field validation before DB insert.
     * Demonstrates encapsulation — logic lives in the model.
     */
    public boolean isValid() {
        return name   != null && !name.trim().isEmpty()  &&
                email  != null && !email.trim().isEmpty() &&
                course != null && !course.trim().isEmpty() &&
                year   >= 1    && year <= 6;
    }

    @Override
    public String toString() {
        return "Student{id=" + id +
                ", name='"    + name   + '\'' +
                ", email='"   + email  + '\'' +
                ", course='"  + course + '\'' +
                ", year="     + year   + '}';
    }
}
