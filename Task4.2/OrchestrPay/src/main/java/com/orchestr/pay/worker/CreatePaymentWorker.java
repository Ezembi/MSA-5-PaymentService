package com.orchestr.pay.worker;

import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class CreatePaymentWorker extends BaseWorker {

  @JobWorker(type = "createPayment")
  public Map<String, Object> handle(final ActivatedJob job) {
    log(job, "CREATE_PAYMENT", "paymentId", "amount", "payerId", "counterpartyId");

    return Map.of(PAYMENT_STATUS_KEY, "PENDING");
  }

}
