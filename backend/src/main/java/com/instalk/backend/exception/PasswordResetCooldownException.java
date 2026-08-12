package com.instalk.backend.exception;

public class PasswordResetCooldownException extends RuntimeException {

    private final long remainingSeconds;

    public PasswordResetCooldownException(long remainingSeconds) {
        super("Vui lòng đợi " + remainingSeconds + " giây trước khi gửi lại yêu cầu");
        this.remainingSeconds = remainingSeconds;
    }

    public long getRemainingSeconds() {
        return remainingSeconds;
    }
}