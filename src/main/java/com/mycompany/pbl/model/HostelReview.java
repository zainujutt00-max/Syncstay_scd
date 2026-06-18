package com.mycompany.pbl.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "hostel_reviews")
public class HostelReview {

    @Id
    @Column(name = "review_id", length = 128)
    private String id;

    private String studentId;
    private String studentName;
    private String hostelId;
    private String hostelName;
    private int rating;
    private String comment;
    private LocalDateTime createdAt;

    protected HostelReview() {
        this.createdAt = LocalDateTime.now();
    }

    public HostelReview(String studentId, String studentName, String hostelId, String hostelName, int rating, String comment) {
        this.id = "REV-" + System.currentTimeMillis();
        this.studentId = studentId;
        this.studentName = studentName;
        this.hostelId = hostelId;
        this.hostelName = hostelName;
        this.rating = Math.max(1, Math.min(5, rating));
        this.comment = comment;
        this.createdAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getHostelId() { return hostelId; }
    public void setHostelId(String hostelId) { this.hostelId = hostelId; }
    public String getHostelName() { return hostelName; }
    public void setHostelName(String hostelName) { this.hostelName = hostelName; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
