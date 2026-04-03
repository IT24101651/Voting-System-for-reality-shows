package com.votingSys;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class VotingSysApplication {

    public static void main(String[] args) {
        SpringApplication.run(VotingSysApplication.class, args);
    }
}
