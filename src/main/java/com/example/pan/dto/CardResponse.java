package com.example.pan.dto;

import java.time.Instant;

public record CardResponse(
    Long id,
    String cardholderName,
    String maskedPan,
    Instant createdAt
) {}
