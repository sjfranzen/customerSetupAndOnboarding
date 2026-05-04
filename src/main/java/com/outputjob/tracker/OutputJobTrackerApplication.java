package com.outputjob.tracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class OutputJobTrackerApplication {
    public static void main(String[] args) {
        SpringApplication.run(OutputJobTrackerApplication.class, args);
    }
}
