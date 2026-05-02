package com.example.dinereservepaymentservice.controller;

import com.example.dinereservepaymentservice.dto.PaymentRequest;
import com.example.dinereservepaymentservice.dto.WebhookPayload;
import com.example.dinereservepaymentservice.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

  private final PaymentService paymentService;

  @PostMapping("/initiate")
  public ResponseEntity<Map<String, String>> initiatePayment(@RequestBody PaymentRequest request) {
    return ResponseEntity.ok(paymentService.initiatePayment(request));
  }

  @PostMapping("/webhook/bank")
  public ResponseEntity<String> handleBankWebhook(@RequestBody WebhookPayload payload) {
    paymentService.processWebHook(payload);

    return ResponseEntity.ok("Webhook successfully received and processed");
  }
}
