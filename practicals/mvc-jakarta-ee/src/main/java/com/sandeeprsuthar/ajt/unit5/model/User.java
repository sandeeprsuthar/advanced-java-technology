package com.sandeeprsuthar.ajt.unit5.model;

import java.io.Serializable;

/**
 * P07 / P08 - Logged-in user, stored in the HttpSession under the name "user".
 * The password hash is never stored in the session.
 *
 * @author sandeeprsuthar
 */
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String username;
    private String fullName;
    private String email;
    private String role;               // USER, AGENT or ADMIN

    public User() { }

    public User(int id, String username, String fullName, String email, String role) {
        this.id = id; this.username = username; this.fullName = fullName; this.email = email; this.role = role;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isAdmin() { return "ADMIN".equals(role); }
    public boolean isAgent() { return "AGENT".equals(role) || isAdmin(); }
}
