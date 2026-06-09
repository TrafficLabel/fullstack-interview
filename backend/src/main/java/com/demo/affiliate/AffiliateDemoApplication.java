package com.demo.affiliate;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class AffiliateDemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(AffiliateDemoApplication.class, args);
    }
}
