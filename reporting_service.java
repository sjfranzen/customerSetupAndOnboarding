// ReportingService.java
package com.outputjob.tracker.service;

import com.outputjob.tracker.entity.JobExecution;
import com.outputjob.tracker.entity.JobStatus;
import com.outputjob.tracker.repository.JobExecutionRepository;
import com.outputjob.tracker.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportingService {
    
    @Autowired
    private JobExecutionRepository jobExecutionRepository;
    
    @Autowired
    private CustomerRepository customerRepository;
    
    /**
     * Generate daily summary report
     */
    public DailySummary generateDailySummary(LocalDate date) {
        List<JobExecution> executions = jobExecutionRepository.findByExecutionDate(date);
        
        DailySummary summary = new DailySummary();
        summary.setDate(date);
        summary.setTotalJobs(executions.size());
        
        int completed = 0;
        int inProgress = 0;
        int pending = 0;
        int errors = 0;
        int lateFiles = 0;
        int onTimeCount = 0;
        double totalProcessingTime = 0;
        int processedCount = 0;
        
        for (JobExecution execution : executions) {
            switch (execution.getStatus()) {
                case COMPLETED:
                    completed++;
                    if (execution.getFileReceivedAt() != null) {
                        long hours = ChronoUnit.HOURS.between(
                            execution.getFileReceivedAt(), 
                            execution.getUpdatedAt()
                        );
                        totalProcessingTime += hours;
                        processedCount++;
                        
                        // Check if completed within SLA
                        int slaHours = execution.getJob().getServiceLevel().getSlaHours();
                        if (hours <= slaHours) {
                            onTimeCount++;
                        }
                    }
                    break;
                case RECEIVED:
                case PROCESSING:
                case PRINTED:
                case SHIPPED:
                    inProgress++;
                    break;
                case PENDING:
                    pending++;
                    // Check if file is late
                    if (execution.getJob().getExpectedTime() != null) {
                        LocalDateTime expected = LocalDateTime.of(date, execution.getJob().getExpectedTime());
                        if (LocalDateTime.now().isAfter(expected.plusHours(1))) {
                            lateFiles++;
                        }
                    }
                    break;
                case ERROR:
                case CANCELLED:
                    errors++;
                    break;
            }
        }
        
        summary.setCompletedJobs(completed);
        summary.setInProgressJobs(inProgress);
        summary.setPendingJobs(pending);
        summary.setErrorJobs(errors);
        summary.setLateFiles(lateFiles);
        summary.setFailedJobs(errors);
        
        if (processedCount > 0) {
            summary.setAvgProcessingTime(totalProcessingTime / processedCount);
            summary.setOnTimeRate((onTimeCount * 100.0) / processedCount);
        } else {
            summary.setAvgProcessingTime(0);
            summary.setOnTimeRate(0);
        }
        
        return summary;
    }
    
    /**
     * Generate weekly report
     */
    public WeeklyReport generateWeeklyReport(LocalDate startDate, LocalDate endDate) {
        WeeklyReport report = new WeeklyReport();
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        
        List<JobExecution> executions = new ArrayList<>();
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            executions.addAll(jobExecutionRepository.findByExecutionDate(current));
            current = current.plusDays(1);
        }
        
        report.setTotalJobs(executions.size());
        report.setCompletedJobs((int) executions.stream()
            .filter(e -> e.getStatus() == JobStatus.COMPLETED).count());
        report.setErrorJobs((int) executions.stream()
            .filter(e -> e.getStatus() == JobStatus.ERROR || e.getStatus() == JobStatus.CANCELLED).count());
        
        // Calculate metrics
        List<JobExecution> completedJobs = executions.stream()
            .filter(e -> e.getStatus() == JobStatus.COMPLETED && e.getFileReceivedAt() != null)
            .collect(Collectors.toList());
        
        if (!completedJobs.isEmpty()) {
            double totalTime = completedJobs.stream()
                .mapToLong(e -> ChronoUnit.HOURS.between(e.getFileReceivedAt(), e.getUpdatedAt()))
                .average()
                .orElse(0);
            report.setAvgProcessingTime(totalTime);
            
            long onTimeCount = completedJobs.stream()
                .filter(e -> {
                    long hours = ChronoUnit.HOURS.between(e.getFileReceivedAt(), e.getUpdatedAt());
                    return hours <= e.getJob().getServiceLevel().getSlaHours();
                })
                .count();
            report.setOnTimeRate((onTimeCount * 100.0) / completedJobs.size());
        }
        
        // Group by customer
        Map<String, Long> customerStats = executions.stream()
            .collect(Collectors.groupingBy(
                e -> e.getJob().getCustomer().getName(),
                Collectors.counting()
            ));
        report.setCustomerBreakdown(customerStats);
        
        // Group by status
        Map<JobStatus, Long> statusStats = executions.stream()
            .collect(Collectors.groupingBy(
                JobExecution::getStatus,
                Collectors.counting()
            ));
        report.setStatusBreakdown(statusStats);
        
        return report;
    }
    
    /**
     * Generate customer performance report
     */
    public CustomerPerformanceReport generateCustomerReport(Long customerId, LocalDate startDate, LocalDate endDate) {
        CustomerPerformanceReport report = new CustomerPerformanceReport();
        report.setCustomer(customerRepository.findById(customerId).orElse(null));
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        
        List<JobExecution> executions = new ArrayList<>();
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            List<JobExecution> dailyExecutions = jobExecutionRepository.findByExecutionDate(current);
            executions.addAll(dailyExecutions.stream()
                .filter(e -> e.getJob().getCustomer().getId().equals(customerId))
                .collect(Collectors.toList()));
            current = current.plusDays(1);
        }
        
        report.setTotalJobs(executions.size());
        report.setCompletedJobs((int) executions.stream()
            .filter(e -> e.getStatus() == JobStatus.COMPLETED).count());
        report.setErrorJobs((int) executions.stream()
            .filter(e -> e.getStatus() == JobStatus.ERROR).count());
        
        // Calculate on-time delivery rate
        List<JobExecution> completedJobs = executions.stream()
            .filter(e -> e.getStatus() == JobStatus.COMPLETED && e.getFileReceivedAt() != null)
            .collect(Collectors.toList());
        
        if (!completedJobs.isEmpty()) {
            long onTimeCount = completedJobs.stream()
                .filter(e -> {
                    long hours = ChronoUnit.HOURS.between(e.getFileReceivedAt(), e.getUpdatedAt());
                    return hours <= e.getJob().getServiceLevel().getSlaHours();
                })
                .count();
            report.setOnTimeDeliveryRate((onTimeCount * 100.0) / completedJobs.size());
        }
        
        return report;
    }
    
    /**
     * Generate SLA compliance report
     */
    public SLAComplianceReport generateSLAReport(LocalDate startDate, LocalDate endDate) {
        SLAComplianceReport report = new SLAComplianceReport();
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        
        List<JobExecution> executions = new ArrayList<>();
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            executions.addAll(jobExecutionRepository.findByExecutionDate(current));
            current = current.plusDays(1);
        }
        
        List<JobExecution> completedJobs = executions.stream()
            .filter(e -> e.getStatus() == JobStatus.COMPLETED && e.getFileReceivedAt() != null)
            .collect(Collectors.toList());
        
        report.setTotalCompleted(completedJobs.size());
        
        int metSLA = 0;
        int missedSLA = 0;
        Map<String, SLAStats> serviceLevelStats = new HashMap<>();
        
        for (JobExecution execution : completedJobs) {
            long actualHours = ChronoUnit.HOURS.between(
                execution.getFileReceivedAt(), 
                execution.getUpdatedAt()
            );
            int slaHours = execution.getJob().getServiceLevel().getSlaHours();
            String serviceLevelName = execution.getJob().getServiceLevel().getName();
            
            if (actualHours <= slaHours) {
                metSLA++;
            } else {
                missedSLA++;
            }
            
            // Track per service level
            serviceLevelStats.putIfAbsent(serviceLevelName, new SLAStats());
            SLAStats stats = serviceLevelStats.get(serviceLevelName);
            stats.total++;
            if (actualHours <= slaHours) {
                stats.met++;
            } else {
                stats.missed++;
            }
        }
        
        report.setMetSLA(metSLA);
        report.setMissedSLA(missedSLA);
        if (completedJobs.size() > 0) {
            report.setComplianceRate((metSLA * 100.0) / completedJobs.size());
        }
        report.setServiceLevelBreakdown(serviceLevelStats);
        
        return report;
    }
}

// WeeklyReport.java
package com.outputjob.tracker.service;

import com.outputjob.tracker.entity.JobStatus;
import lombok.Data;
import java.time.LocalDate;
import java.util.Map;

@Data
public class WeeklyReport {
    private LocalDate startDate;
    private LocalDate endDate;
    private int totalJobs;
    private int completedJobs;
    private int errorJobs;
    private double avgProcessingTime;
    private double onTimeRate;
    private Map<String, Long> customerBreakdown;
    private Map<JobStatus, Long> statusBreakdown;
}

// CustomerPerformanceReport.java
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

// SLAComplianceReport.java
package com.outputjob.tracker.service;

import lombok.Data;
import java.time.LocalDate;
import java.util.Map;

@Data
public class SLAComplianceReport {
    private LocalDate startDate;
    private LocalDate endDate;
    private int totalCompleted;
    private int metSLA;
    private int missedSLA;
    private double complianceRate;
    private Map<String, SLAStats> serviceLevelBreakdown;
}

@Data
class SLAStats {
    int total;
    int met;
    int missed;
    
    public double getComplianceRate() {
        return total > 0 ? (met * 100.0) / total : 0;
    }
}