package com.example.shep;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@Slf4j
@SpringBootApplication
public class ShepOptimizerApplication {

  public static void main(String[] args) {
    SpringApplication.run(ShepOptimizerApplication.class, args);
    log.info("Shep Optimizer started");
  }
}
