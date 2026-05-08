package com.orchestr.pay.worker;

import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import org.springframework.stereotype.Component;

@Component
public class NotifyClientWorker extends BaseWorker {

  @JobWorker(type = "notifyClient")
  public void handle(final ActivatedJob job) {
    log(job, "NOTIFY_CLIENT", "paymentId", "amount", "payerId", "counterpartyId");
  }
}
