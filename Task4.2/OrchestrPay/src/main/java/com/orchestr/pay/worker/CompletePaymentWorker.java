package com.orchestr.pay.worker;

import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class CompletePaymentWorker extends BaseWorker {

  @JobWorker(type = "completePayment")
  public Map<String, Object> handle(final ActivatedJob job) {
    log(job, "COMPLETE_PAYMENT", "paymentId", "amount", "payerId", "counterpartyId");

    return Map.of(PAYMENT_STATUS_KEY, "COMPLETED");
  }
}
