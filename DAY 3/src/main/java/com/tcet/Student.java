package com.tcet;

import java.io.Serializable;

/**
 * Student JavaBean used for JSP action tags and JSTL iteration exercises.
 */
public class Student implements Serializable {

    private int rollNo;
    private String name;
    private String department;
    private String semester;
    private double cgpa;

    public Student() {
    }

    public Student(int rollNo, String name, String department, String semester, double cgpa) {
        this.rollNo = rollNo;
        this.name = name;
        this.department = department;
        this.semester = semester;
        this.cgpa = cgpa;
    }

    public int getRollNo() {
        return rollNo;
    }

    public void setRollNo(int rollNo) {
        this.rollNo = rollNo;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public double getCgpa() {
        return cgpa;
    }

    public void setCgpa(double cgpa) {
        this.cgpa = cgpa;
    }
}
