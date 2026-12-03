package com.tcet;

import java.io.Serializable;

/**
 * MVC Model class representing student marks and computed academic results (Exercise 10).
 */
public class StudentMarks implements Serializable {

    private String name;
    private String rollNo;
    private int subject1;
    private int subject2;
    private int subject3;
    private int total;
    private double percentage;
    private String grade;
    private String result;

    public StudentMarks() {
    }

    public StudentMarks(String name, String rollNo, int subject1, int subject2, int subject3) {
        this.name = name;
        this.rollNo = rollNo;
        this.subject1 = subject1;
        this.subject2 = subject2;
        this.subject3 = subject3;
        calculate();
    }

    /**
     * Computes total marks, percentage, grade, and PASS/FAIL status.
     */
    public void calculate() {
        this.total = this.subject1 + this.subject2 + this.subject3;
        this.percentage = this.total / 3.0;

        boolean allSubjectsPassed = this.subject1 >= 40 && this.subject2 >= 40 && this.subject3 >= 40;
        if (!allSubjectsPassed || this.percentage < 40.0) {
            this.result = "FAIL";
            this.grade = "Fail";
        } else {
            this.result = "PASS";
            if (this.percentage >= 75.0) {
                this.grade = "Distinction";
            } else if (this.percentage >= 60.0) {
                this.grade = "First Class";
            } else if (this.percentage >= 50.0) {
                this.grade = "Second Class";
            } else {
                this.grade = "Pass Class";
            }
        }
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRollNo() {
        return rollNo;
    }

    public void setRollNo(String rollNo) {
        this.rollNo = rollNo;
    }

    public int getSubject1() {
        return subject1;
    }

    public void setSubject1(int subject1) {
        this.subject1 = subject1;
    }

    public int getSubject2() {
        return subject2;
    }

    public void setSubject2(int subject2) {
        this.subject2 = subject2;
    }

    public int getSubject3() {
        return subject3;
    }

    public void setSubject3(int subject3) {
        this.subject3 = subject3;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public double getPercentage() {
        return percentage;
    }

    public void setPercentage(double percentage) {
        this.percentage = percentage;
    }

    public String getFormattedPercentage() {
        return String.format("%.2f", percentage);
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }
}
