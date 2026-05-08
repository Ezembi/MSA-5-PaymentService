package com.orchestr.pay.worker;

import io.camunda.zeebe.client.api.response.ActivatedJob;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class BaseWorker {
  protected static final String PAYMENT_STATUS_KEY = "paymentStatus";
  private final Logger logger = LoggerFactory.getLogger(getClass());

  protected void log(ActivatedJob job, String jobName, String... params) {
    Map<String, Object> variables = job.getVariablesAsMap();

    List<String> logParams = Arrays
        .stream(params)
        .map(p -> p + "=" + variables.get(p))
        .toList();

    logger.info("{}: {}", jobName, logParams);
  }
}
