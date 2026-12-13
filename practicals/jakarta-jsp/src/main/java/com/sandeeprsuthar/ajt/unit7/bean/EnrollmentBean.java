package com.sandeeprsuthar.ajt.unit7.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * J05 - Lab experiment 9: JavaBean for a short-term course enrollment form.
 * The JSP fills it with <jsp:setProperty property="*"/> and reads it with
 * <jsp:getProperty> and EL. Business rules (fee, discount, validation) live here.
 *
 * @author sandeeprsuthar
 */
public class EnrollmentBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;
    private String email;
    private String course;          // JAVA, PYTHON, WEB, CLOUD
    private String mode;            // ONLINE, CLASSROOM
    private int age;
    private boolean student;        // checkbox -> boolean property (isStudent)
    private String[] addons;        // multi-valued checkbox -> array property

    public EnrollmentBean() { }

    public String getName() { return name; }
    public void setName(String name) { this.name = name == null ? null : name.trim(); }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email == null ? null : email.trim(); }
    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }
    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public boolean isStudent() { return student; }
    public void setStudent(boolean student) { this.student = student; }
    public String[] getAddons() { return addons == null ? new String[0] : addons; }
    public void setAddons(String[] addons) { this.addons = addons; }

    // ---------- derived (read-only) properties ----------

    public String getCourseTitle() {
        if (course == null) return "-";
        switch (course) {
            case "JAVA": return "Full Stack Java (Spring Boot)";
            case "PYTHON": return "Python for Data Science";
            case "WEB": return "Modern Web Development";
            case "CLOUD": return "Cloud and DevOps";
            default: return "-";
        }
    }

    public int getBaseFee() {
        if (course == null) return 0;
        switch (course) {
            case "JAVA": return 18000;
            case "PYTHON": return 15000;
            case "WEB": return 12000;
            case "CLOUD": return 20000;
            default: return 0;
        }
    }

    public int getAddonFee() {
        int fee = 0;
        for (String a : getAddons()) fee += "CERT".equals(a) ? 1500 : "PROJECT".equals(a) ? 2500 : "PLACEMENT".equals(a) ? 3000 : 0;
        return fee;
    }

    public int getDiscount() {
        int d = 0;
        if (student) d += getBaseFee() * 20 / 100;            // 20% student discount
        if ("ONLINE".equals(mode)) d += 1000;                  // online learners save Rs. 1000
        return d;
    }

    public int getTotal() { return getBaseFee() + getAddonFee() - getDiscount(); }

    public List<String> getErrors() {
        List<String> e = new ArrayList<>();
        if (name == null || name.length() < 3) e.add("Name must have at least 3 letters");
        if (email == null || !email.matches("^[\\w.+-]+@[\\w-]+\\.[\\w.]+$")) e.add("Enter a valid email");
        if (getBaseFee() == 0) e.add("Choose a course");
        if (mode == null) e.add("Choose classroom or online");
        if (age < 15 || age > 60) e.add("Age must be 15-60");
        return e;
    }

    public boolean isValid() { return getErrors().isEmpty(); }

    public boolean hasAddon(String a) { return Arrays.asList(getAddons()).contains(a); }
}
