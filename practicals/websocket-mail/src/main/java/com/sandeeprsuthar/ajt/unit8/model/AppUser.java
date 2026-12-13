package com.sandeeprsuthar.ajt.unit8.model;

import java.io.Serializable;

/**
 * M03/M04 - A registered user (stored in the HttpSession after login).
 *
 * @author sandeeprsuthar
 */
public class AppUser implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String fullName, email, passwordHash;
    private boolean verified;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }

    /** A chat-friendly name: first name, letters and digits only (used to pre-fill W03). */
    public String getChatName() {
        String first = fullName == null ? "user" : fullName.trim().split("\\s+")[0].replaceAll("[^A-Za-z0-9_]", "");
        return first.length() < 3 ? "user" + id : first.length() > 15 ? first.substring(0, 15) : first;
    }
}
