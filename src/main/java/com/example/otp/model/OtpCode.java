package com.example.otp.model;

import java.time.Instant;
import java.util.UUID;

public class OtpCode {
    private Integer id;
    private UUID operationId;
    private Integer userId;
    private String code;
    private Instant createdAt;
    private Instant expiresAt;
    private Status status;

    public enum Status { ACTIVE, USED, EXPIRED }

    public OtpCode() {}

    public OtpCode(UUID operationId, Integer userId, String code, Instant createdAt, Instant expiresAt, Status status) {
        this.operationId = operationId;
        this.userId = userId;
        this.code = code;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.status = status;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public UUID getOperationId() {
        return operationId;
    }

    public void setOperationId(UUID operationId) {
        this.operationId = operationId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "OtpCode{" +
                "id=" + id +
                ", operationId=" + operationId +
                ", userId=" + userId +
                ", code='" + code + '\'' +
                ", createdAt=" + createdAt +
                ", expiresAt=" + expiresAt +
                ", status=" + status +
                '}';
    }
}
