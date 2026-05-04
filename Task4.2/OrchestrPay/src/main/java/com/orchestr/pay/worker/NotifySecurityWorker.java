package com.orchestr.pay.worker;

import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import org.springframework.stereotype.Component;

@Component
public class NotifySecurityWorker extends BaseWorker {

  @JobWorker(type = "notifySecurity")
  public void handle(final ActivatedJob job) {
    log(job, "NOTIFY_SECURITY", "paymentId", "amount", "payerId", "counterpartyId");
  }
}
