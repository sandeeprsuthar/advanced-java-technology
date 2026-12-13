package com.sandeeprsuthar.ajt.unit5.model;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * P08 - Help-desk ticket JavaBean.
 *
 * @author sandeeprsuthar
 */
public class Ticket implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String title;
    private String description;
    private String category;        // BILLING, TECHNICAL, ACCOUNT, OTHER
    private String priority;        // LOW, MEDIUM, HIGH, CRITICAL
    private String status = "OPEN"; // OPEN, IN_PROGRESS, RESOLVED, CLOSED
    private String raisedBy;
    private String assignedTo;
    private int slaHours;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public Ticket() { }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRaisedBy() { return raisedBy; }
    public void setRaisedBy(String raisedBy) { this.raisedBy = raisedBy; }
    public String getAssignedTo() { return assignedTo; }
    public void setAssignedTo(String assignedTo) { this.assignedTo = assignedTo; }
    public int getSlaHours() { return slaHours; }
    public void setSlaHours(int slaHours) { this.slaHours = slaHours; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    /** True when an open ticket has been waiting longer than its SLA. */
    public boolean isOverdue() {
        if (createdAt == null || slaHours <= 0 || "RESOLVED".equals(status) || "CLOSED".equals(status)) return false;
        long ageHours = (System.currentTimeMillis() - createdAt.getTime()) / 3_600_000L;
        return ageHours > slaHours;
    }
}
