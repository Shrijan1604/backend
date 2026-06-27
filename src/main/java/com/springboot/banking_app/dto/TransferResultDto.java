package com.springboot.banking_app.dto;

public record TransferResultDto(
        String message,
        String paymentStatus,
        String paymentMessage,
        String notificationStatus
) {
}
