package com.example.dinereservepaymentservice.dto;

import com.example.dinereservepaymentservice.model.PaymentStatus;
import lombok.Data;

import java.util.UUID;

@Data
public class WebhookPayload {
  private String transactionId;
  private UUID paymentId;
  private PaymentStatus status;
}