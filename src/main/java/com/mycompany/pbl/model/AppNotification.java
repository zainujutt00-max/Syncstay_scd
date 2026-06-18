package com.mycompany.pbl.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "notifications")
public class AppNotification {
    public enum Type { INFO, REQUEST, ROOMMATE, ROOM, PAYMENT, ROOM_ASSIGNED, PAYMENT_CONFIRMED, ROOMMATE_MATCHED, REQUEST_RECEIVED }

    @Id
    @Column(name = "notification_id", length = 128)
    private String id;

    private String title;
    private String message;

    @Enumerated(EnumType.STRING)
    private Type type;

    private String targetUserId;
    private LocalDateTime timestamp;

    @Column(name = "is_read", nullable = false)
    private boolean read;

    protected AppNotification() {
        this.read = false;
        this.timestamp = LocalDateTime.now();
    }

    public AppNotification(String message, Type type, String targetUserId) {
        this(null, message, type, targetUserId);
    }

    public AppNotification(String title, String message, Type type, String targetUserId) {
        this.id = "N-" + System.currentTimeMillis();
        this.title = title != null ? title : "SyncStay";
        this.message = message;
        this.type = type;
        this.targetUserId = targetUserId;
        this.timestamp = LocalDateTime.now();
        this.read = false;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Type getType() { return type; }
    public void setType(Type type) { this.type = type; }
    public String getTargetUserId() { return targetUserId; }
    public void setTargetUserId(String targetUserId) { this.targetUserId = targetUserId; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    public String getCreatedAt() {
        return timestamp != null
                ? timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                : "";
    }
    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }
}
