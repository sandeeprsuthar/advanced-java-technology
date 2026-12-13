package com.sandeeprsuthar.ajt.unit6.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Student account JavaBean (S06 registration, S07 login, S12 export, S17 API).
 *
 * @author sandeeprsuthar
 */
public class Student implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String enrollment, fullName, email, mobile, gender, branch, skills, role = "STUDENT";
    private int semester;
    private LocalDate dob;

    public Student() { }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getEnrollment() { return enrollment; }
    public void setEnrollment(String enrollment) { this.enrollment = enrollment == null ? null : enrollment.trim().toUpperCase(); }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName == null ? null : fullName.trim(); }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email == null ? null : email.trim().toLowerCase(); }
    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile == null ? null : mobile.trim(); }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }
    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public int getSemester() { return semester; }
    public void setSemester(int semester) { this.semester = semester; }
    public LocalDate getDob() { return dob; }
    public void setDob(LocalDate dob) { this.dob = dob; }

    public boolean isAdmin() { return "ADMIN".equals(role); }

    /** Field-level validation; returns field name -> message. */
    public Map<String, String> validate() {
        Map<String, String> e = new LinkedHashMap<>();
        if (enrollment == null || !enrollment.matches("\\d{2}[A-Z]{2}\\d{3}")) e.put("enrollment", "Enrollment must look like 22IT045");
        if (fullName == null || !fullName.matches("[A-Za-z .]{3,60}")) e.put("fullName", "Name: 3-60 letters");
        if (email == null || !email.matches("^[\\w.+-]+@[\\w-]+\\.[\\w.]+$")) e.put("email", "Enter a valid email");
        if (mobile == null || !mobile.matches("[6-9]\\d{9}")) e.put("mobile", "10-digit Indian mobile number");
        if (gender == null || !gender.matches("Male|Female|Other")) e.put("gender", "Select gender");
        if (branch == null || !branch.matches("IT|CE|EC|ME|CL")) e.put("branch", "Select branch");
        if (semester < 1 || semester > 8) e.put("semester", "Semester 1-8");
        if (dob == null) e.put("dob", "Enter date of birth");
        else if (dob.isAfter(LocalDate.now().minusYears(15))) e.put("dob", "You must be at least 15 years old");
        return e;
    }

    /** Map form used by the JSON API. */
    public Map<String, Object> toMap() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", id); m.put("enrollment", enrollment); m.put("fullName", fullName); m.put("email", email);
        m.put("branch", branch); m.put("semester", semester); m.put("skills", skills);
        return m;
    }
}
