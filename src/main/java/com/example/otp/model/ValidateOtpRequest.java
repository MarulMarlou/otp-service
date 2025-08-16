package com.example.otp.model;

import java.util.UUID;

public class ValidateOtpRequest {
    private UUID operationId;
    private String code;

    public ValidateOtpRequest() {}

    public UUID getOperationId() {
        return operationId;
    }

    public void setOperationId(UUID operationId) {
        this.operationId = operationId;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
