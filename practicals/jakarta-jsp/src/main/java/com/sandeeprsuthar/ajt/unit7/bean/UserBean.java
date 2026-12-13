package com.sandeeprsuthar.ajt.unit7.bean;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * J13 - Model for the profile editor (lab experiment 10).
 *
 * @author sandeeprsuthar
 */
public class UserBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String username, fullName, email, phone, city, bio;
    private Timestamp updatedAt;

    public UserBean() { }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = trim(fullName); }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email == null ? null : email.trim().toLowerCase(); }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = trim(phone); }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = trim(city); }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = trim(bio); }
    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    public String getRole() { return "STUDENT"; }

    /** Initials for the avatar circle, e.g. "SS". */
    public String getInitials() {
        if (fullName == null || fullName.isEmpty()) return "?";
        String[] p = fullName.split("\\s+");
        return (p[0].substring(0, 1) + (p.length > 1 ? p[p.length - 1].substring(0, 1) : "")).toUpperCase();
    }

    /** Percentage of optional fields filled in, shown as a progress bar. */
    public int getCompleteness() {
        int filled = 2;                                    // name and email are required
        if (phone != null && !phone.isEmpty()) filled++;
        if (city != null && !city.isEmpty()) filled++;
        if (bio != null && !bio.isEmpty()) filled++;
        return filled * 20;
    }

    public Map<String, String> validate() {
        Map<String, String> e = new LinkedHashMap<>();
        if (fullName == null || !fullName.matches("[A-Za-z .]{3,60}")) e.put("fullName", "3-60 letters, spaces or dots");
        if (email == null || !email.matches("^[\\w.+-]+@[\\w-]+\\.[\\w.]+$")) e.put("email", "Enter a valid email");
        if (phone != null && !phone.isEmpty() && !phone.matches("[6-9]\\d{9}")) e.put("phone", "10-digit mobile number");
        if (city != null && city.length() > 40) e.put("city", "At most 40 characters");
        if (bio != null && bio.length() > 300) e.put("bio", "At most 300 characters");
        return e;
    }

    private static String trim(String s) { return s == null ? null : s.trim(); }
}
