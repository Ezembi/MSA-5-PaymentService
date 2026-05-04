package com.orchestr.pay;

import io.camunda.zeebe.client.ZeebeClient;
import java.net.URI;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class OrchestrPayApplication {

  public static void main(String[] args) {
    SpringApplication.run(OrchestrPayApplication.class, args);
  }

  @Bean(destroyMethod = "close")
  public ZeebeClient zeebeClient(
      @Value("${zeebe.client.broker.grpcAddress:grpc://zeebe:26500}") String grpcAddress) {
    return ZeebeClient.newClientBuilder()
        .grpcAddress(URI.create(grpcAddress))
        .usePlaintext()
        .build();
  }
}
