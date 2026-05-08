package com.orchestr.pay.worker;

import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class FraudCheckWorker extends BaseWorker {

  @JobWorker(type = "fraudCheck")
  public Map<String, Object> handle(final ActivatedJob job) {
    String payerId = (String) job.getVariablesAsMap().get("payerId");

    String fraudResult;
    if ("terrorist".equals(payerId)) {
      fraudResult = "REJECT";
    } else if ("scammer".equals(payerId)) {
      fraudResult = "MANUAL_CHECK";
    } else {
      fraudResult = "APPROVE";
    }

    log(job, "FRAUD_CHECK(" + fraudResult + ")", "paymentId", "amount", "payerId", "counterpartyId");

    return Map.of(
        "fraudResult", fraudResult,
        PAYMENT_STATUS_KEY, "FRAUD_CHECK"
    );
  }
}
