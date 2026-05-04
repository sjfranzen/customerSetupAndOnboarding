package com.outputjob.tracker.service;

import com.outputjob.tracker.entity.JobExecution;
import com.outputjob.tracker.entity.JobStatus;
import com.outputjob.tracker.repository.CustomerRepository;
import com.outputjob.tracker.repository.JobExecutionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportingService {

    @Autowired
    private JobExecutionRepository jobExecutionRepository;

    @Autowired
    private CustomerRepository customerRepository;

    public DailySummary generateDailySummary(LocalDate date) {
        List<JobExecution> executions = jobExecutionRepository.findByExecutionDate(date);

        DailySummary summary = new DailySummary();
        summary.setDate(date);
        summary.setTotalJobs(executions.size());

        int completed = 0, inProgress = 0, pending = 0, errors = 0, lateFiles = 0, onTimeCount = 0;
        double totalProcessingTime = 0;
        int processedCount = 0;

        for (JobExecution execution : executions) {
            switch (execution.getStatus()) {
                case COMPLETED:
                    completed++;
                    if (execution.getFileReceivedAt() != null && execution.getUpdatedAt() != null) {
                        long hours = ChronoUnit.HOURS.between(execution.getFileReceivedAt(), execution.getUpdatedAt());
                        totalProcessingTime += hours;
                        processedCount++;
                        if (hours <= execution.getJob().getServiceLevel().getSlaHours()) {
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
                    if (execution.getJob().getExpectedTime() != null) {
                        java.time.LocalDateTime expected = java.time.LocalDateTime.of(date, execution.getJob().getExpectedTime());
                        if (java.time.LocalDateTime.now().isAfter(expected.plusHours(1))) {
                            lateFiles++;
                        }
                    }
                    break;
                case ERROR:
                case CANCELLED:
                    errors++;
                    break;
                default:
                    break;
            }
        }

        summary.setCompletedJobs(completed);
        summary.setInProgressJobs(inProgress);
        summary.setPendingJobs(pending);
        summary.setErrorJobs(errors);
        summary.setLateFiles(lateFiles);
        summary.setFailedJobs(errors);
        summary.setAvgProcessingTime(processedCount > 0 ? totalProcessingTime / processedCount : 0);
        summary.setOnTimeRate(processedCount > 0 ? (onTimeCount * 100.0) / processedCount : 0);

        return summary;
    }

    public WeeklyReport generateWeeklyReport(LocalDate startDate, LocalDate endDate) {
        WeeklyReport report = new WeeklyReport();
        report.setStartDate(startDate);
        report.setEndDate(endDate);

        List<JobExecution> executions = new ArrayList<>();
        for (LocalDate d = startDate; !d.isAfter(endDate); d = d.plusDays(1)) {
            executions.addAll(jobExecutionRepository.findByExecutionDate(d));
        }

        report.setTotalJobs(executions.size());
        report.setCompletedJobs((int) executions.stream().filter(e -> e.getStatus() == JobStatus.COMPLETED).count());
        report.setErrorJobs((int) executions.stream()
            .filter(e -> e.getStatus() == JobStatus.ERROR || e.getStatus() == JobStatus.CANCELLED).count());

        List<JobExecution> completed = executions.stream()
            .filter(e -> e.getStatus() == JobStatus.COMPLETED && e.getFileReceivedAt() != null && e.getUpdatedAt() != null)
            .collect(Collectors.toList());

        if (!completed.isEmpty()) {
            double avgTime = completed.stream()
                .mapToLong(e -> ChronoUnit.HOURS.between(e.getFileReceivedAt(), e.getUpdatedAt()))
                .average().orElse(0);
            report.setAvgProcessingTime(avgTime);

            long onTime = completed.stream()
                .filter(e -> ChronoUnit.HOURS.between(e.getFileReceivedAt(), e.getUpdatedAt())
                    <= e.getJob().getServiceLevel().getSlaHours())
                .count();
            report.setOnTimeRate((onTime * 100.0) / completed.size());
        }

        report.setCustomerBreakdown(executions.stream().collect(
            Collectors.groupingBy(e -> e.getJob().getCustomer().getName(), Collectors.counting())));
        report.setStatusBreakdown(executions.stream().collect(
            Collectors.groupingBy(JobExecution::getStatus, Collectors.counting())));

        return report;
    }

    public CustomerPerformanceReport generateCustomerReport(Long customerId, LocalDate startDate, LocalDate endDate) {
        CustomerPerformanceReport report = new CustomerPerformanceReport();
        report.setCustomer(customerRepository.findById(customerId).orElse(null));
        report.setStartDate(startDate);
        report.setEndDate(endDate);

        List<JobExecution> executions = new ArrayList<>();
        for (LocalDate d = startDate; !d.isAfter(endDate); d = d.plusDays(1)) {
            jobExecutionRepository.findByExecutionDate(d).stream()
                .filter(e -> e.getJob().getCustomer().getId().equals(customerId))
                .forEach(executions::add);
        }

        report.setTotalJobs(executions.size());
        report.setCompletedJobs((int) executions.stream().filter(e -> e.getStatus() == JobStatus.COMPLETED).count());
        report.setErrorJobs((int) executions.stream().filter(e -> e.getStatus() == JobStatus.ERROR).count());

        List<JobExecution> completed = executions.stream()
            .filter(e -> e.getStatus() == JobStatus.COMPLETED && e.getFileReceivedAt() != null && e.getUpdatedAt() != null)
            .collect(Collectors.toList());

        if (!completed.isEmpty()) {
            long onTime = completed.stream()
                .filter(e -> ChronoUnit.HOURS.between(e.getFileReceivedAt(), e.getUpdatedAt())
                    <= e.getJob().getServiceLevel().getSlaHours())
                .count();
            report.setOnTimeDeliveryRate((onTime * 100.0) / completed.size());
        }

        return report;
    }

    public SLAComplianceReport generateSLAReport(LocalDate startDate, LocalDate endDate) {
        SLAComplianceReport report = new SLAComplianceReport();
        report.setStartDate(startDate);
        report.setEndDate(endDate);

        List<JobExecution> executions = new ArrayList<>();
        for (LocalDate d = startDate; !d.isAfter(endDate); d = d.plusDays(1)) {
            executions.addAll(jobExecutionRepository.findByExecutionDate(d));
        }

        List<JobExecution> completed = executions.stream()
            .filter(e -> e.getStatus() == JobStatus.COMPLETED && e.getFileReceivedAt() != null && e.getUpdatedAt() != null)
            .collect(Collectors.toList());

        report.setTotalCompleted(completed.size());

        int metSLA = 0, missedSLA = 0;
        Map<String, SLAStats> serviceLevelStats = new HashMap<>();

        for (JobExecution execution : completed) {
            long actualHours = ChronoUnit.HOURS.between(execution.getFileReceivedAt(), execution.getUpdatedAt());
            int slaHours = execution.getJob().getServiceLevel().getSlaHours();
            String slName = execution.getJob().getServiceLevel().getName();

            if (actualHours <= slaHours) metSLA++; else missedSLA++;

            serviceLevelStats.putIfAbsent(slName, new SLAStats());
            SLAStats stats = serviceLevelStats.get(slName);
            stats.total++;
            if (actualHours <= slaHours) stats.met++; else stats.missed++;
        }

        report.setMetSLA(metSLA);
        report.setMissedSLA(missedSLA);
        report.setComplianceRate(completed.size() > 0 ? (metSLA * 100.0) / completed.size() : 0);
        report.setServiceLevelBreakdown(serviceLevelStats);

        return report;
    }
}
