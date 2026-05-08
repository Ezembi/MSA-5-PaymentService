package com.orchestr.pay.worker;

import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class TransferToCounterpartyWorker extends BaseWorker {

  @JobWorker(type = "transferToCounterparty")
  public Map<String, Object> handle(final ActivatedJob job) {
    log(job, "TRANSFER_TO_COUNTERPARTY", "paymentId", "amount", "payerId", "counterpartyId");
    return Map.of(PAYMENT_STATUS_KEY, "TRANSFER_TO_COUNTERPARTY");
  }
}
