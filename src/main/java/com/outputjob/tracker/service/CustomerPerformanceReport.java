package com.outputjob.tracker.service;

import com.outputjob.tracker.entity.Customer;
import lombok.Data;
import java.time.LocalDate;

@Data
public class CustomerPerformanceReport {
    private Customer customer;
    private LocalDate startDate;
    private LocalDate endDate;
    private int totalJobs;
    private int completedJobs;
    private int errorJobs;
    private double onTimeDeliveryRate;
}
