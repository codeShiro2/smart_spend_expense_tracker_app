package com.github.codeShiro2.guvismartspend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableAsync
@EnableScheduling
public class SmartSpendApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartSpendApplication.class, args);
        System.out.println("=========================================");
        System.out.println(" SmartSpend Application Started");
        System.out.println(" http://localhost:8080");
        System.out.println("=========================================");
    }
}