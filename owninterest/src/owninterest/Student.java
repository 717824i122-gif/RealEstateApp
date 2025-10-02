package owninterest;
import java.util.*;
import java.util.stream.Collectors;

class Student {
    private int rollNo;
    private String name;
    private int year;
    private double cgpa;

    // Constructor
    public Student(int rollNo, String name, int year, double cgpa) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        this.rollNo = rollNo;
        this.name = name;
        this.year = year;
        this.cgpa = cgpa;
    }

    // Getters
    public int getRollNo() {
        return rollNo;
    }

    public String getName() {
        return name;
    }

    public int getYear() {
        return year;
    }

    public double getCgpa() {
        return cgpa;
    }

    // Setters
    public void setYear(int year) {
        this.year = year;
    }

    public void setCgpa(double cgpa) {
        this.cgpa = cgpa;
    }

    // toString
    @Override
    public String toString() {
        return "Student [RollNo=" + rollNo + ", Name=" + name +
                ", Year=" + year + ", CGPA=" + cgpa + "]";
    }

    // equals and hashCode to prevent duplicate rollNo
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Student)) return false;
        Student s = (Student) obj;
        return this.rollNo == s.rollNo;  // uniqueness by rollNo
    }

    @Override
    public int hashCode() {
        return Objects.hash(rollNo);
    }
}

