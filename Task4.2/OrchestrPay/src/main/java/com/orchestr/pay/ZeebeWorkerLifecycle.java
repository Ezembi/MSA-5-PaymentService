package com.orchestr.pay;

import com.orchestr.pay.worker.BlockPaymentWorker;
import com.orchestr.pay.worker.CompletePaymentWorker;
import com.orchestr.pay.worker.CreatePaymentWorker;
import com.orchestr.pay.worker.DebitAccountWorker;
import com.orchestr.pay.worker.FraudCheckWorker;
import com.orchestr.pay.worker.NotifyClientWorker;
import com.orchestr.pay.worker.NotifySecurityWorker;
import com.orchestr.pay.worker.RefundAccountWorker;
import com.orchestr.pay.worker.TransferToCounterpartyWorker;
import io.camunda.zeebe.client.ZeebeClient;
import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.client.api.worker.JobWorker;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

// spring-zeebe-starter autoconfiguration не обрабатывает @JobWorker в Spring Boot 4.x,
// поэтому подписки на типы задач открываются здесь явно через ZeebeClient.newWorker().
@Component
public class ZeebeWorkerLifecycle implements SmartLifecycle {

  private static final Logger log = LoggerFactory.getLogger(ZeebeWorkerLifecycle.class);

  private final ZeebeClient zeebeClient;
  private final CreatePaymentWorker createPaymentWorker;
  private final DebitAccountWorker debitAccountWorker;
  private final FraudCheckWorker fraudCheckWorker;
  private final TransferToCounterpartyWorker transferToCounterpartyWorker;
  private final CompletePaymentWorker completePaymentWorker;
  private final BlockPaymentWorker blockPaymentWorker;
  private final RefundAccountWorker refundAccountWorker;
  private final NotifyClientWorker notifyClientWorker;
  private final NotifySecurityWorker notifySecurityWorker;

  private final List<JobWorker> openWorkers = new ArrayList<>();
  private volatile boolean running = false;

  public ZeebeWorkerLifecycle(
      ZeebeClient zeebeClient,
      CreatePaymentWorker createPaymentWorker,
      DebitAccountWorker debitAccountWorker,
      FraudCheckWorker fraudCheckWorker,
      TransferToCounterpartyWorker transferToCounterpartyWorker,
      CompletePaymentWorker completePaymentWorker,
      BlockPaymentWorker blockPaymentWorker,
      RefundAccountWorker refundAccountWorker,
      NotifyClientWorker notifyClientWorker,
      NotifySecurityWorker notifySecurityWorker
  ) {
    this.zeebeClient = zeebeClient;
    this.createPaymentWorker = createPaymentWorker;
    this.debitAccountWorker = debitAccountWorker;
    this.fraudCheckWorker = fraudCheckWorker;
    this.transferToCounterpartyWorker = transferToCounterpartyWorker;
    this.completePaymentWorker = completePaymentWorker;
    this.blockPaymentWorker = blockPaymentWorker;
    this.refundAccountWorker = refundAccountWorker;
    this.notifyClientWorker = notifyClientWorker;
    this.notifySecurityWorker = notifySecurityWorker;
  }

  @Override
  public void start() {
    openWorkers.add(subscribeWithVars("createPayment", createPaymentWorker::handle));
    openWorkers.add(subscribeWithVars("debitAccount", debitAccountWorker::handle));
    openWorkers.add(subscribeWithVars("fraudCheck", fraudCheckWorker::handle));
    openWorkers.add(subscribeWithVars("transferToCounterparty", transferToCounterpartyWorker::handle));
    openWorkers.add(subscribeWithVars("completePayment", completePaymentWorker::handle));
    openWorkers.add(subscribeWithVars("blockPayment", blockPaymentWorker::handle));
    openWorkers.add(subscribeWithVars("refundAccount", refundAccountWorker::handle));
    openWorkers.add(subscribeVoid("notifyClient", notifyClientWorker::handle));
    openWorkers.add(subscribeVoid("notifySecurity", notifySecurityWorker::handle));
    log.info("Opened {} Zeebe job workers", openWorkers.size());
    running = true;
  }

  @Override
  public void stop() {
    openWorkers.forEach(JobWorker::close);
    openWorkers.clear();
    running = false;
  }

  @Override
  public boolean isRunning() {
    return running;
  }

  private JobWorker subscribeWithVars(String jobType, Function<ActivatedJob, Map<String, Object>> handler) {
    log.info("Opening job worker [{}]", jobType);
    return zeebeClient.newWorker()
        .jobType(jobType)
        .handler((client, job) -> {
          Map<String, Object> vars = handler.apply(job);
          client.newCompleteCommand(job.getKey()).variables(vars).send().join();
        })
        .open();
  }

  private JobWorker subscribeVoid(String jobType, Consumer<ActivatedJob> handler) {
    log.info("Opening job worker [{}]", jobType);
    return zeebeClient.newWorker()
        .jobType(jobType)
        .handler((client, job) -> {
          handler.accept(job);
          client.newCompleteCommand(job.getKey()).send().join();
        })
        .open();
  }
}
