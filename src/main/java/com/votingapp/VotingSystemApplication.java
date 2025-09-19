package com.votingapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan("com.votingapp") // ← Add this line
public class VotingSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(VotingSystemApplication.class, args);
    }
}