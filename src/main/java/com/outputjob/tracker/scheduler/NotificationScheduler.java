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

    @Scheduled(cron = "0 0 * * * *")
    public void checkLateFiles() {
        LocalDate today = LocalDate.now();
        List<JobExecution> todayExecutions = jobExecutionRepository.findByExecutionDate(today);

        for (JobExecution execution : todayExecutions) {
            if (execution.getStatus() == JobStatus.PENDING) {
                LocalTime expectedTime = execution.getJob().getExpectedTime();
                if (expectedTime != null) {
                    LocalDateTime cutoff = LocalDateTime.of(today, expectedTime).plusHours(2);
                    if (LocalDateTime.now().isAfter(cutoff)) {
                        System.out.println("Late file detected: " + execution.getExpectedFilename());
                        emailService.sendLateFileNotification(execution);
                    }
                }
            }
        }
    }

    @Scheduled(cron = "0 0 18 * * *")
    public void sendDailySummary() {
        try {
            var summary = reportingService.generateDailySummary(LocalDate.now());
            emailService.sendDailySummaryReport(summary);
            System.out.println("Daily summary report sent");
        } catch (Exception e) {
            System.err.println("Failed to send daily summary: " + e.getMessage());
        }
    }

    @Scheduled(cron = "0 0 8 * * MON")
    public void sendWeeklyReport() {
        try {
            LocalDate end = LocalDate.now();
            reportingService.generateWeeklyReport(end.minusDays(7), end);
            System.out.println("Weekly report generated");
        } catch (Exception e) {
            System.err.println("Failed to generate weekly report: " + e.getMessage());
        }
    }

    @Scheduled(cron = "0 0,30 8-17 * * MON-FRI")
    public void checkSLAWarnings() {
        LocalDate today = LocalDate.now();
        List<JobExecution> executions = jobExecutionRepository.findByExecutionDate(today);

        for (JobExecution execution : executions) {
            if (execution.getStatus() == JobStatus.RECEIVED || execution.getStatus() == JobStatus.PROCESSING) {
                if (execution.getFileReceivedAt() != null) {
                    int slaHours = execution.getJob().getServiceLevel().getSlaHours();
                    LocalDateTime deadline = execution.getFileReceivedAt().plusHours(slaHours);
                    LocalDateTime warning = deadline.minusHours(2);
                    if (LocalDateTime.now().isAfter(warning) && LocalDateTime.now().isBefore(deadline)) {
                        System.out.println("SLA warning for: " + execution.getJob().getJobName());
                    }
                }
            }
        }
    }
}
