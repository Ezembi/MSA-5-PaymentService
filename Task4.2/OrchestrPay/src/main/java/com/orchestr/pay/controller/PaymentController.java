package com.orchestr.pay.controller;

import io.camunda.zeebe.client.ZeebeClient;
import io.camunda.zeebe.client.api.response.ProcessInstanceEvent;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/payment")
public class PaymentController {

  private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);

  private final Random random = new Random();

  @Autowired
  private ZeebeClient zeebeClient;

  @PostMapping
  public ResponseEntity<Map<String, Object>> startPayment(@RequestBody Map<String, Object> request) {
    String paymentId = UUID.randomUUID().toString();

    Map<String, Object> variables = new HashMap<>();
    variables.put("paymentId", paymentId);
    variables.put("amount", request.getOrDefault("amount", random.nextInt(9999)));
    variables.put("payerId", request.getOrDefault("payerId", "user-" + random.nextInt(999)));
    variables.put("counterpartyId", request.getOrDefault("counterpartyId", "merchant-" + random.nextInt(999)));

    ProcessInstanceEvent event = zeebeClient.newCreateInstanceCommand()
        .bpmnProcessId("PAYMENT_PROCESS")
        .latestVersion()
        .variables(variables)
        .send()
        .join();

    Map<String, Object> response = new HashMap<>();
    response.put("processInstanceKey", event.getProcessInstanceKey());
    response.put("paymentId", paymentId);
    response.put("status", "STARTED");

    logger.info("> Start payment process instance with id {}", paymentId);

    return ResponseEntity.ok(response);
  }
}
