package com.example.dinereservepaymentservice.service;

import com.example.dinereservepaymentservice.dto.PaymentRequest;
import com.example.dinereservepaymentservice.dto.WebhookPayload;
import com.example.dinereservepaymentservice.model.Payment;
import com.example.dinereservepaymentservice.model.PaymentStatus;
import com.example.dinereservepaymentservice.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

  private final PaymentRepository paymentRepository;
  private final KafkaTemplate<String, Object> kafkaTemplate;

  @Transactional
  public Map<String, String> initiatePayment(PaymentRequest request) {

    BigDecimal fixedDepositAmount = new BigDecimal("20.00");

    Payment payment = Payment.builder()
        .reservationId(request.getReservationId())
        .userId(request.getUserId())
        .amount(fixedDepositAmount)
        .currency("AZN")
        .status(PaymentStatus.PENDING)
        .build();

    paymentRepository.save(payment);
    log.info("Yeni gözləyən ödəniş yaradıldı. Məbləğ: 20 AZN. ID: {}", payment.getId());

    Map<String, String> response = new HashMap<>();
    response.put("paymentId", payment.getId().toString());
    response.put("amount", "20.00 AZN");
    response.put("message", "Rezervasiyanı təsdiqləmək üçün 20 AZN depozit ödənilməlidir.");
    response.put("checkoutUrl", "https://mock-bank.com/checkout/" + payment.getId());

    return response;
  }

  // 2. ADDIM: BANK BİZƏ ARXA PLANDA XƏBƏR VERİR (WEBHOOK)
  @Transactional
  public void processWebHook(WebhookPayload payload) {

    Payment payment = paymentRepository.findById(payload.getPaymentId())
        .orElseThrow(() -> new RuntimeException("Ödəniş tapılmadı!"));

    if (payment.getStatus() == PaymentStatus.SUCCESS) {
      log.info("Bu ödəniş artıq təsdiqlənib.");
      return;
    }

    if (PaymentStatus.SUCCESS.equals(payload.getStatus())) {
      payment.setStatus(PaymentStatus.SUCCESS);
      payment.setTransactionId(payload.getTransactionId());
      paymentRepository.save(payment);

      log.info("Ödəniş uğurla keçdi! Kafkaya mesaj atılır. Rezervasiya ID: {}", payment.getReservationId());

      kafkaTemplate.send("payment-events-topic", createPaymentEvent(payment));

    } else {
      payment.setStatus(PaymentStatus.FAILED);
      paymentRepository.save(payment);
      log.error("Ödəniş uğursuz oldu!");
    }
  }

  private Map<String, Object> createPaymentEvent(Payment payment) {
    Map<String, Object> event = new HashMap<>();
    event.put("reservationId", payment.getReservationId());
    event.put("paymentId", payment.getId());
    event.put("status", payment.getStatus().toString());
    return event;
  }
}
