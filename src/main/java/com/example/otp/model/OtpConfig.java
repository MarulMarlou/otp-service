package com.example.otp.model;

public class OtpConfig {
    private int id;             // всегда =1
    private int codeLength;
    private int ttlSeconds;

    public OtpConfig() {}

    public OtpConfig(int codeLength, int ttlSeconds) {
        this.id = 1;
        this.codeLength = codeLength;
        this.ttlSeconds = ttlSeconds;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCodeLength() {
        return codeLength;
    }

    public void setCodeLength(int codeLength) {
        this.codeLength = codeLength;
    }

    public int getTtlSeconds() {
        return ttlSeconds;
    }

    public void setTtlSeconds(int ttlSeconds) {
        this.ttlSeconds = ttlSeconds;
    }

    @Override
    public String toString() {
        return "OtpConfig{" +
                "id=" + id +
                ", codeLength=" + codeLength +
                ", ttlSeconds=" + ttlSeconds +
                '}';
    }
}
