// NotificationScheduler.java
package com.outputjob.tracker.scheduler;

import com.outputjob.tracker.entity.JobExecution;
import com.outputjob.tracker.entity.JobStatus;
import com.outputjob.tracker.repository.JobExecutionRepository;
import com.outputjob.tracker.service.EmailService;
import com.outputjob.tracker.service.ReportingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Component
public class NotificationScheduler {
    
    @Autowired
    private JobExecutionRepository jobExecutionRepository;
    
    @Autowired
    private EmailService emailService;
    
    @Autowired
    private ReportingService reportingService;
    
    /**
     * Check for late files every hour
     * Runs at the top of every hour
     */
    @Scheduled(cron = "0 0 * * * *")
    public void checkLateFiles() {
        LocalDate today = LocalDate.now();
        List<JobExecution> todayExecutions = jobExecutionRepository.findByExecutionDate(today);
        
        for (JobExecution execution : todayExecutions) {
            if (execution.getStatus() == JobStatus.PENDING) {
                // Check if file is late based on expected time
                LocalTime expectedTime = execution.getJob().getExpectedTime();
                if (expectedTime != null) {
                    LocalDateTime expectedDateTime = LocalDateTime.of(today, expectedTime);
                    LocalDateTime cutoffTime = expectedDateTime.plusHours(2); // 2 hour grace period
                    
                    if (LocalDateTime.now().isAfter(cutoffTime)) {
                        System.out.println("Late file detected: " + execution.getExpectedFilename());
                        emailService.sendLateFileNotification(execution);
                    }
                }
            }
        }
    }
    
    /**
     * Send daily summary report
     * Runs at 6:00 PM every day
     */
    @Scheduled(cron = "0 0 18 * * *")
    public void sendDailySummary() {
        try {
            var summary = reportingService.generateDailySummary(LocalDate.now());
            emailService.sendDailySummaryReport(summary);
            System.out.println("Daily summary report sent successfully");
        } catch (Exception e) {
            System.err.println("Failed to send daily summary: " + e.getMessage());
        }
    }
    
    /**
     * Send weekly report
     * Runs every Monday at 8:00 AM
     */
    @Scheduled(cron = "0 0 8 * * MON")
    public void sendWeeklyReport() {
        try {
            LocalDate endDate = LocalDate.now();
            LocalDate startDate = endDate.minusDays(7);
            var report = reportingService.generateWeeklyReport(startDate, endDate);
            // Send weekly report email
            System.out.println("Weekly report generated successfully");
        } catch (Exception e) {
            System.err.println("Failed to send weekly report: " + e.getMessage());
        }
    }
    
    /**
     * Check for jobs approaching SLA deadline
     * Runs every 30 minutes during business hours
     */
    @Scheduled(cron = "0 0,30 8-17 * * MON-FRI")
    public void checkSLAWarnings() {
        LocalDate today = LocalDate.now();
        List<JobExecution> executions = jobExecutionRepository.findByExecutionDate(today);
        
        for (JobExecution execution : executions) {
            if (execution.getStatus() == JobStatus.RECEIVED || 
                execution.getStatus() == JobStatus.PROCESSING) {
                
                // Calculate time remaining until SLA deadline
                int slaHours = execution.getJob().getServiceLevel().getSlaHours();
                LocalDateTime deadline = execution.getFileReceivedAt().plusHours(slaHours);
                LocalDateTime warningTime = deadline.minusHours(2); // Warn 2 hours before deadline
                
                if (LocalDateTime.now().isAfter(warningTime) && 
                    LocalDateTime.now().isBefore(deadline)) {
                    System.out.println("SLA warning for: " + execution.getJob().getJobName());
                    // Could send SLA warning email here
                }
            }
        }
    }
}

// Application.java - Enable Scheduling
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