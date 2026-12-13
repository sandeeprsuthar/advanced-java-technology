package com.sandeeprsuthar.ajt.unit5.model;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * P01 / P03 / P04 - The MODEL in MVC, written as a JavaBean.
 *
 * JavaBean rules:
 *   1. public class with a public no-argument constructor
 *   2. private properties
 *   3. public getXxx()/setXxx() (isXxx() for boolean) following naming rules
 *   4. implements Serializable (so it can be stored in a session or sent over a network)
 *
 * Because of these rules, JSP (<jsp:useBean>, EL ${student.name}) and frameworks
 * can create and fill the bean automatically.
 *
 * @author sandeeprsuthar
 */
public class StudentBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String rollNo;
    private String name;
    private String email;
    private String branch;
    private double cgpa;

    public StudentBean() { }                                // required no-arg constructor

    public StudentBean(int id, String rollNo, String name, String email, String branch, double cgpa) {
        this.id = id; this.rollNo = rollNo; this.name = name; this.email = email; this.branch = branch; this.cgpa = cgpa;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getRollNo() { return rollNo; }
    public void setRollNo(String rollNo) { this.rollNo = rollNo == null ? null : rollNo.trim().toUpperCase(); }
    public String getName() { return name; }
    public void setName(String name) { this.name = name == null ? null : name.trim(); }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email == null ? null : email.trim().toLowerCase(); }
    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }
    public double getCgpa() { return cgpa; }
    public void setCgpa(double cgpa) { this.cgpa = cgpa; }

    /** Derived, read-only property: available in EL as ${student.grade}. */
    public String getGrade() {
        if (cgpa >= 9) return "O";
        if (cgpa >= 8) return "A+";
        if (cgpa >= 7) return "A";
        if (cgpa >= 6) return "B+";
        if (cgpa >= 5) return "B";
        return "F";
    }

    /** Business rule kept inside the model, not in the servlet or JSP. */
    public Map<String, String> validate() {
        Map<String, String> errors = new LinkedHashMap<>();
        if (rollNo == null || !rollNo.matches("\\d{2}[A-Z]{2}\\d{3}")) errors.put("rollNo", "Roll no must look like 22IT001");
        if (name == null || name.length() < 3) errors.put("name", "Name must have at least 3 letters");
        if (email == null || !email.matches("^[\\w.+-]+@[\\w-]+\\.[\\w.]+$")) errors.put("email", "Enter a valid email");
        if (branch == null || !branch.matches("IT|CE|EC|ME|CL")) errors.put("branch", "Choose a branch");
        if (cgpa < 0 || cgpa > 10) errors.put("cgpa", "CGPA must be between 0 and 10");
        return errors;
    }

    @Override
    public String toString() { return rollNo + " " + name + " (" + branch + ", " + cgpa + ")"; }
}
