package com.orchestr.pay.worker;

import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class DebitAccountWorker extends BaseWorker {

  @JobWorker(type = "debitAccount")
  public Map<String, Object> handle(final ActivatedJob job) {
    log(job, "DEBIT_ACCOUNT", "paymentId", "amount", "payerId", "counterpartyId");

    return Map.of(PAYMENT_STATUS_KEY, "PENDING");
  }
}
