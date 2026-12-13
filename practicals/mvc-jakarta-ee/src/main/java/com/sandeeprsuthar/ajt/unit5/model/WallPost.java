package com.sandeeprsuthar.ajt.unit5.model;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * P06 - A post on the comment wall.
 *
 * @author sandeeprsuthar
 */
public class WallPost implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String author;
    private String message;
    private Timestamp createdAt;

    public WallPost() { }

    public WallPost(int id, String author, String message, Timestamp createdAt) {
        this.id = id; this.author = author; this.message = message; this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
