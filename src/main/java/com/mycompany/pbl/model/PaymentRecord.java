package com.mycompany.pbl.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "payments")
public class PaymentRecord {

    public enum Status { PENDING, PAID, FAILED, CONFIRMED }
    public enum Kind { STUDENT_ROOM, WARDEN_HOSTEL }

    @Id
    @Column(name = "payment_id", length = 128)
    private String paymentId;

    private String userId;
    private String roomId;
    private String paymentMethod;
    private double amount;

    @Enumerated(EnumType.STRING)
    private Status status;

    private LocalDateTime timestamp;

    @Column(name = "card_last4_digits", length = 8)
    private String cardLast4Digits;

    @Enumerated(EnumType.STRING)
    private Kind kind;

    private String hostelId;
    private double adminShare;
    private double ownerShare;
    private String ownerId;

    @Column(name = "fee_month", length = 7)
    private String feeMonth;

    protected PaymentRecord() {
        this.status = Status.PENDING;
        this.timestamp = LocalDateTime.now();
    }

    public PaymentRecord(String userId, double amount, Kind kind) {
        this.paymentId = "PAY-" + System.currentTimeMillis();
        this.userId = userId;
        this.amount = amount;
        this.kind = kind;
        this.status = Status.PENDING;
        this.timestamp = LocalDateTime.now();
    }

    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    public String getCardLast4Digits() { return cardLast4Digits; }
    public void setCardLast4Digits(String cardLast4Digits) { this.cardLast4Digits = cardLast4Digits; }
    public Kind getKind() { return kind; }
    public void setKind(Kind kind) { this.kind = kind; }
    public String getHostelId() { return hostelId; }
    public void setHostelId(String hostelId) { this.hostelId = hostelId; }
    public double getAdminShare() { return adminShare; }
    public void setAdminShare(double adminShare) { this.adminShare = adminShare; }
    public double getOwnerShare() { return ownerShare; }
    public void setOwnerShare(double ownerShare) { this.ownerShare = ownerShare; }
    public String getOwnerId() { return ownerId; }
    public void setOwnerId(String ownerId) { this.ownerId = ownerId; }
    public String getFeeMonth() { return feeMonth; }
    public void setFeeMonth(String feeMonth) { this.feeMonth = feeMonth; }
}
