package com.example.dinereservepaymentservice.dto;

import lombok.Data;

import java.util.UUID;

@Data
public class PaymentRequest {
  private UUID reservationId;
  private UUID userId;
}
