package com.rentnow.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class RentNowApplication {

    public static void main(String[] args) {
        SpringApplication.run(RentNowApplication.class, args);
    }
}
